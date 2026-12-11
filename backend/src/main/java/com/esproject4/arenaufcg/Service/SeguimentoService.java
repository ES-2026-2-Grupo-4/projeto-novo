package com.esproject4.arenaufcg.Service;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.SeguimentoResponseDTO;
import com.esproject4.arenaufcg.DTO.SituacaoSeguimentoDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Seguimento;
import com.esproject4.arenaufcg.Model.StatusCampeonato;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.SeguimentoRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

// T12 (João Victor F. Martins): seguir e deixar de seguir times, campeonatos e atletas (UC11).
// Também implementa o contrato ConsultaSeguidores, usado pela T13 e pela T16.
@Service
public class SeguimentoService implements ConsultaSeguidores {

    private final SeguimentoRepository seguimentoRepository;
    private final TimeRepository timeRepository;
    private final CampeonatoRepository campeonatoRepository;
    private final AtletaRepository atletaRepository;

    public SeguimentoService(SeguimentoRepository seguimentoRepository,
                             TimeRepository timeRepository,
                             CampeonatoRepository campeonatoRepository,
                             AtletaRepository atletaRepository) {
        this.seguimentoRepository = seguimentoRepository;
        this.timeRepository = timeRepository;
        this.campeonatoRepository = campeonatoRepository;
        this.atletaRepository = atletaRepository;
    }

    // HU-18, HU-19 e HU-20: seguir um alvo.
    @Transactional
    public SeguimentoResponseDTO seguir(TipoSeguimento tipo, UUID alvoId, UUID usuarioId) {
        String alvoNome = exigirAlvo(tipo, alvoId);

        if (seguimentoRepository.existsByUsuarioIdAndTipoAndAlvoId(usuarioId, tipo, alvoId)) {
            throw jaSegue();
        }

        try {
            // saveAndFlush: a restrição UNIQUE estoura aqui dentro, e não só no commit.
            Seguimento salvo = seguimentoRepository.saveAndFlush(Seguimento.de(usuarioId, tipo, alvoId));
            return SeguimentoResponseDTO.de(salvo, alvoNome);
        } catch (DataIntegrityViolationException e) {
            // Dois cliques ao mesmo tempo: o outro pedido gravou primeiro.
            throw jaSegue();
        }
    }

    // Deixar de seguir apaga o registro. Não confere o alvo: dá para deixar de seguir algo já removido.
    @Transactional
    public void deixarDeSeguir(TipoSeguimento tipo, UUID alvoId, UUID usuarioId) {
        Seguimento seguimento = seguimentoRepository
                .findByUsuarioIdAndTipoAndAlvoId(usuarioId, tipo, alvoId)
                .orElseThrow(() -> naoEncontrado("Você não segue este item."));
        seguimentoRepository.delete(seguimento);
    }

    // Situação do botão "Seguir": se o usuário segue e quantos seguidores o alvo tem.
    @Transactional(readOnly = true)
    public SituacaoSeguimentoDTO situacao(TipoSeguimento tipo, UUID alvoId, UUID usuarioId) {
        exigirAlvo(tipo, alvoId);
        boolean seguindo = seguimentoRepository.existsByUsuarioIdAndTipoAndAlvoId(usuarioId, tipo, alvoId);
        long seguidores = seguimentoRepository.countByTipoAndAlvoId(tipo, alvoId);
        return new SituacaoSeguimentoDTO(seguindo, seguidores);
    }

    // HU-21: o que o usuário segue, do mais recente para o mais antigo.
    // type é opcional (TIME, CAMPEONATO ou ATLETA); alvo removido ou inexistente sai da lista.
    @Transactional(readOnly = true)
    public List<SeguimentoResponseDTO> listarDoUsuario(UUID usuarioId, String type) {
        List<Seguimento> seguimentos = (type == null || type.isBlank())
                ? seguimentoRepository.findByUsuarioIdOrderBySeguidoEmDesc(usuarioId)
                : seguimentoRepository.findByUsuarioIdAndTipoOrderBySeguidoEmDesc(usuarioId, tipoDaLista(type));

        return seguimentos.stream()
                .flatMap(s -> nomeDoAlvoAtivo(s.getTipo(), s.getAlvoId())
                        .map(nome -> SeguimentoResponseDTO.de(s, nome))
                        .stream())
                .toList();
    }

    // ConsultaSeguidores (T13): quem segue qualquer um dos alvos, sem repetir.
    @Override
    @Transactional(readOnly = true)
    public Set<UUID> seguidores(TipoSeguimento tipo, Collection<UUID> alvoIds) {
        if (alvoIds == null || alvoIds.isEmpty()) {
            return Set.of();
        }
        return new LinkedHashSet<>(seguimentoRepository.findUsuarioIdsQueSeguem(tipo, alvoIds));
    }

    // ConsultaSeguidores (T16): alvos daquele tipo que o usuário segue.
    @Override
    @Transactional(readOnly = true)
    public List<UUID> seguidosPor(UUID usuarioId, TipoSeguimento tipo) {
        return seguimentoRepository.findAlvoIdsSeguidosPor(usuarioId, tipo);
    }

    private static TipoSeguimento tipoDaLista(String type) {
        try {
            return TipoSeguimento.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS",
                    "type deve ser TIME, CAMPEONATO ou ATLETA.");
        }
    }

    // Nome do alvo se ele ainda existe e está ativo; vazio se foi removido.
    private Optional<String> nomeDoAlvoAtivo(TipoSeguimento tipo, UUID alvoId) {
        return switch (tipo) {
            case TIME -> timeRepository.findById(alvoId)
                    .filter(Time::isAtivo)
                    .map(Time::getNome);
            case ATLETA -> atletaRepository.findByIdAndAtivoTrue(alvoId)
                    .map(Atleta::getNome);
            case CAMPEONATO -> campeonatoRepository.findByIdAndAtivoTrue(alvoId)
                    .map(Campeonato::getNome);
        };
    }

    // Confere se o alvo pode ser seguido e devolve o nome dele; senão, 404.
    //   Time: existe e está ativo. Atleta: existe e está ativo.
    //   Campeonato: existe, está ativo e não está em RASCUNHO.
    private String exigirAlvo(TipoSeguimento tipo, UUID alvoId) {
        return switch (tipo) {
            case TIME -> timeRepository.findById(alvoId)
                    .filter(Time::isAtivo)
                    .map(Time::getNome)
                    .orElseThrow(() -> naoEncontrado("Time não encontrado."));
            case ATLETA -> atletaRepository.findByIdAndAtivoTrue(alvoId)
                    .map(Atleta::getNome)
                    .orElseThrow(() -> naoEncontrado("Atleta não encontrado."));
            case CAMPEONATO -> campeonatoRepository.findByIdAndAtivoTrue(alvoId)
                    .filter(c -> c.getStatus() != StatusCampeonato.RASCUNHO)
                    .map(Campeonato::getNome)
                    .orElseThrow(() -> naoEncontrado("Campeonato não encontrado."));
        };
    }

    private static RegraNegocioException naoEncontrado(String mensagem) {
        return new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", mensagem);
    }

    private static RegraNegocioException jaSegue() {
        return new RegraNegocioException(HttpStatus.CONFLICT, "JA_SEGUE", "Você já segue este item.");
    }
}