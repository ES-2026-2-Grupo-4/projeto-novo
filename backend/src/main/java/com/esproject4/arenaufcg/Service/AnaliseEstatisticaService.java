package com.esproject4.arenaufcg.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.AnaliseEstatisticaTimeDTO;
import com.esproject4.arenaufcg.DTO.AnaliseEstatisticaAtletaDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.DTO.ComparativoCampeonatosResponseDTO;
import com.esproject4.arenaufcg.DTO.ComparativoCampeonatosResponseDTO.DesempenhoCampeonatoDTO;

import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.AtletaEscalado;
import com.esproject4.arenaufcg.Model.Escalacao;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Sumula;
import com.esproject4.arenaufcg.Model.StatusPartida;
import com.esproject4.arenaufcg.Model.ClassificacaoTime;
import com.esproject4.arenaufcg.Model.EstatisticaTimePartida;
import com.esproject4.arenaufcg.Model.EstatisticaAtletaPartida;
import com.esproject4.arenaufcg.Model.RegraPontuacaoModalidade;
import com.esproject4.arenaufcg.Model.AnaliseEstatisticaModalidade;
import com.esproject4.arenaufcg.Model.AnaliseEstatisticaModalidade.DadosTime;
import com.esproject4.arenaufcg.Model.AnaliseEstatisticaModalidade.DadosAtleta;
import com.esproject4.arenaufcg.Model.AnaliseFutebolFutsal;
import com.esproject4.arenaufcg.Model.AnaliseVolei;
import com.esproject4.arenaufcg.Model.AnaliseBasquete;


