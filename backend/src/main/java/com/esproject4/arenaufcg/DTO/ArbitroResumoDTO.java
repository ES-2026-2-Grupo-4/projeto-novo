package com.esproject4.arenaufcg.DTO;

import java.util.UUID;
import com.esproject4.arenaufcg.Model.User;

public record ArbitroResumoDTO(
        UUID id,
        String nome,
        String email) {
    public static ArbitroResumoDTO de(User user) {
        return new ArbitroResumoDTO(
                user.getId(),
                user.getName(),
                user.getEmail() != null ? user.getEmail().toString() : null);
    }
}