package com.esproject4.arenaufcg.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.AnaliseEstatisticaTimeDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;

import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.StatusPartida;
import com.esproject4.arenaufcg.Model.ClassificacaoTime;
import com.esproject4.arenaufcg.Model.EstatisticaTimePartida;
import com.esproject4.arenaufcg.Model.AnaliseEstatisticaModalidade;
import com.esproject4.arenaufcg.Model.AnaliseEstatisticaModalidade.DadosTime;
import com.esproject4.arenaufcg.Model.AnaliseFutebolFutsal;
import com.esproject4.arenaufcg.Model.AnaliseVolei;
import com.esproject4.arenaufcg.Model.AnaliseBasquete;

import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.AnaliseEstatisticaRepository;
import com.esproject4.arenaufcg.Repository.ClassificacaoTimeRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnaliseEstatisticaService {

    private final CampeonatoRepository campeonatoRepository;
    private final AnaliseEstatisticaRepository analiseEstatisticaRepository;
    private final ClassificacaoTimeRepository classificacaoTimeRepository;
    private final TimeRepository timeRepository;

    public List<Campeonato> validarCampeonatosComparacao(
            List<UUID> championshipIds) {

        if (championshipIds == null || championshipIds.size() < 2) {
            throw new RegraNegocioException(
                    HttpStatus.BAD_REQUEST,
                    "DADOS_INVALIDOS",
                    "Informe pelo menos dois campeonatos.");
        }

        if (championshipIds.stream().anyMatch(Objects::isNull)
                || new HashSet<>(championshipIds).size()
                != championshipIds.size()) {

            throw new RegraNegocioException(
                    HttpStatus.BAD_REQUEST,
                    "DADOS_INVALIDOS",
                    "Os campeonatos devem ser distintos e válidos.");
        }

        List<Campeonato> campeonatos = new ArrayList<>();

        for (UUID campeonatoId : championshipIds) {
            campeonatos.add(buscarCampeonato(campeonatoId));
        }

        Modalidade modalidade = campeonatos.get(0).getModalidade();

        for (Campeonato campeonato : campeonatos) {
            if (campeonato.getModalidade() != modalidade) {
                throw new RegraNegocioException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "MODALIDADES_INCOMPATIVEIS_COMPARACAO",
                        "Os campeonatos devem possuir a mesma modalidade.");
            }
        }

        return campeonatos;
    }

    public AnaliseEstatisticaTimeDTO gerarAnaliseTimeNoCampeonato(
            UUID campeonatoId, UUID timeId) {

        Campeonato campeonato = buscarCampeonato(campeonatoId);

        Time time = timeRepository.findById(timeId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "NAO_ENCONTRADO",
                        "Time não encontrado."));

        ClassificacaoTime classificacao = classificacaoTimeRepository
                .findByCampeonatoIdAndTimeId(campeonatoId, timeId)
                .orElseThrow(this::dadosInsuficientes);

        List<EstatisticaTimePartida> estatisticas =
                analiseEstatisticaRepository.buscarEstatisticasTime(
                        campeonatoId,
                        timeId,
                        StatusPartida.FINALIZADA);

        if (classificacao.getJogos() == 0
                || estatisticas.size() != classificacao.getJogos()) {
            throw dadosInsuficientes();
        }

        DadosTime dados = consolidarDadosTime(
                classificacao, estatisticas);

        AnaliseEstatisticaModalidade estrategia =
                selecionarEstrategia(campeonato.getModalidade());

        Map<String, Number> metricas = estrategia.analisarTime(dados);

        return new AnaliseEstatisticaTimeDTO(
                campeonato.getId(),
                campeonato.getNome(),
                time.getId(),
                time.getNome(),
                campeonato.getModalidade(),
                dados.jogos(),
                metricas);
    }

    private DadosTime consolidarDadosTime(
            ClassificacaoTime classificacao,
            List<EstatisticaTimePartida> estatisticas) {

        int pontosMarcados = 0;
        int assistencias = 0;
        int bloqueios = 0;
        int defesas = 0;
        int cartoesAmarelos = 0;
        int cartoesVermelhos = 0;

        for (EstatisticaTimePartida estatistica : estatisticas) {

            pontosMarcados += estatistica.getGolsOuPontos();
            assistencias += estatistica.getAssistencias();
            bloqueios += estatistica.getBloqueios();
            defesas += estatistica.getDefesas();
            cartoesAmarelos += estatistica.getCartoesAmarelos();
            cartoesVermelhos += estatistica.getCartoesVermelhos();
        }

        return new DadosTime(
                classificacao.getJogos(),
                classificacao.getVitorias(),
                classificacao.getPontos(),
                classificacao.getGolsPro(),
                classificacao.getGolsContra(),
                pontosMarcados,
                assistencias,
                bloqueios,
                defesas,
                cartoesAmarelos,
                cartoesVermelhos);
    }

    private AnaliseEstatisticaModalidade selecionarEstrategia(
            Modalidade modalidade) {

        return switch (modalidade) {
            case FUTEBOL, FUTSAL -> new AnaliseFutebolFutsal();
            case VOLEI -> new AnaliseVolei();
            case BASQUETE -> new AnaliseBasquete();
        };
    }

    private Campeonato buscarCampeonato(UUID campeonatoId) {

        return campeonatoRepository
                .findByIdAndAtivoTrue(campeonatoId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "NAO_ENCONTRADO",
                        "Campeonato não encontrado: " + campeonatoId));
    }

    private RegraNegocioException dadosInsuficientes() {

        return new RegraNegocioException(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "DADOS_INSUFICIENTES_ANALISE",
                "Não existem dados suficientes para gerar a análise.");
    }
}