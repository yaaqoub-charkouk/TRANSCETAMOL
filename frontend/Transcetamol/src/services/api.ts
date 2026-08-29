import keycloak from "./keycloak";

export async function secureFetch(endpoint: string, options: RequestInit = {}) {
  if (!keycloak.isTokenExpired()) {
    try {
      await keycloak.updateToken(30);
    } catch (err) {
      console.error("Failed to refresh Keycloak token", err);
      keycloak.logout();
      throw new Error("Authentication failed", { cause: err });
    }
  }
  const headers = {
    ...options.headers,
    "Content-Type": "application/json",
    Authorization: `Bearer ${keycloak.token}`,
  };
  const response = await fetch(`http://localhost:8080/api${endpoint}`, {
    ...options,
    headers,
  });
  if (!response.ok) {
    throw new Error(`API Error: ${response.statusText}`);
  }
  return response.json();
}
