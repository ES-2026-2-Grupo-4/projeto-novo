package com.esproject4.arenaufcg.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Notificacao;
import com.esproject4.arenaufcg.Model.TipoNotificacao;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Service.CaixaNotificacoesService;

// Página sempre com PageRequest: um PageImpl "sem página" quebra a conversão para JSON.
// Testes das rotas da caixa de notificações (T13), no mesmo estilo do InscricaoOrganizadorControllerTest.
@ExtendWith(MockitoExtension.class)
class CaixaNotificacoesControllerTest {

    private static final String TOKEN = "Bearer token-teste";

    @Mock
    private CaixaNotificacoesService service;

    @Mock
    private UsuarioAutenticado usuarioAutenticado;

    private MockMvc mockMvc;
    private UUID usuarioId;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new CaixaNotificacoesController(service, usuarioAutenticado))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        usuarioId = UUID.randomUUID();
        lenient().when(usuarioAutenticado.exigir(TOKEN)).thenReturn(usuarioId);
        // Sem cabeçalho, o UsuarioAutenticado (AuthService da T02) responde 401.
        lenient().when(usuarioAutenticado.exigir(isNull())).thenThrow(
                new RegraNegocioException(HttpStatus.UNAUTHORIZED, "TOKEN_INVALIDO", "Token ausente, malformado ou expirado."));
    }

    @Test
    void deveListarAsNotificacoesDoUsuarioLogado() throws Exception {
        Notificacao n = Notificacao.para(usuarioId, TipoNotificacao.RESULTADO, "Resultado",
                "Computação FC 2 x 1 Engenharia EC", TipoSeguimento.CAMPEONATO, UUID.randomUUID(), UUID.randomUUID());
        when(service.listar(eq(usuarioId), eq(false), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(n), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/api/v1/notifications").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].titulo").value("Resultado"))
                .andExpect(jsonPath("$.content[0].lida").value(false))
                .andExpect(jsonPath("$.content[0].referencia.tipo").value("CAMPEONATO"));
    }

    @Test
    void devePassarOFiltroDeNaoLidas() throws Exception {
        when(service.listar(eq(usuarioId), eq(true), any(Pageable.class))).thenReturn(Page.empty(PageRequest.of(0, 20)));

        mockMvc.perform(get("/api/v1/notifications").param("unread", "true").header("Authorization", TOKEN))
                .andExpect(status().isOk());

        verify(service).listar(eq(usuarioId), eq(true), any(Pageable.class));
    }

    @Test
    void deveContarNaoLidas() throws Exception {
        when(service.contarNaoLidas(usuarioId)).thenReturn(3L);

        mockMvc.perform(get("/api/v1/notifications/unread-count").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.naoLidas").value(3));
    }

    @Test
    void deveMarcarComoLidaERetornar204() throws Exception {
        UUID notificacaoId = UUID.randomUUID();

        mockMvc.perform(patch("/api/v1/notifications/{id}/read", notificacaoId).header("Authorization", TOKEN))
                .andExpect(status().isNoContent());

        verify(service).marcarComoLida(notificacaoId, usuarioId);
    }

    @Test
    void deveDevolver404ParaNotificacaoDeOutroUsuario() throws Exception {
        UUID notificacaoId = UUID.randomUUID();
        when(service.marcarComoLida(notificacaoId, usuarioId)).thenThrow(
                new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Notificação não encontrada."));

        mockMvc.perform(patch("/api/v1/notifications/{id}/read", notificacaoId).header("Authorization", TOKEN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("NAO_ENCONTRADO"));
    }

    @Test
    void deveMarcarTodasComoLidas() throws Exception {
        when(service.marcarTodasComoLidas(usuarioId)).thenReturn(5);

        mockMvc.perform(patch("/api/v1/notifications/read-all").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marcadas").value(5));
    }

    @Test
    void deveExigirLoginNosEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/notifications")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/notifications/unread-count")).andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/v1/notifications/{id}/read", UUID.randomUUID())).andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/v1/notifications/read-all")).andExpect(status().isUnauthorized());

        verify(service, never()).listar(any(), anyBoolean(), any());
        verify(service, never()).marcarTodasComoLidas(any());
    }
}
