package com.perfumaria.config;

import java.time.Clock;
import org.springframework.context.annotation.*;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration @EnableScheduling
public class RecuperacaoConfiguracao {
    @Bean public Clock recuperacaoClock() { return Clock.systemUTC(); }
}