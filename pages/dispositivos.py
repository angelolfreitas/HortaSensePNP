"""HortaSense | Dispositivos e Regras de Alerta (etapa 4).

O painel é montado a partir do cadastro de dispositivos da API: cada
dispositivo mostra as métricas definidas no seu tipo, sem página fixa por sensor.
"""

from datetime import datetime, timezone
from html import escape
from zoneinfo import ZoneInfo

import pandas as pd
import plotly.graph_objects as go
import requests
import streamlit as st

from auth import pode_gerenciar
from database import (
    alterar_regra,
    criar_dispositivo,
    criar_regra,
    criar_tipo,
    excluir_regra,
    listar_alertas,
    listar_dispositivos,
    listar_regras,
    listar_tipos,
    ultimas_leituras,
)

FUSO_LOCAL = ZoneInfo("America/Fortaleza")
LIMITE_RECENTE_SEG = 60
NIVEIS = {
    "CRITICO": ("Crítico", "#AC3028", "#FFD8D0"),
    "ATENCAO": ("Atenção", "#1D5FA7", "#DCEBFC"),
}
OPERADORES = {"Maior que": "MAIOR_QUE", "Menor que": "MENOR_QUE"}
ROTULO_OPERADOR = {v: k.lower() for k, v in OPERADORES.items()}
EXIBICAO_POR_TIPO = {"NUMERO": "LINHA", "BOOLEANO": "LIGADO_DESLIGADO", "TEXTO": "TEXTO"}
ERRO_API = "Não foi possível consultar a API. Confira se o backend está rodando e veja o log."


def estilo():
    st.html("""
    <style>
      .hs-dp-hero {
        background: linear-gradient(112deg, #2F5A3A 0%, #35663F 57%, #668B4A 100%);
        border-radius: 32px 32px 32px 9px; padding: 38px 44px; margin-bottom: 24px;
        color: #FFFDF6; font-family: 'Manrope', sans-serif;
      }
      .hs-dp-hero h1 { color:#FFFDF6 !important; font-family:'Bricolage Grotesque',sans-serif;
        font-size: clamp(30px,4vw,46px); letter-spacing:-.05em; margin:0 0 10px; }
      .hs-dp-hero p { color:#F8F1DC !important; max-width:640px; margin:0; font-size:15px; line-height:1.7; }
      .hs-dp-card { background:#FFFDF6; border:1px solid #D8DFC9; border-radius:24px 24px 24px 9px;
        padding:20px 22px; margin-bottom:14px; font-family:'Manrope',sans-serif;
        box-shadow:0 8px 22px rgba(47,90,58,.05); }
      .hs-dp-head { display:flex; justify-content:space-between; align-items:center;
        gap:12px; flex-wrap:wrap; margin-bottom:12px; }
      .hs-dp-name { color:#2F5A3A; font:800 22px 'Bricolage Grotesque',sans-serif; letter-spacing:-.03em; }
      .hs-dp-meta { color:#57664F; font-size:12px; }
      .hs-dp-pill { font-size:11px; font-weight:800; border-radius:999px; padding:7px 13px; white-space:nowrap; }
      .hs-dp-metrics { display:flex; gap:12px; flex-wrap:wrap; }
      .hs-dp-metric { flex:1 1 150px; border:1px solid #D8DFC9; border-radius:18px 18px 18px 6px;
        padding:14px 16px; background:#F4F7E9; }
      .hs-dp-metric-label { color:#57664F; font-size:11px; font-weight:700; }
      .hs-dp-metric-val { color:#2F5A3A; font:800 28px 'Bricolage Grotesque',sans-serif; margin-top:4px; }
      .hs-dp-metric-unit { font:700 14px 'Manrope',sans-serif; color:#57664F; }
    </style>
    """)


def metricas_de(disp):
    return (disp.get("tipo") or {}).get("metricas", [])


def horario_local(texto):
    return datetime.fromisoformat(texto).astimezone(FUSO_LOCAL)


def formatar_valor(valor, metrica):
    """Mostra o valor conforme o tipo de dado da métrica."""
    if valor is None:
        return "—"
    tipo = metrica.get("tipo_dado")
    if tipo == "BOOLEANO":
        return "Ligado" if valor else "Desligado"
    if tipo == "NUMERO":
        try:
            return f"{float(valor):.1f}".replace(".", ",")
        except (TypeError, ValueError):
            pass
    return str(valor)


def mensagem_http(erro, padrao):
    resposta = getattr(erro, "response", None)
    if resposta is not None:
        return {
            400: "Confira os dados informados.",
            403: "Seu perfil não tem permissão para isso.",
            404: "Item não encontrado.",
            409: "Já existe um registro com esse código ou nome.",
        }.get(resposta.status_code, padrao)
    return padrao


