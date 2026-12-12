package com.esproject4.arenaufcg.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.SeguimentoResponseDTO;
import com.esproject4.arenaufcg.DTO.SituacaoSeguimentoDTO;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Service.SeguimentoService;

// T12 (João Victor F. Martins): seguir e deixar de seguir times, campeonatos e atletas.
// Todas as rotas exigem login.
@RestController
@RequestMapping("/api/v1")
public class SeguimentoController {

    private final SeguimentoService seguimentoService;
    private final UsuarioAutenticado usuarioAutenticado;

    public SeguimentoController(SeguimentoService seguimentoService,
                                UsuarioAutenticado usuarioAutenticado) {
        this.seguimentoService = seguimentoService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    // ---------- Time ----------

    @PostMapping("/teams/{teamId}/follow")
    @ResponseStatus(HttpStatus.CREATED)
    public SeguimentoResponseDTO seguirTime(
            @PathVariable("teamId") UUID teamId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return seguimentoService.seguir(TipoSeguimento.TIME, teamId, usuarioAutenticado.exigir(authorization));
    }

    @DeleteMapping("/teams/{teamId}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deixarDeSeguirTime(
            @PathVariable("teamId") UUID teamId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        seguimentoService.deixarDeSeguir(TipoSeguimento.TIME, teamId, usuarioAutenticado.exigir(authorization));
    }

    @GetMapping("/teams/{teamId}/follow")
    public SituacaoSeguimentoDTO situacaoDoTime(
            @PathVariable("teamId") UUID teamId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return seguimentoService.situacao(TipoSeguimento.TIME, teamId, usuarioAutenticado.exigir(authorization));
    }

    // ---------- Campeonato ----------

    @PostMapping("/championships/{championshipId}/follow")
    @ResponseStatus(HttpStatus.CREATED)
    public SeguimentoResponseDTO seguirCampeonato(
            @PathVariable("championshipId") UUID championshipId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return seguimentoService.seguir(TipoSeguimento.CAMPEONATO, championshipId,
                usuarioAutenticado.exigir(authorization));
    }

    @DeleteMapping("/championships/{championshipId}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deixarDeSeguirCampeonato(
            @PathVariable("championshipId") UUID championshipId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        seguimentoService.deixarDeSeguir(TipoSeguimento.CAMPEONATO, championshipId,
                usuarioAutenticado.exigir(authorization));
    }

    @GetMapping("/championships/{championshipId}/follow")
    public SituacaoSeguimentoDTO situacaoDoCampeonato(
            @PathVariable("championshipId") UUID championshipId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return seguimentoService.situacao(TipoSeguimento.CAMPEONATO, championshipId,
                usuarioAutenticado.exigir(authorization));
    }

    // ---------- Atleta ----------

    @PostMapping("/athletes/{athleteId}/follow")
    @ResponseStatus(HttpStatus.CREATED)
    public SeguimentoResponseDTO seguirAtleta(
            @PathVariable("athleteId") UUID athleteId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return seguimentoService.seguir(TipoSeguimento.ATLETA, athleteId, usuarioAutenticado.exigir(authorization));
    }

    @DeleteMapping("/athletes/{athleteId}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deixarDeSeguirAtleta(
            @PathVariable("athleteId") UUID athleteId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        seguimentoService.deixarDeSeguir(TipoSeguimento.ATLETA, athleteId, usuarioAutenticado.exigir(authorization));
    }

    @GetMapping("/athletes/{athleteId}/follow")
    public SituacaoSeguimentoDTO situacaoDoAtleta(
            @PathVariable("athleteId") UUID athleteId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return seguimentoService.situacao(TipoSeguimento.ATLETA, athleteId, usuarioAutenticado.exigir(authorization));
    }

    // ---------- O que eu sigo (HU-21) ----------

    @GetMapping("/follows/me")
    public List<SeguimentoResponseDTO> listarMeus(
            @RequestParam(name = "type", required = false) String type,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return seguimentoService.listarDoUsuario(usuarioAutenticado.exigir(authorization), type);
    }
}
