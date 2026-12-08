package com.esproject4.arenaufcg.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.ChaveamentoResponseDTO;
import com.esproject4.arenaufcg.DTO.ChaveamentoResponseDTO.ConfrontoDTO;
import com.esproject4.arenaufcg.DTO.ChaveamentoResponseDTO.RodadaDTO;
import com.esproject4.arenaufcg.DTO.PartidaResponseDTO;
import com.esproject4.arenaufcg.DTO.PartidaResponseDTO.TimeResumo;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.FasePartida;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Sorteio;
import com.esproject4.arenaufcg.Model.TipoSorteio;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SorteioRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

// T07 (João Victor): monta a chave completa do mata-mata, com as rodadas futuras "a definir".
@Service
@Transactional(readOnly = true)
public class ConsultaChaveamentoService {

    private final CampeonatoRepository campeonatoRepository;
    private final PartidaRepository partidaRepository;
    private final SorteioRepository sorteioRepository;
    private final TimeRepository timeRepository;

    public ConsultaChaveamentoService(CampeonatoRepository campeonatoRepository,
                                      PartidaRepository partidaRepository,
                                      SorteioRepository sorteioRepository,
                                      TimeRepository timeRepository) {
        this.campeonatoRepository = campeonatoRepository;
        this.partidaRepository = partidaRepository;
        this.sorteioRepository = sorteioRepository;
        this.timeRepository = timeRepository;
    }

    public ChaveamentoResponseDTO montar(UUID campeonatoId) {
        if (!campeonatoRepository.existsById(campeonatoId)) {
            throw new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Campeonato não encontrado.");
        }

        // Sem chaveamento salvo (pontos corridos, ou grupos ainda em andamento): lista vazia.
        List<UUID> chave = sorteioRepository.findByCampeonatoIdAndTipo(campeonatoId, TipoSorteio.CHAVEAMENTO)
                .stream().findFirst().map(Sorteio::getOrdem).orElse(null);
        if (chave == null) {
            return new ChaveamentoResponseDTO(campeonatoId, List.of());
        }

        // Partidas por rodada e posição; o 3º lugar fica separado.
        Map<Integer, Map<Integer, Partida>> porRodada = new HashMap<>();
        Partida terceiroLugar = null;
        for (Partida p : partidaRepository.findByCampeonatoIdOrderByRodadaAscPosicaoNaChaveAsc(campeonatoId)) {
            if (!p.ehMataMata()) {
                continue;
            }
            if (p.getFase() == FasePartida.TERCEIRO_LUGAR) {
                terceiroLugar = p;
            } else {
                porRodada.computeIfAbsent(p.getRodada(), r -> new HashMap<>()).put(p.getPosicaoNaChave(), p);
            }
        }

        int tamanho = chave.size();
        int totalDeRodadas = Integer.numberOfTrailingZeros(tamanho); // log2 (tamanho é potência de 2)
        List<RodadaDTO> rodadas = new ArrayList<>();

        for (int rodada = 1; rodada <= totalDeRodadas; rodada++) {
            int posicoes = tamanho >> rodada;
            Map<Integer, Partida> daRodada = porRodada.getOrDefault(rodada, Map.of());
            List<ConfrontoDTO> confrontos = new ArrayList<>();

            for (int posicao = 1; posicao <= posicoes; posicao++) {
                Partida partida = daRodada.get(posicao);
                UUID folga = rodada == 1 ? idDaFolga(chave, posicao) : null;
                if (partida != null) {
                    confrontos.add(ConfrontoDTO.comPartida(posicao, PartidaResponseDTO.de(partida)));
                } else if (folga != null) {
                    confrontos.add(ConfrontoDTO.comFolga(posicao, TimeResumo.de(buscarTime(folga))));
                } else {
                    confrontos.add(ConfrontoDTO.aDefinir(posicao));
                }
            }
            rodadas.add(new RodadaDTO(rodada, ChaveamentoResponseDTO.nomeDaRodada(posicoes), confrontos));
        }

        // Disputa de 3º lugar: mesma rodada da final, posição 2. Não existe com 2 times
        // nem com 3 times (a semifinal tem folga e só há um perdedor).
        boolean temTerceiroLugar = terceiroLugar != null
                || tamanho > 4
                || (tamanho == 4 && chave.stream().noneMatch(Objects::isNull));
        if (temTerceiroLugar) {
            ConfrontoDTO confronto = terceiroLugar != null
                    ? ConfrontoDTO.comPartida(2, PartidaResponseDTO.de(terceiroLugar))
                    : ConfrontoDTO.aDefinir(2);
            rodadas.add(new RodadaDTO(totalDeRodadas, "3º lugar", List.of(confronto)));
        }

        return new ChaveamentoResponseDTO(campeonatoId, List.copyOf(rodadas));
    }

    // Id do time que tem folga na posição (rodada 1), ou null se as duas vagas têm time.
    private UUID idDaFolga(List<UUID> chave, int posicao) {
        UUID a = chave.get(2 * (posicao - 1));
        UUID b = chave.get(2 * (posicao - 1) + 1);
        if (a != null && b == null) {
            return a;
        }
        if (a == null && b != null) {
            return b;
        }
        return null;
    }

    private com.esproject4.arenaufcg.Model.Time buscarTime(UUID timeId) {
        return timeRepository.findById(timeId)
                .orElseThrow(() -> new IllegalStateException("Time da chave não encontrado: " + timeId));
    }
}