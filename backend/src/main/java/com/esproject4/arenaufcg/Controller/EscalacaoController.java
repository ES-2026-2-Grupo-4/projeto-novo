package com.esproject4.arenaufcg.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.AtletaElegivelDTO;
import com.esproject4.arenaufcg.DTO.AtletaEscaladoRequestDTO;
import com.esproject4.arenaufcg.DTO.EscalacaoResponseDTO;
import com.esproject4.arenaufcg.Service.EscalacaoAtletasService;
import com.esproject4.arenaufcg.Service.MontadorEscalacao;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// HU-14: relacionar atletas para a partida.
@RestController
@RequestMapping("/api/v1/matches/{matchId}/lineups/{teamId}")
@RequiredArgsConstructor
public class EscalacaoController {

    private final EscalacaoAtletasService service;
    private final MontadorEscalacao montadorEscalacao;
    private final UsuarioAutenticado usuarioAutenticado;

    @GetMapping
    public EscalacaoResponseDTO ver(@PathVariable UUID matchId, @PathVariable UUID teamId,
                                    @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return montadorEscalacao.montar(service.ver(matchId, teamId, usuarioAutenticado.exigir(authorization)));
    }

    @PutMapping("/players/{athleteId}")
    public EscalacaoResponseDTO adicionarOuAlterar(@PathVariable UUID matchId, @PathVariable UUID teamId,
                                                   @PathVariable UUID athleteId,
                                                   @Valid @RequestBody AtletaEscaladoRequestDTO dto,
                                                   @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return montadorEscalacao.montar(service.adicionarOuAlterarAtleta(matchId, teamId, athleteId, dto,
                usuarioAutenticado.exigir(authorization)));
    }

    @DeleteMapping("/players/{athleteId}")
    public EscalacaoResponseDTO remover(@PathVariable UUID matchId, @PathVariable UUID teamId,
                                        @PathVariable UUID athleteId,
                                        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return montadorEscalacao.montar(service.removerAtleta(matchId, teamId, athleteId,
                usuarioAutenticado.exigir(authorization)));
    }

    @GetMapping("/eligible-athletes")
    public List<AtletaElegivelDTO> listarElegiveis(@PathVariable UUID matchId, @PathVariable UUID teamId,
                                                   @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return service.listarElegiveis(matchId, teamId, usuarioAutenticado.exigir(authorization));
    }
}
