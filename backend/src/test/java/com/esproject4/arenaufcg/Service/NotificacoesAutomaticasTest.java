package com.esproject4.arenaufcg.Service;

import static com.esproject4.arenaufcg.Model.TipoSeguimento.ATLETA;
import static com.esproject4.arenaufcg.Model.TipoSeguimento.CAMPEONATO;
import static com.esproject4.arenaufcg.Model.TipoSeguimento.TIME;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.Event.AtletaSuspensoEvent;
import com.esproject4.arenaufcg.Event.AvisoPublicadoEvent;
import com.esproject4.arenaufcg.Event.CampeaoDefinidoEvent;
import com.esproject4.arenaufcg.Event.InscricoesAbertasEvent;
import com.esproject4.arenaufcg.Event.PartidaAlteradaEvent;
import com.esproject4.arenaufcg.Event.ResultadoValidadoEvent;
import com.esproject4.arenaufcg.Event.TabelaPublicadaEvent;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Local;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoLocal;
import com.esproject4.arenaufcg.Model.TipoNotificacao;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.ConsultaAvisoNotificacao;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.LocalRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

@ExtendWith(MockitoExtension.class)
class NotificacoesAutomaticasTest {

    @Mock private ConsultaSeguidores seguidores;
    @Mock private GeradorNotificacoes gerador;
    @Mock private CampeonatoRepository campeonatos;
    @Mock private PartidaRepository partidas;
    @Mock private InscricaoRepository inscricoes;
    @Mock private LocalRepository locais;
    @Mock private TimeRepository times;
    @Mock private AtletaRepository atletas;
    @Mock private ConsultaAvisoNotificacao avisos;

