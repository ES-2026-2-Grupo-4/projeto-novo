package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// Um usuário seguindo um time, um campeonato ou um atleta (UC11, RF-06 a RF-08).
// target_id não tem FK porque aponta para três tabelas: o SeguimentoService confere o alvo antes de salvar.
// Deixar de seguir apaga o registro: seguir é preferência do usuário, não histórico.
@Entity
@Table(name = "follows",
        uniqueConstraints = @UniqueConstraint(name = "uk_follows_user_target",
                columnNames = {"user_id", "target_type", "target_id"}),
        indexes = @Index(name = "idx_follows_target", columnList = "target_type, target_id"))
public class Seguimento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 20, updatable = false, columnDefinition = "VARCHAR(20)")
    private TipoSeguimento tipo;

    @Column(name = "target_id", nullable = false, updatable = false)
    private UUID alvoId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime seguidoEm;

    protected Seguimento() {}

    private Seguimento(UUID usuarioId, TipoSeguimento tipo, UUID alvoId) {
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.alvoId = alvoId;
    }

    public static Seguimento de(UUID usuarioId, TipoSeguimento tipo, UUID alvoId) {
        if (usuarioId == null || tipo == null || alvoId == null) {
            throw new RegraNegocioException(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS",
                    "Usuário, tipo e alvo são obrigatórios para seguir.");
        }
        return new Seguimento(usuarioId, tipo, alvoId);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public TipoSeguimento getTipo() {
        return tipo;
    }

    public UUID getAlvoId() {
        return alvoId;
    }

    public OffsetDateTime getSeguidoEm() {
        return seguidoEm;
    }
}
