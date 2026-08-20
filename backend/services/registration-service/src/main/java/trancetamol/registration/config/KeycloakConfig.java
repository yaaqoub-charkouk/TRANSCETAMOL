// package trancetamol.registration.config;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.keycloak.OAuth2Constants;
// import org.keycloak.admin.client.Keycloak;
// import org.keycloak.admin.client.KeycloakBuilder;

// @Configuration
// public class KeycloakConfig {

//     @Bean
//     public Keycloak keycloak(KeycloakAdminProperties props) {

//         return KeycloakBuilder.builder()

//                 .serverUrl(props.serverUrl())

//                 .realm(props.realm())

//                 .clientId(props.clientId())

//                 .clientSecret(props.clientSecret())

//                 .grantType(OAuth2Constants.CLIENT_CREDENTIALS)

//                 .build();
//     }

// }