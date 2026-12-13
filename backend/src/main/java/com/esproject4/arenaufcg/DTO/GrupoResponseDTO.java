package com.esproject4.arenaufcg.DTO;

import java.util.List;
import com.esproject4.arenaufcg.DTO.PartidaResponseDTO.TimeResumo;

public record GrupoResponseDTO(String grupo, List<TimeResumo> times) {}
