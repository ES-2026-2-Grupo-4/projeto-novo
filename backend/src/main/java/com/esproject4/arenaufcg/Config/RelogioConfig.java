package com.esproject4.arenaufcg.Config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Relógio único da aplicação. Os services recebem o Clock para que os testes possam fixar o "agora".
@Configuration
public class RelogioConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
