package com.esproject4.arenaufcg.Service;

import java.time.OffsetDateTime;
import java.util.List;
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

import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;
import com.esproject4.arenaufcg.Repository.HistoricoTimeCampeonatoRepository;
import com.esproject4.arenaufcg.Repository.TrajetoriaAtletaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class HistoricoService {

    private final HistoricoTimeCampeonatoRepository historicoTimeRepository;
    private final TrajetoriaAtletaRepository trajetoriaRepository;
    private final TimeRepository timeRepository;
    private final AtletaRepository atletaRepository;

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
}