package com.esproject4.arenaufcg.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import com.esproject4.arenaufcg.Model.TipoEventoPartida;

public record EventoPartidaDTO(

        @NotNull(message = "O tipo do evento é obrigatório")
        TipoEventoPartida tipo,

        @NotNull(message = "O minuto do evento é obrigatório")
        @Min(value = 0, message = "O minuto não pode ser negativo")
        @Max(value = 130, message = "O minuto não pode ser maior que 130")
        Integer minuto,

        @NotNull(message = "O id da equipe é obrigatório")
        @Positive(message = "O id da equipe deve ser positivo")
        Long equipeId,

        @NotNull(message = "O id do jogador é obrigatório")
        @Positive(message = "O id do jogador deve ser positivo")
        Long jogadorId,

        @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres")
        String observacao
) {
}
