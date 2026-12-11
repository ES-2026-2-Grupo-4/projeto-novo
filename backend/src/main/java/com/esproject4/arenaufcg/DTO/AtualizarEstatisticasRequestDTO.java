package com.esproject4.arenaufcg.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AtualizarEstatisticasRequestDTO(

        @NotNull(message = "O id da partida é obrigatório")
        @Positive(message = "O id da partida deve ser positivo")
        Long partidaId,

        @NotNull(message = "O id da equipe é obrigatório")
        @Positive(message = "O id da equipe deve ser positivo")
        Long equipeId,

        @NotNull(message = "A posse de bola é obrigatória")
        @Min(value = 0, message = "A posse de bola não pode ser menor que 0%")
        @Max(value = 100, message = "A posse de bola não pode ser maior que 100%")
        Integer posseBola,

        @NotNull(message = "O número de finalizações é obrigatório")
        @Min(value = 0, message = "Finalizações não podem ser negativas")
        Integer finalizacoes,

        @NotNull(message = "O número de finalizações no gol é obrigatório")
        @Min(value = 0, message = "Finalizações no gol não podem ser negativas")
        Integer finalizacoesNoGol,

        @NotNull(message = "O número de escanteios é obrigatório")
        @Min(value = 0, message = "Escanteios não podem ser negativos")
        Integer escanteios,

        @NotNull(message = "O número de faltas é obrigatório")
        @Min(value = 0, message = "Faltas não podem ser negativas")
        Integer faltas,

        @NotNull(message = "O número de impedimentos é obrigatório")
        @Min(value = 0, message = "Impedimentos não podem ser negativos")
        Integer impedimentos,

        @NotNull(message = "O número de cartões amarelos é obrigatório")
        @Min(value = 0, message = "Cartões amarelos não podem ser negativos")
        Integer cartoesAmarelos,

        @NotNull(message = "O número de cartões vermelhos é obrigatório")
        @Min(value = 0, message = "Cartões vermelhos não podem ser negativos")
        Integer cartoesVermelhos
) {
}
