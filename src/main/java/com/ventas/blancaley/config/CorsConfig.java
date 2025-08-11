package com.ventas.blancaley.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        // Si NO usás cookies/sesiones desde el front, dejá credentials en false
                        .allowedOriginPatterns(
                                "https://blancaleypinturas.com.ar",
                                "https://www.blancaleypinturas.com.ar",
                                "https://blancaley-frontend.vercel.app",
                                "http://localhost:3000"
                        )
                        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .exposedHeaders("Location")
                        .allowCredentials(true)   // poné true SOLO si vas a usar cookies
                        .maxAge(3600);
            }
        };
    }
}
