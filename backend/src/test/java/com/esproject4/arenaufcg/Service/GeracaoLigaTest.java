package com.esproject4.arenaufcg.Service;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.*;
import com.esproject4.arenaufcg.Repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeracaoLigaTest {
    @Mock Campeonato campeonato;
    @Mock CampeonatoRepository campeonatos;
    @Mock InscricaoRepository inscricoes;
    @Mock PartidaRepository partidas;
    @Mock SorteioRepository sorteios;
    @Mock ConsultaClassificacao classificacao;
    @InjectMocks GeracaoPartidasService service;
    @Captor ArgumentCaptor<Partida> partida;
    @Captor ArgumentCaptor<Sorteio> sorteio;

    private List<Time> criarTimes(int quantidade) {
        return IntStream.rangeClosed(1, quantidade).mapToObj(i -> {
            Time time = new Time("Time " + i, "T" + i, Modalidade.FUTSAL, new UUID(1, i));
            ReflectionTestUtils.setField(time, "id", new UUID(0, i));
            return time;
        }).toList();
    }

    @Test
    void deveGerarAMesmaTabelaComAMesmaSemente() {
        var times = criarTimes(4);
        service.gerarPontosCorridos(campeonato, times, 123L);
        service.gerarPontosCorridos(campeonato, times.reversed(), 123L);
        verify(partidas, times(12)).save(partida.capture());
        var jogos = partida.getAllValues();
        for (int i = 0; i < 6; i++) {
            Partida a = jogos.get(i);
            Partida b = jogos.get(i + 6);
            assertEquals(i / 2 + 1, a.getRodada());
            assertEquals(a.getRodada(), b.getRodada());
            assertEquals(a.getMandante(), b.getMandante());
            assertEquals(a.getVisitante(), b.getVisitante());
            assertEquals(FasePartida.PONTOS_CORRIDOS, a.getFase());
            assertNull(a.getGrupo());
            assertNull(a.getPosicaoNaChave());
        }
    }

    @Test
    void deveColocarCadaCabecaEmUmGrupoDiferente() {
        var times = criarTimes(4);
        var cabecas = List.of(times.get(3).getId(), times.get(1).getId());
        when(campeonato.getQuantidadeGrupos()).thenReturn(2);
        service.sortearGrupos(campeonato, times, cabecas, 7L);
        verify(partidas, times(2)).save(partida.capture());
        var jogos = partida.getAllValues();
        for (int i = 0; i < 2; i++) {
            var jogo = jogos.get(i);
            assertEquals(i == 0 ? "A" : "B", jogo.getGrupo());
            assertTrue(jogo.participa(cabecas.get(i)));
            assertFalse(jogo.participa(cabecas.get(1 - i)));
        }
    }

    @Test
    void deveDistribuirOsDemaisTimesEntreOsGrupos() {
        var times = criarTimes(9);
        var ids = times.stream().map(Time::getId).toList();
        var cabecas = ids.subList(0, 4);
        when(campeonato.getQuantidadeGrupos()).thenReturn(4);
        service.sortearGrupos(campeonato, times, cabecas, 97L);
        verify(sorteios).save(sorteio.capture());
        var registro = sorteio.getValue();
        assertEquals(TipoSorteio.GRUPOS, registro.getTipo());
        assertEquals(97L, registro.getSemente());
        var ordem = registro.getOrdem();
        assertEquals(9, ordem.size());
        assertEquals(Set.copyOf(ids), Set.copyOf(ordem));
        assertEquals(cabecas, ordem.subList(0, 4));

        verify(partidas, times(6)).save(partida.capture());
        Set<Set<UUID>> pares = new HashSet<>();
        for (Partida jogo : partida.getAllValues()) {
            int g = jogo.getGrupo().charAt(0) - 'A';
            UUID mandante = jogo.getMandante().getId();
            UUID visitante = jogo.getVisitante().getId();
            assertEquals(FasePartida.GRUPOS, jogo.getFase());
            assertEquals(ordem.indexOf(mandante) % 4, g);
            assertEquals(ordem.indexOf(visitante) % 4, g);
            assertTrue(pares.add(Set.of(mandante, visitante)));
        }
    }

    @Test
    void deveRecusarQuantidadeDeGruposInvalida() {
        var times = criarTimes(6);
        for (int grupos : List.of(3, 4)) { // 3 é inválido; 4 não comporta 2 times por grupo.
            when(campeonato.getQuantidadeGrupos()).thenReturn(grupos);
            var erro = assertThrows(RegraNegocioException.class,
                    () -> service.sortearGrupos(campeonato, times, List.of(), 1L));
            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, erro.getStatus());
            assertEquals("CONFIGURACAO_INVALIDA", erro.getCodigo());
        }
        verifyNoInteractions(sorteios, partidas);
    }

    @Test
    void deveRecusarNumeroDeCabecasDiferenteDoNumeroDeGrupos() {
        var times = criarTimes(4);
        when(campeonato.getQuantidadeGrupos()).thenReturn(2);
        var erro = assertThrows(RegraNegocioException.class, () ->
                service.sortearGrupos(campeonato, times, List.of(times.getFirst().getId()), 1L));
        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, erro.getStatus());
        assertEquals("CABECAS_INVALIDAS", erro.getCodigo());
        verifyNoInteractions(sorteios, partidas);
    }

    @Test
    void deveSalvarASementeDoSorteio() {
        var times = criarTimes(5);
        service.gerarPontosCorridos(campeonato, times, -427L);
        verify(sorteios).save(sorteio.capture());
        var registro = sorteio.getValue();
        var ordemEsperada = new ArrayList<>(times.stream().map(Time::getId).toList());
        Collections.shuffle(ordemEsperada, new Random(-427L));
        assertEquals(ordemEsperada, registro.getOrdem());
        assertEquals(-427L, registro.getSemente());
        assertEquals(TipoSorteio.TABELA, registro.getTipo());
        assertSame(campeonato, registro.getCampeonato());
    }

    @Test
    void consultaMontaGruposPelasPartidasSemDuplicarTimes() {
        var times = criarTimes(5);
        UUID id = UUID.randomUUID();
        when(campeonatos.existsById(id)).thenReturn(true);
        when(partidas.findByCampeonatoIdAndFase(id, FasePartida.GRUPOS)).thenReturn(List.of(
                new Partida(campeonato, times.get(3), times.get(4), FasePartida.GRUPOS, 1, "B", null),
                new Partida(campeonato, times.get(1), times.get(0), FasePartida.GRUPOS, 1, "A", null),
                new Partida(campeonato, times.get(0), times.get(2), FasePartida.GRUPOS, 2, "A", null)));
        var consulta = new ConsultaPartidasService(campeonatos, partidas, sorteios);
        var grupos = consulta.grupos(id);
        assertEquals(List.of("A", "B"), grupos.stream().map(g -> g.grupo()).toList());
        assertEquals(3, grupos.getFirst().times().size());
        var primeiro = grupos.getFirst().times().getFirst();
        assertEquals(times.getFirst().getId(), primeiro.id());
        assertEquals("Time 1", primeiro.nome());
        assertEquals("T1", primeiro.sigla());
        assertEquals(2, grupos.getLast().times().size());
    }
}
