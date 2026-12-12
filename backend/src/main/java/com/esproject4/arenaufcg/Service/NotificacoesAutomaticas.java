package com.esproject4.arenaufcg.Service;

import static com.esproject4.arenaufcg.Model.TipoSeguimento.ATLETA;
import static com.esproject4.arenaufcg.Model.TipoSeguimento.CAMPEONATO;
import static com.esproject4.arenaufcg.Model.TipoSeguimento.TIME;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.esproject4.arenaufcg.Event.AtletaSuspensoEvent;
import com.esproject4.arenaufcg.Event.AvisoPublicadoEvent;
import com.esproject4.arenaufcg.Event.CampeaoDefinidoEvent;
import com.esproject4.arenaufcg.Event.InscricoesAbertasEvent;
import com.esproject4.arenaufcg.Event.PartidaAlteradaEvent;
import com.esproject4.arenaufcg.Event.ResultadoValidadoEvent;
import com.esproject4.arenaufcg.Event.TabelaPublicadaEvent;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Local;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.TipoNotificacao;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.ConsultaAvisoNotificacao;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.LocalRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;
import com.esproject4.arenaufcg.Service.MensagensNotificacao.Mensagem;

@Component
public class NotificacoesAutomaticas {

    private final GeradorNotificacoes geradorNotificacoes;
    private final Optional<ConsultaSeguidores> consultaSeguidores;
    private final CampeonatoRepository campeonatoRepository;
    private final PartidaRepository partidaRepository;
    private final InscricaoRepository inscricaoRepository;
    private final LocalRepository localRepository;
    private final TimeRepository timeRepository;
    private final AtletaRepository atletaRepository;
    private final Optional<ConsultaAvisoNotificacao> consultaAviso;

    public NotificacoesAutomaticas(GeradorNotificacoes geradorNotificacoes,
                                   Optional<ConsultaSeguidores> consultaSeguidores,
                                   CampeonatoRepository campeonatoRepository,
                                   PartidaRepository partidaRepository,
                                   InscricaoRepository inscricaoRepository,
                                   LocalRepository localRepository,
                                   TimeRepository timeRepository,
                                   AtletaRepository atletaRepository,
                                   Optional<ConsultaAvisoNotificacao> consultaAviso) {
        this.geradorNotificacoes = geradorNotificacoes;
        this.consultaSeguidores = consultaSeguidores;
        this.campeonatoRepository = campeonatoRepository;
        this.partidaRepository = partidaRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.localRepository = localRepository;
        this.timeRepository = timeRepository;
        this.atletaRepository = atletaRepository;
        this.consultaAviso = consultaAviso;
    }

