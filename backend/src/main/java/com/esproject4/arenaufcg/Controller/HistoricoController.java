package com.esproject4.arenaufcg.Controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.HistoricoTimeResponseDTO;
import com.esproject4.arenaufcg.DTO.HistoricoAtletaResponseDTO;
import com.esproject4.arenaufcg.Service.HistoricoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class HistoricoController {

    private final HistoricoService historicoService;

    @GetMapping("/teams/{teamId}/history")
    public HistoricoTimeResponseDTO consultarHistoricoTime(
            @PathVariable UUID teamId) {

        return HistoricoTimeResponseDTO.de(
                teamId,
                historicoService.consultarHistoricoTime(teamId));
    }

    @GetMapping("/athletes/{athleteId}/history")
    public HistoricoAtletaResponseDTO consultarHistoricoAtleta(
            @PathVariable UUID athleteId) {

        return HistoricoAtletaResponseDTO.de(
                athleteId,
                historicoService.consultarHistoricoAtleta(athleteId));
    }
}