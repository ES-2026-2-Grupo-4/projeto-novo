package com.esproject4.arenaufcg.Exception;

import org.springframework.http.HttpStatus;

public final class ValidacaoDominio {

    private static final String CODIGO_PADRAO = "REGRA_NEGOCIO_SUMULA";

    private ValidacaoDominio() { }

    /** Violação comum de regra: 422 com código genérico. */
    public static void exigir(boolean condicao, String mensagem) {
        exigir(condicao, HttpStatus.UNPROCESSABLE_ENTITY, CODIGO_PADRAO, mensagem);
    }

    /** Violação com código próprio (o front consegue tratar cada caso). */
    public static void exigir(boolean condicao, String codigo, String mensagem) {
        exigir(condicao, HttpStatus.UNPROCESSABLE_ENTITY, codigo, mensagem);
    }

    public static void exigir(boolean condicao, HttpStatus status, String codigo, String mensagem) {
        if (!condicao) {
            throw new RegraNegocioException(status, codigo, mensagem);
        }
    }
}