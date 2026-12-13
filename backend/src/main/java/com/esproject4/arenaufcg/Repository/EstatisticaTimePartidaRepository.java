package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.esproject4.arenaufcg.Model.EstatisticaTimePartida;

public interface EstatisticaTimePartidaRepository
        extends JpaRepository<EstatisticaTimePartida, UUID> {

    List<EstatisticaTimePartida> findByPartidaId(UUID partidaId);

    Optional<EstatisticaTimePartida> findByPartidaIdAndTimeId(
            UUID partidaId,
            UUID timeId);
}