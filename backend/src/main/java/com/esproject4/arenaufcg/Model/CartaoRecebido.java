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

// Cartão de um atleta numa partida (T15). Guarda o campeonato para contar os amarelos acumulados.
// Chega pela súmula (T09) através da RegistroCartoes.
@Entity
@Table(name = "cards", indexes = @Index(name = "ix_cards_championship_athlete_type",
        columnList = "championship_id, athlete_id, type"))
public class CartaoRecebido {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "match_id", nullable = false, updatable = false)
    private UUID partidaId;

    @Column(name = "championship_id", nullable = false, updatable = false)
    private UUID campeonatoId;

    @Column(name = "athlete_id", nullable = false, updatable = false)
    private UUID atletaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 10, updatable = false, columnDefinition = "VARCHAR(10)")
    private TipoCartao tipo;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    protected CartaoRecebido() {}

    public CartaoRecebido(Partida partida, UUID atletaId, TipoCartao tipo) {
        if (partida == null || atletaId == null || tipo == null) {
            throw new RegraNegocioException(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS",
                    "Partida, atleta e tipo do cartão são obrigatórios.");
        }
        this.partidaId = partida.getId();
        this.campeonatoId = partida.getCampeonato().getId();
        this.atletaId = atletaId;
        this.tipo = tipo;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPartidaId() {
        return partidaId;
    }

    public UUID getCampeonatoId() {
        return campeonatoId;
    }

    public UUID getAtletaId() {
        return atletaId;
    }

    public TipoCartao getTipo() {
        return tipo;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }
}
