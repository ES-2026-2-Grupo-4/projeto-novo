package com.esproject4.arenaufcg.Controller;

import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.CondicaoAtletaResponseDTO;
import com.esproject4.arenaufcg.DTO.LesaoRequestDTO;
import com.esproject4.arenaufcg.DTO.LesaoResponseDTO;
import com.esproject4.arenaufcg.Service.AtletaService;
import com.esproject4.arenaufcg.Service.CondicaoAtletaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// UC15: lesão do atleta e condição dele para uma partida.
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CondicaoAtletaController {

    private final AtletaService atletaService;
    private final CondicaoAtletaService condicaoAtletaService;
    private final UsuarioAutenticado usuarioAutenticado;

    @PutMapping("/athletes/{athleteId}/injury")
    public LesaoResponseDTO marcarLesao(@PathVariable UUID athleteId, @Valid @RequestBody LesaoRequestDTO dto,
                                        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return atletaService.marcarLesao(athleteId, dto.lesionado(), usuarioAutenticado.exigir(authorization));
    }

    @GetMapping("/matches/{matchId}/athletes/{athleteId}/condition")
    public CondicaoAtletaResponseDTO consultar(@PathVariable UUID matchId, @PathVariable UUID athleteId,
                                               @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return condicaoAtletaService.consultar(matchId, athleteId, usuarioAutenticado.exigir(authorization));
    }
}
