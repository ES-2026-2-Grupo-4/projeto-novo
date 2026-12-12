package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.http.HttpStatus;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;

import jakarta.persistence.*;

// Uma linha por par (time, campeonato) - ver a constraint UNIQUE abaixo.
@Entity
@Table(name = "team_championship_history",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_team_championship_history",
                columnNames = {"team_id", "championship_id"}))
public class TeamChampionshipHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "team_id", nullable = false, updatable = false)
    private Time time;

    @ManyToOne(optional = false)
    @JoinColumn(name = "championship_id", nullable = false, updatable = false)
    private Campeonato campeonato;

    @Enumerated(EnumType.STRING)
    @Column(name = "modality", length = 30, nullable = false, columnDefinition = "VARCHAR(30)")
    private Modalidade modalidade;

    // Posicao final na classificacao. Nula enquanto o campeonato nao encerrou.
    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "final_position")
    private Integer finalPosition;

    @ColumnDefault("false")
    @Column(name = "is_champion", nullable = false)
    private boolean champion;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @ColumnDefault("0")
    @Column(name = "matches_played", nullable = false)
    private int matchesPlayed;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @ColumnDefault("0")
    @Column(name = "wins", nullable = false)
    private int wins;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @ColumnDefault("0")
    @Column(name = "draws", nullable = false)
    private int draws;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @ColumnDefault("0")
    @Column(name = "losses", nullable = false)
    private int losses;

    @ColumnDefault("0")
    @Column(name = "scored", nullable = false)
    private int scored;

    @ColumnDefault("0")
    @Column(name = "conceded", nullable = false)
    private int conceded;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @ColumnDefault("0")
    @Column(name = "points", nullable = false)
    private int points;

    @CreationTimestamp
    @Column(name = "recorded_at", nullable = false, updatable = false)
    private OffsetDateTime recordedAt;

    protected TeamChampionshipHistory() {}

    public TeamChampionshipHistory(Time time, Campeonato campeonato,
        Modalidade modalidade, Integer finalPosition,
        boolean champion, int matchesPlayed,
        int wins, int draws, int losses,
        int scored, int conceded, int points) {
            validarDados(time, campeonato, modalidade, finalPosition,
                champion, matchesPlayed, wins, draws, losses,
                scored, conceded, points);

        this.time = time;
        this.campeonato = campeonato;
        this.modalidade = modalidade;
        this.finalPosition = finalPosition;
        this.champion = champion;
        this.matchesPlayed = matchesPlayed;
        this.wins = wins;
        this.draws = draws;
        this.losses = losses;
        this.scored = scored;
        this.conceded = conceded;
        this.points = points;
    }

    public UUID getId() { return id; }
    public Time getTime() { return time; }
    public Campeonato getCampeonato() { return campeonato; }
    public Modalidade getModalidade() { return modalidade; }
    public Integer getFinalPosition() { return finalPosition; }
    public boolean isChampion() { return champion; }
    public int getMatchesPlayed() { return matchesPlayed; }
    public int getWins() { return wins; }
    public int getDraws() { return draws; }
    public int getLosses() { return losses; }
    public int getScored() { return scored; }
    public int getConceded() { return conceded; }
    public int getPoints() { return points; }
    public OffsetDateTime getRecordedAt() { return recordedAt; }

    private void validarDados(Time time, Campeonato campeonato,
        Modalidade modalidade, Integer finalPosition,
        boolean champion, int matchesPlayed,
        int wins, int draws, int losses,
        int scored, int conceded, int points) {

        if (time == null || campeonato == null || modalidade == null) {
            throw dadosInvalidos(
                    "Time, campeonato e modalidade são obrigatórios.");
        }

        if (finalPosition != null && finalPosition < 1) {
            throw dadosInvalidos(
                    "A posição final deve ser maior ou igual a 1.");
        }

        boolean primeiraPosicao =
                finalPosition != null && finalPosition == 1;

        if (champion != primeiraPosicao) {
            throw dadosInvalidos(
                    "A identificação do campeão deve corresponder à primeira posição.");
        }

        if (matchesPlayed < 0 || wins < 0 || draws < 0
                || losses < 0 || scored < 0 || conceded < 0
                || points < 0) {

            throw dadosInvalidos(
                    "Os dados da campanha não podem ser negativos.");
        }
    }

    private RegraNegocioException dadosInvalidos(String mensagem) {
        return new RegraNegocioException(
            HttpStatus.BAD_REQUEST,
            "DADOS_INVALIDOS",
            mensagem);
    }
}
