package com.esproject4.arenaufcg.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.AnaliseEstatisticaTimeDTO;
import com.esproject4.arenaufcg.DTO.AnaliseEstatisticaAtletaDTO;
import com.esproject4.arenaufcg.DTO.ComparativoCampeonatosResponseDTO;
import com.esproject4.arenaufcg.Service.AnaliseEstatisticaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AnaliseEstatisticaController {

    private final AnaliseEstatisticaService analiseEstatisticaService;

    @GetMapping("/championships/{championshipId}/analytics/teams/{teamId}")
    public ResponseEntity<AnaliseEstatisticaTimeDTO> analisarTime(
            @PathVariable UUID championshipId,
            @PathVariable UUID teamId) {

        AnaliseEstatisticaTimeDTO resposta =
                analiseEstatisticaService.gerarAnaliseTimeNoCampeonato(
                        championshipId, teamId);

        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/championships/{championshipId}/analytics/athletes/{athleteId}")
    public ResponseEntity<AnaliseEstatisticaAtletaDTO> analisarAtleta(
            @PathVariable UUID championshipId,
            @PathVariable UUID athleteId) {

        AnaliseEstatisticaAtletaDTO resposta =
                analiseEstatisticaService.gerarAnaliseAtletaNoCampeonato(
                        championshipId, athleteId);

        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/analytics/compare")
    public ResponseEntity<ComparativoCampeonatosResponseDTO> comparar(
            @RequestParam String targetType,
            @RequestParam UUID targetId,
            @RequestParam List<UUID> championshipIds) {

        ComparativoCampeonatosResponseDTO resposta =
                analiseEstatisticaService.compararDesempenhoEntreCampeonatos(
                        targetType,
                        targetId,
                        championshipIds);

        return ResponseEntity.ok(resposta);
    }
}