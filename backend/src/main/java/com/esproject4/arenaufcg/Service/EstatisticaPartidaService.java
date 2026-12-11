package com.esproject4.arenaufcg.Service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Model.EstatisticaAtletaPartida;
import com.esproject4.arenaufcg.Model.EstatisticaTimePartida;
import com.esproject4.arenaufcg.Model.Sumula;
import com.esproject4.arenaufcg.Repository.EstatisticaAtletaPartidaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EstatisticaPartidaService {

    private final EstatisticaAtletaPartidaRepository estatisticaRepository;

    @Transactional
    public void consolidarEstatisticas(Sumula sumula) {
        UUID partidaId = sumula.getPartidaId();

        List<EstatisticaAtletaPartida> anteriores =
                estatisticaRepository.findByPartidaId(partidaId);

        estatisticaRepository.deleteAll(anteriores);
        estatisticaRepository.flush();

        List<EstatisticaAtletaPartida> consolidadas =
                EstatisticaAtletaPartida.consolidarEventos(
                        partidaId,
                        sumula.getEventos());

        estatisticaRepository.saveAll(consolidadas);
    }

    @Transactional(readOnly = true)
    public List<EstatisticaAtletaPartida> consultarIndividuais(
            UUID partidaId) {

        return estatisticaRepository.findByPartidaId(partidaId);
    }

    @Transactional(readOnly = true)
    public List<EstatisticaTimePartida> consultarColetivas(
            UUID partidaId) {

        List<EstatisticaAtletaPartida> individuais =
                estatisticaRepository.findByPartidaId(partidaId);

        return EstatisticaTimePartida.consolidar(
                partidaId, individuais);
    }
}