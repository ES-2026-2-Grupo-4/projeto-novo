package com.esproject4.arenaufcg.Model;
/**
 * Parcial de um período, set ou tempo da partida.
 * Fica guardada dentro da coluna JSONB "partials" da súmula.
 */
public record Parcial(int periodo, int casa, int visitante) { }
