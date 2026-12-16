import axios, {
  AxiosError,
  AxiosInstance,
  InternalAxiosRequestConfig,
} from "axios";
import { authStorage } from "./auth";

const baseURL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8081/api/v1";

/**
 * Typed Axios instance configured with JWT request interceptor
 * and 401 redirect response interceptor.
 */
export const apiClient: AxiosInstance = axios.create({
  baseURL,
  headers: {
    "Content-Type": "application/json",
  },
  timeout: 15000,
});

// Request Interceptor: Attach JWT Bearer token
apiClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = authStorage.getToken();
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error: AxiosError) => {
    return Promise.reject(error);
  }
);

// Response Interceptor: Handle 401 Unauthorized redirect
apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    if (error.response && error.response.status === 401) {
      // Jeton expiré ou invalide : on ferme la session (y compris le cookie lu par le middleware)
      const hadSession = !!authStorage.getToken();
      authStorage.clear();
      if (typeof window !== "undefined" && hadSession) {
        const currentPath = window.location.pathname;
        fetch("/api/auth/logout", { method: "POST" }).finally(() => {
          if (currentPath !== "/login") {
            window.location.href = `/login?redirect=${encodeURIComponent(currentPath)}`;
          }
        });
      }
    }
    return Promise.reject(error);
  }
);

export default apiClient;

