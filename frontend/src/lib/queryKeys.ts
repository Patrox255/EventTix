import type {
  IEventSearchFiltersSerialized,
  IGetOrderBillingDetailsListFiltersSerialized,
  IGetOrdersFiltersSerialized,
  ILocationSearchFiltersSerialized,
} from "./http";

export const CART_QUERY_KEY_PREFIX = "cart";

export const getAuthUserQueryKey = () => ["authUser"];
export const getLocationByIdQueryKey = (locationId: string) => [
  "location",
  locationId,
];
export const getLocationsQueryKey = (
  filters: ILocationSearchFiltersSerialized,
) => ["locations", filters];
export const getLocationSectionSubdivisionByIdQueryKey = (
  subdivisionId: string,
) => ["locationSectionSubdivision", subdivisionId];
export const getSeatedSectionSeatsDataByIdQueryKey = (
  seatedSectionId: string,
  subdivisionId: string,
) => [
  "locationSectionSubdivision",
  subdivisionId,
  "seatedSection",
  seatedSectionId,
];
export const getEventsQueryKey = (filters: IEventSearchFiltersSerialized) => [
  "events",
  filters,
];
export const getEventByIdQueryKey = (eventId: string) => ["event", eventId];
export const getCartQueryKey = (userId?: string) => [
  CART_QUERY_KEY_PREFIX,
  userId,
];
export const BILLING_DETAILS_LIST_BASE_QUERY_KEY = "billingDetailsList";
export const getBillingDetailsListQueryKey = (
  filters: IGetOrderBillingDetailsListFiltersSerialized,
) => [BILLING_DETAILS_LIST_BASE_QUERY_KEY, filters];
export const getBillingDetailsByIdQueryKey = (id: string) => [
  "billingDetails",
  id,
];
export const getOrderCheckoutSuccessInfoQueryKey = (sessionId: string) => [
  "orderCheckoutSuccessInfo",
  sessionId,
];
export const ORDERS_LIST_BASE_QUERY_KEY = "ordersList";
export const getOrdersQueryKey = (filters: IGetOrdersFiltersSerialized) => [
  ORDERS_LIST_BASE_QUERY_KEY,
  filters,
];
export const getOrderDetailsByIdQueryKey = (orderId: string) => [
  "orderDetails",
  orderId,
];
