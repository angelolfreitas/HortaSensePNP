"""HortaSense: telas de login e cadastro."""

import requests
import streamlit as st

from auth import cadastrar, entrar

SEM_API = "Não foi possível concluir. Confira se o backend está rodando e veja o log."

_, centro, _ = st.columns([1, 1.2, 1])

with centro:
    st.markdown("## 🌱 HortaSense")
    st.caption("Acompanhe sua horta.")

    aba_entrar, aba_criar = st.tabs(["Entrar", "Criar conta"])

    with aba_entrar:
        with st.form("hs_login"):
            email = st.text_input("E-mail")
            senha = st.text_input("Senha", type="password")
            enviar = st.form_submit_button("Entrar", type="primary", width="stretch")

        if enviar:
            if not email.strip() or not senha:
                st.warning("Preencha o e-mail e a senha.")
            else:
                try:
                    ok = entrar(email.strip(), senha)
                except requests.RequestException:
                    st.error(SEM_API)
                else:
                    if ok:
                        st.rerun()
                    st.error("E-mail ou senha inválidos.")

    with aba_criar:
        with st.form("hs_cadastro"):
            nome = st.text_input("Nome", max_chars=100)
            novo_email = st.text_input("Seu e-mail", max_chars=254)
            nova_senha = st.text_input("Crie uma senha", type="password", help="Mínimo de 8 caracteres.")
            confirmacao = st.text_input("Confirme a senha", type="password")
            criar = st.form_submit_button("Criar conta", type="primary", width="stretch")

        if criar:
            if not nome.strip() or not novo_email.strip() or not nova_senha:
                st.warning("Preencha todos os campos.")
            elif len(nova_senha) < 8:
                st.warning("A senha precisa ter pelo menos 8 caracteres.")
            elif nova_senha != confirmacao:
                st.warning("As senhas não são iguais.")
            else:
                try:
                    erro = cadastrar(nome.strip(), novo_email.strip(), nova_senha)
                except requests.RequestException:
                    st.error(SEM_API)
                else:
                    if erro:
                        st.error(erro)
                    else:
                        st.rerun()
