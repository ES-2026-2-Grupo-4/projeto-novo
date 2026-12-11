package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.esproject4.arenaufcg.Model.StatusSumula;
import com.esproject4.arenaufcg.Model.Sumula;

public interface SumulaRepository extends JpaRepository<Sumula, UUID> {

    Optional<Sumula> findByPartidaId(UUID partidaId);

    List<Sumula> findByCampeonatoIdAndStatus(
            UUID campeonatoId,
            StatusSumula status);
}