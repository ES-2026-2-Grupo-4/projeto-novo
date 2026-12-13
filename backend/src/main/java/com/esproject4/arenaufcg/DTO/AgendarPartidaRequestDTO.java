
package com.esproject4.arenaufcg.DTO;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotNull;

public record AgendarPartidaRequestDTO(
    @NotNull(message = "A data/hora é obrigatória.")
    OffsetDateTime dataHora
) {}
