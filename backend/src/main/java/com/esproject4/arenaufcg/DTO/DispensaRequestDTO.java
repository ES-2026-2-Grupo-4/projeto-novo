package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

import com.esproject4.arenaufcg.Model.TipoSeguimento;

import jakarta.validation.constraints.NotNull;

// Corpo do POST /api/v1/recommendations/dismissals (T16, HU-23).
public record DispensaRequestDTO(
        @NotNull TipoSeguimento tipo,
        @NotNull UUID alvoId) {
}
