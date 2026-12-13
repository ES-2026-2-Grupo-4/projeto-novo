package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.esproject4.arenaufcg.Model.TipoEventoPartida;

public record EventoPartidaDTO(

        @NotNull
        TipoEventoPartida tipo,

        @Min(0)
        @Max(32767)
        Integer minuto,

        @Min(1)
        @Max(32767)
        Integer periodo,

        @Min(0)
        @Max(32767)
        Integer valor,

        @NotNull
        UUID equipeId,

        @NotNull
        UUID jogadorId,

        UUID atletaSecundarioId,

        @Size(max = 255)
        String observacao
) {
}