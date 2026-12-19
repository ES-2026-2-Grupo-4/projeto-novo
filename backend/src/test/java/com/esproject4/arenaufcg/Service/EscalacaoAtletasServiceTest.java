package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.DTO.AtletaEscaladoRequestDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.AtletaElenco;
import com.esproject4.arenaufcg.Model.AtletaEscalado;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Escalacao;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Posicao;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Repository.AtletaElencoRepository;
import com.esproject4.arenaufcg.Repository.EscalacaoRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;

// Testes da HU-14 (relacionar atletas para a partida). Futsal: 5 titulares e 14 relacionados.
@ExtendWith(MockitoExtension.class)
class EscalacaoAtletasServiceTest {

    private static final OffsetDateTime AGORA = OffsetDateTime.of(2026, 12, 1, 10, 0, 0, 0, ZoneOffset.UTC);

    @Mock
    private PartidaRepository partidaRepository;

    @Mock
    private EscalacaoRepository escalacaoRepository;

    @Mock
    private InscricaoRepository inscricaoRepository;

    @Mock
    private AtletaElencoRepository atletaElencoRepository;

    @Mock
    private ConsultaCondicaoAtleta consultaCondicaoAtleta;

    private EscalacaoAtletasService service;

    private UUID dirigenteId;
    private Time time;
    private Campeonato campeonato;
    private Partida partida;
    private Inscricao inscricao;
    private List<AtletaElenco> elenco;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(AGORA.toInstant(), ZoneOffset.UTC);
        service = new EscalacaoAtletasService(partidaRepository, escalacaoRepository, inscricaoRepository,
                atletaElencoRepository, new PermissaoPartida(), consultaCondicaoAtleta, clock);

        dirigenteId = UUID.randomUUID();
        time = novoTime("Computação FC", "CCFC", dirigenteId);
        Time adversario = novoTime("Engenharia FC", "ENFC", UUID.randomUUID());

