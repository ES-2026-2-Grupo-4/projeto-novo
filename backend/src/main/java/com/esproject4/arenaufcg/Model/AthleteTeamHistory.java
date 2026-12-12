package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;

@Entity
@Table(name = "athlete_team_history",
        indexes = {
                @Index(name = "idx_ath_team_history_athlete_joined",
                        columnList = "athlete_id, joined_at DESC"),
                @Index(name = "idx_ath_team_history_team_championship",
                        columnList = "team_id, championship_id")
        })
public class AthleteTeamHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "athlete_id", nullable = false, updatable = false)
    private Atleta atleta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "team_id", nullable = false, updatable = false)
    private Time time;

    // Pode ser nulo: a passagem nao esta necessariamente vinculada a um campeonato.
    @ManyToOne
    @JoinColumn(name = "championship_id")
    private Campeonato campeonato;

    @Column(name = "joined_at", nullable = false)
    private OffsetDateTime joinedAt;

    @Column(name = "left_at")
    private OffsetDateTime leftAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false, columnDefinition = "VARCHAR(20)")
    private StatusHistoricoAtleta status;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @ColumnDefault("0")
    @Column(name = "titles_won", nullable = false)
    private int titlesWon;

    protected AthleteTeamHistory() {}

    public AthleteTeamHistory(Atleta atleta, Time time, Campeonato campeonato, OffsetDateTime joinedAt) {
        this.atleta = atleta;
        this.time = time;
        this.campeonato = campeonato;
        this.joinedAt = joinedAt;
        this.status = StatusHistoricoAtleta.ATIVO;
        this.titlesWon = 0;
    }

    // Encerra a passagem do atleta pelo time.
    public void encerrar(OffsetDateTime quando) {
        this.leftAt = quando;
        this.status = StatusHistoricoAtleta.ENCERRADO;
    }

    public void registrarTitulo() {
        this.titlesWon++;
    }

    public UUID getId() { return id; }
    public Atleta getAtleta() { return atleta; }
    public Time getTime() { return time; }
    public Campeonato getCampeonato() { return campeonato; }
    public OffsetDateTime getJoinedAt() { return joinedAt; }
    public OffsetDateTime getLeftAt() { return leftAt; }
    public StatusHistoricoAtleta getStatus() { return status; }
    public int getTitlesWon() { return titlesWon; }
}
