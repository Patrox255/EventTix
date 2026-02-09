import { api } from "@/axios";

export interface ApiErrorData {
  message?: string;
  errors?: Record<string, string[]>;
}

export interface ILoginRequestData {
  username: string;
  password: string;
}
export const login = async (data: ILoginRequestData) => {
  return api.post("/users/login", data);
};
