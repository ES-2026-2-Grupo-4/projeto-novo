package com.esproject4.arenaufcg.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.esproject4.arenaufcg.DTO.common.ErroResponseDTO;
import com.esproject4.arenaufcg.Service.RegraNegocioException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RegraNegocioException.class)
    // public ResponseEntity<ErroResponse> tratarRegraNegocio(RegraNegocioException
    // exception) {
    public ResponseEntity<ErroResponseDTO> tratarRegraNegocio(RegraNegocioException exception) {
        return ResponseEntity
                .status(exception.getStatus())
                .body(new ErroResponseDTO(exception.getCodigo(), exception.getMessage()));
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErroResponseDTO> tratarConcorrencia(ObjectOptimisticLockingFailureException exception) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ErroResponseDTO("CONFLITO_CONCORRENCIA",
                        "O recurso foi alterado por outra operação. Tente novamente."));
    }
}
