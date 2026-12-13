package com.esproject4.arenaufcg.Service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;

import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.AthleteTeamHistory;
import com.esproject4.arenaufcg.Model.TeamChampionshipHistory;
import com.esproject4.arenaufcg.Model.StatusHistoricoAtleta;
import com.esproject4.arenaufcg.Model.AtletaElenco;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.StatusCampeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.ClassificacaoTime;

import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;
import com.esproject4.arenaufcg.Repository.HistoricoTimeCampeonatoRepository;
import com.esproject4.arenaufcg.Repository.TrajetoriaAtletaRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class HistoricoService {

    private final HistoricoTimeCampeonatoRepository historicoTimeRepository;
    private final TrajetoriaAtletaRepository trajetoriaRepository;
    private final TimeRepository timeRepository;
    private final AtletaRepository atletaRepository;
    private final InscricaoRepository inscricaoRepository;
    private final ClassificacaoService classificacaoService;
    private final EntityManager entityManager;
    private final Clock clock;

    public void consolidarHistoricoCampeonato(UUID campeonatoId) {

        Campeonato campeonato = entityManager.find(
                Campeonato.class,
                campeonatoId,
                LockModeType.PESSIMISTIC_WRITE);

        if (campeonato == null || !campeonato.isAtivo()) {
            throw historicoNaoEncontrado(
                    "Campeonato não encontrado.");
        }

        if (campeonato.getStatus() != StatusCampeonato.FINALIZADO) {
            throw transicaoInvalida(
                    "O campeonato precisa estar finalizado.");
        }

        if (campeonato.getFormato() != FormatoDisputa.PONTOS_CORRIDOS) {
            throw transicaoInvalida(
                    "A classificação final deste formato precisa estar disponível.");
        }

        List<ClassificacaoTime> classificacoes =
                classificacaoService.consultar(campeonatoId, null);

        Map<UUID, Time> times =
                buscarTimesParticipantes(campeonatoId);

        validarClassificacaoFinal(
                campeonato, classificacoes, times);

        int posicao = 1;

        for (ClassificacaoTime classificacao : classificacoes) {

            Time time = times.get(classificacao.getTimeId());

            registrarCampanha(
                    campeonato,
                    time,
                    classificacao,
                    posicao);

            posicao++;
        }
    }

    private Map<UUID, Time> buscarTimesParticipantes(
            UUID campeonatoId) {

        List<Inscricao> inscricoes =
                inscricaoRepository.findByCampeonatoIdAndStatus(
                        campeonatoId,
                        StatusInscricao.APROVADA);

        Map<UUID, Time> times = new HashMap<>();

        for (Inscricao inscricao : inscricoes) {

            Time time = inscricao.getTime();

            times.put(time.getId(), time);
        }

        return times;
    }

    private void validarClassificacaoFinal(
            Campeonato campeonato,
            List<ClassificacaoTime> classificacoes,
            Map<UUID, Time> times) {

        Set<UUID> timesClassificados = new HashSet<>();

        for (ClassificacaoTime classificacao : classificacoes) {
            timesClassificados.add(classificacao.getTimeId());
        }

        boolean possuiJogos = classificacoes.stream()
                .anyMatch(c -> c.getJogos() > 0);

        if (classificacoes.size() < 2
                || classificacoes.size() != times.size()
                || !timesClassificados.equals(times.keySet())
                || !possuiJogos) {

            throw transicaoInvalida(
                    "A classificação final do campeonato está incompleta.");
        }

        var criterio = classificacaoService
                .selecionarRegra(campeonato.getModalidade())
                .criterioDesempate();

        if (criterio.compare(
                classificacoes.get(0),
                classificacoes.get(1)) == 0) {

            throw transicaoInvalida(
                    "Não foi possível determinar o campeão.");
        }
    }

    private void registrarCampanha(
            Campeonato campeonato,
            Time time,
            ClassificacaoTime classificacao,
            int posicao) {

        boolean campeao = posicao == 1;

        TeamChampionshipHistory existente =
                historicoTimeRepository.buscarHistorico(
                        time.getId(),
                        campeonato.getId())
                        .orElse(null);

        if (existente == null) {

            TeamChampionshipHistory historico =
                    new TeamChampionshipHistory(
                            time,
                            campeonato,
                            campeonato.getModalidade(),
                            posicao,
                            campeao,
                            classificacao.getJogos(),
                            classificacao.getVitorias(),
                            classificacao.getEmpates(),
                            classificacao.getDerrotas(),
                            classificacao.getGolsPro(),
                            classificacao.getGolsContra(),
                            classificacao.getPontos());

            historicoTimeRepository.save(historico);

            if (campeao) {
                registrarTitulosAtletas(
                        campeonato.getId(), time.getId());
            }

        } else if (!Objects.equals(
                existente.getFinalPosition(), posicao)
                || existente.isChampion() != campeao) {

            throw transicaoInvalida(
                    "O histórico existente diverge da classificação final.");
        }
    }

    private void registrarTitulosAtletas(
            UUID campeonatoId,
            UUID timeId) {

        List<AthleteTeamHistory> trajetorias =
                trajetoriaRepository
                        .findByTeamIdAndChampionshipIdAndStatus(
                                timeId,
                                campeonatoId,
                                StatusHistoricoAtleta.ATIVO);

        Set<UUID> atletasPremiados = new HashSet<>();

        for (AthleteTeamHistory passagem : trajetorias) {

            UUID atletaId = passagem.getAtleta().getId();

            if (atletasPremiados.add(atletaId)
                    && passagem.getTitlesWon() == 0) {

                passagem.incrementarTitulo();

                trajetoriaRepository.save(passagem);
            }
        }
    }

    public AthleteTeamHistory registrarPassagemAtleta(
            Atleta atleta,
            Time time,
            Campeonato campeonato,
            OffsetDateTime dataEntrada) {

        AthleteTeamHistory passagem = trajetoriaRepository
                .findByAtletaAndTimeAndCampeonatoAndStatus(
                        atleta,
                        time,
                        campeonato,
                        StatusHistoricoAtleta.ATIVO)
                .orElseGet(() -> trajetoriaRepository.save(
                        AthleteTeamHistory.registrarEntrada(
                                atleta,
                                time,
                                campeonato,
                                dataEntrada)));

        return passagem;
    }

    public void encerrarPassagemAtleta(
            Atleta atleta,
            Time time,
            Campeonato campeonato,
            OffsetDateTime dataSaida) {

        AthleteTeamHistory passagem = trajetoriaRepository
                .findByAtletaAndTimeAndCampeonatoAndStatus(
                        atleta,
                        time,
                        campeonato,
                        StatusHistoricoAtleta.ATIVO)
                .orElseThrow(() -> historicoNaoEncontrado(
                        "Nenhuma passagem ativa encontrada para o atleta."));

        passagem.encerrarVinculo(dataSaida);

        trajetoriaRepository.save(passagem);
    }

    public AthleteTeamHistory registrarPassagemAtleta(
            AtletaElenco entrada) {

        Inscricao inscricao = entrada.getInscricao();

        OffsetDateTime dataEntrada = entrada.getCriadoEm();

        if (dataEntrada == null) {
            dataEntrada = OffsetDateTime.now(clock);
        }

        return registrarPassagemAtleta(
                entrada.getAtleta(),
                inscricao.getTime(),
                inscricao.getCampeonato(),
                dataEntrada);
    }

    public void encerrarPassagemAtleta(AtletaElenco entrada) {

        Inscricao inscricao = entrada.getInscricao();

        registrarPassagemAtleta(entrada);

        encerrarPassagemAtleta(
                entrada.getAtleta(),
                inscricao.getTime(),
                inscricao.getCampeonato(),
                OffsetDateTime.now(clock));
    }

    @Transactional(readOnly = true)
    public List<TeamChampionshipHistory> consultarHistoricoTime(
            UUID teamId) {

        if (!timeRepository.existsById(teamId)) {
            throw historicoNaoEncontrado("Time não encontrado.");
        }

        return historicoTimeRepository
                .findByTeamIdOrderByRecordedAtDesc(teamId);
    }

    @Transactional(readOnly = true)
    public List<AthleteTeamHistory> consultarHistoricoAtleta(
            UUID athleteId) {

        if (!atletaRepository.existsById(athleteId)) {
            throw historicoNaoEncontrado("Atleta não encontrado.");
        }

        return trajetoriaRepository
                .findByAthleteIdOrderByJoinedAtDesc(athleteId);
    }

    private RegraNegocioException historicoNaoEncontrado(
            String mensagem) {

        return new RegraNegocioException(
                HttpStatus.NOT_FOUND,
                "HISTORICO_NAO_ENCONTRADO",
                mensagem);
    }

    private RegraNegocioException transicaoInvalida(
            String mensagem) {

        return new RegraNegocioException(
                HttpStatus.CONFLICT,
                "TRANSICAO_INVALIDA",
                mensagem);
    }
}