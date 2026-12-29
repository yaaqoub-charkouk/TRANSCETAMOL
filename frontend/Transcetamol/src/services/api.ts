import keycloak from "./keycloak";

export class ApiError extends Error {
  readonly status: number;

  constructor(response: Response) {
    super(`API Error: ${response.statusText}`);
    this.status = response.status;
  }
}

export async function secureResponse(
  endpoint: string,
  options: RequestInit = {},
) {
  try {
    await keycloak.updateToken(30);
  } catch (err) {
    console.error("Failed to refresh Keycloak token", err);
    keycloak.logout();
    throw new Error("Authentication failed", { cause: err });
  }
  const headers: HeadersInit = {
    ...options.headers,
    Authorization: `Bearer ${keycloak.token}`,
    "X-User-Id": keycloak.tokenParsed?.sub || "",
  };

  if (!(options.body instanceof FormData)) {
    (headers as Record<string, string>)["Content-Type"] = "application/json";
  }

  const response = await fetch(
    `${import.meta.env.VITE_API_GATEWAY_URL}/api${endpoint}`,
    {
      ...options,
      headers,
    },
  );
  if (!response.ok) {
    throw new ApiError(response);
  }

  return response;
}

export async function secureFetch(endpoint: string, options: RequestInit = {}) {
  const response = await secureResponse(endpoint, options);
  const body = await response.text();
  return body ? JSON.parse(body) : undefined;
}

export async function getEmailStatus(email: string) {
  const response = await fetch(
    `${import.meta.env.VITE_API_GATEWAY_URL}/api/registration/email-status/${email}`,
  );
  return response.json();
}
