package com.esproject4.arenaufcg.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.DispensaRequestDTO;
import com.esproject4.arenaufcg.DTO.RecomendacaoResponseDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Service.RecomendacaoService;

import jakarta.validation.Valid;

// T16 (João Victor F. Martins): recomendações e dispensas (UC13). Todas as rotas exigem login.
@RestController
@RequestMapping("/api/v1/recommendations")
public class RecomendacaoController {

    private final RecomendacaoService recomendacaoService;
    private final UsuarioAutenticado usuarioAutenticado;

    public RecomendacaoController(RecomendacaoService recomendacaoService,
                                  UsuarioAutenticado usuarioAutenticado) {
        this.recomendacaoService = recomendacaoService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    // HU-22: recomendações do usuário logado, com o motivo de cada uma.
    @GetMapping
    public List<RecomendacaoResponseDTO> recomendar(
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "limit", required = false) String limit,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);
        return recomendacaoService.recomendar(usuarioId, type, lerLimite(limit)).stream()
                .map(RecomendacaoResponseDTO::de)
                .toList();
    }

    // HU-23: dispensa uma recomendação. Já dispensada também devolve 204.
    @PostMapping("/dismissals")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void dispensar(
            @Valid @RequestBody DispensaRequestDTO corpo,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);
        recomendacaoService.dispensar(usuarioId, corpo.tipo(), corpo.alvoId());
    }

    // limit chega como texto para que "abc" vire 400 DADOS_INVALIDOS no formato do projeto,
    // e não um erro genérico do Spring.
    private static Integer lerLimite(String limit) {
        if (limit == null || limit.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(limit.trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS",
                    "O limite deve ser um número inteiro.");
        }
    }
}