def pilula(texto, cor, fundo):
    return (f'<span class="hs-dp-pill" style="color:{cor};background:{fundo};'
            f'border:1px solid {cor}33">{escape(texto)}</span>')


def cartao_dispositivo(disp, leituras, alertas_ativos):
    if not leituras:
        status = pilula("Sem leituras", "#765B27", "#FFF0CD")
        ultimo = "Nenhuma leitura recebida"
        valores = {}
    else:
        recente_leitura = leituras[0]
        hora = horario_local(recente_leitura["received_at"])
        segundos = (datetime.now(timezone.utc) - hora.astimezone(timezone.utc)).total_seconds()
        status = (pilula("Dados recentes", "#256E3C", "#E4F3E0") if segundos <= LIMITE_RECENTE_SEG
                  else pilula("Sem dados recentes", "#765B27", "#FFF0CD"))
        ultimo = f"Última leitura: {hora:%d/%m/%Y às %H:%M:%S}"
        valores = recente_leitura.get("values", {})

    blocos = ""
    for m in metricas_de(disp):
        unidade = m.get("unidade") or ""
        blocos += (
            '<div class="hs-dp-metric">'
            f'<div class="hs-dp-metric-label">{escape(m.get("rotulo", m["chave"]))}</div>'
            f'<div class="hs-dp-metric-val">{escape(formatar_valor(valores.get(m["chave"]), m))} '
            f'<span class="hs-dp-metric-unit">{escape(unidade)}</span></div></div>'
        )

    pilulas_alerta = ""
    for a in alertas_ativos:
        nome, cor, fundo = NIVEIS.get(a.get("nivel"), NIVEIS["ATENCAO"])
        pilulas_alerta += pilula(f"{nome}: {a.get('mensagem', '')}", cor, fundo) + " "

    vazio = '<span class="hs-dp-meta">Sem métricas cadastradas.</span>'
    st.html(
        '<div class="hs-dp-card">'
        '<div class="hs-dp-head"><div>'
        f'<div class="hs-dp-name">{escape(disp.get("nome", disp["codigo"]))}</div>'
        f'<div class="hs-dp-meta">{escape(disp["codigo"])} · {escape(ultimo)}</div>'
        f'</div><div>{status}</div></div>'
        f'<div class="hs-dp-metrics">{blocos or vazio}</div>'
        f'<div style="margin-top:12px;display:flex;gap:8px;flex-wrap:wrap">{pilulas_alerta}</div>'
        '</div>'
    )


def grafico_metrica(disp, leituras):
    numericas = {m["chave"]: m for m in metricas_de(disp) if m.get("tipo_dado") == "NUMERO"}
    if not numericas or not leituras:
        st.info("Sem métricas numéricas ou leituras para o gráfico.")
        return
    chave = st.selectbox(
        "Métrica do gráfico", list(numericas),
        format_func=lambda c: numericas[c].get("rotulo", c),
        key=f"hs_dp_metrica_{disp['codigo']}",
    )
    pontos = [(horario_local(l["received_at"]), l.get("values", {}).get(chave)) for l in leituras]
    dados = pd.DataFrame(pontos, columns=["horario", "valor"]).dropna().sort_values("horario")
    if dados.empty:
        st.info("Sem valores dessa métrica nas últimas leituras.")
        return
    unidade = numericas[chave].get("unidade") or ""
    figura = go.Figure(go.Scatter(
        x=dados["horario"], y=dados["valor"], mode="lines+markers",
        line=dict(color="#438D4D", width=3), marker=dict(size=7),
        hovertemplate="<b>%{x|%d/%m %H:%M:%S}</b><br>%{y:.1f} " + unidade + "<extra></extra>",
    ))
    figura.update_layout(
        height=320, margin=dict(l=10, r=10, t=20, b=20), showlegend=False,
        paper_bgcolor="rgba(0,0,0,0)", plot_bgcolor="rgba(0,0,0,0)",
        yaxis_title=f"{numericas[chave].get('rotulo', chave)} ({unidade})" if unidade else None,
    )
    figura.update_yaxes(gridcolor="#D8DFC9")
    st.plotly_chart(figura, width="stretch", key=f"hs_dp_grafico_{disp['codigo']}",
                    config={"displayModeBar": False})


