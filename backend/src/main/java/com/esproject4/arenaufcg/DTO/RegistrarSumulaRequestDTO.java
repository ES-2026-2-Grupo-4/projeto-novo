package com.esproject4.arenaufcg.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RegistrarSumulaRequestDTO(

        @NotNull(message = "O id da partida é obrigatório")
        @Positive(message = "O id da partida deve ser positivo")
        Long partidaId,

        @NotNull(message = "Os gols do mandante são obrigatórios")
        @Min(value = 0, message = "Os gols do mandante não podem ser negativos")
        Integer golsMandante,

        @NotNull(message = "Os gols do visitante são obrigatórios")
        @Min(value = 0, message = "Os gols do visitante não podem ser negativos")
        Integer golsVisitante,

        @NotBlank(message = "O nome do árbitro é obrigatório")
        @Size(max = 120, message = "O nome do árbitro deve ter no máximo 120 caracteres")
        String arbitro,

        @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres")
        String observacoes,

        @NotNull(message = "A lista de eventos é obrigatória (pode ser vazia)")
        @Valid
        List<@NotNull(message = "Evento não pode ser nulo") @Valid EventoPartidaDTO> eventos
) {

    // Garante imutabilidade real da lista (cópia defensiva).
    public RegistrarSumulaRequestDTO {
        eventos = eventos == null ? null : List.copyOf(eventos);
    }
}