    // Seguidores do campeonato.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoAbrirInscricoes(InscricoesAbertasEvent evento) {
        comCampeonato(evento.campeonatoId(), (campeonato, consulta) -> {
            Set<UUID> destinatarios = consulta.seguidores(CAMPEONATO, List.of(evento.campeonatoId()));
            notificar(destinatarios, TipoNotificacao.INSCRICOES_ABERTAS,
                    MensagensNotificacao.inscricoesAbertas(campeonato.getNome()),
                    CAMPEONATO, evento.campeonatoId(), null);
        });
    }

    // Seguidores do campeonato e dos times dele.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoPublicarTabela(TabelaPublicadaEvent evento) {
        comCampeonato(evento.campeonatoId(), (campeonato, consulta) -> {
            List<UUID> times = inscricaoRepository.findByCampeonatoIdAndStatus(
                            evento.campeonatoId(), StatusInscricao.APROVADA, Pageable.unpaged())
                    .stream().map(inscricao -> inscricao.getTime().getId()).toList();
            Set<UUID> destinatarios = seguidoresDoCampeonatoETimes(consulta, evento.campeonatoId(), times);
            notificar(destinatarios, TipoNotificacao.TABELA_PUBLICADA,
                    MensagensNotificacao.tabelaPublicada(campeonato.getNome()),
                    CAMPEONATO, evento.campeonatoId(), null);
        });
    }

    // Seguidores do campeonato e dos 2 times da partida.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoAlterarPartida(PartidaAlteradaEvent evento) {
        notificarPartida(evento.partidaId(), TipoNotificacao.PARTIDA_ALTERADA, partida -> {
            String local = Optional.ofNullable(partida.getLocalId())
                    .flatMap(localRepository::findById).map(Local::getNome).orElse(null);
            return MensagensNotificacao.partidaAlterada(partida.getMandante().getNome(),
                    partida.getVisitante().getNome(), evento.oQueMudou(), partida.getDataHora(), local);
        });
    }

    // Seguidores do campeonato e dos 2 times da partida.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoValidarResultado(ResultadoValidadoEvent evento) {
        notificarPartida(evento.partidaId(), TipoNotificacao.RESULTADO, partida ->
                MensagensNotificacao.resultado(partida.getMandante().getNome(),
                        evento.golsMandante(), evento.golsVisitante(), partida.getVisitante().getNome()));
    }

    // Seguidores do campeonato e do time campeão.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoDefinirCampeao(CampeaoDefinidoEvent evento) {
        comCampeonato(evento.campeonatoId(), (campeonato, consulta) ->
                timeRepository.findById(evento.timeId()).ifPresent(time -> {
                    Set<UUID> destinatarios = seguidoresDoCampeonatoETimes(
                            consulta, evento.campeonatoId(), List.of(evento.timeId()));
                    notificar(destinatarios, TipoNotificacao.CAMPEAO,
                            MensagensNotificacao.campeao(time.getNome(), campeonato.getNome()),
                            TIME, evento.timeId(), null);
                }));
    }

    // Seguidores do campeonato.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoPublicarAviso(AvisoPublicadoEvent evento) {
        comCampeonato(evento.campeonatoId(), (campeonato, consulta) ->
                consultaAviso.flatMap(avisos -> avisos.buscarTitulo(evento.publicacaoId(), evento.campeonatoId()))
                        .ifPresent(titulo -> {
                            Set<UUID> destinatarios = consulta.seguidores(CAMPEONATO, List.of(evento.campeonatoId()));
                            notificar(destinatarios, TipoNotificacao.AVISO,
                                    MensagensNotificacao.aviso(campeonato.getNome(), titulo),
                                    CAMPEONATO, evento.campeonatoId(), null);
                        }));
    }

    // Seguidores do atleta.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoSuspenderAtleta(AtletaSuspensoEvent evento) {
        comCampeonato(evento.campeonatoId(), (campeonato, consulta) ->
                atletaRepository.findById(evento.atletaId()).ifPresent(atleta -> {
                    Set<UUID> destinatarios = consulta.seguidores(ATLETA, List.of(evento.atletaId()));
                    notificar(destinatarios, TipoNotificacao.ATLETA_SUSPENSO,
                            MensagensNotificacao.atletaSuspenso(atleta.getNome(), campeonato.getNome(), evento.partidas()),
                            ATLETA, evento.atletaId(), null);
                }));
    }

    private void comCampeonato(UUID campeonatoId, BiConsumer<Campeonato, ConsultaSeguidores> acao) {
        if (consultaSeguidores.isEmpty()) {
            return;
        }
        campeonatoRepository.findById(campeonatoId)
                .ifPresent(campeonato -> acao.accept(campeonato, consultaSeguidores.get()));
    }

    private void notificarPartida(UUID partidaId, TipoNotificacao tipo, Function<Partida, Mensagem> montarMensagem) {
        if (consultaSeguidores.isEmpty()) {
            return;
        }
        partidaRepository.findById(partidaId).ifPresent(partida -> {
            UUID campeonatoId = partida.getCampeonato().getId();
            List<UUID> times = List.of(partida.getMandante().getId(), partida.getVisitante().getId());
            Set<UUID> destinatarios = seguidoresDoCampeonatoETimes(consultaSeguidores.get(), campeonatoId, times);
            notificar(destinatarios, tipo, montarMensagem.apply(partida), CAMPEONATO, campeonatoId, partidaId);
        });
    }

    private Set<UUID> seguidoresDoCampeonatoETimes(ConsultaSeguidores consulta, UUID campeonatoId, List<UUID> times) {
        Set<UUID> destinatarios = new HashSet<>(consulta.seguidores(CAMPEONATO, List.of(campeonatoId)));
        destinatarios.addAll(consulta.seguidores(TIME, times));
        return destinatarios;
    }

    private void notificar(Set<UUID> destinatarios, TipoNotificacao tipo, Mensagem mensagem,
                           TipoSeguimento referenciaTipo, UUID referenciaId, UUID partidaId) {
        if (!destinatarios.isEmpty()) {
            geradorNotificacoes.notificar(destinatarios, tipo, mensagem.titulo(), mensagem.texto(),
                    referenciaTipo, referenciaId, partidaId);
        }
    }
}
