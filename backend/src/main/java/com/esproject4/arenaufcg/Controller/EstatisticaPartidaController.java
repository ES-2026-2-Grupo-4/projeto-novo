package com.esproject4.arenaufcg.Controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.esproject4.arenaufcg.DTO.AtualizarEstatisticaAtletaRequestDTO;
import com.esproject4.arenaufcg.DTO.AtualizarEstatisticasRequestDTO;
import com.esproject4.arenaufcg.DTO.EstatisticasPartidaResponseDTO;
import com.esproject4.arenaufcg.Service.EstatisticaPartidaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/matches/{matchId}/statistics")
public class EstatisticaPartidaController {

    private final EstatisticaPartidaService estatisticaService;

    @GetMapping
    public ResponseEntity<EstatisticasPartidaResponseDTO> consultar(
            @PathVariable UUID matchId) {

        return ResponseEntity.ok(
                estatisticaService.consultarEstatisticas(matchId));
    }

    @PutMapping(params = "!tipo")
    public ResponseEntity<EstatisticasPartidaResponseDTO.Coletiva>
            atualizarColetivas(
                    @PathVariable UUID matchId,
                    @RequestHeader(value = "Authorization",
                            required = false) String authorization,
                    @Valid @RequestBody
                            AtualizarEstatisticasRequestDTO request) {

        var estatistica = estatisticaService.atualizarColetivas(
                matchId, request, authorization);

        return ResponseEntity.ok(
                EstatisticasPartidaResponseDTO.Coletiva.from(estatistica));
    }

    @PutMapping(params = "tipo=individual")
    public ResponseEntity<EstatisticasPartidaResponseDTO.Individual>
            atualizarIndividuais(
                    @PathVariable UUID matchId,
                    @RequestHeader(value = "Authorization",
                            required = false) String authorization,
                    @Valid @RequestBody
                            AtualizarEstatisticaAtletaRequestDTO request) {

        var estatistica = estatisticaService.atualizarManualmente(
                matchId, request, authorization);

        return ResponseEntity.ok(
                EstatisticasPartidaResponseDTO.Individual.from(estatistica));
    }
}