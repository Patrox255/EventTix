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
import Cart from "./pages/Cart.tsx";
import BillingDetailsEdit from "./components/billing-details/BillingDetailsEdit.tsx";
import Checkout from "./pages/Checkout.tsx";
import CheckoutSuccess from "./pages/CheckoutSuccess.tsx";
import Profile from "./pages/Profile.tsx";
import OrderDetails from "./pages/OrderDetails.tsx";

export const RoutePath = {
  LOGIN: "login",
  LOCATIONS: "locations",
  LOCATION: "locations/:locationId",
  EVENTS: "events",
  EVENT: "events/:eventId",
  CART: "cart",
  BILLING_DETAILS_NEW: "profile/billing/new",
  BILLING_DETAILS_EDIT: "profile/billing/:id/edit",
  CHECKOUT: "checkout",
  CHECKOUT_SUCCESS: "checkout/success",
  PROFILE: "profile",
  ORDER_DETAILS: "profile/orders/:orderId",
};
export type RoutePath = (typeof RoutePath)[keyof typeof RoutePath];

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
        path: RoutePath.LOGIN,
        element: <Login />,
      },
      {
        path: RoutePath.LOCATIONS,
        element: <Locations />,
      },
      {
        path: RoutePath.LOCATION,
        element: <Location />,
      },
      {
        path: RoutePath.EVENTS,
        element: <Events />,
      },
      {
        path: RoutePath.EVENT,
        element: <EventPage />,
      },
      {
        path: RoutePath.CART,
        element: <Cart />,
      },
      {
        path: RoutePath.PROFILE,
        element: <Profile />,
      },
      {
        path: RoutePath.BILLING_DETAILS_NEW,
        element: <BillingDetailsEdit />,
      },
      {
        path: RoutePath.BILLING_DETAILS_EDIT,
        element: <BillingDetailsEdit />,
      },
      {
        path: RoutePath.CHECKOUT,
        element: <Checkout />,
      },
      {
        path: RoutePath.CHECKOUT_SUCCESS,
        element: <CheckoutSuccess />,
      },
      {
        path: RoutePath.ORDER_DETAILS,
        element: <OrderDetails />,
      },
    ],
  },
]);

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <ThemeProvider defaultTheme="system" storageKey="eventtix-ui-theme">
      <Provider store={store}>
        <QueryClientProvider client={client}>
          <RouterProvider router={router}></RouterProvider>
        </QueryClientProvider>
      </Provider>
    </ThemeProvider>
  </StrictMode>,
);
