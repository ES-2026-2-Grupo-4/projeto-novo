package com.esproject4.arenaufcg.Controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.esproject4.arenaufcg.DTO.ChaveamentoResponseDTO;
import com.esproject4.arenaufcg.Service.ConsultaChaveamentoService;

// T07 (João Victor): consulta pública da chave do mata-mata.
@RestController
@RequestMapping("/api/v1")
public class ChaveamentoController {

    private final ConsultaChaveamentoService consultaChaveamentoService;

    public ChaveamentoController(ConsultaChaveamentoService consultaChaveamentoService) {
        this.consultaChaveamentoService = consultaChaveamentoService;
    }

    @GetMapping("/championships/{championshipId}/bracket")
    public ChaveamentoResponseDTO chaveamento(@PathVariable("championshipId") UUID championshipId) {
        return consultaChaveamentoService.montar(championshipId);
    }
}