
package com.esproject4.arenaufcg.Controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.esproject4.arenaufcg.DTO.PublicacaoRequestDTO;
import com.esproject4.arenaufcg.DTO.PublicacaoResponseDTO;
import com.esproject4.arenaufcg.Model.TipoPublicacao;
import com.esproject4.arenaufcg.Service.PublicacaoService;

import jakarta.validation.Valid;

@RestController
public class PublicacaoController {

    private final PublicacaoService publicacaoService;
    private final UsuarioAutenticado usuarioAutenticado;

    public PublicacaoController(
            PublicacaoService publicacaoService,
            UsuarioAutenticado usuarioAutenticado) {

        this.publicacaoService = publicacaoService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @PostMapping("/api/v1/championships/{championshipId}/posts")
    public ResponseEntity<PublicacaoResponseDTO> publicarAviso(
            @PathVariable UUID championshipId,
            @Valid @RequestBody PublicacaoRequestDTO request,
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false)
            String authorization) {

        var publicacao = publicacaoService.publicarAviso(
                championshipId,
                request.titulo(),
                request.conteudo(),
                usuarioAutenticado.exigir(authorization)
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(PublicacaoResponseDTO.de(publicacao));
    }

    @PutMapping("/api/v1/posts/{postId}")
    public PublicacaoResponseDTO editarAviso(
            @PathVariable UUID postId,
            @Valid @RequestBody PublicacaoRequestDTO request,
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false)
            String authorization) {

        return PublicacaoResponseDTO.de(
                publicacaoService.editarAviso(
                        postId,
                        request.titulo(),
                        request.conteudo(),
                        usuarioAutenticado.exigir(authorization)
                )
        );
    }

    @DeleteMapping("/api/v1/posts/{postId}")
    public ResponseEntity<Void> apagarAviso(
            @PathVariable UUID postId,
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false)
            String authorization) {

        publicacaoService.apagarAviso(
                postId,
                usuarioAutenticado.exigir(authorization)
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/v1/championships/{championshipId}/posts")
    public Page<PublicacaoResponseDTO> listarPorCampeonato(
            @PathVariable UUID championshipId,
            @RequestParam(required = false) TipoPublicacao type,
            @PageableDefault(size = 20) Pageable pageable) {

        return publicacaoService
                .listarPorCampeonato(championshipId, type, pageable)
                .map(PublicacaoResponseDTO::de);
    }

    @GetMapping("/api/v1/posts")
    public Page<PublicacaoResponseDTO> listarFeed(
            @PageableDefault(size = 20) Pageable pageable) {

        return publicacaoService.listarFeed(pageable)
                .map(PublicacaoResponseDTO::de);
    }

    @GetMapping("/api/v1/posts/{postId}")
    public PublicacaoResponseDTO buscar(@PathVariable UUID postId) {

        return PublicacaoResponseDTO.de(
                publicacaoService.buscar(postId)
        );
    }
}