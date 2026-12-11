package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Partida: criada na T08. A T07 ESTENDE esta classe (fase, rodada, chaveamento, agendamento)
// sem renomear getMandante, getVisitante, getDataHora, getStatus, getArbitroId,
// participa, definirLocal e definirArbitro.
@Entity
@Table(name = "matches")
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "championship_id", nullable = false, updatable = false)
    private Campeonato campeonato;

    @ManyToOne(optional = false)
    @JoinColumn(name = "home_team_id", nullable = false)
    private Time mandante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "away_team_id", nullable = false)
    private Time visitante;

    @Column(name = "scheduled_at", nullable = false)
    private OffsetDateTime dataHora;

    @Column(name = "venue_id")
    private UUID localId;

    // Árbitro da partida (usuário com perfil ARBITRO). Fica nulo até ser designado (T07).
    @Column(name = "referee_id")
    private UUID arbitroId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusPartida status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    protected Partida() {
    }

    public Partida(Campeonato campeonato, Time mandante, Time visitante,
                   OffsetDateTime dataHora, UUID localId) {
        if (campeonato == null || mandante == null || visitante == null || dataHora == null) {
            throw dadosInvalidos("Campeonato, mandante, visitante e data/hora são obrigatórios.");
        }
        if (mandante == visitante
                || (mandante.getId() != null && mandante.getId().equals(visitante.getId()))) {
            throw dadosInvalidos("Mandante e visitante precisam ser times diferentes.");
        }
        this.campeonato = campeonato;
        this.mandante = mandante;
        this.visitante = visitante;
        this.dataHora = dataHora;
        this.localId = localId;
        this.status = StatusPartida.AGENDADA;
    }

    // Define o local de mando desta partida (HU-16). Só pode mudar enquanto a partida
    // está AGENDADA; depois de começar, encerrar ou cancelar, o local fica congelado.
    // Se o local pertence ao campeonato é o MandoService que confere (Campeonato.getLocais).
    public void definirLocal(UUID localId) {
        if (localId == null) {
            throw dadosInvalidos("O local é obrigatório.");
        }
        exigirAgendada("O local só pode ser definido enquanto a partida está agendada.");
        this.localId = localId;
    }

    // Guarda o árbitro da partida. As regras da designação (só o organizador,
    // usuário com perfil ARBITRO) ficam no service da T07.
    public void definirArbitro(UUID arbitroId) {
        exigirAgendada("O árbitro só pode ser definido enquanto a partida está agendada.");
        this.arbitroId = arbitroId;
    }

    // true a partir do horário da partida ou se ela já saiu de AGENDADA.
    // É o momento em que as escalações fecham e ficam públicas.
    public boolean jaComecou(OffsetDateTime agora) {
        return status != StatusPartida.AGENDADA || !agora.isBefore(dataHora);
    }

    public void finalizar() {
        if (status == StatusPartida.CANCELADA
                || status == StatusPartida.FINALIZADA) {

            throw new RegraNegocioException(
                    HttpStatus.CONFLICT,
                    "PARTIDA_NAO_EDITAVEL",
                    "Esta partida não pode ser finalizada.");
        }

        this.status = StatusPartida.FINALIZADA;
    }

    private void exigirAgendada(String mensagem) {
        if (status != StatusPartida.AGENDADA) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "PARTIDA_NAO_EDITAVEL", mensagem);
        }
    }

    // true se o time é o mandante ou o visitante desta partida.
    public boolean participa(UUID timeId) {
        return ehMandante(timeId) || ehVisitante(timeId);
    }

    public boolean ehMandante(UUID timeId) {
        return timeId != null && timeId.equals(mandante.getId());
    }

    public boolean ehVisitante(UUID timeId) {
        return timeId != null && timeId.equals(visitante.getId());
    }

    private static RegraNegocioException dadosInvalidos(String mensagem) {
        return new RegraNegocioException(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS", mensagem);
    }

    public UUID getId() {
        return id;
    }

    public Campeonato getCampeonato() {
        return campeonato;
    }

    public Time getMandante() {
        return mandante;
    }

    public Time getVisitante() {
        return visitante;
    }

    public OffsetDateTime getDataHora() {
        return dataHora;
    }

    public UUID getLocalId() {
        return localId;
    }

    public UUID getArbitroId() {
        return arbitroId;
    }

    public StatusPartida getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
