package com.esproject4.arenaufcg.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Local;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.StatusCampeonato;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoLocal;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SorteioRepository;

// Testes da base da geração (Claudio). Os geradores de cada formato (colegas) são
// "desligados" com spy + doNothing: aqui só se testa o que vem antes deles.
@ExtendWith(MockitoExtension.class)
class GeracaoPartidasServiceTest {

    @Mock private CampeonatoRepository campeonatoRepository;
    @Mock private InscricaoRepository inscricaoRepository;
    @Mock private PartidaRepository partidaRepository;
    @Mock private SorteioRepository sorteioRepository;
    @Mock private ConsultaClassificacao consultaClassificacao;

    private GeracaoPartidasService service;
    private UUID organizadorId;
    private UUID campeonatoId;

    @BeforeEach
    void setUp() {
        service = spy(new GeracaoPartidasService(campeonatoRepository, inscricaoRepository,
                partidaRepository, sorteioRepository, consultaClassificacao));
        organizadorId = UUID.randomUUID();
        campeonatoId = UUID.randomUUID();
    }

    @Test
    void deveGerarPartidasSoParaOrganizador() {
        prontoParaGerar(FormatoDisputa.PONTOS_CORRIDOS);

        assertThatThrownBy(() -> service.gerar(campeonatoId, List.of(), UUID.randomUUID()))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException rne = (RegraNegocioException) ex;
                    assertThat(rne.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(rne.getCodigo()).isEqualTo("ACESSO_NEGADO");
                });
    }

    @Test
    void deveRecusarGerarDuasVezes() {
        prontoParaGerar(FormatoDisputa.PONTOS_CORRIDOS);
        when(partidaRepository.existsByCampeonatoId(campeonatoId)).thenReturn(true);

        assertThatThrownBy(() -> service.gerar(campeonatoId, List.of(), organizadorId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> assertThat(((RegraNegocioException) ex).getCodigo()).isEqualTo("PARTIDAS_JA_GERADAS"));
    }

    @Test
    void deveRecusarComMenosDeDoisTimesAprovados() {
        Campeonato c = prontoParaGerar(FormatoDisputa.PONTOS_CORRIDOS);
        aprovados(c, time("Computação FC"));

        assertThatThrownBy(() -> service.gerar(campeonatoId, List.of(), organizadorId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException rne = (RegraNegocioException) ex;
                    assertThat(rne.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
                    assertThat(rne.getCodigo()).isEqualTo("TIMES_INSUFICIENTES");
                });
    }

    @Test
    void deveRecusarCabecaDeChaveNaoInscrita() {
        Campeonato c = prontoParaGerar(FormatoDisputa.MATA_MATA);
        aprovados(c, time("A"), time("B"), time("C"));

        assertThatThrownBy(() -> service.gerar(campeonatoId, List.of(UUID.randomUUID()), organizadorId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> assertThat(((RegraNegocioException) ex).getCodigo()).isEqualTo("CABECAS_INVALIDAS"));
    }

    @Test
    void deveRecusarCabecaDeChaveRepetida() {
        Campeonato c = prontoParaGerar(FormatoDisputa.MATA_MATA);
        Time a = time("A");
        aprovados(c, a, time("B"), time("C"));

        assertThatThrownBy(() -> service.gerar(campeonatoId, List.of(a.getId(), a.getId()), organizadorId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> assertThat(((RegraNegocioException) ex).getCodigo()).isEqualTo("CABECAS_INVALIDAS"));
    }

    @Test
    void deveRecusarCampeonatoComInscricoesAbertas() {
        Campeonato c = campeonato(FormatoDisputa.PONTOS_CORRIDOS);
        c.abrirInscricoes(); // ainda não encerrou
        when(campeonatoRepository.findById(campeonatoId)).thenReturn(Optional.of(c));

        assertThatThrownBy(() -> service.gerar(campeonatoId, List.of(), organizadorId))
                .satisfies(ex -> assertThat(ex.getClass().getSimpleName()).isEqualTo("RegraNegocioException"));
        verify(service, never()).gerarPontosCorridos(any(), anyList(), anyLong());
    }

    @Test
    void deveRecusarCampeonatoInexistente() {
        when(campeonatoRepository.findById(campeonatoId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.gerar(campeonatoId, List.of(), organizadorId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> assertThat(((RegraNegocioException) ex).getCodigo()).isEqualTo("NAO_ENCONTRADO"));
    }

    @Test
    void deveIniciarCampeonatoEChamarOGeradorDoFormato() {
        Campeonato c = prontoParaGerar(FormatoDisputa.PONTOS_CORRIDOS);
        List<Time> times = aprovados(c, time("A"), time("B"), time("C"));
        doNothing().when(service).gerarPontosCorridos(eq(c), anyList(), anyLong());

        service.gerar(campeonatoId, null, organizadorId);

        assertThat(c.getStatus()).isEqualTo(StatusCampeonato.EM_ANDAMENTO);
        verify(service).gerarPontosCorridos(eq(c), eq(times), anyLong());
        verify(campeonatoRepository).save(c);
    }

    @Test
    void deveChamarOSorteioDeGruposNaFaseDeGrupos() {
        Campeonato c = prontoParaGerar(FormatoDisputa.FASE_DE_GRUPOS);
        Time a = time("A");
        aprovados(c, a, time("B"), time("C"), time("D"));
        doNothing().when(service).sortearGrupos(eq(c), anyList(), anyList(), anyLong());

        service.gerar(campeonatoId, List.of(a.getId()), organizadorId);

        verify(service).sortearGrupos(eq(c), anyList(), eq(List.of(a.getId())), anyLong());
    }

    @Test
    void deveChamarOMataMataNoFormatoMataMata() {
        Campeonato c = prontoParaGerar(FormatoDisputa.MATA_MATA);
        aprovados(c, time("A"), time("B"));
        doNothing().when(service).gerarMataMata(eq(c), anyList(), anyList(), anyLong());

        service.gerar(campeonatoId, List.of(), organizadorId);

        verify(service).gerarMataMata(eq(c), anyList(), eq(List.of()), anyLong());
    }

    // ---------- auxiliares ----------

    private Campeonato campeonato(FormatoDisputa formato) {
        Integer grupos = formato == FormatoDisputa.FASE_DE_GRUPOS ? 2 : null;
        Campeonato c = new Campeonato("Copa Teste", null, Modalidade.FUTSAL, formato, grupos, 8,
                LocalDate.now().plusDays(10), LocalDate.now().plusDays(40), organizadorId);
        ReflectionTestUtils.setField(c, "id", campeonatoId);
        c.definirLocais(List.of(new Local("Ginásio", "UFCG", TipoLocal.GINASIO)));
        return c;
    }

    // Campeonato em INSCRICOES_ENCERRADAS, pronto para gerar.
    private Campeonato prontoParaGerar(FormatoDisputa formato) {
        Campeonato c = campeonato(formato);
        c.abrirInscricoes();
        c.encerrarInscricoes();
        when(campeonatoRepository.findById(campeonatoId)).thenReturn(Optional.of(c));
        return c;
    }

    private List<Time> aprovados(Campeonato c, Time... times) {
        List<Inscricao> inscricoes = new java.util.ArrayList<>();
        for (Time t : times) {
            inscricoes.add(new Inscricao(c, t));
        }
        when(inscricaoRepository.findAllByCampeonatoIdAndStatus(campeonatoId, StatusInscricao.APROVADA))
                .thenReturn(inscricoes);
        return List.of(times);
    }

    private static Time time(String nome) {
        Time t = new Time(nome, nome.length() > 5 ? nome.substring(0, 5) : nome, Modalidade.FUTSAL, UUID.randomUUID());
        ReflectionTestUtils.setField(t, "id", UUID.randomUUID());
        return t;
    }
}
