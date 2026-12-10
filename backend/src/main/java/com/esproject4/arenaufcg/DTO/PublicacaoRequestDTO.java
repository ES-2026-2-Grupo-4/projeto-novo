package com.esproject4.arenaufcg.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PublicacaoRequestDTO(

    @NotBlank(message = "O título é obrigatório.")
    @Size(max = 120, message = "O título deve ter no máximo 120 caracteres.")
    String titulo,

    @NotBlank(message = "O conteúdo é obrigatório.")
    @Size(max = 5000, message = "O conteúdo deve ter no máximo 5000 caracteres.")
    String conteudo

) {}