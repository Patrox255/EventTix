import { jwtDecode } from "jwt-decode";

export const RoleEnum = {
  ADMIN: "ADMIN",
  USER: "USER",
} as const;

export type RoleEnum = (typeof RoleEnum)[keyof typeof RoleEnum];

export interface JwtPayload {
  sub: string;
  username: string;
  role: RoleEnum;
  exp: number;
  iat: number;
}

export function decodeToken(token: string | null): JwtPayload | null {
  if (!token) return null;

  try {
    const decoded = jwtDecode<JwtPayload>(token);
    return decoded;
    // eslint-disable-next-line @typescript-eslint/no-unused-vars
  } catch (_) {
    return null;
  }
}
