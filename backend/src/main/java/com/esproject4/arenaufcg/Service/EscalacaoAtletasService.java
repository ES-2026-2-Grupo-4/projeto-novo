package com.esproject4.arenaufcg.Service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.AtletaElegivelDTO;
import com.esproject4.arenaufcg.DTO.AtletaEscaladoRequestDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.AtletaElenco;
import com.esproject4.arenaufcg.Model.Escalacao;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Repository.AtletaElencoRepository;
import com.esproject4.arenaufcg.Repository.EscalacaoRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;

import lombok.RequiredArgsConstructor;

// HU-14: o dirigente relaciona atletas do elenco aprovado para a partida (titulares e reservas).
@Service
@RequiredArgsConstructor
public class EscalacaoAtletasService {

    private final PartidaRepository partidaRepository;
    private final EscalacaoRepository escalacaoRepository;
    private final InscricaoRepository inscricaoRepository;
    private final AtletaElencoRepository atletaElencoRepository;
    private final PermissaoPartida permissaoPartida;
    private final ConsultaCondicaoAtleta consultaCondicaoAtleta;
    private final Clock clock;

    @Transactional
    public Escalacao buscarOuCriar(UUID partidaId, UUID timeId) {
        Partida partida = buscarPartida(partidaId);
        Time time;
        if (partida.ehMandante(timeId)) {
            time = partida.getMandante();
        } else if (partida.ehVisitante(timeId)) {
            time = partida.getVisitante();
        } else {
            throw naoEncontrado("Time não encontrado nesta partida.");
        }
        return buscarOuCriar(partida, time);
    }

    @Transactional
    public Escalacao ver(UUID partidaId, UUID timeId, UUID usuarioId) {
        Partida partida = buscarPartida(partidaId);

        boolean isArbitroOuOrganizador = usuarioId.equals(partida.getArbitroId())
                || usuarioId.equals(partida.getCampeonato().getOrganizadorId());

        Escalacao escalacao;
        if (isArbitroOuOrganizador) {
            escalacao = buscarOuCriar(partidaId, timeId);
        } else {
            Time time = permissaoPartida.exigirDirigenteDoTime(partida, timeId, usuarioId);
            escalacao = buscarOuCriar(partida, time);
        }

        // Inicializa a coleção LAZY enquanto a sessão do Hibernate ainda está aberta
        escalacao.getAtletas().size();
        return escalacao;
    }

    @Transactional
    public Escalacao adicionarOuAlterarAtleta(UUID partidaId, UUID timeId, UUID atletaId,
            AtletaEscaladoRequestDTO dto, UUID usuarioId) {
        OffsetDateTime agora = OffsetDateTime.now(clock);
        Partida partida = buscarPartida(partidaId);

        // 1) o usuário é o dirigente de um time da partida (403)
        Time time = permissaoPartida.exigirDirigenteDoTime(partida, timeId, usuarioId);

        // 2) escalação fechada no horário da partida (409)
        Escalacao escalacao = buscarOuCriar(partida, time);
        escalacao.exigirAberta(agora);

        // 3) o atleta está no elenco da inscrição APROVADA do time no campeonato (422)
        AtletaElenco entrada = elencoAprovado(partida, timeId).stream()
                .filter(e -> e.getAtleta().getId().equals(atletaId))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT,
                        "ATLETA_NAO_INSCRITO", "O atleta não está no elenco aprovado do time neste campeonato."));

        // 4) condição do atleta (T15): suspenso ou lesionado não é relacionado (422)
        if (!consultaCondicaoAtleta.estaApto(atletaId, partidaId)) {
            throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "ATLETA_INAPTO",
                    "O atleta não está apto para esta partida.");
        }

        // 5) e 6) o número da camisa vem do elenco; a entidade confere os limites da
        // modalidade
        escalacao.adicionarOuAlterarAtleta(atletaId, entrada.getNumero(), dto.posicaoNaPartida(),
                dto.titular(), agora);
        return escalacao;
    }

    @Transactional
    public Escalacao removerAtleta(UUID partidaId, UUID timeId, UUID atletaId, UUID usuarioId) {
        OffsetDateTime agora = OffsetDateTime.now(clock);
        Partida partida = buscarPartida(partidaId);
        Time time = permissaoPartida.exigirDirigenteDoTime(partida, timeId, usuarioId);
        Escalacao escalacao = buscarOuCriar(partida, time);
        escalacao.exigirAberta(agora);
        escalacao.removerAtleta(atletaId, agora);
        return escalacao;
    }

    @Transactional(readOnly = true)
    public List<AtletaElegivelDTO> listarElegiveis(UUID partidaId, UUID timeId, UUID usuarioId) {
        Partida partida = buscarPartida(partidaId);
        permissaoPartida.exigirDirigenteDoTime(partida, timeId, usuarioId);
        return elencoAprovado(partida, timeId).stream()
                .filter(e -> consultaCondicaoAtleta.estaApto(e.getAtleta().getId(), partidaId))
                .map(AtletaElegivelDTO::de)
                .toList();
    }

    private Escalacao buscarOuCriar(Partida partida, Time time) {
        return escalacaoRepository.findByPartidaIdAndTimeId(partida.getId(), time.getId())
                .orElseGet(() -> escalacaoRepository.save(new Escalacao(partida, time)));
    }

    // Elenco ativo da inscrição APROVADA do time; vazio se o time não tem inscrição
    // aprovada.
    private List<AtletaElenco> elencoAprovado(Partida partida, UUID timeId) {
        return inscricaoRepository
                .findByCampeonatoIdAndTimeIdAndStatus(partida.getCampeonato().getId(), timeId, StatusInscricao.APROVADA)
                .map(inscricao -> atletaElencoRepository.findByInscricaoIdAndAtivoTrueOrderByNumero(inscricao.getId()))
                .orElse(List.of());
    }

    private Partida buscarPartida(UUID partidaId) {
        return partidaRepository.findById(partidaId)
                .orElseThrow(() -> naoEncontrado("Partida não encontrada."));
    }

    private static RegraNegocioException naoEncontrado(String mensagem) {
        return new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", mensagem);
    }
}
