import { router } from "@/main";
import axios, { type AxiosRequestConfig } from "axios";
import { store } from "@/store/redux";
import { AccessTokenActions } from "@/store/AccessTokenSlice";
import { decodeToken } from "./jwtPayloadDecoder";
import { toast } from "sonner";
import { REFRESH_TOKEN_ENDPOINT, type ApiErrorData } from "./http";

const config: AxiosRequestConfig = {
  withCredentials: true,
};
const UNAUTHORIZED_SERVER_MSG =
  "You have to be logged in to access this resource";
const FORBIDDEN_SERVER_MSG =
  "You don't have permission to access this resource";

const baseUrl = import.meta.env.VITE_API_URL;
if (!baseUrl) {
  throw new Error("VITE_API_URL is not defined in the environment variables");
}

export const setAccessToken = (token: string | null) => {
  const userInfo = decodeToken(token);
  store.dispatch(
    AccessTokenActions.setAuthData({
      accessToken: token,
      userInfo: userInfo,
    }),
  );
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
    const accessToken = store.getState().AccessToken.accessToken;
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
    const originalRequestStatus = error.response?.status;
    const originalRequestMessage = (error.response?.data as ApiErrorData | null)
      ?.error;

    if (originalRequestStatus === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      try {
        const response = await axios.post<string>(
          `${baseUrl}${REFRESH_TOKEN_ENDPOINT}`,
          {},
          config,
        );

        const newAccessToken = response.data;
        setAccessToken(newAccessToken);
        originalRequest.headers.Authorization = `Bearer ${newAccessToken}`;

        return api(originalRequest);
      } catch (refreshError) {
        if (originalRequestMessage === UNAUTHORIZED_SERVER_MSG) {
          toast.error("You have to be logged in to access this resource.");
        }

        setAccessToken(null);
        await router.navigate("/login");
        return Promise.reject(refreshError);
      }
    } else if (
      originalRequestStatus === 403 &&
      originalRequestMessage === FORBIDDEN_SERVER_MSG
    ) {
      toast.error("You don't have permission to access this resource.");
    }
    return Promise.reject(error);
  },
);
