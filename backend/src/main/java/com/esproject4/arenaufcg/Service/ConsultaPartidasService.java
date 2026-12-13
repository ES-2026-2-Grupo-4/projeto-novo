package com.esproject4.arenaufcg.Service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.DTO.GrupoResponseDTO;
import com.esproject4.arenaufcg.DTO.PartidaResponseDTO.TimeResumo;
import com.esproject4.arenaufcg.Model.FasePartida;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Sorteio;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SorteioRepository;

// Consultas públicas da T07: tabela de partidas, uma partida e os sorteios.
@Service
@Transactional(readOnly = true)
public class ConsultaPartidasService {

    private final CampeonatoRepository campeonatoRepository;
    private final PartidaRepository partidaRepository;
    private final SorteioRepository sorteioRepository;

    public ConsultaPartidasService(CampeonatoRepository campeonatoRepository,
            PartidaRepository partidaRepository,
            SorteioRepository sorteioRepository) {
        this.campeonatoRepository = campeonatoRepository;
        this.partidaRepository = partidaRepository;
        this.sorteioRepository = sorteioRepository;
    }

    // rodada e grupo são filtros opcionais (null = todos).
    public List<Partida> listar(UUID campeonatoId, Integer rodada, String grupo) {
        exigirCampeonato(campeonatoId);
        return partidaRepository.findByCampeonatoIdOrderByRodadaAscPosicaoNaChaveAsc(campeonatoId).stream()
                .filter(p -> rodada == null || rodada.equals(p.getRodada()))
                .filter(p -> grupo == null || grupo.equalsIgnoreCase(p.getGrupo()))
                .toList();
    }

    public Partida buscar(UUID partidaId) {
        return partidaRepository.findById(partidaId)
                .orElseThrow(() -> new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO",
                        "Partida não encontrada."));
    }

    public List<Sorteio> sorteios(UUID campeonatoId) {
        exigirCampeonato(campeonatoId);
        return sorteioRepository.findByCampeonatoIdOrderByCriadoEmAsc(campeonatoId);
    }

    public List<GrupoResponseDTO> grupos(UUID campeonatoId) {
        exigirCampeonato(campeonatoId);
        Map<String, Map<UUID, TimeResumo>> grupos = new TreeMap<>();
        for (Partida partida : partidaRepository.findByCampeonatoIdAndFase(campeonatoId, FasePartida.GRUPOS)) {
            var times = grupos.computeIfAbsent(partida.getGrupo(), grupo -> new TreeMap<>());
            for (var time : List.of(partida.getMandante(), partida.getVisitante())) {
                times.putIfAbsent(time.getId(), TimeResumo.de(time));
            }
        }
        return grupos.entrySet().stream()
                .map(g -> new GrupoResponseDTO(g.getKey(), List.copyOf(g.getValue().values())))
                .toList();
    }

    private void exigirCampeonato(UUID campeonatoId) {
        if (!campeonatoRepository.existsById(campeonatoId)) {
            throw new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Campeonato não encontrado.");
        }
    }

    public List<Partida> listarPorArbitro(UUID arbitroId) {
        return partidaRepository.findByArbitroIdOrderByDataHoraAsc(arbitroId);
    }

    public List<Partida> listarPorTimes(List<UUID> timeIds) {
        if (timeIds == null || timeIds.isEmpty()) {
            return List.of();
        }
        return partidaRepository.findByMandanteIdInOrVisitanteIdInOrderByDataHoraAsc(timeIds, timeIds);
    }
}
