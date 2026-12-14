package com.example.demo.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Ajusta o reduce estos rangos si quieres ser aún más estricto (ej. solo 127.0.0.1 y tu subred Docker)
    private static final List<String> PREFIJOS_PERMITIDOS = List.of(
            "127.0.0.1",
            "0:0:0:0:0:0:0:1",
            "::1",
            "10.",
            "192.168.",
            "172.16.", "172.17.", "172.18.", "172.19.",
            "172.20.", "172.21.", "172.22.", "172.23.",
            "172.24.", "172.25.", "172.26.", "172.27.",
            "172.28.", "172.29.", "172.30.", "172.31."
    );


    @Bean
    public AuthorizationManager<RequestAuthorizationContext> soloLocalYRedDocker() {
        return (authentication, context) -> {
            String remoteAddr = context.getRequest().getRemoteAddr();
            boolean permitido = esOrigenLocal(remoteAddr);
            return new AuthorizationDecision(permitido);
        };
    }

    private boolean esOrigenLocal(String ip) {
        if (ip == null || ip.isBlank()) {
            return false;
        }
        // Si viene encapsulada en IPv6 mapped IPv4 (ej: ::ffff:172.18.0.1)
        String limpia = ip.startsWith("::ffff:") ? ip.substring(7) : ip;
        return PREFIJOS_PERMITIDOS.stream().anyMatch(limpia::startsWith);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
            .cors(Customizer.withDefaults())   // <-- NUEVO
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .anyRequest().access(soloLocalYRedDocker())
            )
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable());

    return http.build();
}

@Bean
public CorsConfigurationSource corsConfigurationSource() {   // <-- NUEVO
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:5173"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT","PATCH", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("*"));

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
}
}