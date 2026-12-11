package com.esproject4.arenaufcg.Controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.esproject4.arenaufcg.DTO.RegistrarSumulaRequestDTO;
import com.esproject4.arenaufcg.DTO.SumulaResponseDTO;
import com.esproject4.arenaufcg.Service.SumulaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/matches/{matchId}/scoresheet")
public class SumulaController {

    private final SumulaService sumulaService;

    @PostMapping
    public ResponseEntity<SumulaResponseDTO> salvarRascunho(
            @PathVariable UUID matchId,
            @RequestHeader(value = "Authorization",
                    required = false) String authorization,
            @Valid @RequestBody RegistrarSumulaRequestDTO request) {

        return ResponseEntity.ok(
                sumulaService.salvarRascunho(
                        matchId, request, authorization));
    }

    @GetMapping
    public ResponseEntity<SumulaResponseDTO> consultar(
            @PathVariable UUID matchId,
            @RequestHeader(value = "Authorization",
                    required = false) String authorization) {

        return ResponseEntity.ok(
                sumulaService.consultar(matchId, authorization));
    }

    @PostMapping("/finalize")
    public ResponseEntity<SumulaResponseDTO> finalizar(
            @PathVariable UUID matchId,
            @RequestHeader(value = "Authorization",
                    required = false) String authorization) {

        return ResponseEntity.ok(
                sumulaService.finalizar(matchId, authorization));
    }
}