package com.esproject4.arenaufcg.DTO;

import java.time.LocalDateTime;
import java.util.List;

import com.esproject4.arenaufcg.Model.StatusSumula;

public record SumulaResponseDTO(
        Long id,
        Long partidaId,
        StatusSumula status,
        Integer golsMandante,
        Integer golsVisitante,
        String arbitro,
        String observacoes,
        List<EventoPartidaDTO> eventos,
        LocalDateTime registradaEm
) {

    public SumulaResponseDTO {
        eventos = eventos == null ? List.of() : List.copyOf(eventos);
    }
}
