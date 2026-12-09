package com.esproject4.arenaufcg.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.PunicaoRequestDTO;
import com.esproject4.arenaufcg.DTO.SuspensaoResponseDTO;
import com.esproject4.arenaufcg.Service.SuspensaoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// UC15: punições e suspensões de um campeonato.
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SuspensaoController {

    private final SuspensaoService service;
    private final UsuarioAutenticado usuarioAutenticado;

    @PostMapping("/championships/{championshipId}/suspensions")
    @ResponseStatus(HttpStatus.CREATED)
    public SuspensaoResponseDTO aplicarPunicao(@PathVariable UUID championshipId,
                                               @Valid @RequestBody PunicaoRequestDTO dto,
                                               @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return service.aplicarPunicao(championshipId, dto, usuarioAutenticado.exigir(authorization));
    }

    @GetMapping("/championships/{championshipId}/suspensions")
    public List<SuspensaoResponseDTO> listarAtivas(@PathVariable UUID championshipId,
                                                   @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return service.listarAtivas(championshipId, usuarioAutenticado.exigir(authorization));
    }

    @DeleteMapping("/suspensions/{suspensionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revogar(@PathVariable UUID suspensionId,
                        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        service.revogar(suspensionId, usuarioAutenticado.exigir(authorization));
    }
}
