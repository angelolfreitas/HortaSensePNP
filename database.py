"""HortaSense: acesso aos dados pela API Spring Boot."""

from datetime import datetime

from auth import get_autenticado as _get
from auth import requisitar as _req


def _normalizar(registros):
    # Mantém todas as datas no mesmo formato, mesmo com fração de segundo zero.
    for registro in registros:
        horario = datetime.fromisoformat(registro["received_at"])
        registro["received_at"] = horario.isoformat(timespec="microseconds")
    return registros


def inicializar_banco():
    return True


def salvar_medicao(dados):
    raise NotImplementedError("A API ainda não recebe medições.")


def consultar_ultimas_medicoes(limite=10):
    return _normalizar(_get("/api/medicoes/ultimas", {"limite": limite}))


def consultar_medicoes_intervalo(inicio_local, fim_local):
    if inicio_local.tzinfo is None or fim_local.tzinfo is None:
        raise ValueError("Os horários precisam conter informação de fuso.")
    if inicio_local >= fim_local:
        raise ValueError("O horário final deve ser posterior ao inicial.")

    params = {
        "inicio": inicio_local.isoformat(),
        "fim": fim_local.isoformat(),
        "pagina": 0,
        "tamanho": 1000,
    }
    registros = []
    while True:
        resposta = _get("/api/medicoes", params)
        registros.extend(resposta["itens"])
        if not resposta["tem_proxima"]:
            return _normalizar(registros)
        params["pagina"] += 1


# ---------------------------------------------------------------------------
# Etapa 4: dispositivos, leituras genéricas, alertas e regras.
# "codigo" é o identificador do aparelho (o mesmo usado no MQTT).
# ---------------------------------------------------------------------------

def listar_dispositivos():
    return _get("/api/dispositivos")


def listar_tipos():
    return _get("/api/tipos-dispositivo")


def criar_tipo(tipo):
    return _req("POST", "/api/tipos-dispositivo", corpo=tipo)


def criar_dispositivo(codigo, nome, tipo_id):
    return _req("POST", "/api/dispositivos",
                corpo={"codigo": codigo, "nome": nome, "tipo_id": tipo_id})


def ultimas_leituras(codigo, limite=100):
    return _get(f"/api/dispositivos/{codigo}/leituras/ultimas", {"limite": limite})


def listar_alertas(codigo=None, apenas_ativos=False):
    params = {}
    if codigo:
        params["dispositivo"] = codigo
    if apenas_ativos:
        params["ativo"] = "true"
    return _get("/api/alertas", params)


def listar_regras(codigo=None):
    return _get("/api/regras-alerta", {"dispositivo": codigo} if codigo else {})


def criar_regra(regra):
    return _req("POST", "/api/regras-alerta", corpo=regra)


def alterar_regra(regra_id, ativa):
    return _req("PATCH", f"/api/regras-alerta/{regra_id}", corpo={"ativa": ativa})


def excluir_regra(regra_id):
    return _req("DELETE", f"/api/regras-alerta/{regra_id}")
