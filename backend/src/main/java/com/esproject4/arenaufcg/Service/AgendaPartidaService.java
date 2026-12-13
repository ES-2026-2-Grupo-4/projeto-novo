
package com.esproject4.arenaufcg.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.User;
import com.esproject4.arenaufcg.Model.UserRole;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.UserRepository;

@Service
public class AgendaPartidaService {

    private final PartidaRepository partidaRepository;
    private final UserRepository userRepository;

    public AgendaPartidaService(
            PartidaRepository partidaRepository,
            UserRepository userRepository) {
        this.partidaRepository = partidaRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Partida agendar(
            UUID partidaId,
            OffsetDateTime dataHora,
            UUID usuarioId) {

        Partida partida = buscarPartida(partidaId);
        exigirOrganizador(partida, usuarioId);

        partida.agendar(dataHora);

        // TODO: publicar PartidaAlteradaEvent(partidaId, "DATA")
        // quando o evento estiver disponível na branch.

        return partidaRepository.save(partida);
    }

    @Transactional
    public Partida designarArbitro(
            UUID partidaId,
            UUID arbitroId,
            UUID usuarioId) {

        Partida partida = buscarPartida(partidaId);
        exigirOrganizador(partida, usuarioId);

        User arbitro = userRepository.findById(arbitroId)
            .orElseThrow(() -> new RegraNegocioException(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "ARBITRO_INVALIDO",
                "O usuário informado não existe ou não é um árbitro."
            ));

        if (arbitro.getRole() != UserRole.ARBITRO) {
            throw new RegraNegocioException(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "ARBITRO_INVALIDO",
                "O usuário informado não possui perfil de árbitro."
            );
        }

        partida.definirArbitro(arbitroId);

        return partidaRepository.save(partida);
    }

    private Partida buscarPartida(UUID partidaId) {
        return partidaRepository.findById(partidaId)
            .orElseThrow(() -> new RegraNegocioException(
                HttpStatus.NOT_FOUND,
                "NAO_ENCONTRADO",
                "Partida não encontrada."
            ));
    }

    private void exigirOrganizador(Partida partida, UUID usuarioId) {
        if (!partida.getCampeonato().pertenceA(usuarioId)) {
            throw new RegraNegocioException(
                HttpStatus.FORBIDDEN,
                "ACESSO_NEGADO",
                "Somente o organizador do campeonato pode realizar esta operação."
            );
        }
    }
}
