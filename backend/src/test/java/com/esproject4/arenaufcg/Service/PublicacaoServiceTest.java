
package com.esproject4.arenaufcg.Service;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.*;
import com.esproject4.arenaufcg.Repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PublicacaoServiceTest {

    @Mock
    private PublicacaoRepository publicacaoRepository;

    @Mock
    private CampeonatoRepository campeonatoRepository;

    @InjectMocks
    private PublicacaoService service;

    private Campeonato campeonato;
    private UUID campeonatoId;
    private UUID organizadorId;
    private UUID outroUsuarioId;
    private UUID publicacaoId;

    @BeforeEach
    void setUp() {
        organizadorId = UUID.randomUUID();
        outroUsuarioId = UUID.randomUUID();
        campeonatoId = UUID.randomUUID();
        publicacaoId = UUID.randomUUID();

        campeonato = new Campeonato(
            "Campeonato Universitario",
            null,
            Modalidade.FUTSAL,
            FormatoDisputa.PONTOS_CORRIDOS,
            null,
            4,
            LocalDate.now().plusDays(10),
            LocalDate.now().plusDays(40),
            organizadorId
        );
    }

    @Test
    void devePublicarAvisoComoOrganizador() {
        when(campeonatoRepository.findByIdAndAtivoTrue(campeonatoId))
            .thenReturn(Optional.of(campeonato));

        when(publicacaoRepository.save(any(Publicacao.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Publicacao resultado = service.publicarAviso(
            campeonatoId,
            "Aviso importante",
            "As inscricoes estao abertas.",
            organizadorId
        );

        assertNotNull(resultado);
        assertEquals(TipoPublicacao.AVISO, resultado.getTipo());
        assertEquals("Aviso importante", resultado.getTitulo());
        assertEquals(organizadorId, resultado.getAutorId());

        verify(publicacaoRepository).save(any(Publicacao.class));
    }

    @Test
    void naoDevePublicarAvisoPorOutroUsuario() {
        when(campeonatoRepository.findByIdAndAtivoTrue(campeonatoId))
            .thenReturn(Optional.of(campeonato));

        RegraNegocioException exception = assertThrows(
            RegraNegocioException.class,
            () -> service.publicarAviso(
                campeonatoId,
                "Aviso",
                "Conteudo",
                outroUsuarioId
            )
        );

        assertEquals("ACESSO_NEGADO", exception.getCodigo());
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());

        verify(publicacaoRepository, never()).save(any());
    }

    @Test
    void deveEditarAvisoComoOrganizador() {
        Publicacao aviso = Publicacao.criarAviso(
            campeonato,
            organizadorId,
            "Titulo antigo",
            "Conteudo antigo"
        );

        when(publicacaoRepository.findById(publicacaoId))
            .thenReturn(Optional.of(aviso));

        when(publicacaoRepository.save(any(Publicacao.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Publicacao resultado = service.editarAviso(
            publicacaoId,
            "Titulo atualizado",
            "Conteudo atualizado",
            organizadorId
        );

        assertEquals("Titulo atualizado", resultado.getTitulo());
        assertEquals("Conteudo atualizado", resultado.getConteudo());
    }

    @Test
    void naoDeveEditarAvisoDeOutroOrganizador() {
        Publicacao aviso = Publicacao.criarAviso(
            campeonato,
            organizadorId,
            "Titulo",
            "Conteudo"
        );

        when(publicacaoRepository.findById(publicacaoId))
            .thenReturn(Optional.of(aviso));

        RegraNegocioException exception = assertThrows(
            RegraNegocioException.class,
            () -> service.editarAviso(
                publicacaoId,
                "Novo titulo",
                "Novo conteudo",
                outroUsuarioId
            )
        );

        assertEquals("ACESSO_NEGADO", exception.getCodigo());
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());

        assertEquals("Titulo", aviso.getTitulo());
        verify(publicacaoRepository, never()).save(any());
    }

    @Test
    void naoDeveEditarNoticiaAutomatica() {
        Publicacao noticia = Publicacao.criarNoticia(
            campeonato,
            EventoNoticia.INSCRICOES_ABERTAS,
            "Inscricoes abertas",
            "As inscricoes foram abertas.",
            null
        );

        when(publicacaoRepository.findById(publicacaoId))
            .thenReturn(Optional.of(noticia));

        RegraNegocioException exception = assertThrows(
            RegraNegocioException.class,
            () -> service.editarAviso(
                publicacaoId,
                "Novo titulo",
                "Novo conteudo",
                organizadorId
            )
        );

        assertEquals("NOTICIA_NAO_EDITAVEL", exception.getCodigo());
        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, exception.getStatus());

        verify(publicacaoRepository, never()).save(any());
    }

    @Test
    void deveApagarAvisoComoOrganizador() {
        Publicacao aviso = Publicacao.criarAviso(
            campeonato,
            organizadorId,
            "Aviso",
            "Conteudo"
        );

        when(publicacaoRepository.findById(publicacaoId))
            .thenReturn(Optional.of(aviso));

        service.apagarAviso(publicacaoId, organizadorId);

        verify(publicacaoRepository).delete(aviso);
    }

    @Test
    void naoDeveApagarNoticiaAutomatica() {
        Publicacao noticia = Publicacao.criarNoticia(
            campeonato,
            EventoNoticia.RESULTADO_VALIDADO,
            "Resultado validado",
            "O resultado foi validado.",
            UUID.randomUUID()
        );

        when(publicacaoRepository.findById(publicacaoId))
            .thenReturn(Optional.of(noticia));

        RegraNegocioException exception = assertThrows(
            RegraNegocioException.class,
            () -> service.apagarAviso(publicacaoId, organizadorId)
        );

        assertEquals("NOTICIA_NAO_EDITAVEL", exception.getCodigo());
        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, exception.getStatus());

        verify(publicacaoRepository, never()).delete(any());
    }

    @Test
    void deveListarPublicacoesDoCampeonato() {
        PageRequest pageable = PageRequest.of(0, 20);
        Page<Publicacao> pagina = new PageImpl<>(List.of());

        when(campeonatoRepository.findByIdAndAtivoTrue(campeonatoId))
            .thenReturn(Optional.of(campeonato));

        when(publicacaoRepository
            .findByCampeonatoIdOrderByCreatedAtDesc(campeonatoId, pageable))
            .thenReturn(pagina);

        Page<Publicacao> resultado = service.listarPorCampeonato(
            campeonatoId,
            null,
            pageable
        );

        assertNotNull(resultado);
        assertEquals(0, resultado.getTotalElements());
    }

    @Test
    void deveListarFeedDePublicacoes() {
        PageRequest pageable = PageRequest.of(0, 20);
        Page<Publicacao> pagina = new PageImpl<>(List.of());

        when(publicacaoRepository.findAllByOrderByCreatedAtDesc(pageable))
            .thenReturn(pagina);

        Page<Publicacao> resultado = service.listarFeed(pageable);

        assertNotNull(resultado);
        assertEquals(0, resultado.getTotalElements());
    }

    @Test
    void deveLancarExcecaoAoBuscarPublicacaoInexistente() {
        when(publicacaoRepository.findById(publicacaoId))
            .thenReturn(Optional.empty());

        RegraNegocioException exception = assertThrows(
            RegraNegocioException.class,
            () -> service.buscar(publicacaoId)
        );

        assertEquals("NAO_ENCONTRADO", exception.getCodigo());
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }
}