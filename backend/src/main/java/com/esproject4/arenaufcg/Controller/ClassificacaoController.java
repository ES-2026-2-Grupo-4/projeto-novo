package com.esproject4.arenaufcg.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.esproject4.arenaufcg.DTO.ClassificacaoResponseDTO;
import com.esproject4.arenaufcg.Service.ClassificacaoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/championships/{championshipId}/standings")
public class ClassificacaoController {

    private final ClassificacaoService classificacaoService;

    @GetMapping
    public ResponseEntity<List<ClassificacaoResponseDTO>> consultar(
            @PathVariable UUID championshipId,
            @RequestParam(required = false) String grupo) {

        return ResponseEntity.ok(
                classificacaoService.consultarDTO(
                        championshipId, grupo));
    }
}