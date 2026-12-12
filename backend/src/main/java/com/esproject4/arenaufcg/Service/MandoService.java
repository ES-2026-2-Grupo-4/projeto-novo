package com.esproject4.arenaufcg.Service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Event.PartidaAlteradaEvent;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Escalacao;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Repository.EscalacaoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;

// HU-16 (local de mando) e HU-17 (ver as escalações da partida).
@Service
public class MandoService {

    private final PartidaRepository partidaRepository;
    private final PermissaoPartida permissaoPartida;
    private final EscalacaoRepository escalacaoRepository;
    private final Clock clock;
    private final ApplicationEventPublisher eventos;

    public MandoService(PartidaRepository partidaRepository, PermissaoPartida permissaoPartida,
                        EscalacaoRepository escalacaoRepository, Clock clock,
                        ApplicationEventPublisher eventos) {
        this.partidaRepository = partidaRepository;
        this.permissaoPartida = permissaoPartida;
        this.escalacaoRepository = escalacaoRepository;
        this.clock = clock;
        this.eventos = eventos;
    }

    // As duas escalações de uma partida. Escalação que ainda não existe vem null.
    public record EscalacoesDaPartida(Partida partida, boolean fechada,
                                      Escalacao mandante, Escalacao visitante) {
    }

    @Transactional
    public Partida definirLocal(UUID usuarioId, UUID partidaId, UUID localId) {
        Partida partida = buscarPartida(partidaId);

        // Só o dirigente do mandante pode definir o local (403 caso contrário).
        permissaoPartida.exigirMandante(partida, usuarioId);

        // O local tem que ser um dos locais cadastrados no campeonato.
        boolean localValido = partida.getCampeonato().getLocais().stream()
                .anyMatch(local -> local.getId().equals(localId));
        if (!localValido) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "LOCAL_INVALIDO",
                    "O local informado não pertence a este campeonato.");
        }

        // A Partida valida a editabilidade (só AGENDADA) e aplica a mudança.
        partida.definirLocal(localId);
        Partida salva = partidaRepository.save(partida);

        // T13: avisa os seguidores do campeonato e dos 2 times que o local mudou.
        eventos.publishEvent(new PartidaAlteradaEvent(partidaId, PartidaAlteradaEvent.LOCAL));
        return salva;
    }

    // HU-17. Antes do horário: só o organizador do campeonato e o árbitro da partida.
    // A partir do horário: qualquer pessoa, inclusive sem login (usuarioId nulo).
    @Transactional(readOnly = true)
    public EscalacoesDaPartida verEscalacoesDaPartida(UUID partidaId, UUID usuarioId) {
        Partida partida = buscarPartida(partidaId);
        boolean fechada = partida.jaComecou(OffsetDateTime.now(clock));

        if (!fechada) {
            boolean organizador = partida.getCampeonato().pertenceA(usuarioId);
            boolean arbitro = usuarioId != null && usuarioId.equals(partida.getArbitroId());
            if (!organizador && !arbitro) {
                throw new RegraNegocioException(HttpStatus.FORBIDDEN, "ACESSO_NEGADO",
                        "As escalações só ficam públicas no horário da partida.");
            }
        }

        Escalacao mandante = escalacaoRepository
                .findByPartidaIdAndTimeId(partidaId, partida.getMandante().getId()).orElse(null);
        Escalacao visitante = escalacaoRepository
                .findByPartidaIdAndTimeId(partidaId, partida.getVisitante().getId()).orElse(null);
        return new EscalacoesDaPartida(partida, fechada, mandante, visitante);
    }

    private Partida buscarPartida(UUID partidaId) {
        return partidaRepository.findById(partidaId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "NAO_ENCONTRADO",
                        "Partida não encontrada."));
    }
}
