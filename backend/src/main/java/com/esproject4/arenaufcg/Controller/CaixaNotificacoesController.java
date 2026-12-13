package com.esproject4.arenaufcg.Controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.MarcadasResponseDTO;
import com.esproject4.arenaufcg.DTO.NaoLidasResponseDTO;
import com.esproject4.arenaufcg.DTO.NotificacaoResponseDTO;
import com.esproject4.arenaufcg.Service.CaixaNotificacoesService;

// Caixa de notificações (T13). Todas as rotas exigem login.
// O cabeçalho é required = false de propósito (mesmo padrão da T12): sem token,
// o UsuarioAutenticado responde 401 TOKEN_INVALIDO em vez de o Spring responder 400.
@RestController
@RequestMapping("/api/v1/notifications")
public class CaixaNotificacoesController {

    private final CaixaNotificacoesService caixaNotificacoesService;
    private final UsuarioAutenticado usuarioAutenticado;

    public CaixaNotificacoesController(CaixaNotificacoesService caixaNotificacoesService,
                                       UsuarioAutenticado usuarioAutenticado) {
        this.caixaNotificacoesService = caixaNotificacoesService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @GetMapping
    public Page<NotificacaoResponseDTO> listar(
            @RequestParam(value = "unread", defaultValue = "false") boolean unread,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);
        return caixaNotificacoesService.listar(usuarioId, unread, pageable).map(NotificacaoResponseDTO::de);
    }

    @GetMapping("/unread-count")
    public NaoLidasResponseDTO contarNaoLidas(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);
        return new NaoLidasResponseDTO(caixaNotificacoesService.contarNaoLidas(usuarioId));
    }

    @PatchMapping("/{notificationId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marcarComoLida(
            @PathVariable("notificationId") UUID notificationId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);
        caixaNotificacoesService.marcarComoLida(notificationId, usuarioId);
    }

    @PatchMapping("/read-all")
    public MarcadasResponseDTO marcarTodasComoLidas(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {

        UUID usuarioId = usuarioAutenticado.exigir(authorization);
        return new MarcadasResponseDTO(caixaNotificacoesService.marcarTodasComoLidas(usuarioId));
    }
}
