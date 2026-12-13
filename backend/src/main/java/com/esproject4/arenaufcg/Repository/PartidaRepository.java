package com.esproject4.arenaufcg.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.FasePartida;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusPartida;

public interface PartidaRepository extends JpaRepository<Partida, UUID> {

    // T07: o campeonato já tem partidas geradas?
    boolean existsByCampeonatoId(UUID campeonatoId);

    // Tabela completa, na ordem de rodada e de posição na chave.
    List<Partida> findByCampeonatoIdOrderByRodadaAscPosicaoNaChaveAsc(UUID campeonatoId);

    List<Partida> findByCampeonatoIdAndFase(UUID campeonatoId, FasePartida fase);

    List<Partida> findByCampeonatoIdAndFaseAndRodada(UUID campeonatoId, FasePartida fase, int rodada);

    // Partidas de um grupo (classificação temporária e consulta dos grupos).
    List<Partida> findByCampeonatoIdAndGrupo(UUID campeonatoId, String grupo);

    List<Partida> findByArbitroIdOrderByDataHoraAsc(UUID arbitroId);

    List<Partida> findByMandanteIdInOrVisitanteIdInOrderByDataHoraAsc(
            List<UUID> mandanteIds, List<UUID> visitanteIds);

    @Query("""
            select count(p) from Partida p
            where p.campeonato.id = :campeonatoId
              and (p.mandante.id = :timeId or p.visitante.id = :timeId)
              and p.dataHora > :de
              and p.dataHora < :ate
              and p.status <> :cancelada
            """)
    long contarDoTimeEntre(@Param("campeonatoId") UUID campeonatoId,
            @Param("timeId") UUID timeId,
            @Param("de") OffsetDateTime de,
            @Param("ate") OffsetDateTime ate,
            @Param("cancelada") StatusPartida cancelada);

    default long contarDisputadasDoTimeEntre(UUID campeonatoId, UUID timeId, OffsetDateTime de, OffsetDateTime ate) {
        return contarDoTimeEntre(campeonatoId, timeId, de, ate, StatusPartida.CANCELADA);
    }
}