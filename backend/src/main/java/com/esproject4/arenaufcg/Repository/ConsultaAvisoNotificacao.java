package com.esproject4.arenaufcg.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;

// A T11 fornece a entidade Publicacao. O evento da T13 traz apenas os IDs.
@Repository
@ConditionalOnClass(name = "com.esproject4.arenaufcg.Model.Publicacao")
public class ConsultaAvisoNotificacao {

    private final EntityManager entityManager;

    public ConsultaAvisoNotificacao(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Optional<String> buscarTitulo(UUID publicacaoId, UUID campeonatoId) {
        String titulo = entityManager.createQuery("""
                select p.titulo from Publicacao p
                where p.id = :publicacaoId and p.campeonato.id = :campeonatoId
                  and p.tipo = com.esproject4.arenaufcg.Model.TipoPublicacao.AVISO
                """, String.class)
                .setParameter("publicacaoId", publicacaoId)
                .setParameter("campeonatoId", campeonatoId)
                .getSingleResultOrNull();
        return Optional.ofNullable(titulo);
    }
}
