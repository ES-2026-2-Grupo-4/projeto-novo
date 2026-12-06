package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

import com.esproject4.arenaufcg.Model.Suspensao;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Informe atletaId ou timeId (só um): a regra fica no service (422 ALVO_INVALIDO).
public record PunicaoRequestDTO(
        UUID atletaId,
        UUID timeId,
        @NotNull(message = "Informe o número de partidas.")
        @Min(value = 1, message = "A punição deve ser de pelo menos 1 partida.")
        Integer partidas,
        @NotBlank(message = "O motivo é obrigatório.")
        @Size(max = Suspensao.TAMANHO_MAX_MOTIVO, message = "O motivo deve ter no máximo 255 caracteres.")
        String motivo) {
}