    private final UUID campeonatoId = UUID.randomUUID();
    private final UUID partidaId = UUID.randomUUID();
    private final UUID ana = UUID.randomUUID();
    private final UUID bruno = UUID.randomUUID();
    private final UUID carla = UUID.randomUUID();
    private final Campeonato campeonato = new Campeonato("Copa X", null, Modalidade.FUTSAL,
            FormatoDisputa.PONTOS_CORRIDOS, null, 4, LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 20), UUID.randomUUID());
    private final Time mandante = new Time("Computação", "CC", Modalidade.FUTSAL, UUID.randomUUID());
    private final Time visitante = new Time("Engenharia", "ENG", Modalidade.FUTSAL, UUID.randomUUID());
    private NotificacoesAutomaticas ouvintes;

    @BeforeEach
    void preparar() {
        ReflectionTestUtils.setField(campeonato, "id", campeonatoId);
        ReflectionTestUtils.setField(mandante, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(visitante, "id", UUID.randomUUID());
        ouvintes = criarOuvintes(Optional.of(seguidores), Optional.of(avisos));
    }

    @Test
    void deveNotificarSeguidoresDoCampeonatoAoAbrirInscricoes() {
        when(campeonatos.findById(campeonatoId)).thenReturn(Optional.of(campeonato));
        when(seguidores.seguidores(CAMPEONATO, List.of(campeonatoId))).thenReturn(Set.of(ana, bruno));

        ouvintes.aoAbrirInscricoes(new InscricoesAbertasEvent(campeonatoId));

        verify(gerador).notificar(Set.of(ana, bruno), TipoNotificacao.INSCRICOES_ABERTAS,
                "Inscrições abertas", "Inscrições abertas: Copa X", CAMPEONATO, campeonatoId, null);
    }

    @Test
    void deveNotificarSeguidoresDoCampeonatoEDosTimesAprovadosAoPublicarTabela() {
        when(campeonatos.findById(campeonatoId)).thenReturn(Optional.of(campeonato));
        Inscricao primeira = new Inscricao(campeonato, mandante);
        Inscricao segunda = new Inscricao(campeonato, visitante);
        primeira.aprovar(campeonato.getOrganizadorId());
        segunda.aprovar(campeonato.getOrganizadorId());
        when(inscricoes.findByCampeonatoIdAndStatus(campeonatoId, StatusInscricao.APROVADA, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of(primeira, segunda)));
        when(seguidores.seguidores(CAMPEONATO, List.of(campeonatoId))).thenReturn(Set.of(ana, bruno));
        when(seguidores.seguidores(TIME, List.of(mandante.getId(), visitante.getId()))).thenReturn(Set.of(ana, carla));

        ouvintes.aoPublicarTabela(new TabelaPublicadaEvent(campeonatoId));

        verify(gerador).notificar(Set.of(ana, bruno, carla), TipoNotificacao.TABELA_PUBLICADA,
                "Tabela publicada", "Tabela publicada: Copa X", CAMPEONATO, campeonatoId, null);
        verifyNoMoreInteractions(gerador);
    }

    @Test
    void deveNotificarSeguidoresDosDoisTimesAoAlterarPartida() {
        UUID localId = UUID.randomUUID();
        prepararPartida(localId);
        when(locais.findById(localId)).thenReturn(Optional.of(new Local("Quadra do CCT", null, TipoLocal.QUADRA)));
        when(seguidores.seguidores(CAMPEONATO, List.of(campeonatoId))).thenReturn(Set.of());
        when(seguidores.seguidores(TIME, List.of(mandante.getId(), visitante.getId()))).thenReturn(Set.of(ana, bruno));

        ouvintes.aoAlterarPartida(new PartidaAlteradaEvent(partidaId, PartidaAlteradaEvent.LOCAL));

        verify(gerador).notificar(Set.of(ana, bruno), TipoNotificacao.PARTIDA_ALTERADA,
                "Local da partida alterado", "Computação x Engenharia agora em 12/12 às 19h00, na Quadra do CCT",
                CAMPEONATO, campeonatoId, partidaId);
    }

    @Test
    void naoDeveDuplicarQuemSegueTimeECampeonato() {
        prepararPartida(null);
        when(seguidores.seguidores(CAMPEONATO, List.of(campeonatoId))).thenReturn(Set.of(ana, bruno));
        when(seguidores.seguidores(TIME, List.of(mandante.getId(), visitante.getId()))).thenReturn(Set.of(ana, carla));

        ouvintes.aoAlterarPartida(new PartidaAlteradaEvent(partidaId, PartidaAlteradaEvent.DATA));

        verify(gerador).notificar(Set.of(ana, bruno, carla), TipoNotificacao.PARTIDA_ALTERADA,
                "Partida remarcada", "Computação x Engenharia agora em 12/12 às 19h00",
                CAMPEONATO, campeonatoId, partidaId);
        verifyNoMoreInteractions(gerador);
        verifyNoInteractions(locais);
    }

    @Test
    void deveNotificarResultadoComPlacarDoEvento() {
        prepararPartida(null);
        when(seguidores.seguidores(CAMPEONATO, List.of(campeonatoId))).thenReturn(Set.of(ana));
        when(seguidores.seguidores(TIME, List.of(mandante.getId(), visitante.getId()))).thenReturn(Set.of(bruno));

        ouvintes.aoValidarResultado(new ResultadoValidadoEvent(partidaId, 2, 1));

        verify(gerador).notificar(Set.of(ana, bruno), TipoNotificacao.RESULTADO,
                "Resultado da partida", "Resultado: Computação 2 x 1 Engenharia", CAMPEONATO, campeonatoId, partidaId);
    }

    @Test
    void deveNotificarSeguidoresDoCampeonatoEDoCampeao() {
        when(campeonatos.findById(campeonatoId)).thenReturn(Optional.of(campeonato));
        when(times.findById(mandante.getId())).thenReturn(Optional.of(mandante));
        when(seguidores.seguidores(CAMPEONATO, List.of(campeonatoId))).thenReturn(Set.of(ana));
        when(seguidores.seguidores(TIME, List.of(mandante.getId()))).thenReturn(Set.of(ana, bruno));

        ouvintes.aoDefinirCampeao(new CampeaoDefinidoEvent(campeonatoId, mandante.getId()));

        verify(gerador).notificar(Set.of(ana, bruno), TipoNotificacao.CAMPEAO,
                "Campeão definido", "Computação é campeão da Copa X!", TIME, mandante.getId(), null);
        verifyNoMoreInteractions(gerador);
    }

    @Test
    void deveNotificarAvisoComTituloDaPublicacao() {
        UUID publicacaoId = UUID.randomUUID();
        when(campeonatos.findById(campeonatoId)).thenReturn(Optional.of(campeonato));
        when(avisos.buscarTitulo(publicacaoId, campeonatoId)).thenReturn(Optional.of("Novo regulamento"));
        when(seguidores.seguidores(CAMPEONATO, List.of(campeonatoId))).thenReturn(Set.of(ana));

        ouvintes.aoPublicarAviso(new AvisoPublicadoEvent(publicacaoId, campeonatoId));

        verify(gerador).notificar(Set.of(ana), TipoNotificacao.AVISO,
                "Novo aviso", "Novo aviso em Copa X: Novo regulamento", CAMPEONATO, campeonatoId, null);
    }

    @Test
    void naoDeveNotificarAvisoSemPublicacaoCorrespondente() {
        UUID publicacaoId = UUID.randomUUID();
        when(campeonatos.findById(campeonatoId)).thenReturn(Optional.of(campeonato));
        when(avisos.buscarTitulo(publicacaoId, campeonatoId)).thenReturn(Optional.empty());

        ouvintes.aoPublicarAviso(new AvisoPublicadoEvent(publicacaoId, campeonatoId));

        verifyNoInteractions(gerador);
    }

    @Test
    void deveNotificarSeguidoresDoAtletaSuspenso() {
        UUID atletaId = UUID.randomUUID();
        Atleta atleta = new Atleta(mandante, "Rafael", null, LocalDate.of(2000, 1, 1), null);
        when(atletas.findById(atletaId)).thenReturn(Optional.of(atleta));
        when(campeonatos.findById(campeonatoId)).thenReturn(Optional.of(campeonato));
        when(seguidores.seguidores(ATLETA, List.of(atletaId))).thenReturn(Set.of(carla));

        ouvintes.aoSuspenderAtleta(new AtletaSuspensoEvent(atletaId, campeonatoId, 2));

        verify(gerador).notificar(Set.of(carla), TipoNotificacao.ATLETA_SUSPENSO,
                "Atleta suspenso", "Rafael está suspenso por 2 partidas na Copa X", ATLETA, atletaId, null);
        verify(seguidores).seguidores(ATLETA, List.of(atletaId));
        verifyNoMoreInteractions(seguidores);
    }

    @Test
    void naoDeveNotificarNinguemSemSeguidores() {
        when(campeonatos.findById(campeonatoId)).thenReturn(Optional.of(campeonato));
        when(seguidores.seguidores(CAMPEONATO, List.of(campeonatoId))).thenReturn(Set.of());

        ouvintes.aoAbrirInscricoes(new InscricoesAbertasEvent(campeonatoId));

        verifyNoInteractions(gerador);
    }

    @Test
    void naoDeveFalharSemAImplementacaoDaT12() {
        NotificacoesAutomaticas semT12 = criarOuvintes(Optional.empty(), Optional.of(avisos));

        semT12.aoAbrirInscricoes(new InscricoesAbertasEvent(campeonatoId));
        semT12.aoPublicarTabela(new TabelaPublicadaEvent(campeonatoId));
        semT12.aoAlterarPartida(new PartidaAlteradaEvent(partidaId, PartidaAlteradaEvent.DATA));
        semT12.aoValidarResultado(new ResultadoValidadoEvent(partidaId, 1, 0));
        semT12.aoDefinirCampeao(new CampeaoDefinidoEvent(campeonatoId, mandante.getId()));
        semT12.aoPublicarAviso(new AvisoPublicadoEvent(UUID.randomUUID(), campeonatoId));
        semT12.aoSuspenderAtleta(new AtletaSuspensoEvent(UUID.randomUUID(), campeonatoId, 1));

        verifyNoInteractions(gerador, campeonatos, partidas, inscricoes, locais, times, atletas, avisos);
    }

    @Test
    void naoDeveFalharSemAT11() {
        NotificacoesAutomaticas semT11 = criarOuvintes(Optional.of(seguidores), Optional.empty());
        when(campeonatos.findById(campeonatoId)).thenReturn(Optional.of(campeonato));

        semT11.aoPublicarAviso(new AvisoPublicadoEvent(UUID.randomUUID(), campeonatoId));

        verifyNoInteractions(gerador, seguidores);
    }

    private NotificacoesAutomaticas criarOuvintes(Optional<ConsultaSeguidores> consulta,
                                                 Optional<ConsultaAvisoNotificacao> consultaAviso) {
        return new NotificacoesAutomaticas(gerador, consulta, campeonatos, partidas, inscricoes,
                locais, times, atletas, consultaAviso);
    }

    private void prepararPartida(UUID localId) {
        Partida partida = new Partida(campeonato, mandante, visitante,
                OffsetDateTime.parse("2026-12-12T22:00:00Z"), localId);
        when(partidas.findById(partidaId)).thenReturn(Optional.of(partida));
    }
}
