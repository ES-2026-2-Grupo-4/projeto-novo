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

import com.esproject4.arenaufcg.DTO.DefinirLocalRequestDTO;
import com.esproject4.arenaufcg.DTO.EscalacoesDaPartidaResponseDTO;
import com.esproject4.arenaufcg.DTO.LocalDefinidoResponseDTO;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Service.MandoService;
import com.esproject4.arenaufcg.Service.MandoService.EscalacoesDaPartida;
import com.esproject4.arenaufcg.Service.MontadorEscalacao;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/matches")
public class MandoController {

    private final MandoService mandoService;
    private final UsuarioAutenticado usuarioAutenticado;
    private final MontadorEscalacao montadorEscalacao;

    public MandoController(MandoService mandoService, UsuarioAutenticado usuarioAutenticado,
                           MontadorEscalacao montadorEscalacao) {
        this.mandoService = mandoService;
        this.usuarioAutenticado = usuarioAutenticado;
        this.montadorEscalacao = montadorEscalacao;
    }

    // HU-16: login obrigatório.
    @PutMapping("/{matchId}/venue")
    public LocalDefinidoResponseDTO definirLocal(
            @PathVariable("matchId") UUID matchId,
            @Valid @RequestBody DefinirLocalRequestDTO request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);
        Partida partida = mandoService.definirLocal(usuarioId, matchId, request.localId());
        return LocalDefinidoResponseDTO.de(partida);
    }

    // HU-17: login opcional. Sem o cabeçalho, o usuário é anônimo (usuarioId nulo).
    @GetMapping("/{matchId}/lineups")
    public EscalacoesDaPartidaResponseDTO verEscalacoes(
            @PathVariable("matchId") UUID matchId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {

        UUID usuarioId = authorization == null ? null : usuarioAutenticado.exigir(authorization);
        EscalacoesDaPartida escalacoes = mandoService.verEscalacoesDaPartida(matchId, usuarioId);
        return new EscalacoesDaPartidaResponseDTO(
                matchId,
                escalacoes.fechada(),
                montadorEscalacao.montarOuNulo(escalacoes.mandante()),
                montadorEscalacao.montarOuNulo(escalacoes.visitante()));
    }
}
