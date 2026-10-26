import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import "./index.css";
import { createBrowserRouter, RouterProvider } from "react-router";
import { Provider } from "react-redux";
import { store } from "./store/redux.ts";
import { QueryClientProvider } from "@tanstack/react-query";
import Layout from "./pages/Layout.tsx";
import Login from "./pages/Login.tsx";
import { ThemeProvider } from "./components/ui/theme-provider.tsx";
import Locations from "./pages/Locations.tsx";
import { client } from "./lib/http.ts";
import NotFound from "./pages/NotFound.tsx";
import Location from "./pages/Location.tsx";
import Events from "./pages/Events.tsx";
import EventPage from "./pages/Event.tsx";

export const router = createBrowserRouter([
  {
    path: "/",
    element: <Layout />,
    errorElement: (
      <Layout>
        <NotFound />
      </Layout>
    ),
    children: [
      {
        path: "login",
        element: <Login />,
      },
      {
        path: "locations",
        element: <Locations />,
      },
      {
        path: "locations/:locationId",
        element: <Location />,
      },
      {
        path: "events",
        element: <Events />,
      },
      {
        path: "events/:eventId",
        element: <EventPage />,
      },
    ],
  },
]);

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <ThemeProvider defaultTheme="dark" storageKey="eventtix-ui-theme">
      <Provider store={store}>
        <QueryClientProvider client={client}>
          <RouterProvider router={router}></RouterProvider>
        </QueryClientProvider>
      </Provider>
    </ThemeProvider>
  </StrictMode>,
);
