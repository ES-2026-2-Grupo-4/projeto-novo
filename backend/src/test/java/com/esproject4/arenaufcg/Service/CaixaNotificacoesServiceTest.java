package com.esproject4.arenaufcg.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Notificacao;
import com.esproject4.arenaufcg.Model.TipoNotificacao;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Repository.NotificacaoRepository;

// Testes da caixa de notificações (T13).
@ExtendWith(MockitoExtension.class)
class CaixaNotificacoesServiceTest {

    private static final OffsetDateTime AGORA = OffsetDateTime.of(2026, 12, 12, 10, 0, 0, 0, ZoneOffset.ofHours(-3));

    @Mock
    private NotificacaoRepository notificacaoRepository;

    private CaixaNotificacoesService service;
    private UUID usuarioId;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(AGORA.toInstant(), ZoneOffset.ofHours(-3));
        service = new CaixaNotificacoesService(notificacaoRepository, clock);
        usuarioId = UUID.randomUUID();
    }

    @Test
    void deveListarSoAsNotificacoesDoUsuario() {
        Page<Notificacao> pagina = new PageImpl<>(List.of(notificacao(usuarioId)));
        when(notificacaoRepository.findByUsuarioIdOrderByCriadaEmDesc(eq(usuarioId), any(Pageable.class)))
                .thenReturn(pagina);

        Page<Notificacao> resultado = service.listar(usuarioId, false, PageRequest.of(0, 20));

        assertThat(resultado.getContent()).allSatisfy(n -> assertThat(n.getUsuarioId()).isEqualTo(usuarioId));
        verify(notificacaoRepository, never()).findByUsuarioIdAndLidaFalseOrderByCriadaEmDesc(any(), any());
    }

    @Test
    void deveFiltrarSoNaoLidas() {
        when(notificacaoRepository.findByUsuarioIdAndLidaFalseOrderByCriadaEmDesc(eq(usuarioId), any(Pageable.class)))
                .thenReturn(Page.empty());

        service.listar(usuarioId, true, PageRequest.of(0, 20));

        verify(notificacaoRepository).findByUsuarioIdAndLidaFalseOrderByCriadaEmDesc(eq(usuarioId), any(Pageable.class));
        verify(notificacaoRepository, never()).findByUsuarioIdOrderByCriadaEmDesc(any(), any());
    }

    @Test
    void deveLimitarOTamanhoDaPaginaEIgnorarOrdenacaoDaUrl() {
        when(notificacaoRepository.findByUsuarioIdOrderByCriadaEmDesc(eq(usuarioId), any(Pageable.class)))
                .thenReturn(Page.empty());

        service.listar(usuarioId, false, PageRequest.of(2, 500, Sort.by("titulo")));

        ArgumentCaptor<Pageable> usado = ArgumentCaptor.forClass(Pageable.class);
        verify(notificacaoRepository).findByUsuarioIdOrderByCriadaEmDesc(eq(usuarioId), usado.capture());
        assertThat(usado.getValue().getPageNumber()).isEqualTo(2);
        assertThat(usado.getValue().getPageSize()).isEqualTo(CaixaNotificacoesService.TAMANHO_MAXIMO_PAGINA);
        assertThat(usado.getValue().getSort().isUnsorted()).isTrue();
    }

    @Test
    void deveContarNaoLidas() {
        when(notificacaoRepository.countByUsuarioIdAndLidaFalse(usuarioId)).thenReturn(3L);

        assertThat(service.contarNaoLidas(usuarioId)).isEqualTo(3L);
    }

    @Test
    void deveMarcarComoLida() {
        Notificacao n = notificacao(usuarioId);
        UUID id = UUID.randomUUID();
        when(notificacaoRepository.findByIdAndUsuarioId(id, usuarioId)).thenReturn(Optional.of(n));
        when(notificacaoRepository.save(n)).thenReturn(n);

        Notificacao resultado = service.marcarComoLida(id, usuarioId);

        assertThat(resultado.isLida()).isTrue();
        assertThat(resultado.getLidaEm()).isEqualTo(AGORA);
    }

    @Test
    void deveDevolver404AoMarcarNotificacaoDeOutroUsuario() {
        UUID idDeOutraPessoa = UUID.randomUUID();
        // O repositório só acha a notificação se ela for do usuário: a de outra pessoa volta vazia.
        when(notificacaoRepository.findByIdAndUsuarioId(idDeOutraPessoa, usuarioId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.marcarComoLida(idDeOutraPessoa, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException rne = (RegraNegocioException) ex;
                    assertThat(rne.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rne.getCodigo()).isEqualTo("NAO_ENCONTRADO");
                });
        verify(notificacaoRepository, never()).save(any());
    }

    @Test
    void deveMarcarTodasComoLidas() {
        when(notificacaoRepository.marcarTodasComoLidas(usuarioId, AGORA)).thenReturn(5);

        assertThat(service.marcarTodasComoLidas(usuarioId)).isEqualTo(5);
    }

    private static Notificacao notificacao(UUID destinatario) {
        return Notificacao.para(destinatario, TipoNotificacao.PARTIDA_ALTERADA, "Partida remarcada",
                "Computação FC x Engenharia EC agora em 14/12 às 19h00.", TipoSeguimento.TIME,
                UUID.randomUUID(), UUID.randomUUID());
    }
}
