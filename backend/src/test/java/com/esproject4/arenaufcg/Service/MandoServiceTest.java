package com.esproject4.arenaufcg.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.Event.PartidaAlteradaEvent;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Escalacao;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.Local;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Repository.EscalacaoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Service.MandoService.EscalacoesDaPartida;

// Testes da HU-16 (definir o local de mando) e da HU-17 (ver as escalações). A Partida é mockada: a regra de
// editabilidade (só AGENDADA) é dela e vive no Partida.definirLocal — aqui testamos
// a orquestração do serviço (busca, permissão, validação do local e persistência).
@ExtendWith(MockitoExtension.class)
class MandoServiceTest {

    @Mock
    private PartidaRepository partidaRepository;

    @Mock
    private PermissaoPartida permissaoPartida;

    @Mock
    private EscalacaoRepository escalacaoRepository;

    @Mock
    private ApplicationEventPublisher eventos;

    // "Agora" fixo nos testes: 10/12/2026 às 12h (UTC-3).
    private static final OffsetDateTime AGORA = OffsetDateTime.of(2026, 12, 10, 12, 0, 0, 0, ZoneOffset.ofHours(-3));

    private MandoService mandoService;

    private UUID usuarioId;
    private UUID partidaId;
    private UUID localId;
    private Partida partida;
    private Campeonato campeonato;
    private Local local;

    @BeforeEach
    void setUp() {
        usuarioId = UUID.randomUUID();
        partidaId = UUID.randomUUID();
        localId = UUID.randomUUID();
        partida = org.mockito.Mockito.mock(Partida.class);
        campeonato = org.mockito.Mockito.mock(Campeonato.class);
        local = org.mockito.Mockito.mock(Local.class);
        Clock clock = Clock.fixed(AGORA.toInstant(), ZoneOffset.ofHours(-3));
        mandoService = new MandoService(partidaRepository, permissaoPartida, escalacaoRepository, clock, eventos);
    }

    @Test
    void deveDefinirLocalComSucesso() {
        when(partidaRepository.findById(partidaId)).thenReturn(Optional.of(partida));
        when(partida.getCampeonato()).thenReturn(campeonato);
        when(campeonato.getLocais()).thenReturn(Set.of(local));
        when(local.getId()).thenReturn(localId);
        when(partidaRepository.save(partida)).thenReturn(partida);

        Partida resultado = mandoService.definirLocal(usuarioId, partidaId, localId);

        assertThat(resultado).isSameAs(partida);
        verify(permissaoPartida).exigirMandante(partida, usuarioId);
        verify(partida).definirLocal(localId);
        verify(partidaRepository).save(partida);
        verify(eventos).publishEvent(new PartidaAlteradaEvent(partidaId, PartidaAlteradaEvent.LOCAL));
    }

