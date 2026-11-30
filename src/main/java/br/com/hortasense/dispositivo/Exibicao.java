package br.com.hortasense.dispositivo;


public enum Exibicao {
    NUMERO, LINHA, LIGADO_DESLIGADO, TEXTO;

    public boolean aceita(TipoDado tipo) {
        return switch (this) {
            case NUMERO, LINHA -> tipo == TipoDado.NUMERO;
            case LIGADO_DESLIGADO -> tipo == TipoDado.BOOLEANO;
            case TEXTO -> tipo == TipoDado.TEXTO;
        };
    }
}
