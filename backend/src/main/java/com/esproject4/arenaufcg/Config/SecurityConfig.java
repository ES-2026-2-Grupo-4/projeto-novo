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
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        // Anônimo em rota protegida recebe 401 (e não 403)
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                        // ---- Preflight CORS e Infraestrutura ----
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // ---- Autenticação (T03) ----
                        .requestMatchers("/api/v1/auth/**", "/api/auth/**").permitAll()

                        // ---- Leituras públicas (T03, T05, T09) ----
                        .requestMatchers(HttpMethod.GET, "/api/v1/championships/public", "/api/v1/championships/open")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/championships/*/standings").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/standings/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/matches/*/statistics").permitAll()
                        // Súmula: o filtro libera; a regra "restrita se RASCUNHO" fica no SumulaService
                        .requestMatchers(HttpMethod.GET, "/api/v1/matches/*/scoresheet").permitAll()

                        // ---- Escrita protegida (T05, T09) ----
                        // Nota: exige que um filtro JWT popule o SecurityContext, caso contrário
                        // retornará 401
                        // ---- Escrita validada via AuthService / UsuarioAutenticado ----
                        .requestMatchers(HttpMethod.POST, "/api/v1/matches/*/scoresheet/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/matches/*/scoresheet").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/v1/matches/*/statistics").permitAll()

                        // ---- Demais rotas ----
                        // Validação de Bearer Token ocorre via UsuarioAutenticado / AuthService
                        .anyRequest().permitAll());

        // Se houver um filtro JWT na T03, descomente e registre-o abaixo:
        // http.addFilterBefore(jwtAuthFilter,
        // UsernamePasswordAuthenticationFilter.class);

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