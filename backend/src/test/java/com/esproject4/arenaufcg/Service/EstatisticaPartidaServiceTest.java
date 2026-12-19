package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.esproject4.arenaufcg.DTO.*;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.*;
import com.esproject4.arenaufcg.Repository.*;

@ExtendWith(MockitoExtension.class)
class EstatisticaPartidaServiceTest {

    @Mock
    private EstatisticaAtletaPartidaRepository estatisticaRepository;

    @Mock
    private EstatisticaTimePartidaRepository estatisticaTimeRepository;

    @Mock
    private PartidaRepository partidaRepository;

    @Mock
    private CampeonatoRepository campeonatoRepository;

    @Mock
    private EscalacaoRepository escalacaoRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private EstatisticaPartidaService service;

    private static final String TOKEN = "Bearer token-teste";

    private final UUID partidaId = UUID.randomUUID();
    private final UUID campeonatoId = UUID.randomUUID();
    private final UUID mandanteId = UUID.randomUUID();
    private final UUID visitanteId = UUID.randomUUID();
    private final UUID atletaId = UUID.randomUUID();
    private final UUID dirigenteId = UUID.randomUUID();

    @Test
    void deveConsolidarEstatisticasAutomaticamenteAPartirDosEventos() {

        Partida partida = mock(Partida.class);

        prepararTimes(partida);

        when(partidaRepository.findById(partidaId))
                .thenReturn(Optional.of(partida));

        UUID assistenteId = UUID.randomUUID();
        UUID atletaVisitanteId = UUID.randomUUID();

        Sumula sumula = Sumula.abrir(
                partidaId, campeonatoId, UUID.randomUUID());

        sumula.vincularPartida(mandanteId, visitanteId);

        sumula.registrarOuAtualizarDados(
                2, 1, List.of(), null);

        sumula.adicionarEvento(EventoPartida.criar(
                mandanteId, TipoEventoPartida.GOL,
                atletaId, assistenteId, 10, 1, 1, null));

        sumula.adicionarEvento(criarEvento(TipoEventoPartida.GOL));
        sumula.adicionarEvento(criarEvento(TipoEventoPartida.FALTA));
        sumula.adicionarEvento(criarEvento(TipoEventoPartida.DEFESA));
        sumula.adicionarEvento(criarEvento(TipoEventoPartida.DESARME));
        sumula.adicionarEvento(criarEvento(TipoEventoPartida.CARTAO_AMARELO));
        sumula.adicionarEvento(criarEvento(TipoEventoPartida.CARTAO_VERMELHO));

        sumula.adicionarEvento(EventoPartida.criar(
                visitanteId, TipoEventoPartida.GOL,
                atletaVisitanteId, null, 15, 1, 1, null));

        sumula.encerrar(
                OffsetDateTime.now(),
                new RegraFutebolFutsal());

        List<EstatisticaAtletaPartida> armazenadas =
                new ArrayList<>();

        when(estatisticaRepository.findByPartidaId(partidaId))
                .thenAnswer(invocation -> List.copyOf(armazenadas));

        when(estatisticaRepository.saveAllAndFlush(anyList()))
                .thenAnswer(invocation -> {
                    List<EstatisticaAtletaPartida> estatisticas =
                            invocation.getArgument(0);

                    armazenadas.addAll(estatisticas);

                    return estatisticas;
                });

        EstatisticaTimePartida mandante =
                EstatisticaTimePartida.nova(partidaId, mandanteId);

        EstatisticaTimePartida visitante =
                EstatisticaTimePartida.nova(partidaId, visitanteId);

        prepararEstatisticasColetivas(mandante, visitante);

        service.consolidarEstatisticas(sumula);

        assertEquals(3, armazenadas.size());

        EstatisticaAtletaPartida individual =
                buscarEstatistica(armazenadas, atletaId);

        assertEquals(2, individual.getGolsOuPontos());
        assertEquals(1, individual.getFaltas());
        assertEquals(1, individual.getDefesas());
        assertEquals(1, individual.getDesarmes());
        assertEquals(1, individual.getCartoesAmarelos());
        assertEquals(1, individual.getCartoesVermelhos());
        assertEquals(OrigemEstatistica.AUTOMATICA, individual.getOrigem());

        EstatisticaAtletaPartida assistente =
                buscarEstatistica(armazenadas, assistenteId);

        assertEquals(1, assistente.getAssistencias());

        assertEquals(2, mandante.getGolsOuPontos());
        assertEquals(1, mandante.getAssistencias());
        assertEquals(1, mandante.getFaltas());
        assertEquals(1, mandante.getDefesas());
        assertEquals(1, mandante.getDesarmes());
        assertEquals(1, mandante.getCartoesAmarelos());
        assertEquals(1, mandante.getCartoesVermelhos());

        assertEquals(1, visitante.getGolsOuPontos());
        assertEquals(0, visitante.getCartoesAmarelos());

        verify(estatisticaRepository).saveAllAndFlush(anyList());

        verify(estatisticaTimeRepository)
                .saveAll(List.of(mandante, visitante));

        // Verifica também a consolidação de pontos e bloqueios.
        List<EventoPartida> eventosBasquete = List.of(
                EventoPartida.criar(
                        mandanteId, TipoEventoPartida.PONTO,
                        atletaId, null, 10, 1, 2, null),

                EventoPartida.criar(
                        mandanteId, TipoEventoPartida.PONTO,
                        atletaId, null, 12, 1, 3, null),

                criarEvento(TipoEventoPartida.BLOQUEIO)
        );

        List<EstatisticaAtletaPartida> estatisticasBasquete =
                EstatisticaAtletaPartida.consolidarEventos(
                        UUID.randomUUID(), eventosBasquete);

        EstatisticaAtletaPartida basquete =
                buscarEstatistica(estatisticasBasquete, atletaId);

        assertEquals(5, basquete.getGolsOuPontos());
        assertEquals(1, basquete.getBloqueios());

        EstatisticaTimePartida coletivaBasquete =
                EstatisticaTimePartida.nova(
                        basquete.getPartidaId(), mandanteId);

        coletivaBasquete.recalcular(estatisticasBasquete);

        assertEquals(5, coletivaBasquete.getGolsOuPontos());
        assertEquals(1, coletivaBasquete.getBloqueios());
    }

