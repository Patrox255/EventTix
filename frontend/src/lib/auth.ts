import { router } from "@/main";
import { toast } from "sonner";
import { getAuthUserQueryKey } from "./queryKeys";
import { client } from "./http";
import { setAccessToken } from "./axios";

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
  setAccessToken(null);
  client.invalidateQueries({ queryKey: getAuthUserQueryKey() });
  if (redirect) {
    router.navigate("/");
  }
  if (showNotification) {
    toast.success("Logged out successfully.");
  }
};
