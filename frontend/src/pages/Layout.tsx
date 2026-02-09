import Header from "@/components/Header";
import { Outlet } from "react-router";

export default function Layout() {
  return (
    <>
      <div className="min-h-screen w-full">
        <Header />
        <main className="flex px-4 py-8 justify-center items-center w-full min-h-[85vh]">
          <Outlet />
        </main>
        <footer className="border-t py-4 text-center text-sm h-[5vh] flex justify-center items-center">
          &copy; 2026 EventTix. All Rights Reserved.
        </footer>
      </div>
    </>
  );
}