    @Test
    void devePermitirComplementacaoManualDeEstatisticasPorModalidade() {

        Partida partida = prepararEdicaoAutorizada();

        prepararTimes(partida);

        EstatisticaAtletaPartida existente =
                EstatisticaAtletaPartida.nova(
                        partidaId,
                        mandanteId,
                        atletaId,
                        OrigemEstatistica.AUTOMATICA);

        when(estatisticaRepository.findByPartidaIdAndAtletaId(
                partidaId, atletaId))
                .thenReturn(Optional.of(existente));

        when(estatisticaRepository.saveAndFlush(existente))
                .thenReturn(existente);

        when(estatisticaRepository.findByPartidaId(partidaId))
                .thenReturn(List.of(existente));

        EstatisticaTimePartida mandante =
                EstatisticaTimePartida.nova(partidaId, mandanteId);

        EstatisticaTimePartida visitante =
                EstatisticaTimePartida.nova(partidaId, visitanteId);

        prepararEstatisticasColetivas(mandante, visitante);

        AtualizarEstatisticaAtletaRequestDTO request =
                new AtualizarEstatisticaAtletaRequestDTO(
                        mandanteId, atletaId,
                        3, 2, 1, 4, 0, 2, 1, 0);

        EstatisticaAtletaPartida resultado =
                service.atualizarManualmente(
                        partidaId, request, TOKEN);

        assertEquals(OrigemEstatistica.MANUAL, resultado.getOrigem());
        assertEquals(3, resultado.getGolsOuPontos());
        assertEquals(2, resultado.getAssistencias());
        assertEquals(1, resultado.getFaltas());
        assertEquals(4, resultado.getDefesas());
        assertEquals(2, resultado.getDesarmes());

        assertEquals(3, mandante.getGolsOuPontos());
        assertEquals(2, mandante.getAssistencias());

        AtualizarEstatisticasRequestDTO requestColetiva =
                new AtualizarEstatisticasRequestDTO(
                        mandanteId, 60, 10, 5, 3, null);

        when(estatisticaTimeRepository.save(mandante))
                .thenReturn(mandante);

        EstatisticaTimePartida coletiva =
                service.atualizarColetivas(
                        partidaId, requestColetiva, TOKEN);

        assertEquals(60, coletiva.getPosseBola());
        assertEquals(10, coletiva.getFinalizacoes());
        assertEquals(5, coletiva.getFinalizacoesNoGol());
        assertEquals(3, coletiva.getEscanteios());

        // Os totais individuais não são perdidos.
        assertEquals(3, coletiva.getGolsOuPontos());
        assertEquals(2, coletiva.getAssistencias());

        verify(estatisticaRepository).saveAndFlush(existente);
        verify(estatisticaTimeRepository).save(mandante);
    }

