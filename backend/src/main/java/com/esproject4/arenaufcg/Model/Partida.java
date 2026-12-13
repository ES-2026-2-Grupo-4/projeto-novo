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

// Partida: criada na T08 e estendida na T07 (fase, rodada, grupo, chave, vencedor).
// NÃO renomear: getMandante, getVisitante, getDataHora, getStatus, getArbitroId,
// participa, definirLocal, definirArbitro e jaComecou (usados pela T08).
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

    // T07: opcional. As partidas nascem sem data e o organizador agenda depois.
    @Column(name = "scheduled_at")
    private OffsetDateTime dataHora;

    @Column(name = "venue_id")
    private UUID localId;

    // Árbitro da partida (usuário com perfil ARBITRO). Fica nulo até ser designado.
    @Column(name = "referee_id")
    private UUID arbitroId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusPartida status;

    // ---------- T07 ----------

    @Enumerated(EnumType.STRING)
    @Column(name = "phase", length = 20)
    private FasePartida fase;

    @Column(name = "round")
    private Integer rodada;

    // "A", "B"... só na fase de grupos.
    @Column(name = "group_name", length = 5)
    private String grupo;

    // Posição do confronto na chave (1, 2, 3...), só no mata-mata.
    @Column(name = "bracket_position")
    private Integer posicaoNaChave;

    // Preenchido pela T09 quando a súmula é validada. Nulo = sem resultado ou empate.
    @Column(name = "winner_id")
    private UUID vencedorId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    protected Partida() {
    }

    // Construtor da T08 (partida já com data). Continua valendo.
    public Partida(Campeonato campeonato, Time mandante, Time visitante,
                   OffsetDateTime dataHora, UUID localId) {
        this(campeonato, mandante, visitante);
        if (dataHora == null) {
            throw dadosInvalidos("A data/hora é obrigatória neste construtor.");
        }
        this.dataHora = dataHora;
        this.localId = localId;
    }

    // Construtor da T07: usado na geração das partidas. Nasce AGENDADA e sem data.
    public Partida(Campeonato campeonato, Time mandante, Time visitante,
                   FasePartida fase, int rodada, String grupo, Integer posicaoNaChave) {
        this(campeonato, mandante, visitante);
        if (fase == null || rodada < 1) {
            throw dadosInvalidos("Fase e rodada (a partir de 1) são obrigatórias.");
        }
        this.fase = fase;
        this.rodada = rodada;
        this.grupo = grupo;
        this.posicaoNaChave = posicaoNaChave;
    }

    private Partida(Campeonato campeonato, Time mandante, Time visitante) {
        if (campeonato == null || mandante == null || visitante == null) {
            throw dadosInvalidos("Campeonato, mandante e visitante são obrigatórios.");
        }
        if (mandante == visitante
                || (mandante.getId() != null && mandante.getId().equals(visitante.getId()))) {
            throw dadosInvalidos("Mandante e visitante precisam ser times diferentes.");
        }
        this.campeonato = campeonato;
        this.mandante = mandante;
        this.visitante = visitante;
        this.status = StatusPartida.AGENDADA;
    }

    // Define o local de mando desta partida (HU-16, T08).
    public void definirLocal(UUID localId) {
        if (localId == null) {
            throw dadosInvalidos("O local é obrigatório.");
        }
        exigirAgendada("O local só pode ser definido enquanto a partida está agendada.");
        this.localId = localId;
    }

    // Guarda o árbitro. As regras da designação ficam no service (t07/agenda).
    public void definirArbitro(UUID arbitroId) {
        exigirAgendada("O árbitro só pode ser definido enquanto a partida está agendada.");
        this.arbitroId = arbitroId;
    }

    // t07/agenda (Camila): apagar o throw e escrever a regra.
    // Só com a partida AGENDADA (409 PARTIDA_NAO_EDITAVEL); a data precisa estar entre
    // dataInicio e dataFim do campeonato (422 DATA_FORA_DO_CAMPEONATO); nula = 400 DADOS_INVALIDOS.
    
    public void agendar(OffsetDateTime dataHora) {
        if (dataHora == null) {
            throw dadosInvalidos("A data/hora é obrigatória.");
        }

        exigirAgendada("Só é possível agendar uma partida que ainda está agendada.");

        if (dataHora.toLocalDate().isBefore(campeonato.getDataInicio())
                || dataHora.toLocalDate().isAfter(campeonato.getDataFim())) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "DATA_FORA_DO_CAMPEONATO",
                    "A data da partida precisa estar dentro do período do campeonato."
            );
        }

        this.dataHora = dataHora;
    }

    // Chamado pela T09 quando a súmula é validada.
    // vencedorId nulo = empate, permitido só em PONTOS_CORRIDOS e GRUPOS.
    public void finalizar(UUID vencedorId) {
        if (status == StatusPartida.FINALIZADA || status == StatusPartida.CANCELADA) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "PARTIDA_NAO_EDITAVEL",
                    "A partida já foi finalizada ou cancelada.");
        }
        if (vencedorId == null && ehMataMata()) {
            throw dadosInvalidos("Partida de mata-mata não termina empatada: informe o vencedor.");
        }
        if (vencedorId != null && !participa(vencedorId)) {
            throw dadosInvalidos("O vencedor precisa ser o mandante ou o visitante.");
        }
        this.vencedorId = vencedorId;
        this.status = StatusPartida.FINALIZADA;
    }

    // O outro time, quando há vencedor. Nulo se não há resultado ou foi empate.
    public UUID getPerdedorId() {
        if (vencedorId == null) {
            return null;
        }
        return ehMandante(vencedorId) ? visitante.getId() : mandante.getId();
    }

    public boolean ehMataMata() {
        return fase == FasePartida.MATA_MATA || fase == FasePartida.FINAL
                || fase == FasePartida.TERCEIRO_LUGAR;
    }

    // true a partir do horário da partida ou se ela já saiu de AGENDADA.
    // Partida sem data ainda não começou. É quando as escalações fecham (T08).
    public boolean jaComecou(OffsetDateTime agora) {
        if (status != StatusPartida.AGENDADA) {
            return true;
        }
        return dataHora != null && !agora.isBefore(dataHora);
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

    public FasePartida getFase() {
        return fase;
    }

    public Integer getRodada() {
        return rodada;
    }

    public String getGrupo() {
        return grupo;
    }

    public Integer getPosicaoNaChave() {
        return posicaoNaChave;
    }

    public UUID getVencedorId() {
        return vencedorId;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
