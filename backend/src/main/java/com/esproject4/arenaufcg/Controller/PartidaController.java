package com.esproject4.arenaufcg.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.ArbitroResumoDTO;
import com.esproject4.arenaufcg.DTO.GerarPartidasRequestDTO;
import com.esproject4.arenaufcg.DTO.GrupoResponseDTO;
import com.esproject4.arenaufcg.DTO.PartidaResponseDTO;
import com.esproject4.arenaufcg.DTO.SorteioResponseDTO;
import com.esproject4.arenaufcg.Service.ArbitragemPartidaService;
import com.esproject4.arenaufcg.Service.ConsultaPartidasService;
import com.esproject4.arenaufcg.Service.GeracaoPartidasService;

// T07 (base): gerar as partidas e consultar a tabela. Os GETs são públicos.
@RestController
@RequestMapping("/api/v1")
public class PartidaController {

    private final GeracaoPartidasService geracaoPartidasService;
    private final ConsultaPartidasService consultaPartidasService;
    private final ArbitragemPartidaService arbitragemPartidaService;
    private final UsuarioAutenticado usuarioAutenticado;

    public PartidaController(GeracaoPartidasService geracaoPartidasService,
            ConsultaPartidasService consultaPartidasService,
            ArbitragemPartidaService arbitragemPartidaService,
            UsuarioAutenticado usuarioAutenticado) {
        this.geracaoPartidasService = geracaoPartidasService;
        this.consultaPartidasService = consultaPartidasService;
        this.arbitragemPartidaService = arbitragemPartidaService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @PostMapping("/championships/{championshipId}/matches/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public List<PartidaResponseDTO> gerar(
            @PathVariable("championshipId") UUID championshipId,
            @RequestBody(required = false) GerarPartidasRequestDTO request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);
        List<UUID> cabecas = request == null ? null : request.cabecasDeChave();
        return geracaoPartidasService.gerar(championshipId, cabecas, usuarioId).stream()
                .map(PartidaResponseDTO::de)
                .toList();
    }

    @GetMapping("/championships/{championshipId}/matches")
    public List<PartidaResponseDTO> listar(
            @PathVariable("championshipId") UUID championshipId,
            @RequestParam(value = "round", required = false) Integer round,
            @RequestParam(value = "group", required = false) String group) {

        return consultaPartidasService.listar(championshipId, round, group).stream()
                .map(PartidaResponseDTO::de)
                .toList();
    }

    @GetMapping("/championships/{championshipId}/groups")
    public List<GrupoResponseDTO> grupos(@PathVariable("championshipId") UUID championshipId) {
        return consultaPartidasService.grupos(championshipId);
    }

    @GetMapping("/matches/{matchId}")
    public PartidaResponseDTO buscar(@PathVariable("matchId") UUID matchId) {
        return PartidaResponseDTO.de(consultaPartidasService.buscar(matchId));
    }

    @GetMapping("/championships/{championshipId}/draws")
    public List<SorteioResponseDTO> sorteios(@PathVariable("championshipId") UUID championshipId) {
        return consultaPartidasService.sorteios(championshipId).stream()
                .map(SorteioResponseDTO::de)
                .toList();
    }

    // T07 (João Victor): avança o mata-mata (próxima rodada, final e 3º lugar).
    @PostMapping("/championships/{championshipId}/next-phase")
    @ResponseStatus(HttpStatus.CREATED)
    public List<PartidaResponseDTO> proximaFase(
            @PathVariable("championshipId") UUID championshipId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);
        return geracaoPartidasService.gerarProximaFase(championshipId, usuarioId).stream()
                .map(PartidaResponseDTO::de)
                .toList();
    }

    @GetMapping("/referees")
    public List<ArbitroResumoDTO> listarArbitros(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        usuarioAutenticado.exigir(authorization);
        return arbitragemPartidaService.listarArbitrosDisponiveis();
    }

    @GetMapping("/referees/me/matches")
    public List<PartidaResponseDTO> listarMinhasPartidasComoArbitro(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        UUID usuarioId = usuarioAutenticado.exigir(authorization);
        return consultaPartidasService.listarPorArbitro(usuarioId).stream()
                .map(PartidaResponseDTO::de)
                .toList();
    }
}