    @Test
    void deveLancar404QuandoPartidaNaoExiste() {
        when(partidaRepository.findById(partidaId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> mandoService.definirLocal(usuarioId, partidaId, localId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException rne = (RegraNegocioException) ex;
                    assertThat(rne.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rne.getCodigo()).isEqualTo("NAO_ENCONTRADO");
                });

        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveLancar403QuandoNaoEhMandante() {
        when(partidaRepository.findById(partidaId)).thenReturn(Optional.of(partida));
        org.mockito.Mockito.doThrow(new RegraNegocioException(
                        HttpStatus.FORBIDDEN, "ACESSO_NEGADO", "Acesso negado."))
                .when(permissaoPartida).exigirMandante(partida, usuarioId);

        assertThatThrownBy(() -> mandoService.definirLocal(usuarioId, partidaId, localId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> assertThat(((RegraNegocioException) ex).getStatus())
                        .isEqualTo(HttpStatus.FORBIDDEN));

        verify(partida, never()).definirLocal(any());
        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveLancarLocalInvalidoQuandoLocalNaoPertenceAoCampeonato() {
        when(partidaRepository.findById(partidaId)).thenReturn(Optional.of(partida));
        when(partida.getCampeonato()).thenReturn(campeonato);
        when(campeonato.getLocais()).thenReturn(Set.of(local));
        when(local.getId()).thenReturn(UUID.randomUUID()); // outro local, não o pedido

        assertThatThrownBy(() -> mandoService.definirLocal(usuarioId, partidaId, localId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException rne = (RegraNegocioException) ex;
                    assertThat(rne.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
                    assertThat(rne.getCodigo()).isEqualTo("LOCAL_INVALIDO");
                });

        verify(partida, never()).definirLocal(any());
        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveLancarLocalInvalidoQuandoCampeonatoNaoTemLocais() {
        when(partidaRepository.findById(partidaId)).thenReturn(Optional.of(partida));
        when(partida.getCampeonato()).thenReturn(campeonato);
        when(campeonato.getLocais()).thenReturn(Set.of());

        assertThatThrownBy(() -> mandoService.definirLocal(usuarioId, partidaId, localId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> assertThat(((RegraNegocioException) ex).getCodigo())
                        .isEqualTo("LOCAL_INVALIDO"));

        verify(partidaRepository, never()).save(any());
    }

    @Test
    void devePropagarPartidaNaoEditavelVindaDaPartida() {
        // Quando a partida não está AGENDADA, o Partida.definirLocal lança 409.
        when(partidaRepository.findById(partidaId)).thenReturn(Optional.of(partida));
        when(partida.getCampeonato()).thenReturn(campeonato);
        when(campeonato.getLocais()).thenReturn(Set.of(local));
        when(local.getId()).thenReturn(localId);
        org.mockito.Mockito.doThrow(new RegraNegocioException(
                        HttpStatus.CONFLICT, "PARTIDA_NAO_EDITAVEL", "Não editável."))
                .when(partida).definirLocal(localId);

        assertThatThrownBy(() -> mandoService.definirLocal(usuarioId, partidaId, localId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException rne = (RegraNegocioException) ex;
                    assertThat(rne.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(rne.getCodigo()).isEqualTo("PARTIDA_NAO_EDITAVEL");
                });

        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveValidarPermissaoAntesDeValidarLocal() {
        // Garante a ordem: nem toca no campeonato/local se o usuário não é o mandante.
        when(partidaRepository.findById(partidaId)).thenReturn(Optional.of(partida));
        org.mockito.Mockito.doThrow(new RegraNegocioException(
                        HttpStatus.FORBIDDEN, "ACESSO_NEGADO", "Acesso negado."))
                .when(permissaoPartida).exigirMandante(partida, usuarioId);

        assertThatThrownBy(() -> mandoService.definirLocal(usuarioId, partidaId, localId))
                .isInstanceOf(RegraNegocioException.class);

        verify(partida, never()).getCampeonato();
    }

    // =====================================================================
    // HU-17: ver as escalações da partida
    // =====================================================================

    private UUID organizadorId;
    private UUID arbitroId;

    // Partida real (não mockada) do futsal, com ids preenchidos como se viesse do banco.
    private Partida partidaReal(OffsetDateTime horario) {
        organizadorId = UUID.randomUUID();
        arbitroId = UUID.randomUUID();
        Campeonato camp = new Campeonato("Copa Teste", null, Modalidade.FUTSAL,
                FormatoDisputa.PONTOS_CORRIDOS, null, 4,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), organizadorId);
        Time mandante = new Time("Computação FC", "CCFC", Modalidade.FUTSAL, UUID.randomUUID());
        Time visitante = new Time("Engenharia EC", "ENG", Modalidade.FUTSAL, UUID.randomUUID());
        ReflectionTestUtils.setField(mandante, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(visitante, "id", UUID.randomUUID());
        Partida p = new Partida(camp, mandante, visitante, horario, null);
        ReflectionTestUtils.setField(p, "id", partidaId);
        p.definirArbitro(arbitroId);
        when(partidaRepository.findById(partidaId)).thenReturn(Optional.of(p));
        return p;
    }

    @Test
    void deveMostrarEscalacoesAoOrganizadorAntesDoFechamento() {
        Partida p = partidaReal(AGORA.plusDays(2));
        Escalacao escMandante = new Escalacao(p, p.getMandante());
        when(escalacaoRepository.findByPartidaIdAndTimeId(partidaId, p.getMandante().getId()))
                .thenReturn(Optional.of(escMandante));
        when(escalacaoRepository.findByPartidaIdAndTimeId(partidaId, p.getVisitante().getId()))
                .thenReturn(Optional.empty());

        EscalacoesDaPartida resultado = mandoService.verEscalacoesDaPartida(partidaId, organizadorId);

        assertThat(resultado.fechada()).isFalse();
        assertThat(resultado.mandante()).isSameAs(escMandante);
        assertThat(resultado.visitante()).isNull();
    }

    @Test
    void deveMostrarEscalacoesAoArbitroAntesDoFechamento() {
        partidaReal(AGORA.plusDays(2));
        when(escalacaoRepository.findByPartidaIdAndTimeId(any(), any())).thenReturn(Optional.empty());

        EscalacoesDaPartida resultado = mandoService.verEscalacoesDaPartida(partidaId, arbitroId);

        assertThat(resultado.fechada()).isFalse();
    }

    @Test
    void deveEsconderEscalacoesDoPublicoAntesDoFechamento() {
        partidaReal(AGORA.plusDays(2));

        assertThatThrownBy(() -> mandoService.verEscalacoesDaPartida(partidaId, null))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException rne = (RegraNegocioException) ex;
                    assertThat(rne.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(rne.getCodigo()).isEqualTo("ACESSO_NEGADO");
                });
    }

    @Test
    void deveEsconderEscalacoesDeDirigenteAntesDoFechamento() {
        Partida p = partidaReal(AGORA.plusDays(2));

        // Nem o dirigente de um dos times vê a escalação do adversário antes da hora.
        assertThatThrownBy(() -> mandoService.verEscalacoesDaPartida(partidaId, p.getVisitante().getDirigenteId()))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> assertThat(((RegraNegocioException) ex).getCodigo()).isEqualTo("ACESSO_NEGADO"));
    }

    @Test
    void deveMostrarEscalacoesAoPublicoAposFechamento() {
        partidaReal(AGORA.minusHours(1));
        when(escalacaoRepository.findByPartidaIdAndTimeId(any(), any())).thenReturn(Optional.empty());

        EscalacoesDaPartida resultado = mandoService.verEscalacoesDaPartida(partidaId, null);

        assertThat(resultado.fechada()).isTrue();
    }
}
