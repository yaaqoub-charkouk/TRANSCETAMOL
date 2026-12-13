package trancetamol.appointment.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// import org.springframework.security.config.Customizer;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import trancetamol.appointment.service.KeycloakRealmRoleConverter;


@Configuration
@EnableMethodSecurity
public class SecurityConfig{


    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                new KeycloakRealmRoleConverter()
        );
        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception{
         http.csrf(AbstractHttpConfigurer::disable)
//ADTODO: WHY HttpMethod.GET,??
         .authorizeHttpRequests(auth -> auth
                 .requestMatchers(
                         HttpMethod.GET,
                         "/internal/patients/*/dashboard"
                 ).authenticated()
                .requestMatchers("/api/appointment/**")
                .authenticated()
                .anyRequest().denyAll()
        );

         http.oauth2ResourceServer(oauth ->
                 oauth.jwt(jwt ->
                         jwt.jwtAuthenticationConverter(
                                 jwtAuthenticationConverter
                         )
                 )
         );
         return http.build();
    }
}