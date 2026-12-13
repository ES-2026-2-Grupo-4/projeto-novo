package com.esproject4.arenaufcg.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex
                // anônimo em rota protegida recebe 401 (e não 403)
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> auth
                // ---- Leituras públicas (T05) ----
                .requestMatchers(HttpMethod.GET, "/api/v1/standings/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/matches/*/statistics").permitAll()
                // Súmula: o filtro libera; a regra "restrita se RASCUNHO" fica no SumulaService
                .requestMatchers(HttpMethod.GET, "/api/v1/matches/*/scoresheet").permitAll()

                // ---- Escrita da súmula: exige login (papel checado via @PreAuthorize) ----
                .requestMatchers(HttpMethod.POST, "/api/v1/matches/*/scoresheet/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/v1/matches/*/scoresheet").authenticated()

                // ---- T09 ----
                .requestMatchers(HttpMethod.GET, "/api/v1/championships/*/standings").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/v1/matches/*/statistics").authenticated()

                // ---- Demais regras da T03 entram aqui, antes do anyRequest ----

                .anyRequest().authenticated()
            );

        // Se a T03 tem filtro JWT, registre aqui:
        // http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/v1/auth/**", "/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/championships/public", "/api/v1/championships/open")
                        .permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .anyRequest().permitAll()); // Validação de Bearer Token ocorre via UsuarioAutenticado /
                                                    // AuthService

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}