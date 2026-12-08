package com.esproject4.arenaufcg.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

// Consulta pública do chaveamento (T07): o GET /bracket não exige login.
@Configuration
public class ConsultaChaveamentoConfig {

    @Bean
    WebSecurityCustomizer consultaPublicaDoChaveamento() {
        var consulta = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/v1/championships/{championshipId}/bracket");
        return web -> web.ignoring().requestMatchers(consulta);
    }
}