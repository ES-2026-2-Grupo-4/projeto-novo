package com.esproject4.arenaufcg.Service;

import java.util.Optional;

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
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;


@Component
public class NotificacoesAutomaticas {

    private final GeradorNotificacoes geradorNotificacoes;
    private final Optional<ConsultaSeguidores> consultaSeguidores;
    private final CampeonatoRepository campeonatoRepository;
    private final PartidaRepository partidaRepository;

    public NotificacoesAutomaticas(GeradorNotificacoes geradorNotificacoes,
                                   Optional<ConsultaSeguidores> consultaSeguidores,
                                   CampeonatoRepository campeonatoRepository,
                                   PartidaRepository partidaRepository) {
        this.geradorNotificacoes = geradorNotificacoes;
        this.consultaSeguidores = consultaSeguidores;
        this.campeonatoRepository = campeonatoRepository;
        this.partidaRepository = partidaRepository;
    }

    // Seguidores do campeonato.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoAbrirInscricoes(InscricoesAbertasEvent evento) {
        throw new UnsupportedOperationException("t13/automaticas: Brunno");
    }

    // Seguidores do campeonato e dos times dele.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoPublicarTabela(TabelaPublicadaEvent evento) {
        throw new UnsupportedOperationException("t13/automaticas: Brunno");
    }

    // Seguidores do campeonato e dos 2 times da partida.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoAlterarPartida(PartidaAlteradaEvent evento) {
        throw new UnsupportedOperationException("t13/automaticas: Brunno");
    }

    // Seguidores do campeonato e dos 2 times da partida.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoValidarResultado(ResultadoValidadoEvent evento) {
        throw new UnsupportedOperationException("t13/automaticas: Brunno");
    }

    // Seguidores do campeonato e do time campeão.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoDefinirCampeao(CampeaoDefinidoEvent evento) {
        throw new UnsupportedOperationException("t13/automaticas: Brunno");
    }

    // Seguidores do campeonato.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoPublicarAviso(AvisoPublicadoEvent evento) {
        throw new UnsupportedOperationException("t13/automaticas: Brunno");
    }

    // Seguidores do atleta.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoSuspenderAtleta(AtletaSuspensoEvent evento) {
        throw new UnsupportedOperationException("t13/automaticas: Brunno");
    }
}
