
package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record DesignarArbitroRequestDTO(
    @NotNull(message = "O árbitro é obrigatório.")
    UUID arbitroId
) {}
