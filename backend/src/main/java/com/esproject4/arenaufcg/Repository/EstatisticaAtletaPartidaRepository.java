package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.esproject4.arenaufcg.Model.EstatisticaAtletaPartida;

public interface EstatisticaAtletaPartidaRepository
        extends JpaRepository<EstatisticaAtletaPartida, UUID> {

    List<EstatisticaAtletaPartida> findByPartidaId(UUID partidaId);

    List<EstatisticaAtletaPartida> findByPartidaIdAndTimeId(
            UUID partidaId,
            UUID timeId);

    Optional<EstatisticaAtletaPartida> findByPartidaIdAndAtletaId(
            UUID partidaId,
            UUID atletaId);
}