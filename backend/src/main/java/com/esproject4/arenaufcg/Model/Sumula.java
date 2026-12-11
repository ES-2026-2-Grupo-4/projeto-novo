package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.ValidacaoDominio;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "scoresheets")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Sumula {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "match_id", nullable = false, unique = true, updatable = false)
    private UUID partidaId;

    @Column(name = "championship_id", nullable = false, updatable = false)
    private UUID campeonatoId;

    @Column(name = "referee_id", nullable = false, updatable = false)
    private UUID arbitroId;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "home_score", nullable = false)
    private Integer placarCasa = 0;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "away_score", nullable = false)
    private Integer placarVisitante = 0;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "partials")
    private List<Parcial> parciais = new ArrayList<>();

    @Column(name = "notes", columnDefinition = "text")
    private String observacoes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusSumula status = StatusSumula.RASCUNHO;

    @Version
    @Column(name = "version", nullable = false)
    private Long versao;

    @Column(name = "closed_at")
    private OffsetDateTime encerradaEm;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime criadaEm;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime atualizadaEm;

    // Os eventos pertencem à súmula: salvar/remover a súmula salva/remove os eventos
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "scoresheet_id", nullable = false, updatable = false)
    @OrderBy("periodo ASC, minuto ASC")
    @Getter(AccessLevel.NONE)
    private List<EventoPartida> eventos = new ArrayList<>();

    // Contexto da partida, preenchido pelo service (a tabela só guarda match_id)
    @Transient
    private UUID timeCasaId;

    @Transient
    private UUID timeVisitanteId;

    @PrePersist
    void aoCriar() {
        criadaEm = OffsetDateTime.now();
        atualizadaEm = criadaEm;
    }

    @PreUpdate
    void aoAtualizar() {
        atualizadaEm = OffsetDateTime.now();
    }

    public static Sumula abrir(UUID partidaId, UUID campeonatoId, UUID arbitroId) {
        ValidacaoDominio.exigir(partidaId != null, "A partida é obrigatória");
        ValidacaoDominio.exigir(campeonatoId != null, "O campeonato é obrigatório");
        ValidacaoDominio.exigir(arbitroId != null, "O árbitro é obrigatório");

        var s = new Sumula();
        s.partidaId = partidaId;
        s.campeonatoId = campeonatoId;
        s.arbitroId = arbitroId;
        return s;
    }

    /** Informa mandante e visitante, necessário para validar o time dos eventos. */
    public void vincularPartida(UUID timeCasaId, UUID timeVisitanteId) {
        ValidacaoDominio.exigir(timeCasaId != null && timeVisitanteId != null,
                "Os times da partida são obrigatórios");
        ValidacaoDominio.exigir(!timeCasaId.equals(timeVisitanteId),
                "Os times da partida devem ser diferentes");
        this.timeCasaId = timeCasaId;
        this.timeVisitanteId = timeVisitanteId;
    }

    public void registrarOuAtualizarDados(Integer placarCasa, Integer placarVisitante,
                                          List<Parcial> parciais, String observacoes) {
        garantirEditavel();
        ValidacaoDominio.exigir(placarCasa != null && placarVisitante != null, "O placar é obrigatório");
        ValidacaoDominio.exigir(placarCasa >= 0 && placarVisitante >= 0, "O placar não pode ser negativo");

        if (parciais != null) {
            for (Parcial p : parciais) {
                ValidacaoDominio.exigir(p.periodo() >= 1, "O período da parcial deve ser maior ou igual a 1");
                ValidacaoDominio.exigir(p.casa() >= 0 && p.visitante() >= 0,
                        "A parcial não pode ter placar negativo");
            }
        }

        this.placarCasa = placarCasa;
        this.placarVisitante = placarVisitante;
        this.parciais = parciais == null ? new ArrayList<>() : new ArrayList<>(parciais);
        this.observacoes = observacoes;
    }

    public void adicionarEvento(EventoPartida evento) {
        garantirEditavel();
        ValidacaoDominio.exigir(evento != null, "O evento é obrigatório");
        if (partidaVinculada()) {
            ValidacaoDominio.exigir(
                    evento.getTimeId().equals(timeCasaId) || evento.getTimeId().equals(timeVisitanteId),
                    "O time do evento não participa desta partida");
        }
        eventos.add(evento);
    }

    public void removerEvento(UUID eventoId) {
        garantirEditavel();
        boolean removido = eventos.removeIf(e -> eventoId != null && eventoId.equals(e.getId()));
        ValidacaoDominio.exigir(removido, "Evento não encontrado nesta súmula");
    }

    /** Valida o placar final conforme a modalidade e bloqueia qualquer edição futura. */
    public void encerrar(OffsetDateTime agora, RegraPontuacaoModalidade regra) {
        garantirEditavel();
        ValidacaoDominio.exigir(agora != null, "A data de encerramento é obrigatória");
        ValidacaoDominio.exigir(regra != null, "A regra de pontuação da modalidade é obrigatória");

        regra.validarPlacarFinal(placarCasa, placarVisitante);

        this.status = StatusSumula.ENCERRADA;
        this.encerradaEm = agora;
    }

    public ResultadoPartida determinarVencedor() {
        if (placarCasa > placarVisitante) return ResultadoPartida.VITORIA_CASA;
        if (placarVisitante > placarCasa) return ResultadoPartida.VITORIA_VISITANTE;
        return ResultadoPartida.EMPATE;
    }

    public boolean estaEncerrada() {
        return status == StatusSumula.ENCERRADA;
    }

    public boolean envolve(UUID timeId) {
        exigirPartidaVinculada();
        return timeId.equals(timeCasaId) || timeId.equals(timeVisitanteId);
    }

    public int placarDo(UUID timeId) {
        ValidacaoDominio.exigir(envolve(timeId), "O time não participa desta partida");
        return timeId.equals(timeCasaId) ? placarCasa : placarVisitante;
    }

    public int placarContra(UUID timeId) {
        ValidacaoDominio.exigir(envolve(timeId), "O time não participa desta partida");
        return timeId.equals(timeCasaId) ? placarVisitante : placarCasa;
    }

    public List<EventoPartida> getEventos() {
        return Collections.unmodifiableList(eventos);
    }

    public List<Parcial> getParciais() {
        return Collections.unmodifiableList(parciais);
    }

    private boolean partidaVinculada() {
        return timeCasaId != null && timeVisitanteId != null;
    }

    private void exigirPartidaVinculada() {
        ValidacaoDominio.exigir(partidaVinculada(),
                "Os times da partida ainda não foram vinculados à súmula");
    }

    private void garantirEditavel() {
        ValidacaoDominio.exigir(
            !estaEncerrada(),
            HttpStatus.CONFLICT,
            "SUMULA_JA_ENCERRADA",
            "Súmula encerrada não pode mais ser alterada"
        );
    }

    public void limparEventos() {
        garantirEditavel();
        eventos.clear();
    }
}
