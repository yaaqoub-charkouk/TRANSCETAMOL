import Keycloak from "keycloak-js";

const keycloak = new Keycloak({
  url: "http://localhost:9090",
  realm: "ft_transcetamol",
  clientId: "frontend_service",
});

export default keycloak;
