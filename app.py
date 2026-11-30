"""
HortaSense — Aplicação principal.

Configura a navegação multipáginas e a identidade
visual da barra lateral do dashboard.

A camada de dados (database.py) consulta a API Spring Boot.
As funcionalidades permanecem separadas nos módulos
da pasta pages.
"""

import streamlit as st

from auth import autenticado, sair, usuario_atual
from database import inicializar_banco
from hortasense_theme import aplicar_tema


# Configuração inicial da aplicação.
st.set_page_config(
    page_title="HortaSense | Monitoramento Ambiental",
    page_icon="🌱",
    layout="wide",
    initial_sidebar_state="expanded",
)


def main():
    """Inicializa os recursos e configura a navegação."""

    aplicar_tema()
    inicializar_banco()

    # Sem login, a única página disponível é a de acesso.
    if not autenticado():
        st.navigation(
            [st.Page("pages/login.py", title="Entrar")],
            position="hidden",
        ).run()
        return

    # ==========================================
    # REGISTRO DAS PÁGINAS
    # ==========================================

    visao_geral = st.Page(
        "pages/visao_geral.py",
        title="Visão Geral",
        icon=":material/dashboard:",
        default=True,
    )

    monitoramento_ar = st.Page(
        "pages/monitoramento_ar.py",
        title="Condições do Ar",
        icon=":material/air:",
    )

    historico = st.Page(
        "pages/historico.py",
        title="Histórico e Irrigação",
        icon=":material/show_chart:",
    )

    alertas = st.Page(
        "pages/alertas.py",
        title="Alertas e Ocorrências",
        icon=":material/notifications:",
    )

    dispositivos = st.Page(
        "pages/dispositivos.py",
        title="Dispositivos",
        icon=":material/sensors:",
    )

    configuracoes = st.Page(
        "pages/configuracoes.py",
        title="Configurações",
        icon=":material/settings:",
    )

    paginas = [
        visao_geral,
        monitoramento_ar,
        historico,
        alertas,
        dispositivos,
        configuracoes,
    ]

    # ==========================================
    # NAVEGAÇÃO
    # ==========================================

    navegacao = st.navigation(paginas, position="hidden")

    # ==========================================
    # MENU LATERAL
    # ==========================================

    with st.sidebar:

        # Identidade visual da plataforma.
        st.markdown("## 🌱 HortaSense")
        st.caption("Monitoramento Ambiental")

        st.divider()

        st.caption("MENU PRINCIPAL")

        for pagina in paginas:
            st.page_link(
                pagina,
                label=pagina.title,
                icon=pagina.icon,
                width="stretch",
            )

        st.divider()

        # Informações fixas do dispositivo.
        st.caption("DISPOSITIVO")
        st.markdown("**ESP32 • HortaSense 01**")
        st.caption("MVP IoT — Microcontroladores")

        st.divider()
        st.caption(f"Conectado como {usuario_atual()['nome']} ({usuario_atual()['role']})")
        if st.button("Sair", type="primary", width="stretch"):
            sair()
            st.rerun()

    # Executa a página selecionada.
    navegacao.run()


if __name__ == "__main__":
    main()
