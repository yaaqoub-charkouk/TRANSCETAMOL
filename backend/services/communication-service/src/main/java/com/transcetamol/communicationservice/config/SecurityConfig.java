package com.transcetamol.communicationservice.config;

import com.transcetamol.communicationservice.security.KeycloakAuthorities;
import org.springframework.http.HttpMethod;
import org.springframework.core.annotation.Order;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableConfigurationProperties({ChatProperties.class, NotificationProperties.class})
public class SecurityConfig {
    @Bean
    JwtAuthenticationConverter chatJwtConverter(KeycloakAuthorities authorities) {
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    @Bean
    @Order(2)
    SecurityFilterChain chatSecurity(HttpSecurity http, JwtAuthenticationConverter converter) throws Exception {
        // REST uses bearer JWTs. The /ws transport authenticates separately on STOMP CONNECT.
        return http.csrf(csrf -> csrf.disable())
            .cors(cors -> {})
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/internal/notifications", "/internal/events/batch").authenticated()
                .requestMatchers("/actuator/health", "/ws").permitAll()
                .requestMatchers("/api/chat/**").hasAnyRole("DOCTOR", "PATIENT")
                .requestMatchers(HttpMethod.GET, "/internal/dashboard/patient").hasRole("PATIENT")
                .requestMatchers(HttpMethod.GET, "/api/notifications").hasAnyRole("DOCTOR", "PATIENT", "SECRETARY")
                .requestMatchers(HttpMethod.PUT, "/api/notifications/*/read").hasAnyRole("DOCTOR", "PATIENT", "SECRETARY")
                .anyRequest().denyAll())
            .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
            .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(ChatProperties properties) {
        var config = new CorsConfiguration();
        config.setAllowedOrigins(properties.getAllowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
