package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.esproject4.arenaufcg.Model.ClassificacaoTime;

public interface ClassificacaoTimeRepository
        extends JpaRepository<ClassificacaoTime, UUID> {

    List<ClassificacaoTime> findByCampeonatoId(UUID campeonatoId);

    List<ClassificacaoTime> findByCampeonatoIdAndGrupo(
            UUID campeonatoId,
            String grupo);

    Optional<ClassificacaoTime> findByCampeonatoIdAndTimeId(
            UUID campeonatoId,
            UUID timeId);
}