import { router } from "@/main";
import axios, { type AxiosRequestConfig } from "axios";

const config: AxiosRequestConfig = {
  withCredentials: true,
};

// In this application access token is only stored in dynamic memory to solidify security. On the other hand refresh token is stored in httpOnly cookie to prevent XSS attacks. This means that when the user refreshes the page, the access token will be lost and the user will have to log in again. To prevent this, we can use the refresh token to get a new access token when the user refreshes the page. This is done by sending a request to the backend to get a new access token using the refresh token stored in the
// httpOnly cookie. The backend will then send a new access token in the response from endpoint `/users/refresh-token`,
// which we can store in dynamic memory again.
export let accessToken: string | null = null;

const baseUrl = "http://localhost:8080";

export const setAccessToken = (token: string | null) => {
  accessToken = token;
};

export const api = axios.create({
  baseURL: baseUrl,
  headers: {
    "Content-Type": "application/json",
  },
  ...config,
});

api.interceptors.request.use(
  (config) => {
    if (accessToken) {
      config.headers.Authorization = `Bearer ${accessToken}`;
    }
    return config;
  },
  (error) => Promise.reject(error),
);

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      try {
        const response = await axios.post<string>(
          `${baseUrl}/users/refresh-token`,
          {},
          config,
        );

        const newAccessToken = response.data;
        setAccessToken(newAccessToken);
        originalRequest.headers.Authorization = `Bearer ${newAccessToken}`;

        return api(originalRequest);
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
      } catch (refreshError) {
        setAccessToken(null);
        await router.navigate("/login");
        return Promise.reject(refreshError);
      }
    }
    return Promise.reject(error);
  },
);
