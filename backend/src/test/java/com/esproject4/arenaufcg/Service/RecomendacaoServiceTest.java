package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.DispensaRecomendacao;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.DispensaRecomendacaoRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;
import com.esproject4.arenaufcg.Service.recomendacao.Candidato;
import com.esproject4.arenaufcg.Service.recomendacao.Ligacao;
import com.esproject4.arenaufcg.Service.recomendacao.Recomendacao;

@ExtendWith(MockitoExtension.class)
class RecomendacaoServiceTest {

    @Mock
    private DispensaRecomendacaoRepository dispensaRepository;

    @Mock
    private ConsultaSeguidores consultaSeguidores;

    @Mock
    private TimeRepository timeRepository;

    @Mock
    private CampeonatoRepository campeonatoRepository;

    @Mock
    private AtletaRepository atletaRepository;

    @InjectMocks
    private RecomendacaoService service;

    private final UUID usuarioId = UUID.randomUUID();

    @Test
    void deveRecomendarPopularesQuandoNaoSegueNada() {

        Candidato time = criarCandidato(
                TipoSeguimento.TIME, "Computação FC", 100);

        Candidato campeonato = criarCandidato(
                TipoSeguimento.CAMPEONATO, "Copa Arena", 200);

        Candidato atleta = criarCandidato(
                TipoSeguimento.ATLETA, "Pedro", 50);

        when(consultaSeguidores.seguidosPor(
                eq(usuarioId), any(TipoSeguimento.class)))
                .thenReturn(List.of());

        when(dispensaRepository.timesMaisSeguidos(any(Pageable.class)))
                .thenReturn(List.of(time));

        when(dispensaRepository.campeonatosMaisSeguidos(any(Pageable.class)))
                .thenReturn(List.of(campeonato));

        when(dispensaRepository.atletasMaisSeguidos(any(Pageable.class)))
                .thenReturn(List.of(atleta));

        List<Recomendacao> resultado =
                service.recomendar(usuarioId, null, null);

        assertEquals(3, resultado.size());

        assertEquals(campeonato.alvoId(), resultado.get(0).alvoId());
        assertEquals(time.alvoId(), resultado.get(1).alvoId());
        assertEquals(atleta.alvoId(), resultado.get(2).alvoId());

        for (Recomendacao recomendacao : resultado) {
            assertEquals(0, recomendacao.pontuacao());
            assertEquals(
                    List.of("Popular na Arena"),
                    recomendacao.motivos());
        }
    }

    @Test
    void deveFiltrarPorTipoERespeitarOLimite() {

        Candidato campeonato = criarCandidato(
                TipoSeguimento.CAMPEONATO, "Copa Arena", 100);

        Candidato time = criarCandidato(
                TipoSeguimento.TIME, "Computação FC", 200);

        Candidato atletaA = criarCandidato(
                TipoSeguimento.ATLETA, "Pedro", 50);

        Candidato atletaB = criarCandidato(
                TipoSeguimento.ATLETA, "Lucas", 20);

        when(consultaSeguidores.seguidosPor(
                usuarioId, TipoSeguimento.CAMPEONATO))
                .thenReturn(List.of(campeonato.alvoId()));

        when(consultaSeguidores.seguidosPor(
                usuarioId, TipoSeguimento.TIME))
                .thenReturn(List.of());

        when(consultaSeguidores.seguidosPor(
                usuarioId, TipoSeguimento.ATLETA))
                .thenReturn(List.of());

        when(dispensaRepository.campeonatosAtivosPorIds(anyCollection()))
                .thenReturn(List.of(campeonato));

        when(dispensaRepository.timesDosCampeonatos(anyCollection()))
                .thenReturn(List.of(
                        new Ligacao(campeonato.alvoId(), time.alvoId())));

        when(dispensaRepository.timesAtivosPorIds(anyCollection()))
                .thenReturn(List.of(time));

        when(dispensaRepository.atletasAtivosDosTimes(anyCollection()))
                .thenReturn(List.of(
                        new Ligacao(time.alvoId(), atletaA.alvoId()),
                        new Ligacao(time.alvoId(), atletaB.alvoId())));

        when(dispensaRepository.atletasAtivosPorIds(anyCollection()))
                .thenReturn(List.of(atletaB, atletaA));

        List<Recomendacao> resultado =
                service.recomendar(usuarioId, "ATLETA", 1);

        assertEquals(1, resultado.size());

        Recomendacao recomendacao = resultado.get(0);

        assertEquals(TipoSeguimento.ATLETA, recomendacao.tipo());
        assertEquals(atletaA.alvoId(), recomendacao.alvoId());
        assertEquals(3, recomendacao.pontuacao());

        assertTrue(recomendacao.motivos()
                .contains("Joga na Copa Arena"));

        assertTrue(recomendacao.motivos()
                .contains("Futsal, como o que você acompanha"));
    }

