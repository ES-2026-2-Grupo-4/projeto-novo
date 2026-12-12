package com.esproject4.arenaufcg.Model;

import java.util.Map;

public interface AnaliseEstatisticaModalidade {

    Map<String, Number> analisarTime(DadosTime dados);

    Map<String, Number> analisarAtleta(DadosAtleta dados);

    record DadosTime(
            int jogos,
            int vitorias,
            int pontosClassificacao,
            int placarPro,
            int placarContra,
            int pontosMarcados,
            int assistencias,
            int bloqueios,
            int defesas,
            int cartoesAmarelos,
            int cartoesVermelhos) {
    }

    record DadosAtleta(
            int jogos,
            int golsOuPontos,
            int assistencias,
            int bloqueios,
            int defesas,
            int cartoesAmarelos,
            int cartoesVermelhos,
            int vitoriasTime,
            int placarProTime,
            int placarContraTime) {
    }

    default double media(double total, int jogos) {
        double resultado = 0.0;

        if (jogos > 0) {
            resultado = total / jogos;
        }

        return resultado;
    }

    default double percentual(double valor, double total) {
        double resultado = 0.0;

        if (total > 0) {
            resultado = (valor / total) * 100;
        }

        return resultado;
    }
}