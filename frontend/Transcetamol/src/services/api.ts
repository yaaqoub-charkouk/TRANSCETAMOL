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

export async function secureUpload(
  endpoint: string,
  formData: FormData,
  onProgress?: (percent: number) => void,
) {
  try {
    await keycloak.updateToken(30);
  } catch (err) {
    console.error("Failed to refresh Keycloak token", err);
    keycloak.logout();
    throw new Error("Authentication failed", { cause: err });
  }

  return new Promise<unknown>((resolve, reject) => {
    const xhr = new XMLHttpRequest();
    xhr.open("POST", `${import.meta.env.VITE_API_GATEWAY_URL}/api${endpoint}`);
    xhr.setRequestHeader("Authorization", `Bearer ${keycloak.token}`);
    xhr.setRequestHeader("X-User-Id", keycloak.tokenParsed?.sub || "");

    onProgress?.(0);

    xhr.upload.onprogress = (event) => {
      if (event.lengthComputable && event.total > 0) {
        const percent = Math.min(
          100,
          Math.round((event.loaded / event.total) * 100),
        );
        onProgress?.(percent);
      }
    };

    xhr.onload = () => {
      if (xhr.status >= 200 && xhr.status < 300) {
        onProgress?.(100);
        resolve(xhr.responseText ? JSON.parse(xhr.responseText) : undefined);
        return;
      }
      reject(
        new ApiError(
          new Response(xhr.responseText, {
            status: xhr.status,
            statusText: xhr.statusText || "Upload failed",
          }),
        ),
      );
    };

    xhr.onerror = () => {
      reject(new Error("Network error while uploading file"));
    };

    xhr.onabort = () => {
      reject(new Error("Upload cancelled"));
    };

    xhr.send(formData);
  });
}

export async function getEmailStatus(email: string) {
  const response = await fetch(
    `${import.meta.env.VITE_API_GATEWAY_URL}/api/registration/email-status/${email}`,
  );
  return response.json();
}
