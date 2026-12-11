package com.esproject4.arenaufcg.DTO;

public record EstatisticasPartidaResponseDTO(
        Long partidaId,
        Long equipeId,
        Integer posseBola,
        Integer finalizacoes,
        Integer finalizacoesNoGol,
        Integer escanteios,
        Integer faltas,
        Integer impedimentos,
        Integer cartoesAmarelos,
        Integer cartoesVermelhos
) {
}
