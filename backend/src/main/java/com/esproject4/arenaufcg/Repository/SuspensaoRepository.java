package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.Suspensao;

public interface SuspensaoRepository extends JpaRepository<Suspensao, UUID> {

    List<Suspensao> findByCampeonatoIdAndAtivaTrueOrderByCriadoEmDesc(UUID campeonatoId);

    // Suspensões ativas que atingem o atleta no campeonato: as dele e as do time dele.
    @Query("""
        select s from Suspensao s
        where s.campeonatoId = :campeonatoId
          and s.ativa = true
          and (s.atletaId = :atletaId or s.timeId = :timeId)
        """)
    List<Suspensao> findAtivasDoAtletaOuTime(@Param("campeonatoId") UUID campeonatoId,
                                             @Param("atletaId") UUID atletaId,
                                             @Param("timeId") UUID timeId);
}
