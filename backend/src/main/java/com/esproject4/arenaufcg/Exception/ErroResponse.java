package com.esproject4.arenaufcg.Exception;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponse(
        String codigo,
        String mensagem,
        Instant timestamp,
        String path,
        List<ErroCampo> erros
) {
    public record ErroCampo(String campo, String mensagem) { }
}