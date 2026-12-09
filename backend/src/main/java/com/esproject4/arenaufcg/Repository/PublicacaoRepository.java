package com.esproject4.arenaufcg.Repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.esproject4.arenaufcg.Model.Publicacao;
import com.esproject4.arenaufcg.Model.TipoPublicacao;

public interface PublicacaoRepository extends JpaRepository<Publicacao, UUID> {

    Page<Publicacao> findByCampeonatoIdOrderByCreatedAtDesc(
            UUID campeonatoId, Pageable pageable);

    Page<Publicacao> findByCampeonatoIdAndTipoOrderByCreatedAtDesc(
            UUID campeonatoId, TipoPublicacao tipo, Pageable pageable);

    Page<Publicacao> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
