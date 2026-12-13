package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AtualizarEstatisticaAtletaRequestDTO(

        @NotNull UUID timeId,
        @NotNull UUID atletaId,

        @NotNull @Min(0) Integer golsOuPontos,
        @NotNull @Min(0) Integer assistencias,
        @NotNull @Min(0) Integer faltas,
        @NotNull @Min(0) Integer defesas,
        @NotNull @Min(0) Integer bloqueios,
        @NotNull @Min(0) Integer desarmes,
        @NotNull @Min(0) Integer cartoesAmarelos,
        @NotNull @Min(0) Integer cartoesVermelhos
) {
}