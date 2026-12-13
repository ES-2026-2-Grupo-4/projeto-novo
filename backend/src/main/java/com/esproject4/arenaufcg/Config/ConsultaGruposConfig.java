package com.esproject4.arenaufcg.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
public class ConsultaGruposConfig {
    @Bean
    WebSecurityCustomizer consultaPublicaDeGrupos() {
        var consulta = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/v1/championships/{championshipId}/groups");
        return web -> web.ignoring().requestMatchers(consulta);
    }
}
