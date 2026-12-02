package com.esproject4.arenaufcg.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.EscalacaoResponseDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.AtletaEscalado;
import com.esproject4.arenaufcg.Model.Escalacao;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.EscalacaoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;

@Service
public class MandoService {

	private final PartidaRepository partidaRepository;
	private final PermissaoPartida permissaoPartida;
	private final EscalacaoRepository escalacaoRepository;
	private final AtletaRepository atletaRepository;

	public MandoService(PartidaRepository partidaRepository,
			PermissaoPartida permissaoPartida,
			EscalacaoRepository escalacaoRepository,
			AtletaRepository atletaRepository) {
		this.partidaRepository = partidaRepository;
		this.permissaoPartida = permissaoPartida;
		this.escalacaoRepository = escalacaoRepository;
		this.atletaRepository = atletaRepository;
	}
	@Transactional
	public Partida definirLocal(UUID usuarioId, UUID partidaId, UUID localId) {
		Partida partida = partidaRepository.findById(partidaId)
			.orElseThrow(() -> new RegraNegocioException(
						HttpStatus.NOT_FOUND,
						"PARTIDA_NAO_ENCONTRADA",
						"Partida não encontrada."));

		// Só o dirigente do mandante pode definir o local (403 caso contrário).
		permissaoPartida.exigirMandante(partida, usuarioId);

		// O local tem que ser um dos locais cadastrados no campeonato.
		boolean localValido = partida.getCampeonato().getLocais().stream()
			.anyMatch(local -> local.getId().equals(localId));
		if (!localValido) {
			throw new RegraNegocioException(
					HttpStatus.UNPROCESSABLE_CONTENT,
					"LOCAL_INVALIDO",
					"O local informado não pertence a este campeonato.");
		}

		// A Partida valida a editabilidade (só AGENDADA) e aplica a mudança.
		partida.definirLocal(localId);
		return partidaRepository.save(partida);
	}


	@Transactional(readOnly = true)
	public List<EscalacaoResponseDTO> verEscalacoesDaPartida(UUID partidaId, UUID usuarioId) {
		Partida partida = buscarPartida(partidaId);

		if (!estaLiberadaAoPublico(partida)) {
			boolean organizador = usuarioId != null
				&& partida.getCampeonato().pertenceA(usuarioId);
			if (!organizador && !ehArbitro(partida, usuarioId)) {
				throw new RegraNegocioException(
						HttpStatus.FORBIDDEN,
						"ACESSO_NEGADO",
						"As escalações só ficam visíveis a partir do horário da partida.");
			}
		}

		List<Escalacao> escalacoes = escalacaoRepository.findByPartidaId(partidaId);
		Map<UUID, Atleta> atletasPorId = carregarAtletas(escalacoes);

		return escalacoes.stream()
			.map(e -> EscalacaoResponseDTO.de(e, atletasPorId))
			.toList();
	}

	private boolean estaLiberadaAoPublico(Partida partida) {
		return !OffsetDateTime.now().isBefore(partida.getDataHora());
	}

	// TODO(arbitroId): enquanto a Partida não expõe getArbitroId(), o árbitro ainda
	// não consegue ver antes do horário. Quando o campo existir, trocar por:
	//   return usuarioId != null && usuarioId.equals(partida.getArbitroId());
	private boolean ehArbitro(Partida partida, UUID usuarioId) {
		return false;
	}

	// Busca os atletas de todas as escalações numa tacada só (nome + idade vêm daqui).
	private Map<UUID, Atleta> carregarAtletas(List<Escalacao> escalacoes) {
		List<UUID> ids = escalacoes.stream()
			.flatMap(e -> e.getAtletas().stream())
			.map(AtletaEscalado::getAtletaId)
			.distinct()
			.toList();
		if (ids.isEmpty()) {
			return Map.of();
		}
		return atletaRepository.findAllById(ids).stream()
			.collect(Collectors.toMap(Atleta::getId, Function.identity()));
	}

	private Partida buscarPartida(UUID partidaId) {
		return partidaRepository.findById(partidaId)
			.orElseThrow(() -> new RegraNegocioException(
						HttpStatus.NOT_FOUND,
						"PARTIDA_NAO_ENCONTRADA",
						"Partida não encontrada."));
	}
}