import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.AnaliseEstatisticaRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SumulaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnaliseEstatisticaService {

    private final CampeonatoRepository campeonatoRepository;
    private final AnaliseEstatisticaRepository analiseEstatisticaRepository;
    private final TimeRepository timeRepository;
    private final AtletaRepository atletaRepository;
    private final PartidaRepository partidaRepository;
    private final SumulaRepository sumulaRepository;
    private final ClassificacaoService classificacaoService;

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

        List<Partida> partidas =
                analiseEstatisticaRepository.buscarPartidasTime(
                        campeonatoId,
                        timeId,
                        StatusPartida.FINALIZADA);

        List<EstatisticaTimePartida> estatisticas =
                analiseEstatisticaRepository.buscarEstatisticasTime(
                        campeonatoId,
                        timeId,
                        StatusPartida.FINALIZADA);

        if (partidas.isEmpty()
                || estatisticas.size() != partidas.size()) {
            throw dadosInsuficientes();
        }

        ClassificacaoTime classificacao =
                consolidarCampanhaTime(campeonato, timeId, partidas);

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

    public AnaliseEstatisticaAtletaDTO gerarAnaliseAtletaNoCampeonato(
            UUID campeonatoId, UUID atletaId) {

        Campeonato campeonato = buscarCampeonato(campeonatoId);

        Atleta atleta = atletaRepository.findById(atletaId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "NAO_ENCONTRADO",
                        "Atleta não encontrado."));

        List<EstatisticaAtletaPartida> estatisticas =
                analiseEstatisticaRepository.buscarEstatisticasAtleta(
                        campeonatoId,
                        atletaId,
                        StatusPartida.FINALIZADA);

        List<Escalacao> escalacoes =
                analiseEstatisticaRepository.buscarEscalacoesAtleta(
                        campeonatoId,
                        atletaId,
                        StatusPartida.FINALIZADA);

        Map<UUID, UUID> timesPorPartida =
                identificarParticipacoes(
                        atletaId, estatisticas, escalacoes);

        if (timesPorPartida.isEmpty()) {
            throw dadosInsuficientes();
        }

        DadosAtleta dados = consolidarDadosAtleta(
                estatisticas, timesPorPartida);

        AnaliseEstatisticaModalidade estrategia =
                selecionarEstrategia(campeonato.getModalidade());

        Map<String, Number> metricas =
                estrategia.analisarAtleta(dados);

        return new AnaliseEstatisticaAtletaDTO(
                campeonato.getId(),
                campeonato.getNome(),
                atleta.getId(),
                atleta.getNome(),
                campeonato.getModalidade(),
                dados.jogos(),
                metricas);
    }

    private ClassificacaoTime consolidarCampanhaTime(
            Campeonato campeonato,
            UUID timeId,
            List<Partida> partidas) {

        ClassificacaoTime campanha = ClassificacaoTime.nova(
                campeonato.getId(), timeId, null);

        RegraPontuacaoModalidade regra =
                classificacaoService.selecionarRegra(
                        campeonato.getModalidade());

        for (Partida partida : partidas) {

            Sumula sumula = buscarSumulaEncerrada(partida);

            campanha.aplicarResultado(
                    sumula.placarDo(timeId),
                    sumula.placarContra(timeId),
                    regra);
        }

        return campanha;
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

    private Map<UUID, UUID> identificarParticipacoes(
            UUID atletaId,
            List<EstatisticaAtletaPartida> estatisticas,
            List<Escalacao> escalacoes) {

        Map<UUID, UUID> timesPorPartida = new HashMap<>();

        for (Escalacao escalacao : escalacoes) {

            boolean titular = escalacao.buscarAtleta(atletaId)
                    .map(AtletaEscalado::isTitular)
                    .orElse(false);

            if (titular) {
                timesPorPartida.put(
                        escalacao.getPartida().getId(),
                        escalacao.getTime().getId());
            }
        }

        for (EstatisticaAtletaPartida estatistica : estatisticas) {
            timesPorPartida.put(
                    estatistica.getPartidaId(),
                    estatistica.getTimeId());
        }

        return timesPorPartida;
    }

    private DadosAtleta consolidarDadosAtleta(
            List<EstatisticaAtletaPartida> estatisticas,
            Map<UUID, UUID> timesPorPartida) {

        int golsOuPontos = 0;
        int assistencias = 0;
        int bloqueios = 0;
        int defesas = 0;
        int cartoesAmarelos = 0;
        int cartoesVermelhos = 0;

        int vitoriasTime = 0;
        int placarProTime = 0;
        int placarContraTime = 0;

        for (EstatisticaAtletaPartida estatistica : estatisticas) {

            golsOuPontos += estatistica.getGolsOuPontos();
            assistencias += estatistica.getAssistencias();
            bloqueios += estatistica.getBloqueios();
            defesas += estatistica.getDefesas();
            cartoesAmarelos += estatistica.getCartoesAmarelos();
            cartoesVermelhos += estatistica.getCartoesVermelhos();
        }

        List<Partida> partidas = partidaRepository.findAllById(
                timesPorPartida.keySet());

        if (partidas.size() != timesPorPartida.size()) {
            throw dadosInsuficientes();
        }

        for (Partida partida : partidas) {

            UUID timeId = timesPorPartida.get(partida.getId());

            Sumula sumula = buscarSumulaEncerrada(partida);

            int placarPro = sumula.placarDo(timeId);
            int placarContra = sumula.placarContra(timeId);

            placarProTime += placarPro;
            placarContraTime += placarContra;

            if (placarPro > placarContra) {
                vitoriasTime++;
            }
        }

        return new DadosAtleta(
                partidas.size(),
                golsOuPontos,
                assistencias,
                bloqueios,
                defesas,
                cartoesAmarelos,
                cartoesVermelhos,
                vitoriasTime,
                placarProTime,
                placarContraTime);
    }

    private Sumula buscarSumulaEncerrada(Partida partida) {

        Sumula sumula = sumulaRepository
                .findByPartidaId(partida.getId())
                .filter(Sumula::estaEncerrada)
                .orElseThrow(this::dadosInsuficientes);

        sumula.vincularPartida(
                partida.getMandante().getId(),
                partida.getVisitante().getId());

        return sumula;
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

    public ComparativoCampeonatosResponseDTO compararDesempenhoEntreCampeonatos(
        String targetType,
        UUID targetId,
        List<UUID> championshipIds) {

        if (targetType == null || targetId == null) {
                throw new RegraNegocioException(
                        HttpStatus.BAD_REQUEST,
                        "DADOS_INVALIDOS",
                        "Informe o tipo e o identificador do alvo.");
        }

        String tipo = targetType.trim().toUpperCase(Locale.ROOT);

        if (!tipo.equals("TEAM") && !tipo.equals("ATHLETE")) {
                throw new RegraNegocioException(
                        HttpStatus.BAD_REQUEST,
                        "DADOS_INVALIDOS",
                        "O tipo deve ser TEAM ou ATHLETE.");
        }

        List<Campeonato> campeonatos =
                validarCampeonatosComparacao(championshipIds);

        List<DesempenhoCampeonatoDTO> desempenhos = new ArrayList<>();

        String nome = null;
        Modalidade modalidade = campeonatos.get(0).getModalidade();

        for (Campeonato campeonato : campeonatos) {

                if (tipo.equals("TEAM")) {

                AnaliseEstatisticaTimeDTO analise =
                        gerarAnaliseTimeNoCampeonato(
                                campeonato.getId(), targetId);

                nome = analise.timeNome();

                desempenhos.add(new DesempenhoCampeonatoDTO(
                        analise.campeonatoId(),
                        analise.campeonatoNome(),
                        analise.jogos(),
                        analise.metricas()));

                } else {

                AnaliseEstatisticaAtletaDTO analise =
                        gerarAnaliseAtletaNoCampeonato(
                                campeonato.getId(), targetId);

                nome = analise.atletaNome();

                desempenhos.add(new DesempenhoCampeonatoDTO(
                        analise.campeonatoId(),
                        analise.campeonatoNome(),
                        analise.jogos(),
                        analise.metricas()));
                }
        }

        return new ComparativoCampeonatosResponseDTO(tipo, targetId,
                nome,
                modalidade,
                desempenhos);
        }
}