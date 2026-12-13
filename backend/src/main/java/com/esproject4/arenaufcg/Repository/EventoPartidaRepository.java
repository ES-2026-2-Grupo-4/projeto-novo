package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.EventoPartida;

public interface EventoPartidaRepository
        extends JpaRepository<EventoPartida, UUID> {

    @Query("""
            SELECT e FROM Sumula s JOIN s.eventos e
            WHERE s.id = :sumulaId
            ORDER BY e.periodo ASC, e.minuto ASC
            """)
    List<EventoPartida> findBySumulaIdOrderByPeriodoAscMinutoAsc(
            @Param("sumulaId") UUID sumulaId);
}