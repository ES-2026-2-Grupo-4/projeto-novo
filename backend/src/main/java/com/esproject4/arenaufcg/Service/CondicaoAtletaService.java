package com.esproject4.arenaufcg.Service;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.CondicaoAtletaResponseDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.CondicaoAtleta;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Suspensao;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SuspensaoRepository;

import lombok.RequiredArgsConstructor;

// UC15: condição do atleta para uma partida (APTO, SUSPENSO ou LESIONADO).
// Implementa o contrato da T08 (ConsultaCondicaoAtleta): a escalação só aceita atletas APTOS.
@Service
@RequiredArgsConstructor
public class CondicaoAtletaService implements ConsultaCondicaoAtleta {

    private final AtletaRepository atletaRepository;
    private final PartidaRepository partidaRepository;
    private final SuspensaoRepository suspensaoRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean estaApto(UUID atletaId, UUID partidaId) {
        Optional<Atleta> atleta = atletaRepository.findByIdAndAtivoTrue(atletaId);
        Optional<Partida> partida = partidaRepository.findById(partidaId);
        if (atleta.isEmpty() || partida.isEmpty()) {
            return false;
        }
        return calcular(atleta.get(), partida.get()).condicao() == CondicaoAtleta.APTO;
    }

    // GET /api/v1/matches/{matchId}/athletes/{athleteId}/condition
    @Transactional(readOnly = true)
    public CondicaoAtletaResponseDTO consultar(UUID partidaId, UUID atletaId, UUID usuarioId) {
        Partida partida = partidaRepository.findById(partidaId)
                .orElseThrow(() -> naoEncontrado("Partida não encontrada."));
        Atleta atleta = atletaRepository.findByIdAndAtivoTrue(atletaId)
                .orElseThrow(() -> naoEncontrado("Atleta não encontrado."));

        boolean dirigenteDaPartida = partida.getMandante().pertenceA(usuarioId)
                || partida.getVisitante().pertenceA(usuarioId);
        if (!dirigenteDaPartida && !partida.getCampeonato().pertenceA(usuarioId)) {
            throw new RegraNegocioException(HttpStatus.FORBIDDEN, "ACESSO_NEGADO",
                    "Apenas os dirigentes dos times da partida e o organizador podem consultar.");
        }
        return calcular(atleta, partida);
    }

    public CondicaoAtletaResponseDTO calcular(Atleta atleta, Partida partida) {
        if (atleta.isLesionado()) {
            return new CondicaoAtletaResponseDTO(atleta.getId(), partida.getId(), CondicaoAtleta.LESIONADO,
                    null, null);
        }

        UUID campeonatoId = partida.getCampeonato().getId();
        UUID timeId = atleta.getTimeId();

        // Uma suspensão vale para a partida se começou antes dela e o time ainda não
        // disputou, entre o início e esta partida, todas as partidas da suspensão.
        record Vigente(Suspensao suspensao, int restantes) {}
        Optional<Vigente> vigente = suspensaoRepository.findAtivasDoAtletaOuTime(campeonatoId, atleta.getId(), timeId)
                .stream()
                .filter(s -> s.getInicio().isBefore(partida.getDataHora()))
                .map(s -> new Vigente(s, s.partidasRestantes(partidaRepository.contarDisputadasDoTimeEntre(
                        campeonatoId, timeId, s.getInicio(), partida.getDataHora()))))
                .filter(v -> v.restantes() > 0)
                .max(Comparator.comparingInt(Vigente::restantes));

        return vigente
                .map(v -> new CondicaoAtletaResponseDTO(atleta.getId(), partida.getId(), CondicaoAtleta.SUSPENSO,
                        v.suspensao().getId(), v.restantes()))
                .orElseGet(() -> new CondicaoAtletaResponseDTO(atleta.getId(), partida.getId(),
                        CondicaoAtleta.APTO, null, null));
    }

    // Partidas que faltam cumprir em "ate" (ex.: agora). O time é o suspenso ou o do atleta suspenso.
    @Transactional(readOnly = true)
    public int partidasRestantes(Suspensao suspensao, OffsetDateTime ate) {
        UUID timeId = suspensao.getTimeId() != null
                ? suspensao.getTimeId()
                : atletaRepository.findById(suspensao.getAtletaId()).map(Atleta::getTimeId).orElse(null);
        if (timeId == null || !suspensao.getInicio().isBefore(ate)) {
            return suspensao.getPartidas();
        }
        return suspensao.partidasRestantes(partidaRepository.contarDisputadasDoTimeEntre(
                suspensao.getCampeonatoId(), timeId, suspensao.getInicio(), ate));
    }

    private static RegraNegocioException naoEncontrado(String mensagem) {
        return new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", mensagem);
    }
}
