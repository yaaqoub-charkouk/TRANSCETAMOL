package trancetamol.appointment.config;

// import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// import org.springframework.security.config.Customizer;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

// import org.springframework.web.cors.CorsConfiguration;
// import org.springframework.web.cors.CorsConfigurationSource;
// import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


@Configuration
public class SecurityConfig{
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
         http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/appointment/fill/**").permitAll()
            .anyRequest()
            .authenticated());
         http.csrf(csrf-> csrf.disable());

         http.oauth2ResourceServer(oauth -> oauth
                 .jwt(Customizer.withDefaults()));
         return http.build();
    }
}


















// @Configuration
// public class SecurityConfig {

//     @Bean
//     SecurityFilterChain security(HttpSecurity http) throws Exception {

//         http
//             .cors(Customizer.withDefaults())
//             .csrf(csrf -> csrf.disable())
//             // .authorizeHttpRequests(auth -> auth
//             // .requestMatchers("/appointments").permitAll())
//             .authorizeHttpRequests(auth -> auth
//             .anyRequest().authenticated()
//             )
//             .oauth2ResourceServer(oauth ->
//                 oauth.jwt(Customizer.withDefaults())
//             );

//         return http.build();
//     }

//     @Bean
//     CorsConfigurationSource corsConfigurationSource() {

//         CorsConfiguration config = new CorsConfiguration();

//         config.setAllowedOrigins(List.of("http://localhost:5173"));
//         config.setAllowedMethods(List.of("*"));
//         config.setAllowedHeaders(List.of("*"));

//         UrlBasedCorsConfigurationSource source =
//                 new UrlBasedCorsConfigurationSource();

//         source.registerCorsConfiguration("/**", config);

//         return source;
//     }
// }