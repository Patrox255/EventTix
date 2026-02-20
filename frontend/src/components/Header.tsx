import { Link } from "react-router";
import { getAuthUser, logoutSuccess } from "@/lib/auth";
import { useMutation, useQuery } from "@tanstack/react-query";
import { logout } from "@/lib/http";
import { toast } from "sonner";
import { Loader2 } from "lucide-react";
import { getAuthUserQueryKey } from "@/lib/queryKeys";
import FunctionalButton from "./FunctionalButton";
import { router } from "@/main";

export default function Header() {
  const { data: curUser } = useQuery({
    queryKey: getAuthUserQueryKey(),
    queryFn: getAuthUser,
    staleTime: Infinity,
  });

  const { mutate: logoutMutation, isPending } = useMutation({
    mutationFn: logout,
    onSuccess: () => {
      logoutSuccess();
    },
    onError: () => {
      toast.error("Failed to log out. Please try again.");
    },
  });

  return (
    <header className="sticky z-50 w-full border-b h-[10vh] flex items-center justify-between">
      <div className="p-4 flex items-center justify-between w-full h-full">
        <div className="font-bold text-xl h-full">
          <Link to="/" className="h-full">
            <img
              src="/EventTixLogo.png"
              alt="EventTix Logo"
              className="fill h-full rounded-3xl object-contain"
            />
          </Link>
        </div>
        <nav className="flex items-center gap-6">
          <FunctionalButton
            variant="ghost"
            onClick={() => router.navigate("/locations", { replace: true })}
            className="text-md"
          >
            Browse locations
          </FunctionalButton>
          {!curUser ? (
            <FunctionalButton
              onClick={() => router.navigate("/login", { replace: true })}
            >
              Log in
            </FunctionalButton>
          ) : (
            <article className="user-info flex flex-row justify-center items-center gap-4">
              <h2>{curUser.username}</h2>
              <FunctionalButton
                onClick={() => logoutMutation()}
                disabled={isPending}
              >
                {isPending ? (
                  <Loader2 className="animate-spin h-4 w-4" />
                ) : (
                  "Log out"
                )}
              </FunctionalButton>
            </article>
          )}
        </nav>
      </div>
    </header>
  );
}
