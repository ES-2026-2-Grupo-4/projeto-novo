package com.esproject4.arenaufcg.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnaliseEstatisticaService {

    private final CampeonatoRepository campeonatoRepository;

    public List<Campeonato> validarCampeonatosComparacao(
            List<UUID> championshipIds) {

        if (championshipIds == null || championshipIds.size() < 2) {
            throw new RegraNegocioException(
                    HttpStatus.BAD_REQUEST,
                    "DADOS_INVALIDOS",
                    "Informe pelo menos dois campeonatos.");
        }

        if (championshipIds.contains(null)
                || new HashSet<>(championshipIds).size()
                != championshipIds.size()) {

            throw new RegraNegocioException(
                    HttpStatus.BAD_REQUEST,
                    "DADOS_INVALIDOS",
                    "Os campeonatos devem ser distintos e válidos.");
        }

        List<Campeonato> campeonatos = new ArrayList<>();

        for (UUID campeonatoId : championshipIds) {

            Campeonato campeonato = campeonatoRepository
                    .findByIdAndAtivoTrue(campeonatoId)
                    .orElseThrow(() -> new RegraNegocioException(
                            HttpStatus.NOT_FOUND,
                            "NAO_ENCONTRADO",
                            "Campeonato não encontrado: " + campeonatoId));

            campeonatos.add(campeonato);
        }

        Modalidade modalidade = campeonatos.get(0).getModalidade();

        for (Campeonato campeonato : campeonatos) {
            if (campeonato.getModalidade() != modalidade) {
                throw new RegraNegocioException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "MODALIDADES_INCOMPATIVEIS_COMPARACAO",
                        "Os campeonatos devem possuir a mesma modalidade.");
            }
        }

        return campeonatos;
    }
}