@st.fragment(run_every="10s")
def painel():
    try:
        dispositivos = listar_dispositivos()
        alertas = listar_alertas(apenas_ativos=True)
    except requests.RequestException:
        st.error(ERRO_API)
        return

    if not dispositivos:
        st.info("Nenhum dispositivo cadastrado ainda."
                + (" Use a aba Cadastro para adicionar o primeiro." if pode_gerenciar() else ""))
        return

    for disp in dispositivos:
        try:
            leituras = ultimas_leituras(disp["codigo"], 100)
        except requests.RequestException:
            st.error(f"Falha ao consultar {disp.get('nome', disp['codigo'])}.")
            continue
        ativos = [a for a in alertas if a.get("dispositivo") == disp["codigo"]]
        cartao_dispositivo(disp, leituras, ativos)
        with st.expander("Ver gráfico"):
            grafico_metrica(disp, leituras)


def aba_alertas():
    try:
        nomes = {d["codigo"]: d.get("nome", d["codigo"]) for d in listar_dispositivos()}
        alertas = listar_alertas()
    except requests.RequestException:
        st.error(ERRO_API)
        return
    if not alertas:
        st.success("Nenhum alerta registrado.")
        return
    for a in alertas:
        nome, cor, fundo = NIVEIS.get(a.get("nivel"), NIVEIS["ATENCAO"])
        inicio = horario_local(a["inicio"]).strftime("%d/%m/%Y %H:%M:%S") if a.get("inicio") else "—"
        situacao = "Em andamento" if a.get("ativo") else "Encerrado"
        st.html(
            '<div class="hs-dp-card">'
            f'<div class="hs-dp-head"><div><div class="hs-dp-name">{escape(a.get("mensagem", "Alerta"))}</div>'
            f'<div class="hs-dp-meta">{escape(nomes.get(a.get("dispositivo"), a.get("dispositivo", "")))} · {escape(inicio)}</div></div>'
            f'<div>{pilula(nome, cor, fundo)} {pilula(situacao, "#2F5A3A", "#EDF3E5")}</div></div></div>'
        )


def aba_regras():
    try:
        dispositivos = listar_dispositivos()
        regras = listar_regras()
    except requests.RequestException:
        st.error(ERRO_API)
        return

    por_codigo = {d["codigo"]: d for d in dispositivos}
    if regras:
        for r in regras:
            disp = por_codigo.get(r["dispositivo"], {})
            rotulo = next((m.get("rotulo", m["chave"]) for m in metricas_de(disp) if m["chave"] == r["metrica"]),
                          r["metrica"])
            texto = (f"**{disp.get('nome', r['dispositivo'])}** · {rotulo} "
                     f"{ROTULO_OPERADOR.get(r['operador'], r['operador'])} {r['limite']:g} "
                     f"→ {NIVEIS.get(r['nivel'], (r['nivel'],))[0]}")
            col_t, col_a, col_x = st.columns([6, 2, 1], vertical_alignment="center")
            col_t.markdown(texto)
            if not pode_gerenciar():
                continue
            atual = bool(r.get("ativa", True))
            nova = col_a.toggle("Ativa", value=atual, key=f"hs_regra_ativa_{r['id']}")
            if nova != atual:
                try:
                    alterar_regra(r["id"], nova)
                    st.rerun()
                except requests.RequestException as erro:
                    st.error(mensagem_http(erro, "Não foi possível alterar a regra."))
            if col_x.button("🗑", key=f"hs_regra_del_{r['id']}", help="Excluir regra"):
                try:
                    excluir_regra(r["id"])
                    st.rerun()
                except requests.RequestException as erro:
                    st.error(mensagem_http(erro, "Não foi possível excluir a regra."))
    else:
        st.info("Nenhuma regra cadastrada.")

    if not pode_gerenciar():
        st.caption("Somente ADMIN e MANAGER criam ou alteram regras.")
        return
    if not dispositivos:
        return

    st.markdown("#### Nova regra")
    codigo = st.selectbox("Dispositivo", list(por_codigo),
                          format_func=lambda c: por_codigo[c].get("nome", c), key="hs_nr_disp")
    numericas = {m["chave"]: m for m in metricas_de(por_codigo[codigo]) if m.get("tipo_dado") == "NUMERO"}
    with st.form("hs_nova_regra", clear_on_submit=True):
        chave = st.selectbox("Métrica", list(numericas) or ["—"],
                             format_func=lambda c: numericas.get(c, {}).get("rotulo", c))
        c1, c2, c3 = st.columns(3)
        operador = c1.selectbox("Condição", list(OPERADORES))
        limite = c2.number_input("Limite", value=0.0, step=1.0)
        nivel = c3.selectbox("Nível", list(NIVEIS), format_func=lambda n: NIVEIS[n][0])
        enviar = st.form_submit_button("Criar regra", type="primary", width="stretch")
    if enviar:
        if not numericas:
            st.warning("Esse dispositivo não tem métricas numéricas.")
            return
        try:
            criar_regra({
                "dispositivo": codigo, "metrica": chave, "operador": OPERADORES[operador],
                "limite": limite, "nivel": nivel, "ativa": True,
            })
            st.rerun()
        except requests.RequestException as erro:
            st.error(mensagem_http(erro, "Não foi possível criar a regra."))


