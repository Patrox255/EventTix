import Header from "@/components/Header";
import { initCSRF } from "@/lib/http";
import { useQuery } from "@tanstack/react-query";
import { Outlet } from "react-router";
import { Toaster } from "sonner";

export default function Layout({ children }: { children?: React.ReactNode }) {
  // I use this only to initialize the CSRF token cookie on app load, so that it's available for subsequent requests.
  //  The token will be then refreshed automatically by the backend when needed.
  useQuery({
    queryFn: initCSRF,
    queryKey: ["init-csrf"],
  });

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
