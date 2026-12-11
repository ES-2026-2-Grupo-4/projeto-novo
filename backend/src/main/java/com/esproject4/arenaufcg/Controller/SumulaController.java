package com.esproject4.arenaufcg.Controller;

import com.esproject4.arenaufcg.DTO.RegistrarSumulaRequestDTO;
import com.esproject4.arenaufcg.DTO.SumulaResponseDTO;
import com.esproject4.arenaufcg.Service.SumulaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/scoresheet")
@Validated
public class SumulaController {

    private final SumulaService sumulaService;

    public SumulaController(SumulaService sumulaService) {
        this.sumulaService = sumulaService;
    }

    /** Cadastra a súmula ou atualiza o rascunho existente (upsert). */
    @PostMapping
    @PreAuthorize("hasAnyRole('ARBITRO', 'ADMIN')")
    public ResponseEntity<SumulaResponseDTO> salvarRascunho(
            @PathVariable @Positive Long matchId,
            @Valid @RequestBody RegistrarSumulaRequestDTO request) {

        return ResponseEntity.ok(sumulaService.salvarRascunho(matchId, request));
    }

    /** Pública se ENCERRADA; restrita se RASCUNHO (regra aplicada no service). */
    @GetMapping
    public ResponseEntity<SumulaResponseDTO> consultar(
            @PathVariable @Positive Long matchId,
            Authentication authentication) {

        return ResponseEntity.ok(sumulaService.consultar(matchId, authentication));
    }

    /** Encerra a súmula e consolida pontuação e cartões. */
    @PostMapping("/finalize")
    @PreAuthorize("hasAnyRole('ARBITRO', 'ADMIN')")
    public ResponseEntity<SumulaResponseDTO> finalizar(
            @PathVariable @Positive Long matchId) {

        return ResponseEntity.ok(sumulaService.finalizar(matchId));
    }
}
