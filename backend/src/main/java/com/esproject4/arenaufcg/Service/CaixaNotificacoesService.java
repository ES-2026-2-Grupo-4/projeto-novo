package com.esproject4.arenaufcg.Service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Notificacao;
import com.esproject4.arenaufcg.Repository.NotificacaoRepository;

// Caixa de notificações do usuário logado (T13, parte da caixa).
// O usuarioId vem SEMPRE do token (controller); nunca de parâmetro da URL ou do corpo.
@Service
public class CaixaNotificacoesService {

    // Página grande demais pesa no banco e no front.
    static final int TAMANHO_MAXIMO_PAGINA = 50;

    private final NotificacaoRepository notificacaoRepository;
    private final Clock clock;

    public CaixaNotificacoesService(NotificacaoRepository notificacaoRepository, Clock clock) {
        this.notificacaoRepository = notificacaoRepository;
        this.clock = clock;
    }

    // Da mais nova para a mais antiga. soNaoLidas = true mostra só as não lidas.
    // A ordem é sempre a do repositório: uma ordenação pedida na URL é ignorada.
    @Transactional(readOnly = true)
    public Page<Notificacao> listar(UUID usuarioId, boolean soNaoLidas, Pageable pageable) {
        Pageable pagina = PageRequest.of(pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), TAMANHO_MAXIMO_PAGINA));
        return soNaoLidas
                ? notificacaoRepository.findByUsuarioIdAndLidaFalseOrderByCriadaEmDesc(usuarioId, pagina)
                : notificacaoRepository.findByUsuarioIdOrderByCriadaEmDesc(usuarioId, pagina);
    }

    @Transactional(readOnly = true)
    public long contarNaoLidas(UUID usuarioId) {
        return notificacaoRepository.countByUsuarioIdAndLidaFalse(usuarioId);
    }

    // Notificação de outra pessoa dá o mesmo 404 de uma inexistente, para não revelar que ela existe.
    @Transactional
    public Notificacao marcarComoLida(UUID notificacaoId, UUID usuarioId) {
        Notificacao notificacao = notificacaoRepository.findByIdAndUsuarioId(notificacaoId, usuarioId)
                .orElseThrow(() -> new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO",
                        "Notificação não encontrada."));
        notificacao.marcarComoLida(OffsetDateTime.now(clock));
        return notificacaoRepository.save(notificacao);
    }

    // Devolve quantas mudaram (as que já estavam lidas não contam).
    @Transactional
    public int marcarTodasComoLidas(UUID usuarioId) {
        return notificacaoRepository.marcarTodasComoLidas(usuarioId, OffsetDateTime.now(clock));
    }
}
