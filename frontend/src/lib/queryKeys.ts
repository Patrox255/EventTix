import type {
  IEventSearchFiltersSerialized,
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
