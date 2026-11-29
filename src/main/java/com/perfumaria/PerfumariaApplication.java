package com.perfumaria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class PerfumariaApplication {

    public static void main(String[] args) {
        // As datas sao gravadas como horario de Brasilia (LocalDateTime) e o Hibernate usa
        // jdbc.time_zone=UTC: com a JVM em outro fuso, leitura e SQL divergiriam em horas.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(PerfumariaApplication.class, args);
    }
}
