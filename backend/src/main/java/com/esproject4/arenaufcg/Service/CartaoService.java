package com.esproject4.arenaufcg.Service;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.CartaoRecebido;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Suspensao;
import com.esproject4.arenaufcg.Model.TipoCartao;
import com.esproject4.arenaufcg.Model.TipoSuspensao;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CartaoRecebidoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SuspensaoRepository;

import lombok.RequiredArgsConstructor;

// UC15: cartões vindos da súmula (T09). Vermelho = 1 partida; a cada 3 amarelos no campeonato = 1 partida.
@Service
@RequiredArgsConstructor
public class CartaoService implements RegistroCartoes {

    public static final int AMARELOS_POR_SUSPENSAO = 3;

    private final PartidaRepository partidaRepository;
    private final AtletaRepository atletaRepository;
    private final CartaoRecebidoRepository cartaoRepository;
    private final SuspensaoRepository suspensaoRepository;

    @Override
    @Transactional
    public void registrarCartao(UUID partidaId, UUID atletaId, TipoCartao tipo) {
        Partida partida = partidaRepository.findById(partidaId)
                .orElseThrow(() -> naoEncontrado("Partida não encontrada."));
        Atleta atleta = atletaRepository.findById(atletaId)
                .orElseThrow(() -> naoEncontrado("Atleta não encontrado."));
        if (!partida.participa(atleta.getTimeId())) {
            throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "ATLETA_FORA_DA_PARTIDA",
                    "O atleta não joga por um dos times da partida.");
        }

        cartaoRepository.saveAndFlush(new CartaoRecebido(partida, atletaId, tipo));

        if (tipo == TipoCartao.VERMELHO) {
            suspensaoRepository.save(Suspensao.porCartao(partida, atletaId, TipoSuspensao.CARTAO_VERMELHO));
            return;
        }
        long amarelos = cartaoRepository.countByCampeonatoIdAndAtletaIdAndTipo(
                partida.getCampeonato().getId(), atletaId, TipoCartao.AMARELO);
        if (amarelos % AMARELOS_POR_SUSPENSAO == 0) {
            suspensaoRepository.save(Suspensao.porCartao(partida, atletaId, TipoSuspensao.ACUMULO_AMARELOS));
        }
    }

    private static RegraNegocioException naoEncontrado(String mensagem) {
        return new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", mensagem);
    }
}
