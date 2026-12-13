package com.esproject4.arenaufcg.Service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.ArbitroResumoDTO;
import com.esproject4.arenaufcg.Model.UserRole;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.UserRepository;

@Service
public class ArbitragemPartidaService {

    private final UserRepository userRepository;

    public ArbitragemPartidaService(
            UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<ArbitroResumoDTO> listarArbitrosDisponiveis() {
        return userRepository.findByRoleAndActiveTrueOrderByNameAsc(UserRole.ARBITRO).stream()
                .map(ArbitroResumoDTO::de)
                .toList();
    }
}