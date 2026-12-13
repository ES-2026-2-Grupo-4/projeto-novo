package com.esproject4.arenaufcg.Model;

/**
 * Tipos de evento da súmula.
 *
 * Convenção do atleta secundário:
 *  - GOL / PONTO: quem deu a assistência (opcional);
 *  - SUBSTITUICAO: principal = quem sai, secundário = quem entra (obrigatório);
 *  - demais tipos: não aceitam atleta secundário.
 */
public enum TipoEventoPartida {

    GOL(true, false),
    PONTO(true, false),
    FALTA(false, false),
    CARTAO_AMARELO(false, false),
    CARTAO_VERMELHO(false, false),
    SUBSTITUICAO(false, true),
    DEFESA(false, false),
    BLOQUEIO(false, false),
    DESARME(false, false);

    private final boolean pontua;
    private final boolean exigeSecundario;

    TipoEventoPartida(boolean pontua, boolean exigeSecundario) {
        this.pontua = pontua;
        this.exigeSecundario = exigeSecundario;
    }

    /** O evento soma gols/pontos para o atleta principal. */
    public boolean pontua() {
        return pontua;
    }

    public boolean exigeAtletaSecundario() {
        return exigeSecundario;
    }

    public boolean aceitaAtletaSecundario() {
        return pontua || exigeSecundario;
    }
}