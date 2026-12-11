package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

import com.esproject4.arenaufcg.Model.ClassificacaoTime;

public record ClassificacaoResponseDTO(
        Integer posicao,
        UUID equipeId,
        String nomeEquipe,
        String grupo,
        Integer pontos,
        Integer jogos,
        Integer vitorias,
        Integer empates,
        Integer derrotas,
        Integer golsPro,
        Integer golsContra,
        Integer saldoGols
) {

    public static ClassificacaoResponseDTO from(
            ClassificacaoTime classificacao,
            String nomeEquipe,
            int posicao) {

        return new ClassificacaoResponseDTO(
                posicao,
                classificacao.getTimeId(),
                nomeEquipe,
                classificacao.getGrupo(),
                classificacao.getPontos(),
                classificacao.getJogos(),
                classificacao.getVitorias(),
                classificacao.getEmpates(),
                classificacao.getDerrotas(),
                classificacao.getGolsPro(),
                classificacao.getGolsContra(),
                classificacao.getSaldoGols());
    }
}