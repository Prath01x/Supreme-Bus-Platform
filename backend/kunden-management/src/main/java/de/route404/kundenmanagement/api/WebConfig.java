package de.route404.kundenmanagement.api;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS Konfiguration - erlaubt Frontend-Zugriff auf Backend.
 * Wichtig: Authorization Header muss erlaubt sein, sonst kann Frontend
 * den Token nicht mitschicken!
 */
@Configuration
public class WebConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                registry.addMapping("/api/**")
                        // Erlaubte Origins (Frontend URLs)
                        .allowedOrigins(
                                "http://localhost:63342",  // IntelliJ Live Server
                                "http://localhost:3000",   // Falls ihr React o.ä. nutzt
                                "http://127.0.0.1:5500",    // VS Code Live Server
                                "http://localhost:8081",
                                "http://localhost:8082",
                                "http://localhost:8083",
                                "http://localhost:8084"
                        )
                        // Erlaubte HTTP Methoden
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        // Erlaubte Headers - WICHTIG: Authorization muss dabei sein!
                        .allowedHeaders("*")
                        // Authorization Header muss exposed werden sonst sieht Frontend ihn nicht
                        .exposedHeaders("Authorization");
            }
        };
    }
}