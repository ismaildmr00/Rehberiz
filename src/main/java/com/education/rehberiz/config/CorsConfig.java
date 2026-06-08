package com.education.rehberiz.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class CorsConfig {

  // ─────────────────────────────────────────
  // CORS ayarları
  // Frontend (React/Vue vb.) farklı port'tan istek atabilsin
  // ─────────────────────────────────────────
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {

    CorsConfiguration config = new CorsConfiguration();

    // Tüm origin'lere izin ver
    // Production'da: List.of("http://localhost:5173", "https://rehberiz.com")
    config.setAllowedOriginPatterns(List.of("*"));

    // İzin verilen HTTP metodları
    config.setAllowedMethods(List.of(
        "GET",
        "POST",
        "PUT",
        "DELETE",
        "PATCH",
        "OPTIONS"
    ));

    // İzin verilen header'lar
    config.setAllowedHeaders(List.of("*"));

    // Cookie/credential gönderilmesine izin ver
    config.setAllowCredentials(true);

    // Preflight cache süresi (saniye)
    config.setMaxAge(3600L);

    // Tüm endpoint'lere uygula
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);

    return source;
  }
}