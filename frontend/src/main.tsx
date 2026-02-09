import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import "./index.css";
import { createBrowserRouter, RouterProvider } from "react-router";
import { Provider } from "react-redux";
import { store } from "./store/redux.ts";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import Layout from "./pages/Layout.tsx";
import Login from "./pages/Login.tsx";
import { ThemeProvider } from "./components/ui/theme-provider.tsx";

export const router = createBrowserRouter([
  {
    path: "/",
    element: <Layout />,
    children: [
      {
        path: "login",
        element: <Login />,
      },
    ],
  },
]);

export const client = new QueryClient();

createRoot(document.getElementById("root")!).render(
  <ThemeProvider defaultTheme="dark" storageKey="eventtix-ui-theme">
    <Provider store={store}>
      <QueryClientProvider client={client}>
        <RouterProvider router={router}>
          <StrictMode></StrictMode>
        </RouterProvider>
      </QueryClientProvider>
    </Provider>
  </ThemeProvider>,
);
