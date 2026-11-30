"""HortaSense: login e sessão com a API Spring Boot."""

import os

import requests
import streamlit as st

API_URL = os.getenv("HORTASENSE_API_URL", "http://localhost:8080").rstrip("/")
CHAVE = "hs_sessao"


def autenticado():
    return CHAVE in st.session_state


def usuario_atual():
    return st.session_state.get(CHAVE, {})


def pode_gerenciar():
    """ADMIN e MANAGER podem cadastrar dispositivos e regras de alerta."""
    return usuario_atual().get("role") in ("ADMIN", "MANAGER")


def _post(caminho, corpo):
    return requests.post(f"{API_URL}{caminho}", json=corpo, timeout=10)


def entrar(email, senha):
    resp = _post("/api/auth/login", {"email": email, "senha": senha})
    if resp.status_code in (400, 401):
        return False
    resp.raise_for_status()
    st.session_state[CHAVE] = resp.json()
    return True


def cadastrar(nome, email, senha):
    """Cria a conta e já inicia a sessão. Retorna a mensagem de erro, se houver."""
    resp = _post("/api/auth/registrar", {"nome": nome, "email": email, "senha": senha})
    if resp.status_code == 409:
        return "Este e-mail já está cadastrado."
    if resp.status_code == 400:
        return "Confira o nome, o e-mail e a senha."
    resp.raise_for_status()
    st.session_state[CHAVE] = resp.json()
    return None


def sair():
    sessao = st.session_state.pop(CHAVE, None)
    if sessao:
        try:
            _post("/api/auth/logout", {"refresh_token": sessao["refresh_token"]})
        except requests.RequestException:
            pass  # A sessão local já foi encerrada.


def _encerrar_sessao():
    st.session_state.pop(CHAVE, None)
    st.rerun()  # volta para a tela de login


def _renovar():
    resp = _post("/api/auth/refresh", {"refresh_token": usuario_atual()["refresh_token"]})
    if resp.status_code == 401:
        _encerrar_sessao()
    resp.raise_for_status()
    st.session_state[CHAVE] = resp.json()


def requisitar(metodo, caminho, params=None, corpo=None):
    """Chamada com o token; se ele expirou, renova e tenta mais uma vez."""
    if not autenticado():
        _encerrar_sessao()

    def chamar():
        cabecalhos = {"Authorization": f"Bearer {usuario_atual()['access_token']}"}
        return requests.request(
            metodo, f"{API_URL}{caminho}", params=params, json=corpo,
            headers=cabecalhos, timeout=15,
        )

    resp = chamar()
    if resp.status_code == 401:
        _renovar()
        resp = chamar()
        if resp.status_code == 401:
            _encerrar_sessao()
    resp.raise_for_status()
    return resp.json() if resp.content else None


def get_autenticado(caminho, params=None):
    return requisitar("GET", caminho, params=params)
