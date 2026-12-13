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

// Notificação dentro do sistema (UC-12). Uma linha por destinatário.
// referenciaTipo + referenciaId dizem ao front para onde levar (campeonato, time ou atleta).
@Entity
@Table(name = "notifications",
        indexes = @Index(name = "idx_notifications_user_read", columnList = "user_id, is_read, created_at"))
public class Notificacao {

    public static final int MAX_TITULO = 120;
    public static final int MAX_MENSAGEM = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Destinatário. Sem FK de propósito: a notificação é só do usuário, como o Seguimento (T12).
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30, updatable = false)
    private TipoNotificacao tipo;

    @Column(name = "title", nullable = false, length = MAX_TITULO, updatable = false)
    private String titulo;

    @Column(name = "message", nullable = false, length = MAX_MENSAGEM, updatable = false)
    private String mensagem;

    @Enumerated(EnumType.STRING)
    @Column(name = "reference_type", nullable = false, length = 20, updatable = false)
    private TipoSeguimento referenciaTipo;

    @Column(name = "reference_id", nullable = false, updatable = false)
    private UUID referenciaId;

    // Partida envolvida, quando houver (partida alterada, resultado).
    @Column(name = "match_id", updatable = false)
    private UUID partidaId;

    @Column(name = "is_read", nullable = false)
    private boolean lida;

    @Column(name = "read_at")
    private OffsetDateTime lidaEm;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime criadaEm;

    protected Notificacao() {
    }

    private Notificacao(UUID usuarioId, TipoNotificacao tipo, String titulo, String mensagem,
                        TipoSeguimento referenciaTipo, UUID referenciaId, UUID partidaId) {
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.referenciaTipo = referenciaTipo;
        this.referenciaId = referenciaId;
        this.partidaId = partidaId;
        this.lida = false;
    }

    // Única forma de criar: valida tudo e já nasce NÃO lida.
    public static Notificacao para(UUID usuarioId, TipoNotificacao tipo, String titulo, String mensagem,
                                   TipoSeguimento referenciaTipo, UUID referenciaId, UUID partidaId) {
        if (usuarioId == null || tipo == null || referenciaTipo == null || referenciaId == null) {
            throw dadosInvalidos("Destinatário, tipo e referência da notificação são obrigatórios.");
        }
        String t = titulo == null ? "" : titulo.trim();
        String m = mensagem == null ? "" : mensagem.trim();
        if (t.isEmpty() || t.length() > MAX_TITULO) {
            throw dadosInvalidos("O título da notificação precisa ter de 1 a " + MAX_TITULO + " caracteres.");
        }
        if (m.isEmpty() || m.length() > MAX_MENSAGEM) {
            throw dadosInvalidos("A mensagem da notificação precisa ter de 1 a " + MAX_MENSAGEM + " caracteres.");
        }
        return new Notificacao(usuarioId, tipo, t, m, referenciaTipo, referenciaId, partidaId);
    }

    // Marcar de novo não muda nada (a data da primeira leitura fica).
    public void marcarComoLida(OffsetDateTime agora) {
        if (lida) {
            return;
        }
        this.lida = true;
        this.lidaEm = agora;
    }

    public boolean pertenceA(UUID usuarioId) {
        return usuarioId != null && usuarioId.equals(this.usuarioId);
    }

    private static RegraNegocioException dadosInvalidos(String mensagem) {
        return new RegraNegocioException(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS", mensagem);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public TipoNotificacao getTipo() {
        return tipo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public TipoSeguimento getReferenciaTipo() {
        return referenciaTipo;
    }

    public UUID getReferenciaId() {
        return referenciaId;
    }

    public UUID getPartidaId() {
        return partidaId;
    }

    public boolean isLida() {
        return lida;
    }

    public OffsetDateTime getLidaEm() {
        return lidaEm;
    }

    public OffsetDateTime getCriadaEm() {
        return criadaEm;
    }
}
