package com.esproject4.arenaufcg.Service;

import org.springframework.security.core.Authentication;

import com.esproject4.arenaufcg.DTO.RegistrarSumulaRequestDTO;
import com.esproject4.arenaufcg.DTO.SumulaResponseDTO;


public interface SumulaService {
    SumulaResponseDTO salvarRascunho(Long matchId, RegistrarSumulaRequestDTO request);
    SumulaResponseDTO consultar(Long matchId, Authentication authentication);
    SumulaResponseDTO finalizar(Long matchId);
}
