import { Link } from "react-router";
import { logoutSuccess } from "@/lib/auth";
import { useMutation } from "@tanstack/react-query";
import { logout } from "@/lib/http";
import { toast } from "sonner";
import { Loader2, ShoppingCart } from "lucide-react";
import FunctionalButton from "./FunctionalButton";
import { RoutePath, router } from "@/main";
// import { getDecodedUser } from "@/lib/jwtPayloadDecoder";
import { useAppSelector } from "@/store/redux";
import { useCart } from "@/hooks/cart/useCart";
import { Badge } from "../ui/badge";
import EventTixLogo from "./EventTixLogo";
import ThemeToggle from "./ThemeToggle";

// const USER_DATA_FETCH_STALE_TIME = 1000 * 60 * 5; // 5 minutes

export default function Header() {
  // const { data: curUser, isLoading } = useQuery({
  //   queryKey: getAuthUserQueryKey(),
  //   queryFn: ({ signal }) => getCurrentUserInfo(signal),
  //   staleTime: USER_DATA_FETCH_STALE_TIME,
  //   retry: false,
  // });
  const curUser = useAppSelector((state) => state.AccessToken.userInfo);
  const { data: cartTickets } = useCart();
  const cartCount = cartTickets?.length ?? 0;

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
        <Link
          to="/"
          aria-label="EventTix Home"
          className="group inline-flex h-full items-center rounded-md focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
        >
          <EventTixLogo
            aria-hidden="true"
            className="h-12 sm:h-14 max-h-full transition-transform duration-200 group-hover:scale-[1.02]"
          />
        </Link>
        <nav className="flex items-center gap-6">
          <ThemeToggle />
          <FunctionalButton
            variant="ghost"
            onClick={() => router.navigate("/locations", { replace: true })}
            className="text-md"
          >
            Browse locations
          </FunctionalButton>
          <FunctionalButton
            variant="ghost"
            onClick={() => router.navigate("/events", { replace: true })}
            className="text-md"
          >
            Browse events
          </FunctionalButton>
          {
            // isLoading ? (
            //   <Loader />
            // ) :
            !curUser ? (
              <FunctionalButton
                onClick={() => router.navigate("/login", { replace: true })}
              >
                Log in
              </FunctionalButton>
            ) : (
              <article className="user-info flex flex-row justify-center items-center gap-4">
                <FunctionalButton
                  variant="ghost"
                  size="icon"
                  className="relative"
                  aria-label={`Cart, ${cartCount} tickets`}
                  onClick={() => router.navigate("/cart")}
                >
                  <ShoppingCart className="h-5 w-5" />
                  {cartCount > 0 && (
                    <Badge className="absolute -top-1 -right-1 h-5 min-w-5 justify-center rounded-full px-1 text-[10px]">
                      {cartCount}
                    </Badge>
                  )}
                </FunctionalButton>
                <FunctionalButton
                  variant="ghost"
                  onClick={() =>
                    router.navigate(`/${RoutePath.BILLING_DETAILS}`)
                  }
                  className="font-semibold text-base px-2"
                >
                  {curUser.username}
                </FunctionalButton>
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
            )
          }
        </nav>
      </div>
    </header>
  );
}
