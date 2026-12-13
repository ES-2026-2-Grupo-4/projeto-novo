package com.esproject4.arenaufcg.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Model.*;
import com.esproject4.arenaufcg.Repository.*;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import java.util.ArrayList;
import java.util.HashMap;

import com.esproject4.arenaufcg.DTO.ClassificacaoResponseDTO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClassificacaoService {

    private final ClassificacaoTimeRepository classificacaoRepository;
    private final CampeonatoRepository campeonatoRepository;
    private final SumulaRepository sumulaRepository;
    private final PartidaRepository partidaRepository;
    private final InscricaoRepository inscricaoRepository;
    private final TimeRepository timeRepository;

    @Transactional
    public void recalcular(UUID campeonatoId) {
        Campeonato campeonato = buscarCampeonato(campeonatoId);

        if (campeonato.getFormato() != FormatoDisputa.MATA_MATA) {
            RegraPontuacaoModalidade regra =
                    selecionarRegra(campeonato.getModalidade());

            List<Sumula> sumulas =
                    sumulaRepository.findByCampeonatoIdAndStatus(
                            campeonatoId, StatusSumula.ENCERRADA);

            Map<UUID, ClassificacaoTime> classificacoes =
                    new LinkedHashMap<>();

            for (ClassificacaoTime classificacao :
                    classificacaoRepository.findByCampeonatoId(campeonatoId)) {

                classificacoes.put(
                        classificacao.getTimeId(), classificacao);
            }

            if (campeonato.getFormato() == FormatoDisputa.PONTOS_CORRIDOS) {
                for (Inscricao inscricao :
                        inscricaoRepository.findByCampeonatoIdAndStatus(
                                campeonatoId, StatusInscricao.APROVADA)) {

                    UUID timeId = inscricao.getTime().getId();

                    classificacoes.computeIfAbsent(
                            timeId,
                            id -> ClassificacaoTime.nova(
                                    campeonatoId, id, null));
                }
            }

            for (Sumula sumula : sumulas) {
                Partida partida = partidaRepository
                        .findById(sumula.getPartidaId())
                        .orElseThrow(() -> new RegraNegocioException(
                                HttpStatus.NOT_FOUND,
                                "PARTIDA_NAO_ENCONTRADA",
                                "Partida não encontrada."));

                UUID mandanteId = partida.getMandante().getId();
                UUID visitanteId = partida.getVisitante().getId();

                sumula.vincularPartida(mandanteId, visitanteId);

                if (campeonato.getFormato() == FormatoDisputa.FASE_DE_GRUPOS) {
                    validarGrupos(
                            classificacoes.get(mandanteId),
                            classificacoes.get(visitanteId));
                } else {
                    classificacoes.computeIfAbsent(
                            mandanteId,
                            id -> ClassificacaoTime.nova(
                                    campeonatoId, id, null));

                    classificacoes.computeIfAbsent(
                            visitanteId,
                            id -> ClassificacaoTime.nova(
                                    campeonatoId, id, null));
                }
            }

            for (ClassificacaoTime classificacao : classificacoes.values()) {
                classificacao.recalcular(sumulas, regra);
            }

            classificacaoRepository.saveAll(classificacoes.values());
        }
    }

    @Transactional(readOnly = true)
    public List<ClassificacaoTime> consultar(
            UUID campeonatoId, String grupo) {

        Campeonato campeonato = buscarCampeonato(campeonatoId);

        if (campeonato.getFormato() == FormatoDisputa.MATA_MATA) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "FORMATO_SEM_TABELA",
                    "Campeonatos mata-mata não possuem tabela de classificação.");
        }

        List<ClassificacaoTime> classificacoes;

        if (grupo != null) {
            classificacoes =
                    classificacaoRepository.findByCampeonatoIdAndGrupo(
                            campeonatoId, grupo);
        } else {
            classificacoes =
                    classificacaoRepository.findByCampeonatoId(campeonatoId);
        }

        RegraPontuacaoModalidade regra =
                selecionarRegra(campeonato.getModalidade());

        Comparator<ClassificacaoTime> comparador =
                Comparator.comparing(
                        ClassificacaoTime::getGrupo,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(regra.criterioDesempate());

        return classificacoes.stream()
                .sorted(comparador)
                .toList();
    }

    public RegraPontuacaoModalidade selecionarRegra(
            Modalidade modalidade) {

        return switch (modalidade) {
            case FUTEBOL, FUTSAL -> new RegraFutebolFutsal();
            case VOLEI -> new RegraVolei();
            case BASQUETE -> new RegraBasquete();
        };
    }

    private Campeonato buscarCampeonato(UUID campeonatoId) {
        return campeonatoRepository.findByIdAndAtivoTrue(campeonatoId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "CAMPEONATO_NAO_ENCONTRADO",
                        "Campeonato não encontrado."));
    }

    private void validarGrupos(
            ClassificacaoTime mandante,
            ClassificacaoTime visitante) {

        if (mandante == null || visitante == null
                || mandante.getGrupo() == null
                || visitante.getGrupo() == null
                || !mandante.getGrupo().equals(visitante.getGrupo())) {

            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "GRUPO_INVALIDO",
                    "Os times precisam estar vinculados ao mesmo grupo.");
        }
    }

    @Transactional(readOnly = true)
    public List<ClassificacaoResponseDTO> consultarDTO(UUID campeonatoId, String grupo) {
        List<ClassificacaoTime> classificacoes =
        consultar(campeonatoId, grupo);

        List<UUID> timesIds = classificacoes.stream()
                .map(ClassificacaoTime::getTimeId)
                .toList();

        Map<UUID, String> nomesTimes = new HashMap<>();

        for (Time time : timeRepository.findAllById(timesIds)) {
                nomesTimes.put(time.getId(), time.getNome());
        }

        Map<String, Integer> posicoesPorGrupo = new HashMap<>();

        List<ClassificacaoResponseDTO> resultado = new ArrayList<>();

        for (ClassificacaoTime classificacao : classificacoes) {

                int posicao = posicoesPorGrupo.merge(
                        classificacao.getGrupo(),
                        1,
                        Integer::sum);

                String nomeEquipe =
                        nomesTimes.get(classificacao.getTimeId());

                resultado.add(
                        ClassificacaoResponseDTO.from(
                                classificacao,
                                nomeEquipe,
                                posicao));
        }

        return resultado;
        }
}