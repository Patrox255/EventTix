import { api } from "@/axios";

export interface ApiErrorData {
  error?: string;
  errors?: Record<string, string[]>;
}

export interface ILoginRequestData {
  username: string;
  password: string;
}
export const login = async (data: ILoginRequestData) => {
  return api.post("/users/login", data);
};

export const logout = async () => {
  return api.post("/users/refresh-token/logout");
};

export const initCSRF = async () => {
  return api.get("/users/csrf-init");
};