def ler_metricas(texto):
    """Converte linhas 'chave;rótulo;unidade;tipo;mínimo;máximo'. Retorna (lista, erro)."""
    metricas = []
    for linha in texto.splitlines():
        if not linha.strip():
            continue
        p = [x.strip() for x in linha.split(";")]
        p += [""] * (6 - len(p))
        chave, rotulo, unidade, tipo, minimo, maximo = p[:6]
        tipo = (tipo or "NUMERO").upper()
        if not chave or not rotulo or tipo not in EXIBICAO_POR_TIPO:
            return None, f"Linha inválida: {linha}"
        try:
            vmin = float(minimo.replace(",", ".")) if minimo else None
            vmax = float(maximo.replace(",", ".")) if maximo else None
        except ValueError:
            return None, f"Mínimo ou máximo inválido: {linha}"
        metricas.append({
            "chave": chave, "rotulo": rotulo, "unidade": unidade or None,
            "tipo_dado": tipo, "exibicao": EXIBICAO_POR_TIPO[tipo],
            "minimo": vmin, "maximo": vmax,
        })
    return metricas, None


def aba_cadastro():
    if not pode_gerenciar():
        st.info("Somente ADMIN e MANAGER cadastram tipos e dispositivos.")
        return

    st.markdown("#### Novo dispositivo")
    try:
        tipos = listar_tipos()
    except requests.RequestException:
        st.error(ERRO_API)
        return
    if tipos:
        with st.form("hs_novo_dispositivo", clear_on_submit=True):
            codigo = st.text_input("Código (o mesmo usado no MQTT)", placeholder="reservatorio_01")
            nome = st.text_input("Nome", placeholder="Reservatório principal")
            tipo = st.selectbox("Tipo", tipos, format_func=lambda t: t["nome"])
            enviar = st.form_submit_button("Cadastrar dispositivo", type="primary", width="stretch")
        if enviar:
            if not codigo.strip() or not nome.strip():
                st.warning("Preencha o código e o nome.")
            else:
                try:
                    criar_dispositivo(codigo.strip(), nome.strip(), tipo["id"])
                    st.success("Dispositivo cadastrado.")
                except requests.RequestException as erro:
                    st.error(mensagem_http(erro, "Não foi possível cadastrar. Veja o log do backend."))
    else:
        st.info("Cadastre primeiro um tipo de dispositivo, logo abaixo.")

    st.markdown("#### Novo tipo de dispositivo")
    st.caption("Uma métrica por linha: chave;rótulo;unidade;tipo;mínimo;máximo. "
               "Tipo: NUMERO, BOOLEANO ou TEXTO. A chave usa minúsculas, números e _.")
    with st.form("hs_novo_tipo", clear_on_submit=True):
        nome_tipo = st.text_input("Nome do tipo", placeholder="Reservatório")
        texto = st.text_area("Métricas", placeholder="water_level;Nível da água;%;NUMERO;0;100\npump_on;Bomba;;BOOLEANO",
                             height=120)
        enviar_tipo = st.form_submit_button("Criar tipo", type="primary", width="stretch")
    if enviar_tipo:
        metricas, erro_linha = ler_metricas(texto)
        if erro_linha:
            st.warning(erro_linha)
        elif not nome_tipo.strip() or not metricas:
            st.warning("Preencha o nome e ao menos uma métrica.")
        else:
            try:
                criar_tipo({"nome": nome_tipo.strip(), "metricas": metricas})
                st.success("Tipo criado.")
                st.rerun()
            except requests.RequestException as erro:
                st.error(mensagem_http(erro, "Não foi possível criar o tipo. Veja o log do backend."))


def main():
    estilo()
    st.html("""
    <div class="hs-dp-hero"><h1>Dispositivos</h1>
    <p>Acompanhe todos os dispositivos cadastrados, como horta e reservatório,
    com leituras em tempo quase real e alertas configuráveis.</p></div>
    """)
    abas = ["Painel", "Alertas", "Regras"] + (["Cadastro"] if pode_gerenciar() else [])
    telas = st.tabs(abas)
    with telas[0]:
        painel()
    with telas[1]:
        aba_alertas()
    with telas[2]:
        aba_regras()
    if pode_gerenciar():
        with telas[3]:
            aba_cadastro()


main()
