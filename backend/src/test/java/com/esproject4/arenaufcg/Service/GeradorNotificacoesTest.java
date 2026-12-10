package com.esproject4.arenaufcg.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.esproject4.arenaufcg.Model.Notificacao;
import com.esproject4.arenaufcg.Model.TipoNotificacao;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Repository.NotificacaoRepository;

// Testes do GeradorNotificacoes (base da T13).
@ExtendWith(MockitoExtension.class)
class GeradorNotificacoesTest {

    @Mock
    private NotificacaoRepository notificacaoRepository;

    @InjectMocks
    private GeradorNotificacoes gerador;

    @Captor
    private ArgumentCaptor<List<Notificacao>> salvas;

    private final UUID campeonatoId = UUID.randomUUID();

    @Test
    void deveGerarUmaNotificacaoPorDestinatario() {
        UUID ana = UUID.randomUUID();
        UUID bruno = UUID.randomUUID();
        UUID carla = UUID.randomUUID();

        int criadas = gerador.notificar(Set.of(ana, bruno, carla), TipoNotificacao.INSCRICOES_ABERTAS,
                "Inscrições abertas", "As inscrições da Copa Arena estão abertas.",
                TipoSeguimento.CAMPEONATO, campeonatoId, null);

        assertThat(criadas).isEqualTo(3);
        verify(notificacaoRepository).saveAll(salvas.capture());
        assertThat(salvas.getValue())
                .extracting(Notificacao::getUsuarioId)
                .containsExactlyInAnyOrder(ana, bruno, carla);
        assertThat(salvas.getValue())
                .allSatisfy(n -> {
                    assertThat(n.isLida()).isFalse();
                    assertThat(n.getReferenciaId()).isEqualTo(campeonatoId);
                    assertThat(n.getTipo()).isEqualTo(TipoNotificacao.INSCRICOES_ABERTAS);
                });
    }

    @Test
    void naoDeveGravarNadaSemDestinatarios() {
        int criadas = gerador.notificar(Set.of(), TipoNotificacao.AVISO, "Aviso", "Texto",
                TipoSeguimento.CAMPEONATO, campeonatoId, null);

        assertThat(criadas).isZero();
        verify(notificacaoRepository, never()).saveAll(any());
    }

    @Test
    void naoDeveGravarNadaComDestinatariosNulos() {
        int criadas = gerador.notificar(null, TipoNotificacao.AVISO, "Aviso", "Texto",
                TipoSeguimento.CAMPEONATO, campeonatoId, null);

        assertThat(criadas).isZero();
        verify(notificacaoRepository, never()).saveAll(any());
    }

    @Test
    void deveIgnorarDestinatarioNuloNoMeioDaLista() {
        Set<UUID> destinatarios = new HashSet<>();
        destinatarios.add(UUID.randomUUID());
        destinatarios.add(null);

        int criadas = gerador.notificar(destinatarios, TipoNotificacao.AVISO, "Aviso", "Texto",
                TipoSeguimento.CAMPEONATO, campeonatoId, null);

        assertThat(criadas).isEqualTo(1);
    }
}
