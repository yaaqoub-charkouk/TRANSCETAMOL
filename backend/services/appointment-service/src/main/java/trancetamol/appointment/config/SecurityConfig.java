package trancetamol.appointment.config;

// import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

// import org.springframework.web.cors.CorsConfiguration;
// import org.springframework.web.cors.CorsConfigurationSource;
// import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/*Exercise 1 — Understand SecurityFilterChain
Task
Configure:
/api/public     → public
everything else → authenticated
Do not use JWT or Keycloak yet.
Postman
Test:
GET /api/public
GET /api/user
GET /api/admin
POST /api/users
DELETE /api/users/10
Record which requests produce:
200
401
Goal
Understand:
.requestMatchers(...).permitAll()
.anyRequest().authenticated()*/

//Exercise 1 — Understand SecurityFilterChain
// @Configuration
// public class SecurityConfig{

//     @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) {

//         return http
//         .authorizeHttpRequests(auth -> auth.requestMatchers("/api/public").permitAll().anyRequest().authenticated())
//         .build();
//     }
// }

/*
UserDetailsService
InMemoryUserDetailsManager
UserDetails
User.builder()
*/
// Exercise 2 — Create an in-memory user
@Configuration
public class SecurityConfig{
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        return http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/public")
            .permitAll()
            .anyRequest()
            .authenticated())
            .build();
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