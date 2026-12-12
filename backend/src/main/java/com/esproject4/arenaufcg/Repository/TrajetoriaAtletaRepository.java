package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.AthleteTeamHistory;
import com.esproject4.arenaufcg.Model.StatusHistoricoAtleta;

public interface TrajetoriaAtletaRepository
        extends JpaRepository<AthleteTeamHistory, UUID> {

    @Query("""
            SELECT h FROM AthleteTeamHistory h
            WHERE h.atleta.id = :athleteId
            ORDER BY h.joinedAt DESC
            """)
    List<AthleteTeamHistory> findByAthleteIdOrderByJoinedAtDesc(
            @Param("athleteId") UUID athleteId);

    @Query("""
            SELECT h FROM AthleteTeamHistory h
            WHERE h.time.id = :teamId
            AND h.campeonato.id = :championshipId
            AND h.status = :status
            """)
    List<AthleteTeamHistory> findByTeamIdAndChampionshipIdAndStatus(
            @Param("teamId") UUID teamId,
            @Param("championshipId") UUID championshipId,
            @Param("status") StatusHistoricoAtleta status);

    Optional<AthleteTeamHistory>
            findByAtletaAndTimeAndCampeonatoAndStatus(
                    Atleta atleta,
                    Time time,
                    Campeonato campeonato,
                    StatusHistoricoAtleta status);
}