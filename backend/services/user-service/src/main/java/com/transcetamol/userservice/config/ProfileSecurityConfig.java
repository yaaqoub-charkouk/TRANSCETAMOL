package com.transcetamol.userservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.cors.*;
import java.util.*;

@Configuration
public class ProfileSecurityConfig {
    @Bean
    SecurityFilterChain profileSecurity(HttpSecurity http) throws Exception {
        return http.csrf(c -> c.disable()).cors(c -> {})
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/user/doctors/me")
                        .access((authentication, context) -> {
                            var principal = authentication.get();
                            if (!(principal instanceof JwtAuthenticationToken token) || !token.isAuthenticated()) {
                                return new AuthorizationDecision(false);
                            }
                            Map<String, Object> realm = token.getToken().getClaimAsMap("realm_access");
                            boolean allowed = realm != null && realm.get("roles") instanceof Collection<?> roles
                                    && (roles.contains("DOCTOR") || roles.contains("DOCTOR_APPLICANT"));
                            return new AuthorizationDecision(allowed);
                        })
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/user/doctors/*/profile-picture").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/user/responsibles/me/patients").denyAll()
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/user/responsibles/me/patients/*").denyAll()
                        .requestMatchers("/internal/doctors/*/secretaries/active", "/internal/family/**", "/internal/care/**", "/internal/patients/family-candidates").authenticated()
                        .requestMatchers("/api/user/admin/**").authenticated()
                        .requestMatchers("/internal/users/*/phone-verification").denyAll()
                        .requestMatchers("/internal/friendships/**").authenticated()
                        .requestMatchers("/api/user/*/me", "/api/user/*/me/**").authenticated()
                        .anyRequest().permitAll())
                .oauth2ResourceServer(o -> o.jwt(j -> {})).build();
    }
    @Bean
    JwtDecoder jwtDecoder(@Value("${user-security.issuer}") String issuer,
                          @Value("${user-security.jwk-set-uri}") String jwks) {
        var decoder = NimbusJwtDecoder.withJwkSetUri(jwks).build();
        OAuth2TokenValidator<Jwt> subject = jwt -> {
            try { UUID.fromString(jwt.getSubject()); return OAuth2TokenValidatorResult.success(); }
            catch (Exception ex) { return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Invalid user subject", null)); }
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(issuer), subject));
        return decoder;
    }
//    @Bean
//    CorsConfigurationSource corsConfigurationSource(@Value("${user-security.allowed-origins:http://localhost:5173}") String origins) {
//        var config = new CorsConfiguration();
//        config.setAllowedOrigins(Arrays.asList(origins.split(",")));
//        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
//        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-User-Id", "X-User-Role"));
//        var source = new UrlBasedCorsConfigurationSource(); source.registerCorsConfiguration("/**", config); return source;
//    }
}
