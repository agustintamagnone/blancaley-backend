package com.ventas.blancaley.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        CorsConfiguration cfg = new CorsConfiguration();

        // 🔒 Lista explícita de orígenes permitidos
        cfg.setAllowedOrigins(List.of(
                "https://blancaleypinturas.com.ar",
                "https://www.blancaleypinturas.com.ar",
                "https://blancaley-frontend.vercel.app",
                "https://blancaley-frontend-git-develop-agustintamagnones-projects.vercel.app/",
                "https://blancaley-local.vercel.app/",
                "http://localhost:3000"
        ));

        cfg.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        cfg.setExposedHeaders(List.of("Location"));
        cfg.setAllowCredentials(false); // poné true solo si usás cookies/sesión
        cfg.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);

        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE); // corre primero, agrega headers incluso en errores
        return bean;
    }
}
