package com.esproject4.arenaufcg.Repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.esproject4.arenaufcg.Model.CartaoRecebido;
import com.esproject4.arenaufcg.Model.TipoCartao;

public interface CartaoRecebidoRepository extends JpaRepository<CartaoRecebido, UUID> {

    long countByCampeonatoIdAndAtletaIdAndTipo(UUID campeonatoId, UUID atletaId, TipoCartao tipo);
}
