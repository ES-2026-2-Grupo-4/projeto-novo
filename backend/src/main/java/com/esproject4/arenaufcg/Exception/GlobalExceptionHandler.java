package com.esproject4.arenaufcg.Exception;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Status oficial de cada código. Garante o mapeamento mesmo que quem lançou erre o status.
    private static final Map<String, HttpStatus> STATUS_POR_CODIGO = Map.of(
            CodigosErro.SUMULA_JA_ENCERRADA, HttpStatus.CONFLICT,
            CodigosErro.EVENTO_INCOMPATIVEL_MODALIDADE, HttpStatus.UNPROCESSABLE_ENTITY,
            CodigosErro.ATLETA_NAO_RELACIONADO, HttpStatus.UNPROCESSABLE_ENTITY,
            CodigosErro.PLACAR_INVALIDO_MODALIDADE, HttpStatus.UNPROCESSABLE_ENTITY,
            CodigosErro.METRICA_INVALIDA_MODALIDADE, HttpStatus.UNPROCESSABLE_ENTITY,
            CodigosErro.FORMATO_SEM_TABELA, HttpStatus.UNPROCESSABLE_ENTITY);

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> handleRegraNegocio(RegraNegocioException ex, HttpServletRequest req) {
        HttpStatus status = STATUS_POR_CODIGO.getOrDefault(ex.getCodigo(), ex.getStatus());
        return ResponseEntity.status(status)
                .body(montar(ex.getCodigo(), ex.getMessage(), req, null));
    }

    // @Valid no @RequestBody
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> handleBodyInvalido(MethodArgumentNotValidException ex,
                                                           HttpServletRequest req) {
        List<ErroResponse.ErroCampo> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> new ErroResponse.ErroCampo(f.getField(), f.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest()
                .body(montar("VALIDACAO_INVALIDA", "Dados da requisição inválidos", req, erros));
    }

    // @Validated em @PathVariable / @RequestParam
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErroResponse> handleParametroInvalido(ConstraintViolationException ex,
                                                                HttpServletRequest req) {
        List<ErroResponse.ErroCampo> erros = ex.getConstraintViolations().stream()
                .map(v -> new ErroResponse.ErroCampo(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return ResponseEntity.badRequest()
                .body(montar("VALIDACAO_INVALIDA", "Parâmetros inválidos", req, erros));
    }

    // JSON malformado ou enum inexistente (ex.: tipo de evento inválido)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> handleCorpoIlegivel(HttpMessageNotReadableException ex,
                                                            HttpServletRequest req) {
        return ResponseEntity.badRequest()
                .body(montar("CORPO_INVALIDO", "Corpo da requisição ilegível ou com valores inválidos", req, null));
    }

    // Deixa o Spring Security decidir entre 401 e 403 (regra do GET de rascunho)
    @ExceptionHandler({ AccessDeniedException.class, AuthenticationException.class })
    public void repassarSeguranca(RuntimeException ex) {
        throw ex;
    }

    // Fallback: não vaza detalhes internos
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleGenerico(Exception ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(montar("ERRO_INTERNO", "Erro inesperado", req, null));
    }

    private ErroResponse montar(String codigo, String mensagem, HttpServletRequest req,
                                List<ErroResponse.ErroCampo> erros) {
        return new ErroResponse(codigo, mensagem, Instant.now(), req.getRequestURI(), erros);
    }
}