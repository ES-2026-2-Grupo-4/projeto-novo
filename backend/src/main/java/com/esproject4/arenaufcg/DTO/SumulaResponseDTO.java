package com.esproject4.arenaufcg.DTO;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Parcial;
import com.esproject4.arenaufcg.Model.StatusSumula;

public record SumulaResponseDTO(
        UUID id,
        UUID partidaId,
        UUID campeonatoId,
        UUID arbitroId,
        StatusSumula status,
        Integer golsMandante,
        Integer golsVisitante,
        List<Parcial> parciais,
        String observacoes,
        List<EventoPartidaDTO> eventos,
        OffsetDateTime registradaEm,
        OffsetDateTime atualizadaEm,
        OffsetDateTime encerradaEm
) {
    public SumulaResponseDTO {
        parciais = List.copyOf(parciais);
        eventos = List.copyOf(eventos);
    }
}