        campeonato = new Campeonato("Copa UFCG de Futsal 2026", null, Modalidade.FUTSAL,
                FormatoDisputa.PONTOS_CORRIDOS, null, 8,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 12), UUID.randomUUID());
        ReflectionTestUtils.setField(campeonato, "id", UUID.randomUUID());
        campeonato.definirFaixaNumeros(1, 99);

        partida = new Partida(campeonato, time, adversario, AGORA.plusDays(2), null);
        ReflectionTestUtils.setField(partida, "id", UUID.randomUUID());

        inscricao = new Inscricao(campeonato, time);
        ReflectionTestUtils.setField(inscricao, "id", UUID.randomUUID());

        elenco = new ArrayList<>();

        lenient().when(partidaRepository.findById(partida.getId())).thenReturn(Optional.of(partida));
        lenient().when(escalacaoRepository.findByPartidaIdAndTimeId(partida.getId(), time.getId()))
                .thenReturn(Optional.empty());
        lenient().when(escalacaoRepository.save(any(Escalacao.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(inscricaoRepository.findByCampeonatoIdAndTimeIdAndStatus(
                campeonato.getId(), time.getId(), StatusInscricao.APROVADA)).thenReturn(Optional.of(inscricao));
        lenient().when(atletaElencoRepository.findByInscricaoIdAndAtivoTrueOrderByNumero(inscricao.getId()))
                .thenReturn(elenco);
        lenient().when(consultaCondicaoAtleta.estaApto(any(), any())).thenReturn(true);
    }

    private static Time novoTime(String nome, String sigla, UUID dirigente) {
        Time novo = new Time(nome, sigla, Modalidade.FUTSAL, dirigente);
        ReflectionTestUtils.setField(novo, "id", UUID.randomUUID());
        return novo;
    }

    // Cria um atleta do time e o coloca no elenco aprovado com o número dado.
    private Atleta noElenco(int numero) {
        Atleta atleta = new Atleta(time, "Atleta " + numero, null, LocalDate.of(2003, 5, 10), Posicao.ALA);
        ReflectionTestUtils.setField(atleta, "id", UUID.randomUUID());
        AtletaElenco entrada = new AtletaElenco(inscricao, atleta, numero, Posicao.ALA);
        ReflectionTestUtils.setField(entrada, "id", UUID.randomUUID());
        elenco.add(entrada);
        return atleta;
    }

    private Escalacao escalar(Atleta atleta, boolean titular) {
        return service.adicionarOuAlterarAtleta(partida.getId(), time.getId(), atleta.getId(),
                new AtletaEscaladoRequestDTO(titular, "ALA"), dirigenteId);
    }

    // Usa a mesma escalação entre chamadas, como o banco faria.
    private Escalacao escalacaoSalva() {
        Escalacao escalacao = new Escalacao(partida, time);
        when(escalacaoRepository.findByPartidaIdAndTimeId(partida.getId(), time.getId()))
                .thenReturn(Optional.of(escalacao));
        return escalacao;
    }

    private static void assertRegra(int status, String codigo, Executable acao) {
        RegraNegocioException ex = assertThrows(RegraNegocioException.class, acao);
        assertEquals(status, ex.getStatus().value());
        assertEquals(codigo, ex.getCodigo());
    }

    @Test
    void deveAdicionarAtletaInscritoEApto() {
        Atleta atleta = noElenco(7);

        Escalacao escalacao = escalar(atleta, true);

        AtletaEscalado escalado = escalacao.buscarAtleta(atleta.getId()).orElseThrow();
        assertTrue(escalado.isTitular());
        assertEquals("ALA", escalado.getPosicaoNaPartida());
        assertEquals(1, escalacao.contarRelacionados());
    }

    @Test
    void deveRecusarAtletaNaoInscritoNoCampeonato() {
        Atleta foraDoElenco = new Atleta(time, "Sem Inscrição", null, LocalDate.of(2002, 1, 1), Posicao.FIXO);
        ReflectionTestUtils.setField(foraDoElenco, "id", UUID.randomUUID());

        assertRegra(422, "ATLETA_NAO_INSCRITO", () -> escalar(foraDoElenco, false));
    }

    @Test
    void deveRecusarAtletaInapto() {
        Atleta atleta = noElenco(9);
        when(consultaCondicaoAtleta.estaApto(atleta.getId(), partida.getId())).thenReturn(false);

        assertRegra(422, "ATLETA_INAPTO", () -> escalar(atleta, true));
    }

    @Test
    void deveRecusarAcimaDoMaximoDeRelacionados() {
        Escalacao escalacao = escalacaoSalva();
        for (int numero = 1; numero <= 14; numero++) {
            escalar(noElenco(numero), false);
        }
        Atleta decimoQuinto = noElenco(15);

        assertRegra(422, "LIMITE_DE_RELACIONADOS", () -> escalar(decimoQuinto, false));
        assertEquals(14, escalacao.contarRelacionados());
    }

    @Test
    void deveRecusarAcimaDoLimiteDeTitulares() {
        Escalacao escalacao = escalacaoSalva();
        for (int numero = 1; numero <= 5; numero++) {
            escalar(noElenco(numero), true);
        }
        Atleta sextoTitular = noElenco(6);

        assertRegra(422, "LIMITE_DE_TITULARES", () -> escalar(sextoTitular, true));
        assertEquals(5, escalacao.contarTitulares());
    }

    @Test
    void deveRecusarAlteracaoComEscalacaoFechada() {
        Atleta atleta = noElenco(10);
        ReflectionTestUtils.setField(partida, "dataHora", AGORA.minusMinutes(1));

        assertRegra(409, "ESCALACAO_FECHADA", () -> escalar(atleta, true));
    }

    @Test
    void deveRemoverAtletaDaEscalacao() {
        Escalacao escalacao = escalacaoSalva();
        Atleta atleta = noElenco(11);
        escalar(atleta, false);

        service.removerAtleta(partida.getId(), time.getId(), atleta.getId(), dirigenteId);

        assertFalse(escalacao.buscarAtleta(atleta.getId()).isPresent());
        assertEquals(0, escalacao.contarRelacionados());
    }

    @Test
    void deveCopiarNumeroDaCamisaDaInscricao() {
        Atleta atleta = noElenco(23);

        Escalacao escalacao = escalar(atleta, false);

        assertEquals(23, escalacao.buscarAtleta(atleta.getId()).orElseThrow().getNumero());
    }

    // ---------- testes que matam mutantes sobreviventes (relatório de mutação) ----------

    // Mata EscalacaoAtletasService:76: o filtro que acha o atleta no elenco virava "sempre true"
    // e pegava o primeiro do elenco. Com um só atleta no elenco, os testes acima não percebiam.
    @Test
    void deveUsarONumeroDoAtletaCertoQuandoOElencoTemVarios() {
        noElenco(7);
        Atleta camisa23 = noElenco(23);

        Escalacao escalacao = escalar(camisa23, false);

        assertEquals(23, escalacao.buscarAtleta(camisa23.getId()).orElseThrow().getNumero());
    }

    @Test
    void deveRecusarAtletaForaDoElencoMesmoComElencoPreenchido() {
        noElenco(7);
        Atleta foraDoElenco = new Atleta(time, "Sem Inscrição", null, LocalDate.of(2002, 1, 1), Posicao.FIXO);
        ReflectionTestUtils.setField(foraDoElenco, "id", UUID.randomUUID());

        assertRegra(422, "ATLETA_NAO_INSCRITO", () -> escalar(foraDoElenco, false));
    }

    // Mata EscalacaoAtletasService:101: removerAtleta devolvia null sem nenhum teste perceber.
    @Test
    void removerDeveDevolverAEscalacaoAtualizada() {
        Escalacao escalacao = escalacaoSalva();
        Atleta atleta = noElenco(11);
        escalar(atleta, false);

        Escalacao resultado = service.removerAtleta(partida.getId(), time.getId(), atleta.getId(), dirigenteId);

        assertSame(escalacao, resultado);
        assertEquals(0, resultado.contarRelacionados());
    }
}
