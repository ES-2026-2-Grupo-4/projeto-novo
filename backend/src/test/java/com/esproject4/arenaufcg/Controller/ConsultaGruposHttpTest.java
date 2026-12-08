package com.esproject4.arenaufcg.Controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.esproject4.arenaufcg.Config.ConsultaGruposConfig;
import com.esproject4.arenaufcg.DTO.GrupoResponseDTO;
import com.esproject4.arenaufcg.DTO.PartidaResponseDTO.TimeResumo;
import com.esproject4.arenaufcg.Service.ConsultaPartidasService;
import com.esproject4.arenaufcg.Service.GeracaoPartidasService;

@WebMvcTest(PartidaController.class)
@Import(ConsultaGruposConfig.class)
class ConsultaGruposHttpTest {
    @Autowired MockMvc mvc;
    @MockitoBean ConsultaPartidasService consulta;
    @MockitoBean GeracaoPartidasService geracao;
    @MockitoBean UsuarioAutenticado usuario;

    @Test
    void devePermitirConsultaDeGruposSemToken() throws Exception {
        UUID campeonato = UUID.randomUUID();
        UUID time = UUID.randomUUID();
        when(consulta.grupos(campeonato)).thenReturn(List.of(
                new GrupoResponseDTO("A", List.of(new TimeResumo(time, "Computação", "COMP")))));

        mvc.perform(get("/api/v1/championships/{id}/groups", campeonato))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].grupo").value("A"))
                .andExpect(jsonPath("$[0].times[0].id").value(time.toString()))
                .andExpect(jsonPath("$[0].times[0].nome").value("Computação"))
                .andExpect(jsonPath("$[0].times[0].sigla").value("COMP"));
    }
}
