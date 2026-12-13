
package com.esproject4.arenaufcg.Controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.AgendarPartidaRequestDTO;
import com.esproject4.arenaufcg.DTO.DesignarArbitroRequestDTO;
import com.esproject4.arenaufcg.DTO.PartidaResponseDTO;
import com.esproject4.arenaufcg.Service.AgendaPartidaService;

@RestController
@RequestMapping("/api/v1/matches")
public class AgendaPartidaController {

    private final AgendaPartidaService agendaPartidaService;
    private final UsuarioAutenticado usuarioAutenticado;

    public AgendaPartidaController(
            AgendaPartidaService agendaPartidaService,
            UsuarioAutenticado usuarioAutenticado) {
        this.agendaPartidaService = agendaPartidaService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @PutMapping("/{matchId}/schedule")
    public PartidaResponseDTO agendar(
            @PathVariable UUID matchId,
            @Valid @RequestBody AgendarPartidaRequestDTO request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);

        return PartidaResponseDTO.de(
                agendaPartidaService.agendar(matchId, request.dataHora(), usuarioId)
        );
    }

    @PutMapping("/{matchId}/referee")
    public PartidaResponseDTO designarArbitro(
            @PathVariable UUID matchId,
            @Valid @RequestBody DesignarArbitroRequestDTO request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);

        return PartidaResponseDTO.de(
                agendaPartidaService.designarArbitro(matchId, request.arbitroId(), usuarioId)
        );
    }
}
