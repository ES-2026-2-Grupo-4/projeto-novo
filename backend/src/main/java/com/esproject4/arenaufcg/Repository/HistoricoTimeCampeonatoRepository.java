package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.TeamChampionshipHistory;

public interface HistoricoTimeCampeonatoRepository
        extends JpaRepository<TeamChampionshipHistory, UUID> {

    @Query("""
            SELECT h FROM TeamChampionshipHistory h
            WHERE h.time.id = :teamId
            ORDER BY h.recordedAt DESC
            """)
    List<TeamChampionshipHistory> findByTeamIdOrderByRecordedAtDesc(
            @Param("teamId") UUID teamId);

    @Query("""
            SELECT COUNT(h) > 0 FROM TeamChampionshipHistory h
            WHERE h.time.id = :teamId
            AND h.campeonato.id = :championshipId
            """)
    boolean existsByTeamIdAndChampionshipId(
            @Param("teamId") UUID teamId,
            @Param("championshipId") UUID championshipId);

    @Query("""
            SELECT h FROM TeamChampionshipHistory h
            WHERE h.time.id = :teamId
            AND h.campeonato.id = :championshipId
            """)
    Optional<TeamChampionshipHistory> buscarHistorico(
            @Param("teamId") UUID teamId,
            @Param("championshipId") UUID championshipId);
}