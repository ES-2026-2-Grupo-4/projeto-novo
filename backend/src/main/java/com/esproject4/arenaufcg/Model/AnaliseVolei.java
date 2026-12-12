package com.esproject4.arenaufcg.Model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class AnaliseVolei implements AnaliseEstatisticaModalidade {

    @Override
    public Map<String, Number> analisarTime(DadosTime dados) {

        double aproveitamento = percentual(
                dados.pontosClassificacao(),
                dados.jogos() * 3.0);

        Double razaoSets = null;

        if (dados.placarContra() > 0) {
            razaoSets = (double) dados.placarPro()
                    / dados.placarContra();
        }

        Map<String, Number> metricas = new LinkedHashMap<>();

        metricas.put("razaoSets", razaoSets);
        metricas.put("setsVencidos", dados.placarPro());
        metricas.put("setsPerdidos", dados.placarContra());
        metricas.put("mediaPontos",
                media(dados.pontosMarcados(), dados.jogos()));
        metricas.put("mediaBloqueios",
                media(dados.bloqueios(), dados.jogos()));
        metricas.put("mediaDefesas",
                media(dados.defesas(), dados.jogos()));
        metricas.put("aproveitamento", aproveitamento);

        return Collections.unmodifiableMap(metricas);
    }

    @Override
    public Map<String, Number> analisarAtleta(DadosAtleta dados) {

        return Map.of(
                "pontos", dados.golsOuPontos(),
                "mediaPontos", media(dados.golsOuPontos(), dados.jogos()),
                "mediaBloqueios", media(dados.bloqueios(), dados.jogos()),
                "mediaDefesas", media(dados.defesas(), dados.jogos())
        );
    }
}