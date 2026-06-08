package com.education.rehberiz.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AppConfig {

  // ─────────────────────────────────────────
  // ObjectMapper — ResourceService'de inject ediliyor
  // JavaTimeModule → LocalDate, LocalDateTime JSON desteği
  // @Primary → Spring Boot'un kendi ObjectMapper'ı ile çakışmasın
  // ─────────────────────────────────────────
  @Bean
  @Primary
  public ObjectMapper objectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    return mapper;
  }
}
