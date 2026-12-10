package com.esproject4.arenaufcg.Service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Publicacao;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.PublicacaoRepository;
import com.esproject4.arenaufcg.Model.TipoPublicacao;

@Service
public class PublicacaoService {
    
    private final PublicacaoRepository publicacaoRepository;
    private final CampeonatoRepository campeonatoRepository;

    public PublicacaoService(
            PublicacaoRepository publicacaoRepository,
            CampeonatoRepository campeonatoRepository) {

        this.publicacaoRepository = publicacaoRepository;
        this.campeonatoRepository = campeonatoRepository;
    }

    @Transactional
    public Publicacao publicarAviso(
            UUID campeonatoId,
            String titulo,
            String conteudo,
            UUID usuarioId) {

        Campeonato campeonato = buscarCampeonato(campeonatoId);
        verificarOrganizador(campeonato, usuarioId);

        Publicacao publicacao = Publicacao.criarAviso(
                campeonato,
                usuarioId,
                titulo,
                conteudo);

        return publicacaoRepository.save(publicacao);
    }

    @Transactional
    public Publicacao editarAviso(
            UUID publicacaoId,
            String titulo,
            String conteudo,
            UUID usuarioId) {

        Publicacao publicacao = buscarPublicacao(publicacaoId);

        verificarOrganizador(publicacao.getCampeonato(), usuarioId);
        verificarSeEhAviso(publicacao);

        publicacao.editar(titulo, conteudo);

        return publicacaoRepository.save(publicacao);
    }

    @Transactional
    public void apagarAviso(UUID publicacaoId, UUID usuarioId) {

        Publicacao publicacao = buscarPublicacao(publicacaoId);

        verificarOrganizador(publicacao.getCampeonato(), usuarioId);
        verificarSeEhAviso(publicacao);

        publicacaoRepository.delete(publicacao);
    }

    @Transactional(readOnly = true)
    public Page<Publicacao> listarPorCampeonato(
        
        UUID campeonatoId,
        TipoPublicacao tipo,
        Pageable pageable) {

        buscarCampeonato(campeonatoId);

        if (tipo == null) {
            return publicacaoRepository
                .findByCampeonatoIdOrderByCreatedAtDesc(campeonatoId, pageable);
        }

        return publicacaoRepository
            .findByCampeonatoIdAndTipoOrderByCreatedAtDesc(
                    campeonatoId, tipo, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Publicacao> listarFeed(Pageable pageable) {

        return publicacaoRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Publicacao buscar(UUID publicacaoId) {

        return buscarPublicacao(publicacaoId);
    }

    private Campeonato buscarCampeonato(UUID campeonatoId) {

        return campeonatoRepository.findByIdAndAtivoTrue(campeonatoId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "NAO_ENCONTRADO",
                        "Campeonato não encontrado."));
    }

    private Publicacao buscarPublicacao(UUID publicacaoId) {

        return publicacaoRepository.findById(publicacaoId)
                .orElseThrow(() -> new RegraNegocioException(
                        HttpStatus.NOT_FOUND,
                        "NAO_ENCONTRADO",
                        "Publicação não encontrada."));
    }

    private void verificarOrganizador(
            Campeonato campeonato,
            UUID usuarioId) {

        if (!campeonato.pertenceA(usuarioId)) {
            throw new RegraNegocioException(
                    HttpStatus.FORBIDDEN,
                    "ACESSO_NEGADO",
                    "Somente o organizador do campeonato pode realizar esta operação.");
        }
    }

    private void verificarSeEhAviso(Publicacao publicacao) {

        if (!publicacao.ehAviso()) {
            throw new RegraNegocioException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "NOTICIA_NAO_EDITAVEL",
                    "Notícias automáticas não podem ser editadas ou apagadas.");
        }
    }
}