    @Test
    void deveRejeitarMetricaInvalidaParaModalidadeDaPartida() {

        prepararEdicaoAutorizada();

        // Bloqueios não são permitidos nas métricas de futsal
        // conforme a validação implementada.
        AtualizarEstatisticaAtletaRequestDTO request =
                new AtualizarEstatisticaAtletaRequestDTO(
                        mandanteId, atletaId,
                        0, 0, 0, 0, 5, 0, 0, 0);

        RegraNegocioException ex = assertThrows(
                RegraNegocioException.class,
                () -> service.atualizarManualmente(
                        partidaId, request, TOKEN));

        assertEquals(422, ex.getStatus().value());
        assertEquals("METRICA_INVALIDA_MODALIDADE", ex.getCodigo());

        // Impedimentos também não são permitidos no futsal.
        AtualizarEstatisticasRequestDTO requestColetiva =
                new AtualizarEstatisticasRequestDTO(
                        mandanteId, 60, 10, 5, 3, 2);

        RegraNegocioException exColetiva = assertThrows(
                RegraNegocioException.class,
                () -> service.atualizarColetivas(
                        partidaId, requestColetiva, TOKEN));

        assertEquals(422, exColetiva.getStatus().value());
        assertEquals(
                "METRICA_INVALIDA_MODALIDADE",
                exColetiva.getCodigo());

        verifyNoInteractions(estatisticaRepository);
        verifyNoInteractions(estatisticaTimeRepository);
    }

    private Partida prepararEdicaoAutorizada() {

        Campeonato campeonato = mock(Campeonato.class);
        Partida partida = mock(Partida.class);
        Time mandante = mock(Time.class);

        when(campeonato.getModalidade())
                .thenReturn(Modalidade.FUTSAL);

        when(partida.getCampeonato()).thenReturn(campeonato);
        when(partida.getMandante()).thenReturn(mandante);
        when(partida.ehMandante(mandanteId)).thenReturn(true);
        when(partida.getStatus()).thenReturn(StatusPartida.FINALIZADA);

        when(mandante.pertenceA(dirigenteId)).thenReturn(true);

        when(partidaRepository.findById(partidaId))
                .thenReturn(Optional.of(partida));

        when(campeonatoRepository.bloquearPorPartida(partidaId))
                .thenReturn(Optional.of(campeonato));

        UserResponseDTO usuario = new UserResponseDTO(
                dirigenteId,
                "Dirigente Teste",
                "dirigente@teste.com",
                UserRole.DIRIGENTE,
                true,
                OffsetDateTime.now());

        when(authService.getSessionUser(TOKEN))
                .thenReturn(usuario);

        Escalacao escalacao = mock(Escalacao.class);

        when(escalacaoRepository.findByPartidaIdAndTimeId(
                partidaId, mandanteId))
                .thenReturn(Optional.of(escalacao));

        when(escalacao.buscarAtleta(atletaId))
                .thenReturn(Optional.of(
                        new AtletaEscalado(atletaId, 10, "ALA", true)));

        return partida;
    }

    private void prepararTimes(Partida partida) {

        Time mandante = partida.getMandante();

        if (mandante == null) {
            mandante = mock(Time.class);
            when(partida.getMandante()).thenReturn(mandante);
        }

        Time visitante = mock(Time.class);

        when(partida.getId()).thenReturn(partidaId);
        when(mandante.getId()).thenReturn(mandanteId);
        when(visitante.getId()).thenReturn(visitanteId);
        when(partida.getVisitante()).thenReturn(visitante);
    }

    private void prepararEstatisticasColetivas(
            EstatisticaTimePartida mandante,
            EstatisticaTimePartida visitante) {

        when(estatisticaTimeRepository.findByPartidaIdAndTimeId(
                partidaId, mandanteId))
                .thenReturn(Optional.of(mandante));

        when(estatisticaTimeRepository.findByPartidaIdAndTimeId(
                partidaId, visitanteId))
                .thenReturn(Optional.of(visitante));
    }

    private EventoPartida criarEvento(TipoEventoPartida tipo) {
        return EventoPartida.criar(
                mandanteId,
                tipo,
                atletaId,
                null,
                15,
                1,
                1,
                null);
    }

    private EstatisticaAtletaPartida buscarEstatistica(
            List<EstatisticaAtletaPartida> estatisticas,
            UUID id) {

        return estatisticas.stream()
                .filter(e -> e.getAtletaId().equals(id))
                .findFirst()
                .orElseThrow();
    }
}