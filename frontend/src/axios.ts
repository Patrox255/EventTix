import axios, { type AxiosRequestConfig } from "axios";
import { router } from "./main";
import { getCookie } from "./lib/utils";

const config: AxiosRequestConfig = {
  withCredentials: true,
  xsrfCookieName: "XSRF-TOKEN",
  xsrfHeaderName: "X-XSRF-TOKEN",
};

const baseUrl = "http://localhost:8080";

export const api = axios.create({
  baseURL: baseUrl,
  headers: {
    "Content-Type": "application/json",
  },
  ...config,
});

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      try {
        await axios.post(`${baseUrl}/users/refresh-token`, {}, config);

        return api(originalRequest);
      } catch (refreshError) {
        localStorage.removeItem("access-token");
        await router.navigate("/login");
        return Promise.reject(refreshError);
      }
    }
    return Promise.reject(error);
  },
);

api.interceptors.request.use((config) => {
  const token = getCookie("XSRF-TOKEN");
  console.log(token);
  if (token) {
    config.headers["X-XSRF-TOKEN"] = decodeURIComponent(token);
  }
  return config;
});
