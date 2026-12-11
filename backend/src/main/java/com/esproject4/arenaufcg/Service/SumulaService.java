package com.esproject4.arenaufcg.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.EventoPartidaDTO;
import com.esproject4.arenaufcg.DTO.RegistrarSumulaRequestDTO;
import com.esproject4.arenaufcg.DTO.SumulaResponseDTO;
import com.esproject4.arenaufcg.DTO.UserResponseDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.*;
import com.esproject4.arenaufcg.Repository.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SumulaService {

    private final SumulaRepository sumulaRepository;
    private final PartidaRepository partidaRepository;
    private final CampeonatoRepository campeonatoRepository;
    private final EscalacaoRepository escalacaoRepository;

    private final AuthService authService;
    private final RegistroCartoes registroCartoes;
    private final EstatisticaPartidaService estatisticaService;
    private final ClassificacaoService classificacaoService;

    @Transactional
    public SumulaResponseDTO salvarRascunho(
            UUID partidaId,
            RegistrarSumulaRequestDTO request,
            String authorization) {

        UserResponseDTO usuario =
                authService.getSessionUser(authorization);

        bloquearCampeonato(partidaId);

        Partida partida = buscarPartida(partidaId);

        validarPermissao(partida, usuario);

        Sumula sumula = sumulaRepository.findByPartidaId(partidaId)
                .orElseGet(() -> criarSumula(partida));

        validarSumulaAberta(sumula);
        validarPartidaEditavel(partida);

        vincularPartida(sumula, partida);

        sumula.registrarOuAtualizarDados(
                request.golsMandante(),
                request.golsVisitante(),
                request.parciais(),
                request.observacoes());

        sumula.limparEventos();

        for (EventoPartidaDTO dto : request.eventos()) {
            validarEvento(partida, dto);

            EventoPartida evento = EventoPartida.criar(
                    dto.equipeId(),
                    dto.tipo(),
                    dto.jogadorId(),
                    dto.atletaSecundarioId(),
                    dto.minuto(),
                    dto.periodo(),
                    dto.valor(),
                    dto.observacao());

            sumula.adicionarEvento(evento);
        }

        Sumula salva = sumulaRepository.saveAndFlush(sumula);

        return converterDTO(salva);
    }

    @Transactional(readOnly = true)
    public SumulaResponseDTO consultar(
            UUID partidaId,
            String authorization) {

        Sumula sumula = buscarSumula(partidaId);

        if (!sumula.estaEncerrada()) {
            UserResponseDTO usuario =
                    authService.getSessionUser(authorization);

            Partida partida = buscarPartida(partidaId);

            validarPermissao(partida, usuario);
        }

        return converterDTO(sumula);
    }

    @Transactional
    public SumulaResponseDTO finalizar(
            UUID partidaId,
            String authorization) {

        UserResponseDTO usuario =
                authService.getSessionUser(authorization);

        bloquearCampeonato(partidaId);

        Partida partida = buscarPartida(partidaId);

        validarPermissao(partida, usuario);

        Sumula sumula = buscarSumula(partidaId);

        validarSumulaAberta(sumula);
        validarPartidaEditavel(partida);

        vincularPartida(sumula, partida);

        for (EventoPartida evento : sumula.getEventos()) {
            validarEvento(partida, converterEventoDTO(evento));
        }

        RegraPontuacaoModalidade regra =
                classificacaoService.selecionarRegra(
                        partida.getCampeonato().getModalidade());

        sumula.encerrar(OffsetDateTime.now(), regra);

        partida.finalizar();

        sumulaRepository.saveAndFlush(sumula);
        partidaRepository.save(partida);

        registrarCartoes(sumula);

        estatisticaService.consolidarEstatisticas(sumula);

        classificacaoService.recalcular(
                partida.getCampeonato().getId());

        return converterDTO(sumula);
    }

    private Sumula criarSumula(Partida partida) {
        if (partida.getArbitroId() == null) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "ARBITRO_NAO_DESIGNADO",
                    "A partida não possui árbitro designado.");
        }

        return Sumula.abrir(
                partida.getId(),
                partida.getCampeonato().getId(),
                partida.getArbitroId());
    }

    private void validarPermissao(
            Partida partida,
            UserResponseDTO usuario) {

        boolean arbitroAutorizado =
                usuario.perfil() == UserRole.ARBITRO
                && usuario.id().equals(partida.getArbitroId());

        boolean organizadorAutorizado =
                usuario.perfil() == UserRole.ORGANIZADOR
                && usuario.id().equals(
                        partida.getCampeonato().getOrganizadorId());

        if (!arbitroAutorizado && !organizadorAutorizado) {
            throw new RegraNegocioException(
                    HttpStatus.FORBIDDEN,
                    "ACESSO_NEGADO",
                    "Usuário sem permissão para acessar esta súmula.");
        }
    }

    private void validarEvento(
            Partida partida,
            EventoPartidaDTO evento) {

        validarTipoEvento(
                partida.getCampeonato().getModalidade(),
                evento.tipo());

        if (!partida.participa(evento.equipeId())) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "TIME_FORA_DA_PARTIDA",
                    "O time do evento não participa da partida.");
        }

        validarAtletaRelacionado(
                partida.getId(),
                evento.equipeId(),
                evento.jogadorId());

        if (evento.atletaSecundarioId() != null) {
            validarAtletaRelacionado(
                    partida.getId(),
                    evento.equipeId(),
                    evento.atletaSecundarioId());
        }
    }

    private void validarAtletaRelacionado(
            UUID partidaId,
            UUID timeId,
            UUID atletaId) {

        boolean relacionado = escalacaoRepository
                .findByPartidaIdAndTimeId(partidaId, timeId)
                .flatMap(escalacao -> escalacao.buscarAtleta(atletaId))
                .isPresent();

        if (!relacionado) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "ATLETA_NAO_RELACIONADO",
                    "O atleta não está relacionado na partida.");
        }
    }

    private void validarTipoEvento(
            Modalidade modalidade,
            TipoEventoPartida tipo) {

        boolean compativel = switch (modalidade) {

            case FUTEBOL, FUTSAL -> switch (tipo) {
                case GOL, FALTA, CARTAO_AMARELO,
                     CARTAO_VERMELHO, SUBSTITUICAO,
                     DEFESA, DESARME -> true;
                default -> false;
            };

            case VOLEI -> switch (tipo) {
                case PONTO, FALTA, SUBSTITUICAO,
                     DEFESA, BLOQUEIO,
                     CARTAO_AMARELO, CARTAO_VERMELHO -> true;
                default -> false;
            };

            case BASQUETE -> switch (tipo) {
                case PONTO, FALTA, SUBSTITUICAO,
                     BLOQUEIO, DESARME -> true;
                default -> false;
            };
        };

        if (!compativel) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "EVENTO_INCOMPATIVEL_MODALIDADE",
                    "Evento incompatível com a modalidade da partida.");
        }
    }

    private void registrarCartoes(Sumula sumula) {
        for (EventoPartida evento : sumula.getEventos()) {
            if (evento.getTipo() == TipoEventoPartida.CARTAO_AMARELO) {
                registroCartoes.registrarCartao(
                        sumula.getPartidaId(),
                        evento.getAtletaId(),
                        TipoCartao.AMARELO);

            } else if (evento.getTipo() ==
                    TipoEventoPartida.CARTAO_VERMELHO) {

                registroCartoes.registrarCartao(
                        sumula.getPartidaId(),
                        evento.getAtletaId(),
                        TipoCartao.VERMELHO);
            }
        }
    }

    private void validarSumulaAberta(Sumula sumula) {
        if (sumula.estaEncerrada()) {
            throw new RegraNegocioException(
                    HttpStatus.CONFLICT,
                    "SUMULA_JA_ENCERRADA",
                    "A súmula já está encerrada.");
        }
    }

    private void validarPartidaEditavel(Partida partida) {
        if (partida.getStatus() == StatusPartida.CANCELADA
                || partida.getStatus() == StatusPartida.FINALIZADA) {

            throw new RegraNegocioException(
                    HttpStatus.CONFLICT,
                    "PARTIDA_NAO_EDITAVEL",
                    "Esta partida não pode mais ser alterada.");
        }
    }

    private void vincularPartida(
            Sumula sumula,
            Partida partida) {

        sumula.vincularPartida(
                partida.getMandante().getId(),
                partida.getVisitante().getId());
    }

    private Partida buscarPartida(UUID partidaId) {
        return partidaRepository.findById(partidaId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "PARTIDA_NAO_ENCONTRADA",
                        "Partida não encontrada."));
    }

    private Sumula buscarSumula(UUID partidaId) {
        return sumulaRepository.findByPartidaId(partidaId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "SUMULA_NAO_ENCONTRADA",
                        "Súmula não encontrada."));
    }

    private void bloquearCampeonato(UUID partidaId) {
        campeonatoRepository.bloquearPorPartida(partidaId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "PARTIDA_NAO_ENCONTRADA",
                        "Partida não encontrada."));
    }

    private EventoPartidaDTO converterEventoDTO(
            EventoPartida evento) {

        return new EventoPartidaDTO(
                evento.getTipo(),
                evento.getMinuto(),
                evento.getPeriodo(),
                evento.getValor(),
                evento.getTimeId(),
                evento.getAtletaId(),
                evento.getAtletaSecundarioId(),
                evento.getDescricao());
    }

    private SumulaResponseDTO converterDTO(Sumula sumula) {

        List<EventoPartidaDTO> eventos = sumula.getEventos()
                .stream()
                .map(this::converterEventoDTO)
                .toList();

        return new SumulaResponseDTO(
                sumula.getId(),
                sumula.getPartidaId(),
                sumula.getCampeonatoId(),
                sumula.getArbitroId(),
                sumula.getStatus(),
                sumula.getPlacarCasa(),
                sumula.getPlacarVisitante(),
                sumula.getParciais(),
                sumula.getObservacoes(),
                eventos,
                sumula.getCriadaEm(),
                sumula.getAtualizadaEm(),
                sumula.getEncerradaEm());
    }
}