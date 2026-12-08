package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.esproject4.arenaufcg.Model.Sorteio;
import com.esproject4.arenaufcg.Model.TipoSorteio;

public interface SorteioRepository extends JpaRepository<Sorteio, UUID> {

    List<Sorteio> findByCampeonatoIdAndTipo(UUID campeonatoId, TipoSorteio tipo);

    List<Sorteio> findByCampeonatoIdOrderByCriadoEmAsc(UUID campeonatoId);
}
