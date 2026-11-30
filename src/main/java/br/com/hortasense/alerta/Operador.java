package br.com.hortasense.alerta;

public enum Operador {
    MAIOR_QUE("maior que"),
    MENOR_QUE("menor que");

    private final String texto;

    Operador(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    /** Verdadeiro quando o valor viola a regra. */
    public boolean viola(double valor, double limite) {
        return switch (this) {
            case MAIOR_QUE -> valor > limite;
            case MENOR_QUE -> valor < limite;
        };
    }
}
