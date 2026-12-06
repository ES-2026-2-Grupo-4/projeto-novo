package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.CondicaoAtleta;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Posicao;
import com.esproject4.arenaufcg.Model.Suspensao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoCartao;
import com.esproject4.arenaufcg.Model.TipoSuspensao;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CartaoRecebidoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SuspensaoRepository;

// T15 - UC15: cartões vindos da súmula (T09) e as suspensões automáticas.
@DataJpaTest
class CartaoServiceTest {

    private static final OffsetDateTime RODADA_1 = OffsetDateTime.of(2026, 12, 3, 19, 0, 0, 0, ZoneOffset.UTC);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private AtletaRepository atletaRepository;

    @Autowired
    private PartidaRepository partidaRepository;

    @Autowired
    private SuspensaoRepository suspensaoRepository;

    @Autowired
    private CartaoRecebidoRepository cartaoRepository;

    private CartaoService service;
    private CondicaoAtletaService condicaoService;

    private Campeonato campeonato;
    private Time time;
    private Time adversario;
    private Atleta atleta;

    @BeforeEach
    void setUp() {
        service = new CartaoService(partidaRepository, atletaRepository, cartaoRepository, suspensaoRepository);
        condicaoService = new CondicaoAtletaService(atletaRepository, partidaRepository, suspensaoRepository);
        campeonato = em.persist(new Campeonato("Copa UFCG de Futsal 2026", null, Modalidade.FUTSAL,
                FormatoDisputa.PONTOS_CORRIDOS, null, 8, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 12),
                UUID.randomUUID()));
        time = em.persist(new Time("Computação FC", "CCFC", Modalidade.FUTSAL, UUID.randomUUID()));
        adversario = em.persist(new Time("Engenharia FC", "ENFC", Modalidade.FUTSAL, UUID.randomUUID()));
        atleta = em.persist(new Atleta(time, "Pedro Silva", null, LocalDate.of(2003, 5, 10), Posicao.ALA));
    }

    private Partida rodada(int n) {
        return em.persist(new Partida(campeonato, time, adversario, RODADA_1.plusDays(n - 1L), null));
    }

    private List<Suspensao> suspensoes() {
        em.flush();
        return suspensaoRepository.findByCampeonatoIdAndAtivaTrueOrderByCriadoEmDesc(campeonato.getId());
    }

    @Test
    void deveSuspenderNaProximaPartidaAoReceberCartaoVermelho() {
        Partida origem = rodada(1);
        Partida proxima = rodada(2);
        Partida depois = rodada(3);

        service.registrarCartao(origem.getId(), atleta.getId(), TipoCartao.VERMELHO);

        List<Suspensao> suspensoes = suspensoes();
        assertEquals(1, suspensoes.size());
        assertEquals(TipoSuspensao.CARTAO_VERMELHO, suspensoes.get(0).getTipo());
        assertEquals(1, suspensoes.get(0).getPartidas());
        assertEquals(origem.getId(), suspensoes.get(0).getPartidaOrigemId());
        assertEquals(CondicaoAtleta.SUSPENSO, condicaoService.calcular(atleta, proxima).condicao());
        assertEquals(CondicaoAtleta.APTO, condicaoService.calcular(atleta, depois).condicao());
    }

    @Test
    void deveSuspenderAoReceberTerceiroCartaoAmarelo() {
        Partida primeira = rodada(1);
        Partida segunda = rodada(2);
        Partida terceira = rodada(3);

        service.registrarCartao(primeira.getId(), atleta.getId(), TipoCartao.AMARELO);
        service.registrarCartao(segunda.getId(), atleta.getId(), TipoCartao.AMARELO);
        service.registrarCartao(terceira.getId(), atleta.getId(), TipoCartao.AMARELO);

        List<Suspensao> suspensoes = suspensoes();
        assertEquals(1, suspensoes.size());
        assertEquals(TipoSuspensao.ACUMULO_AMARELOS, suspensoes.get(0).getTipo());
        assertEquals(terceira.getId(), suspensoes.get(0).getPartidaOrigemId());
    }

    @Test
    void naoDeveSuspenderComDoisCartoesAmarelos() {
        Partida primeira = rodada(1);
        Partida segunda = rodada(2);
        Partida terceira = rodada(3);

        service.registrarCartao(primeira.getId(), atleta.getId(), TipoCartao.AMARELO);
        service.registrarCartao(segunda.getId(), atleta.getId(), TipoCartao.AMARELO);

        assertTrue(suspensoes().isEmpty());
        assertEquals(CondicaoAtleta.APTO, condicaoService.calcular(atleta, terceira).condicao());
    }

    @Test
    void deveRecusarCartaoDeAtletaForaDaPartida() {
        Time outro = em.persist(new Time("Medicina FC", "MDFC", Modalidade.FUTSAL, UUID.randomUUID()));
        Partida semOTime = em.persist(new Partida(campeonato, outro, adversario, RODADA_1, null));

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> service.registrarCartao(semOTime.getId(), atleta.getId(), TipoCartao.AMARELO));
        assertEquals("ATLETA_FORA_DA_PARTIDA", ex.getCodigo());
    }
}
