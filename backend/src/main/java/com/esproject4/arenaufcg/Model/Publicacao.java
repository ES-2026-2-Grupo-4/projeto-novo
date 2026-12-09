package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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

@Entity
@Table(name = "posts")
public class Publicacao {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "championship_id", nullable = false)
    private Campeonato campeonato;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPublicacao tipo;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT", length = 5000)
    private String conteudo;

    @Column(name = "author_id")
    private UUID autorId;

    @Enumerated(EnumType.STRING)
    private EventoNoticia evento;

    @Column(name = "match_id")
    private UUID partidaId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
    
    protected Publicacao() {
    }

    private Publicacao(
            Campeonato campeonato,
            TipoPublicacao tipo,
            String titulo,
            String conteudo,
            UUID autorId,
            EventoNoticia evento,
            UUID partidaId) {
                
        if (tipo == null) {
            throw dadosInvalidos("O tipo da publicação é obrigatório.");
        
        }
        
        validarDados(campeonato, titulo, conteudo);

        this.campeonato = campeonato;
        this.tipo = tipo;
        this.titulo = titulo.trim();
        this.conteudo = conteudo.trim();
        this.autorId = autorId;
        this.evento = evento;
        this.partidaId = partidaId;
    }

    public static Publicacao criarAviso(
            Campeonato campeonato,
            UUID autorId,
            String titulo,
            String conteudo) {

        if (autorId == null) {
            throw dadosInvalidos("O autor do aviso é obrigatório.");
        }

        return new Publicacao(
                campeonato,
                TipoPublicacao.AVISO,
                titulo,
                conteudo,
                autorId,
                null,
                null);
    }

    public static Publicacao criarNoticia(
            Campeonato campeonato,
            EventoNoticia evento,
            String titulo,
            String conteudo,
            UUID partidaId) {

        if (evento == null) {
            throw dadosInvalidos("O evento da notícia é obrigatório.");
        }

        return new Publicacao(
                campeonato,
                TipoPublicacao.NOTICIA,
                titulo,
                conteudo,
                null,
                evento,
                partidaId);
    }

    public void editar(String titulo, String conteudo) {

        if (this.tipo == TipoPublicacao.NOTICIA) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "NOTICIA_NAO_EDITAVEL",
                    "Notícias automáticas não podem ser editadas.");
        }

        validarDados(this.campeonato, titulo, conteudo);

        this.titulo = titulo.trim();
        this.conteudo = conteudo.trim();
    }

    public boolean ehAviso() {
        return this.tipo == TipoPublicacao.AVISO;
    }

    private static void validarDados(
        Campeonato campeonato,
        String titulo,
        String conteudo) {

        if (campeonato == null
            || titulo == null
            || titulo.trim().isBlank()
            || titulo.trim().length() > 120
            || conteudo == null
            || conteudo.trim().isBlank()
            || conteudo.trim().length() > 5000) {

            throw dadosInvalidos("Dados da publicação inválidos.");
        }
    }

    private static RegraNegocioException dadosInvalidos(String mensagem) {
        return new RegraNegocioException(
                HttpStatus.BAD_REQUEST,
                "DADOS_INVALIDOS",
                mensagem);
    }

    public UUID getId() {
        return id;
    }

    public Campeonato getCampeonato() {
        return campeonato;
    }

    public TipoPublicacao getTipo() {
        return tipo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getConteudo() {
        return conteudo;
    }

    public UUID getAutorId() {
        return autorId;
    }

    public EventoNoticia getEvento() {
        return evento;
    }

    public UUID getPartidaId() {
        return partidaId;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
