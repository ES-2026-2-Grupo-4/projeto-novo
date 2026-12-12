package com.esproject4.arenaufcg.DTO;

// Situação do botão "Seguir": se o usuário já segue e quantos seguidores o alvo tem (T12).
public record SituacaoSeguimentoDTO(boolean seguindo, long seguidores) {
}