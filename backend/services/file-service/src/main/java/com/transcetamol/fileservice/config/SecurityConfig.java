package com.transcetamol.fileservice.config;

import com.transcetamol.fileservice.security.FileTokenValidator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
@EnableConfigurationProperties(FileSecurityProperties.class)
public class SecurityConfig {
    private static final String[] USER_ROLES = {
        "PATIENT", "DOCTOR", "DOCTOR_APPLICANT", "RESPONSIBLE", "SECRETARY", "ADMIN"
    };

    @Bean
    JwtDecoder fileJwtDecoder(FileSecurityProperties properties) {
        var decoder = NimbusJwtDecoder.withJwkSetUri(properties.getJwkSetUri()).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(properties.getIssuer()),
                new FileTokenValidator()));
        return decoder;
    }

    @Bean
    JwtAuthenticationConverter fileJwtConverter() {
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Object realm = jwt.getClaims().get("realm_access");
            if (!(realm instanceof Map<?, ?> claims)
                    || !(claims.get("roles") instanceof Collection<?> roles)) {
                return List.of();
            }
            return roles.stream().filter(String.class::isInstance).map(String.class::cast)
                    .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role)).toList();
        });
        return converter;
    }

    @Bean
    SecurityFilterChain fileSecurity(HttpSecurity http, JwtAuthenticationConverter converter,
                                     FileSecurityProperties properties) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                    .requestMatchers(HttpMethod.GET, "/internal/files/doctors/*/profile-picture").permitAll()
                    .requestMatchers(HttpMethod.GET, "/internal/files/{id}/content", "/internal/files/{id}/proof-name").access((authentication, context) -> {
                        var principal = authentication.get();
                        boolean permitted = principal instanceof JwtAuthenticationToken jwt
                                && principal.isAuthenticated()
                                && properties.getAdministrationClientId().equals(jwt.getToken().getClaimAsString("azp"))
                                && ("service-account-" + properties.getAdministrationClientId()).equals(
                                        jwt.getToken().getClaimAsString("preferred_username"));
                        return new AuthorizationDecision(permitted);
                    })
                    .requestMatchers(HttpMethod.GET, "/internal/files/{id}/verification-content").access((authentication, context) -> {
                        var principal = authentication.get();
                        String client = properties.getVerificationClientId();
                        String account = properties.getVerificationServiceAccount();
                        if (account == null || account.isBlank()) account = "service-account-" + client;
                        return new AuthorizationDecision(principal instanceof JwtAuthenticationToken jwt
                                && principal.isAuthenticated()
                                && client.equals(jwt.getToken().getClaimAsString("azp"))
                                && account.equals(jwt.getToken().getClaimAsString("preferred_username"))
                                && hasMetadataPermission(jwt, properties.getMetadataRoleClientId()));
                    })
                    .requestMatchers(HttpMethod.GET, "/internal/files/{id}/metadata").access((authentication, context) -> {
                        var principal = authentication.get();
                        boolean permitted = principal instanceof JwtAuthenticationToken jwt
                                && principal.isAuthenticated()
                                && properties.getVerificationClientId().equals(jwt.getToken().getClaimAsString("azp"))
                                && hasMetadataPermission(jwt, properties.getMetadataRoleClientId());
                        return new AuthorizationDecision(permitted);
                    })
                    .requestMatchers(HttpMethod.GET, "/api/files/admin/users/*/profile-picture").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/files/{id}/admin").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/api/files/upload").hasAnyRole(USER_ROLES)
                    .requestMatchers(HttpMethod.GET, "/api/files/{id}/content", "/api/files/{id}/metadata").hasAnyRole(USER_ROLES)
                    .requestMatchers(HttpMethod.PUT, "/api/files/{id}/archive", "/api/files/{id}/restore", "/api/files/{id}/delete").hasAnyRole(USER_ROLES)
                    .requestMatchers(HttpMethod.DELETE, "/api/files/{id}").hasAnyRole(USER_ROLES)
                    .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
                .build();
    }

    private boolean hasMetadataPermission(JwtAuthenticationToken authentication, String roleClientId) {
        Object resources = authentication.getToken().getClaims().get("resource_access");
        return resources instanceof Map<?, ?> clients
                && clients.get(roleClientId) instanceof Map<?, ?> client
                && client.get("roles") instanceof Collection<?> roles
                && roles.contains("FILE_METADATA_READ");
    }

}
