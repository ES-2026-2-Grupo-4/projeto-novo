package com.esproject4.arenaufcg.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.AtualizarEstatisticaAtletaRequestDTO;
import com.esproject4.arenaufcg.DTO.AtualizarEstatisticasRequestDTO;
import com.esproject4.arenaufcg.DTO.UserResponseDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.*;
import com.esproject4.arenaufcg.Repository.*;
import com.esproject4.arenaufcg.DTO.EstatisticasPartidaResponseDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EstatisticaPartidaService {

    private final EstatisticaAtletaPartidaRepository estatisticaRepository;
    private final EstatisticaTimePartidaRepository estatisticaTimeRepository;
    private final PartidaRepository partidaRepository;
    private final CampeonatoRepository campeonatoRepository;
    private final EscalacaoRepository escalacaoRepository;
    private final AuthService authService;

    @Transactional
    public void consolidarEstatisticas(Sumula sumula) {

        UUID partidaId = sumula.getPartidaId();

        List<EstatisticaAtletaPartida> anteriores =
                estatisticaRepository.findByPartidaId(partidaId);

        Set<UUID> atletasComEstatisticasManuais = anteriores.stream()
                .filter(e -> e.getOrigem() == OrigemEstatistica.MANUAL)
                .map(EstatisticaAtletaPartida::getAtletaId)
                .collect(Collectors.toSet());

        List<EstatisticaAtletaPartida> automaticas = anteriores.stream()
                .filter(e -> e.getOrigem() == OrigemEstatistica.AUTOMATICA)
                .toList();

        estatisticaRepository.deleteAll(automaticas);
        estatisticaRepository.flush();

        List<EstatisticaAtletaPartida> consolidadas =
                EstatisticaAtletaPartida.consolidarEventos(
                        partidaId,
                        sumula.getEventos());

        List<EstatisticaAtletaPartida> novasEstatisticas =
                consolidadas.stream()
                        .filter(e -> !atletasComEstatisticasManuais
                                .contains(e.getAtletaId()))
                        .toList();

        estatisticaRepository.saveAllAndFlush(novasEstatisticas);

        recalcularColetivas(buscarPartida(partidaId));
    }

    @Transactional
    public EstatisticaAtletaPartida atualizarManualmente(
            UUID partidaId,
            AtualizarEstatisticaAtletaRequestDTO request,
            String authorization) {

        UserResponseDTO usuario =
                authService.getSessionUser(authorization);

        bloquearCampeonato(partidaId);

        Partida partida = buscarPartida(partidaId);

        Time time = buscarTimeDaPartida(
                partida, request.timeId());

        validarPermissao(partida, time, usuario);
        validarPartidaEditavel(partida);

        validarAtletaRelacionado(
                partidaId,
                request.timeId(),
                request.atletaId());

        validarMetricas(
                partida.getCampeonato().getModalidade(),
                request);

        EstatisticaAtletaPartida estatistica =
                estatisticaRepository
                        .findByPartidaIdAndAtletaId(
                                partidaId, request.atletaId())
                        .orElseGet(() ->
                                EstatisticaAtletaPartida.nova(
                                        partidaId,
                                        request.timeId(),
                                        request.atletaId(),
                                        OrigemEstatistica.MANUAL));

        if (!estatistica.getTimeId().equals(request.timeId())) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "ATLETA_NAO_RELACIONADO",
                    "A estatística pertence a outro time.");
        }

        estatistica.lancarManualmente(
                request.golsOuPontos(),
                request.assistencias(),
                request.faltas(),
                request.defesas(),
                request.bloqueios(),
                request.desarmes(),
                request.cartoesAmarelos(),
                request.cartoesVermelhos());

        EstatisticaAtletaPartida salva =
                estatisticaRepository.saveAndFlush(estatistica);

        recalcularColetivas(partida);

        return salva;
    }

    @Transactional
    public EstatisticaTimePartida atualizarColetivas(
            UUID partidaId,
            AtualizarEstatisticasRequestDTO request,
            String authorization) {

        UserResponseDTO usuario =
                authService.getSessionUser(authorization);

        bloquearCampeonato(partidaId);

        Partida partida = buscarPartida(partidaId);

        Time time = buscarTimeDaPartida(
                partida, request.timeId());

        validarPermissao(partida, time, usuario);
        validarPartidaEditavel(partida);

        validarMetricasColetivas(
                partida.getCampeonato().getModalidade(),
                request);

        recalcularColetivas(partida);

        EstatisticaTimePartida estatistica =
                obterEstatisticaTime(
                        partidaId,
                        request.timeId());

        estatistica.atualizarManualmente(
                request.posseBola(),
                request.finalizacoes(),
                request.finalizacoesNoGol(),
                request.escanteios(),
                request.impedimentos());

        return estatisticaTimeRepository.save(estatistica);
    }

    @Transactional(readOnly = true)
    public List<EstatisticaAtletaPartida> consultarIndividuais(
            UUID partidaId) {

        buscarPartida(partidaId);

        return estatisticaRepository.findByPartidaId(partidaId);
    }

    @Transactional(readOnly = true)
    public List<EstatisticaTimePartida> consultarColetivas(
            UUID partidaId) {

        buscarPartida(partidaId);

        return estatisticaTimeRepository.findByPartidaId(partidaId);
    }

    private void recalcularColetivas(Partida partida) {

        List<EstatisticaAtletaPartida> individuais =
                estatisticaRepository.findByPartidaId(
                        partida.getId());

        EstatisticaTimePartida mandante = obterEstatisticaTime(
                partida.getId(),
                partida.getMandante().getId());

        EstatisticaTimePartida visitante = obterEstatisticaTime(
                partida.getId(),
                partida.getVisitante().getId());

        mandante.recalcular(individuais);
        visitante.recalcular(individuais);

        estatisticaTimeRepository.saveAll(
                List.of(mandante, visitante));
    }

    private EstatisticaTimePartida obterEstatisticaTime(
            UUID partidaId,
            UUID timeId) {

        return estatisticaTimeRepository
                .findByPartidaIdAndTimeId(partidaId, timeId)
                .orElseGet(() ->
                        EstatisticaTimePartida.nova(
                                partidaId, timeId));
    }

    private Partida buscarPartida(UUID partidaId) {

        return partidaRepository.findById(partidaId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "PARTIDA_NAO_ENCONTRADA",
                        "Partida não encontrada."));
    }

    private Time buscarTimeDaPartida(
            Partida partida,
            UUID timeId) {

        Time time;

        if (partida.ehMandante(timeId)) {
            time = partida.getMandante();

        } else if (partida.ehVisitante(timeId)) {
            time = partida.getVisitante();

        } else {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "TIME_FORA_DA_PARTIDA",
                    "O time não participa da partida.");
        }

        return time;
    }

    private void bloquearCampeonato(UUID partidaId) {

        campeonatoRepository.bloquearPorPartida(partidaId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "PARTIDA_NAO_ENCONTRADA",
                        "Partida não encontrada."));
    }

    private void validarPermissao(
            Partida partida,
            Time time,
            UserResponseDTO usuario) {

        boolean arbitroAutorizado =
                usuario.perfil() == UserRole.ARBITRO
                        && usuario.id().equals(partida.getArbitroId());

        boolean dirigenteAutorizado =
                usuario.perfil() == UserRole.DIRIGENTE
                        && time.pertenceA(usuario.id());

        if (!arbitroAutorizado && !dirigenteAutorizado) {
            throw new RegraNegocioException(
                    HttpStatus.FORBIDDEN,
                    "ACESSO_NEGADO",
                    "Usuário sem permissão para alterar estas estatísticas.");
        }
    }

    private void validarPartidaEditavel(Partida partida) {

        if (partida.getStatus() == StatusPartida.CANCELADA) {
            throw new RegraNegocioException(
                    HttpStatus.CONFLICT,
                    "PARTIDA_NAO_EDITAVEL",
                    "Não é possível atualizar estatísticas de uma partida cancelada.");
        }
    }

    private void validarAtletaRelacionado(
            UUID partidaId,
            UUID timeId,
            UUID atletaId) {

        boolean relacionado = escalacaoRepository
                .findByPartidaIdAndTimeId(partidaId, timeId)
                .flatMap(escalacao ->
                        escalacao.buscarAtleta(atletaId))
                .isPresent();

        if (!relacionado) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "ATLETA_NAO_RELACIONADO",
                    "O atleta não está relacionado na partida.");
        }
    }

    private void validarMetricas(
            Modalidade modalidade,
            AtualizarEstatisticaAtletaRequestDTO request) {

        boolean metricasInvalidas = switch (modalidade) {

            case FUTEBOL, FUTSAL ->
                    request.bloqueios() > 0;

            case VOLEI ->
                    request.desarmes() > 0;

            case BASQUETE ->
                    request.defesas() > 0
                            || request.cartoesAmarelos() > 0
                            || request.cartoesVermelhos() > 0;
        };

        if (metricasInvalidas) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "METRICA_INVALIDA_MODALIDADE",
                    "Uma ou mais métricas são incompatíveis com a modalidade.");
        }
    }

    private void validarMetricasColetivas(
            Modalidade modalidade,
            AtualizarEstatisticasRequestDTO request) {

        boolean modalidadeInvalida =
                modalidade != Modalidade.FUTEBOL
                        && modalidade != Modalidade.FUTSAL;

        boolean impedimentoInvalido =
                modalidade == Modalidade.FUTSAL
                        && request.impedimentos() != null;

        boolean finalizacoesInvalidas =
                request.finalizacoesNoGol() != null
                        && (request.finalizacoes() == null
                        || request.finalizacoesNoGol()
                                > request.finalizacoes());

        if (modalidadeInvalida
                || impedimentoInvalido
                || finalizacoesInvalidas) {

            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "METRICA_INVALIDA_MODALIDADE",
                    "Estatísticas coletivas inválidas para a modalidade.");
        }
    }

    @Transactional(readOnly = true)
    public EstatisticasPartidaResponseDTO consultarEstatisticas(UUID partidaId) {
        buscarPartida(partidaId);

        var individuais = estatisticaRepository
                .findByPartidaId(partidaId)
                .stream()
                .map(EstatisticasPartidaResponseDTO.Individual::from)
                .toList();

        var coletivas = estatisticaTimeRepository
                .findByPartidaId(partidaId)
                .stream()
                .map(EstatisticasPartidaResponseDTO.Coletiva::from)
                .toList();

        return new EstatisticasPartidaResponseDTO(
                partidaId,
                individuais,
                coletivas);
        }
}