import { ROLE_SESSION_KEY, TOKEN_SESSION_KEY } from "../../application/contexts/AuthContext";

export class HttpError extends Error {
  public readonly status: number;
  public readonly code?: string;
  public readonly data: unknown;

  constructor(status: number, message: string, data?: unknown, code?: string) {
    super(message);
    this.name = "HttpError";
    this.status = status;
    this.code = code;
    this.data = data;
  }
}

interface RequestOptions extends Omit<RequestInit, "body"> {
  body?: unknown;
  requiresAuth?: boolean;
}

const BASE_URL = (import.meta.env.VITE_API_URL || "http://localhost:8080/api/v1").replace(/\/$/, "");

async function request<T>(endpoint: string, options: RequestOptions = {}): Promise<T> {
  const { body, requiresAuth = false, headers, ...customConfig } = options;

  const requestHeaders = new Headers(headers);
  requestHeaders.set("Accept", "application/json");

  if (body !== undefined) {
    requestHeaders.set("Content-Type", "application/json");
  }

  if (requiresAuth) {
    const token = sessionStorage.getItem(TOKEN_SESSION_KEY);
    if (!token) {
      throw new HttpError(401, "Sessão expirada ou usuário não autenticado.", null, "NAO_AUTENTICADO");
    }
    requestHeaders.set("Authorization", `Bearer ${token}`);
  }

  const normalizedEndpoint = endpoint.startsWith("/") ? endpoint : `/${endpoint}`;

  const response = await fetch(`${BASE_URL}${normalizedEndpoint}`, {
    ...customConfig,
    headers: requestHeaders,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (response.status === 204) {
    return undefined as T;
  }

  const isJson = response.headers.get("content-type")?.includes("application/json");
  const data = isJson ? await response.json() : null;

  if (!response.ok) {
    if (response.status === 401 && requiresAuth) {
      sessionStorage.removeItem(TOKEN_SESSION_KEY);
      sessionStorage.removeItem(ROLE_SESSION_KEY);
    }

    const record = data && typeof data === "object" ? (data as Record<string, unknown>) : null;
    const errorMessage =
      (record && typeof record.mensagem === "string" && record.mensagem) ||
      (record && typeof record.message === "string" && record.message) ||
      `Erro HTTP ${response.status}`;
    const errorCode = record && typeof record.codigo === "string" ? record.codigo : undefined;

    throw new HttpError(response.status, errorMessage, data, errorCode);
  }

  return data as T;
}

export const apiClient = {
  get: <T>(endpoint: string, options?: RequestOptions) => request<T>(endpoint, { ...options, method: "GET" }),

  post: <T>(endpoint: string, body?: unknown, options?: RequestOptions) =>
    request<T>(endpoint, { ...options, method: "POST", body }),

  put: <T>(endpoint: string, body?: unknown, options?: RequestOptions) =>
    request<T>(endpoint, { ...options, method: "PUT", body }),

  patch: <T>(endpoint: string, body?: unknown, options?: RequestOptions) =>
    request<T>(endpoint, { ...options, method: "PATCH", body }),

  delete: <T>(endpoint: string, options?: RequestOptions) => request<T>(endpoint, { ...options, method: "DELETE" }),
};