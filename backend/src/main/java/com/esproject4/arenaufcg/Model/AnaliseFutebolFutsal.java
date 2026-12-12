package com.esproject4.arenaufcg.Model;

import java.util.Map;

public class AnaliseFutebolFutsal
        implements AnaliseEstatisticaModalidade {

    @Override
    public Map<String, Number> analisarTime(DadosTime dados) {

        double aproveitamento = percentual(
                dados.pontosClassificacao(),
                dados.jogos() * 3.0);

        int saldoGols =
                dados.placarPro() - dados.placarContra();

        int totalCartoes =
                dados.cartoesAmarelos() + dados.cartoesVermelhos();

        return Map.of(
                "aproveitamento", aproveitamento,
                "mediaGolsPro", media(dados.placarPro(), dados.jogos()),
                "mediaGolsContra", media(dados.placarContra(), dados.jogos()),
                "saldoGols", saldoGols,
                "mediaCartoes", media(totalCartoes, dados.jogos())
        );
    }

    @Override
    public Map<String, Number> analisarAtleta(DadosAtleta dados) {

        int participacoesDiretas =
                dados.golsOuPontos() + dados.assistencias();

        int totalCartoes =
                dados.cartoesAmarelos() + dados.cartoesVermelhos();

        return Map.of(
                "gols", dados.golsOuPontos(),
                "assistencias", dados.assistencias(),
                "mediaGols", media(dados.golsOuPontos(), dados.jogos()),
                "participacoesDiretasEmGols", participacoesDiretas,
                "mediaCartoes", media(totalCartoes, dados.jogos())
        );
    }
}