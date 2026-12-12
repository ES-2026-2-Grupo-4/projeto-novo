package com.esproject4.arenaufcg.Service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.PunicaoRequestDTO;
import com.esproject4.arenaufcg.DTO.SuspensaoResponseDTO;
import com.esproject4.arenaufcg.Event.AtletaSuspensoEvent;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Suspensao;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.SuspensaoRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

import lombok.RequiredArgsConstructor;

// UC15: punições do organizador (atleta ou time inteiro), lista e revogação de suspensões.
@Service
@RequiredArgsConstructor
public class SuspensaoService {

    private final SuspensaoRepository suspensaoRepository;
    private final CampeonatoRepository campeonatoRepository;
    private final AtletaRepository atletaRepository;
    private final TimeRepository timeRepository;
    private final CondicaoAtletaService condicaoAtletaService;
    private final Clock clock;
    private final ApplicationEventPublisher eventos;

    @Transactional
    public SuspensaoResponseDTO aplicarPunicao(UUID campeonatoId, PunicaoRequestDTO dto, UUID usuarioId) {
        Campeonato campeonato = buscarCampeonato(campeonatoId);
        exigirOrganizador(campeonato, usuarioId);

        if ((dto.atletaId() == null) == (dto.timeId() == null)) {
            throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "ALVO_INVALIDO",
                    "Informe um atleta ou um time, não os dois.");
        }
        if (dto.atletaId() != null) {
            atletaRepository.findByIdAndAtivoTrue(dto.atletaId())
                    .orElseThrow(() -> naoEncontrado("Atleta não encontrado."));
            if (!suspensaoRepository.atletaNoElencoAprovado(campeonatoId, dto.atletaId())) {
                throw naoInscrito("O atleta não está no elenco aprovado de um time do campeonato.");
            }
        } else {
            timeRepository.findById(dto.timeId())
                    .orElseThrow(() -> naoEncontrado("Time não encontrado."));
            if (!suspensaoRepository.timeComInscricaoAprovada(campeonatoId, dto.timeId())) {
                throw naoInscrito("O time não tem inscrição aprovada no campeonato.");
            }
        }

        Suspensao suspensao = suspensaoRepository.save(Suspensao.punicao(campeonatoId, dto.atletaId(), dto.timeId(),
                dto.partidas() == null ? 0 : dto.partidas(), dto.motivo(), OffsetDateTime.now(clock), usuarioId));

        // T13: só a suspensão de atleta vira notificação (para quem segue o atleta).
        if (dto.atletaId() != null) {
            eventos.publishEvent(new AtletaSuspensoEvent(dto.atletaId(), campeonatoId, suspensao.getPartidas()));
        }
        return SuspensaoResponseDTO.de(suspensao, suspensao.getPartidas());
    }

    // Suspensões ativas e ainda não cumpridas do campeonato.
    @Transactional(readOnly = true)
    public List<SuspensaoResponseDTO> listarAtivas(UUID campeonatoId, UUID usuarioId) {
        Campeonato campeonato = buscarCampeonato(campeonatoId);
        if (!campeonato.pertenceA(usuarioId) && !suspensaoRepository.dirigenteComInscricaoAprovada(
                campeonatoId, usuarioId)) {
            throw acessoNegado("Apenas o organizador e os dirigentes dos times inscritos podem ver as suspensões.");
        }
        OffsetDateTime agora = OffsetDateTime.now(clock);
        return suspensaoRepository.findByCampeonatoIdAndAtivaTrueOrderByCriadoEmDesc(campeonatoId).stream()
                .map(s -> SuspensaoResponseDTO.de(s, condicaoAtletaService.partidasRestantes(s, agora)))
                .filter(s -> s.partidasRestantes() > 0)
                .toList();
    }

    @Transactional
    public void revogar(UUID suspensaoId, UUID usuarioId) {
        Suspensao suspensao = suspensaoRepository.findById(suspensaoId)
                .filter(Suspensao::isAtiva)
                .orElseThrow(() -> naoEncontrado("Suspensão não encontrada."));
        Campeonato campeonato = campeonatoRepository.findById(suspensao.getCampeonatoId())
                .orElseThrow(() -> naoEncontrado("Campeonato não encontrado."));
        exigirOrganizador(campeonato, usuarioId);
        suspensao.revogar();
    }

    private Campeonato buscarCampeonato(UUID campeonatoId) {
        return campeonatoRepository.findByIdAndAtivoTrue(campeonatoId)
                .orElseThrow(() -> naoEncontrado("Campeonato não encontrado."));
    }

    private static void exigirOrganizador(Campeonato campeonato, UUID usuarioId) {
        if (!campeonato.pertenceA(usuarioId)) {
            throw acessoNegado("Apenas o organizador do campeonato pode aplicar ou revogar punições.");
        }
    }

    private static RegraNegocioException acessoNegado(String mensagem) {
        return new RegraNegocioException(HttpStatus.FORBIDDEN, "ACESSO_NEGADO", mensagem);
    }

    private static RegraNegocioException naoEncontrado(String mensagem) {
        return new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", mensagem);
    }

    private static RegraNegocioException naoInscrito(String mensagem) {
        return new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "NAO_INSCRITO", mensagem);
    }
}