    @Test
    void deveAtualizarRecomendacoesQuandoOUsuarioSegueAlgo() {

        Candidato time = criarCandidato(
                TipoSeguimento.TIME, "Computação FC", 100);

        Candidato campeonatoPopular = criarCandidato(
                TipoSeguimento.CAMPEONATO, "Copa Popular", 500);

        Candidato campeonatoRelacionado = criarCandidato(
                TipoSeguimento.CAMPEONATO, "Copa Arena", 20);

        when(consultaSeguidores.seguidosPor(
                usuarioId, TipoSeguimento.TIME))
                .thenReturn(
                        List.of(),
                        List.of(time.alvoId()));

        when(dispensaRepository.campeonatosMaisSeguidos(any(Pageable.class)))
                .thenReturn(List.of(campeonatoPopular));

        List<Recomendacao> antes =
                service.recomendar(usuarioId, "CAMPEONATO", 10);

        assertEquals(1, antes.size());
        assertEquals(campeonatoPopular.alvoId(), antes.get(0).alvoId());

        assertEquals(
                List.of("Popular na Arena"),
                antes.get(0).motivos());

        when(dispensaRepository.timesAtivosPorIds(anyCollection()))
                .thenReturn(List.of(time));

        when(dispensaRepository.campeonatosComTimes(anyCollection()))
                .thenReturn(List.of(
                        new Ligacao(
                                time.alvoId(),
                                campeonatoRelacionado.alvoId())));

        when(dispensaRepository.campeonatosVisiveisPorIds(anyCollection()))
                .thenReturn(List.of(campeonatoRelacionado));

        List<Recomendacao> depois =
                service.recomendar(usuarioId, "CAMPEONATO", 10);

        assertEquals(1, depois.size());

        assertEquals(
                campeonatoRelacionado.alvoId(),
                depois.get(0).alvoId());

        assertEquals(4, depois.get(0).pontuacao());

        assertTrue(depois.get(0).motivos()
                .contains("Computação FC participa"));

        assertNotEquals(antes, depois);
    }

    @Test
    void deveDispensarDuasVezesSemErro() {

        UUID alvoId = UUID.randomUUID();
        Atleta atleta = mock(Atleta.class);

        when(atletaRepository.findByIdAndAtivoTrue(alvoId))
                .thenReturn(Optional.of(atleta));

        when(dispensaRepository.existsByUsuarioIdAndTipoAndAlvoId(
                usuarioId, TipoSeguimento.ATLETA, alvoId))
                .thenReturn(false, true);

        assertDoesNotThrow(() ->
                service.dispensar(
                        usuarioId, TipoSeguimento.ATLETA, alvoId));

        assertDoesNotThrow(() ->
                service.dispensar(
                        usuarioId, TipoSeguimento.ATLETA, alvoId));

        verify(dispensaRepository, times(1))
                .saveAndFlush(any(DispensaRecomendacao.class));
    }

    @Test
    void deveLancarExcecaoAoDispensarAlvoInexistente() {

        UUID alvoId = UUID.randomUUID();

        when(atletaRepository.findByIdAndAtivoTrue(alvoId))
                .thenReturn(Optional.empty());

        assertThrows(
                RegraNegocioException.class,
                () -> service.dispensar(
                        usuarioId, TipoSeguimento.ATLETA, alvoId));

        verify(dispensaRepository, never())
                .saveAndFlush(any(DispensaRecomendacao.class));
    }

    private Candidato criarCandidato(
            TipoSeguimento tipo, String nome, long seguidores) {

        return new Candidato(
                tipo,
                UUID.randomUUID(),
                nome,
                Modalidade.FUTSAL,
                seguidores);
    }
}