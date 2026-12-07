package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.esproject4.arenaufcg.Model.FasePartida;
import com.esproject4.arenaufcg.Model.Partida;

public interface PartidaRepository extends JpaRepository<Partida, UUID> {

    // T07: o campeonato já tem partidas geradas?
    boolean existsByCampeonatoId(UUID campeonatoId);

    // Tabela completa, na ordem de rodada e de posição na chave.
    List<Partida> findByCampeonatoIdOrderByRodadaAscPosicaoNaChaveAsc(UUID campeonatoId);

    List<Partida> findByCampeonatoIdAndFase(UUID campeonatoId, FasePartida fase);

    List<Partida> findByCampeonatoIdAndFaseAndRodada(UUID campeonatoId, FasePartida fase, int rodada);

    // Partidas de um grupo (classificação temporária e consulta dos grupos).
    List<Partida> findByCampeonatoIdAndGrupo(UUID campeonatoId, String grupo);
}
