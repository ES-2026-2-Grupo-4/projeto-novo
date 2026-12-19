package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AtualizarEstatisticasRequestDTO(

        @NotNull
        UUID timeId,

        @Min(0)
        @Max(100)
        Integer posseBola,

        @Min(0)
        Integer finalizacoes,

        @Min(0)
        Integer finalizacoesNoGol,

        @Min(0)
        Integer escanteios,

        @Min(0)
        Integer impedimentos
) {
}