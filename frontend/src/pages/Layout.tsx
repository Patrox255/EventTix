import Header from "@/components/generic/Header";
import LoaderWithText from "@/components/generic/LoaderWithText";
import { api, setAccessToken } from "@/lib/axios";
import { REFRESH_TOKEN_ENDPOINT } from "@/lib/http";
import { AccessTokenActions } from "@/store/AccessTokenSlice";
import { useAppDispatch, useAppSelector } from "@/store/redux";
import { useEffect } from "react";
import { Outlet } from "react-router";
import { Toaster } from "sonner";

export default function Layout({ children }: { children?: React.ReactNode }) {
  const dispatch = useAppDispatch();
  const isAuthResolved = useAppSelector(
    (state) => state.AccessToken.isAuthResolved,
  );

  useEffect(() => {
    if (isAuthResolved) return;

    const initializeSession = async () => {
      try {
        const response = await api.post<string>(REFRESH_TOKEN_ENDPOINT);
        setAccessToken(response.data);
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
      } catch (_) {
        dispatch(AccessTokenActions.setAuthResolvedAsGuest());
      }
    };

    initializeSession();
  }, [dispatch, isAuthResolved]);

  if (!isAuthResolved) {
    return (
      <div className="min-h-screen w-full flex items-center justify-center">
        <LoaderWithText text="Starting up..." />
      </div>
    );
  }

  return (
    <>
      <div className="min-h-screen w-full">
        <Header />
        <main className="flex px-4 py-8 justify-center items-center w-full min-h-[85vh]">
          {children ? children : <Outlet />}
        </main>
        <footer className="border-t py-4 text-center text-sm h-[5vh] flex justify-center items-center">
          &copy; 2026 EventTix. All Rights Reserved.
        </footer>
        <Toaster />
      </div>
    </>
  );
}
