package com.esproject4.arenaufcg.DTO;

public record ClassificacaoResponseDTO(
        Integer posicao,
        Long equipeId,
        String nomeEquipe,
        Integer pontos,
        Integer jogos,
        Integer vitorias,
        Integer empates,
        Integer derrotas,
        Integer golsPro,
        Integer golsContra,
        Integer saldoGols
) {
}