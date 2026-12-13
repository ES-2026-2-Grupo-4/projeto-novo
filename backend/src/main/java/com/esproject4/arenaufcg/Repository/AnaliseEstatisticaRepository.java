package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusPartida;
import com.esproject4.arenaufcg.Model.EstatisticaTimePartida;
import com.esproject4.arenaufcg.Model.EstatisticaAtletaPartida;
import com.esproject4.arenaufcg.Model.Escalacao;

public interface AnaliseEstatisticaRepository
        extends Repository<Partida, UUID> {

    @Query("""
        SELECT e FROM EstatisticaTimePartida e
        WHERE e.timeId = :timeId
        AND EXISTS (
            SELECT p.id FROM Partida p
            WHERE p.id = e.partidaId
            AND p.campeonato.id = :campeonatoId
            AND p.status = :status
        )
        """)
    List<EstatisticaTimePartida> buscarEstatisticasTime(
            @Param("campeonatoId") UUID campeonatoId,
            @Param("timeId") UUID timeId,
            @Param("status") StatusPartida status);

    @Query("""
        SELECT e FROM EstatisticaAtletaPartida e
        WHERE e.atletaId = :atletaId
        AND EXISTS (
            SELECT p.id FROM Partida p
            WHERE p.id = e.partidaId
            AND p.campeonato.id = :campeonatoId
            AND p.status = :status
        )
        """)
    List<EstatisticaAtletaPartida> buscarEstatisticasAtleta(
            @Param("campeonatoId") UUID campeonatoId,
            @Param("atletaId") UUID atletaId,
            @Param("status") StatusPartida status);

    @Query("""
        SELECT p FROM Partida p
        WHERE p.campeonato.id = :campeonatoId
        AND p.status = :status
        AND (p.mandante.id = :timeId OR p.visitante.id = :timeId)
        """)
    List<Partida> buscarPartidasTime(
            @Param("campeonatoId") UUID campeonatoId,
            @Param("timeId") UUID timeId,
            @Param("status") StatusPartida status);

    @Query("""
        SELECT DISTINCT e FROM Escalacao e
        JOIN e.atletas a
        WHERE e.partida.campeonato.id = :campeonatoId
        AND e.partida.status = :status
        AND a.atletaId = :atletaId
        """)
    List<Escalacao> buscarEscalacoesAtleta(
            @Param("campeonatoId") UUID campeonatoId,
            @Param("atletaId") UUID atletaId,
            @Param("status") StatusPartida status);
}