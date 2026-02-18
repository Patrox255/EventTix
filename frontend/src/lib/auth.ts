import { router } from "@/main";
import { jwtDecode } from "jwt-decode";
import { toast } from "sonner";
import { getAuthUserQueryKey } from "./queryKeys";
import { client } from "./http";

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

export const logoutSuccess = (
  {
    showNotification = true,
    redirect = true,
  }: {
    showNotification: boolean;
    redirect: boolean;
  } = {
    showNotification: true,
    redirect: true,
  },
) => {
  localStorage.removeItem("access-token");
  client.invalidateQueries({ queryKey: getAuthUserQueryKey() });
  if (redirect) {
    router.navigate("/");
  }
  if (showNotification) {
    toast.success("Logged out successfully.");
  }
};
