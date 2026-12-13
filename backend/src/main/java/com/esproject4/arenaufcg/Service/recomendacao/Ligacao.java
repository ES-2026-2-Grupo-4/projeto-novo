package com.esproject4.arenaufcg.Service.recomendacao;

import java.util.UUID;

// Uma ligação entre dois alvos, lida do banco pelo DispensaRecomendacaoRepository (T16).
// O sentido é o da consulta: time → campeonato, campeonato → time, atleta → time ou time → atleta.
public record Ligacao(UUID origemId, UUID destinoId) {
}
