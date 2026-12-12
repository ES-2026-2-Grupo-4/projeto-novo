package com.esproject4.arenaufcg.Model;

import java.util.Map;

public class AnaliseBasquete implements AnaliseEstatisticaModalidade {

    @Override
    public Map<String, Number> analisarTime(DadosTime dados) {

        double pontosPorJogo = media(
                dados.placarPro(), dados.jogos());

        int diferencialPontos =
                dados.placarPro() - dados.placarContra();

        double percentualVitorias = percentual(
                dados.vitorias(), dados.jogos());

        return Map.of(
                "ppg", pontosPorJogo,
                "diferencialPontos", diferencialPontos,
                "percentualVitorias", percentualVitorias
        );
    }

    @Override
    public Map<String, Number> analisarAtleta(DadosAtleta dados) {

        double pontosPorJogo = media(
                dados.golsOuPontos(), dados.jogos());

        int diferencialPontosTime =
                dados.placarProTime() - dados.placarContraTime();

        double percentualVitoriasTime = percentual(
                dados.vitoriasTime(), dados.jogos());

        return Map.of(
                "ppg", pontosPorJogo,
                "diferencialPontosTime", diferencialPontosTime,
                "percentualVitoriasTime", percentualVitoriasTime
        );
    }
}