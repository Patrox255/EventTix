import { jwtDecode } from "jwt-decode";

interface UserPayload {
  sub: string;
  username: string;
  email: string;
  role: string;
}

export const getAuthUser = (): UserPayload | null => {
  const token = localStorage.getItem("access-token");
  if (!token) return null;
  try {
    return jwtDecode<UserPayload>(token);
  } catch {
    return null;
  }
};
