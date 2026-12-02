/* eslint-disable @typescript-eslint/no-empty-object-type */
import { api } from "@/lib/axios";
import { MutationCache, QueryCache, QueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import {
  extractErrorData,
  getValidNumberFromStrOrNull,
  timeout,
} from "./utils";
import type { AxiosError } from "axios";
import type {
  ILocationSeatedSectionWithSeatsDto,
  ILocationSectionSubdivisionDto,
} from "./zodValidationSchemas";
import type {
  BriefUserOrderDto,
  CheckoutRequest,
  CheckoutResponse,
  CreateLocationSectionSubdivisionRequest,
  CreateOrderBillingDetailsRequest,
  CreateTicketRequest,
  EventDetailsDto,
  LoginUserRequest,
  OrderBillingDetailsDto,
  OrderBillingDetailsListItemDto,
  TicketDto,
  UserOrderDetailsDto,
} from "@/generated/api/types";
import { serializeNumberStable } from "@/hooks/useManageDebouncedAndSavedVal";

export const REFRESH_TOKEN_ENDPOINT = "/users/refresh-token";

export interface IQueryClientMeta extends Record<string, unknown> {
  showToastError?: boolean;
  defaultErrorMesssage?: string;
}

const generateErrorToastWhenQueryError = (
  error: ApiErrorData,
  meta: Record<string, unknown>,
) => {
  if (meta?.showToastError) {
    toast.error(
      (error as ApiErrorData).error ||
        (meta?.defaultErrorMesssage as string | undefined) ||
        "An error occurred",
    );
  }
};

export const client = new QueryClient({
  queryCache: new QueryCache({
    onError: (error, query) => {
      generateErrorToastWhenQueryError(
        extractErrorData(error as AxiosError<ApiErrorData>) || {},
        query.meta || {},
      );
    },
  }),
  mutationCache: new MutationCache({
    onError: (error, _, __, mutation) => {
      generateErrorToastWhenQueryError(
        extractErrorData(error as AxiosError<ApiErrorData>) || {},
        mutation.meta || {},
      );
    },
  }),
});

export type tanstackBackendErrorType = AxiosError<ApiErrorData>;
export type ApiErrorDataErrors = Record<string, string[]> | undefined;
export interface ApiErrorData {
  error?: string;
  errors?: ApiErrorDataErrors;
}

export const login = async (data: LoginUserRequest) => {
  return api.post("/users/login", data);
};

export const logout = async () => {
  return api.post("/users/refresh-token/logout");
};

export type searchFilterSerializedType = string;

export interface IPageableResourceSearchFiltersSerializedBase {
  page: searchFilterSerializedType;
  size: searchFilterSerializedType;
}
interface ISearchParamsCoordinatesPart {
  "coordinates.latitude": searchFilterSerializedType;
  "coordinates.longitude": searchFilterSerializedType;
}
export const COORDINATES_SEARCH_PARAMS_KEYS = {
  LATITUDE: "coordinates.latitude",
  LONGITUDE: "coordinates.longitude",
} as const;

export const getCoordinatesObj = (
  latitudeSerialized: string,
  longitudeSerialized: string,
): ISearchParamsCoordinatesPart => {
  const parsedLatitude = getValidNumberFromStrOrNull(latitudeSerialized);
  const parsedLongitude = getValidNumberFromStrOrNull(longitudeSerialized);
  if (parsedLatitude === null || parsedLongitude === null) {
    return {
      "coordinates.latitude": "",
      "coordinates.longitude": "",
    };
  }
  return {
    "coordinates.latitude": serializeNumberStable(parsedLatitude),
    "coordinates.longitude": serializeNumberStable(parsedLongitude),
  };
};

export interface ILocationSearchFiltersSerialized
  extends
    Record<string, string>,
    IPageableResourceSearchFiltersSerializedBase,
    ISearchParamsCoordinatesPart {
  city: searchFilterSerializedType;
  radiusInKm: searchFilterSerializedType;
  minCapacity: searchFilterSerializedType;
}

export interface PageableResponse<T> {
  totalPages: number;
  totalElements: number;
  content: T[];
}

export interface ILocationsListSubdivisionInfo {
  id: string;
  name: string;
}

interface ILocationDtoBase {
  id: string;
  name: string;
  city: string;
  address: string;
  postalCode: string;
  maxCapacity: number;
  latitude: number;
  longitude: number;
}

export interface ILocationDto extends ILocationDtoBase {
  isLocationManager: boolean;
  subdivisionsInfo: ILocationsListSubdivisionInfo[];
}

export interface IUserDto {
  id: string;
  username: string;
  email: string;
  role: string;
}

export interface ISearchResultsLocationDto extends ILocationDto {
  distanceInKm: number | null;
}

export type IGetLocationsResponse = PageableResponse<ISearchResultsLocationDto>;

export const createSearchParams = (
  serializedParams: Record<string, string>,
) => {
  const params = new URLSearchParams();
  Object.entries(serializedParams).forEach(([key, value]) => {
    if (value !== "") params.append(key, String(value));
  });
  return params;
};

export const getLocations = async (
  filters: ILocationSearchFiltersSerialized,
  signal: AbortSignal,
) => {
  const params = createSearchParams(filters);
  return api.get("/locations", { params, signal });
};

export const getCurrentUserInfo = async (signal: AbortSignal) => {
  const data = await api.get<IUserDto>("/users/me", { signal });
  return data.data;
};

export const getLocationById = async (id: string, signal: AbortSignal) => {
  const data = await api.get<ILocationDto>(`/locations/${id}`, { signal });
  return data.data;
};

export const getLocationSectionSubdivisionById = async (
  id: string,
  signal: AbortSignal,
) => {
  const data = await api.get<ILocationSectionSubdivisionDto>(
    `/location-section-subdivisions/${id}`,
    {
      signal,
    },
  );
  return data.data;
};

export const getSeatedSectionSeatsDataById = async (
  seatedSectionId: string,
  subdivisionId: string,
  signal: AbortSignal,
) => {
  const data = await api.get<ILocationSeatedSectionWithSeatsDto>(
    `/location-section-subdivisions/${subdivisionId}/seated-sections/${seatedSectionId}`,
    { signal },
  );
  return data?.data;
};

export const createLocationSectionSubdivision = async (
  reqData: CreateLocationSectionSubdivisionRequest,
) => {
  await api.post(`/location-section-subdivisions`, reqData);
};

export interface IEventSearchFiltersSerialized
  extends
    Record<string, string>,
    IPageableResourceSearchFiltersSerializedBase,
    ISearchParamsCoordinatesPart {
  city: searchFilterSerializedType;
  title: searchFilterSerializedType;
  locationName: searchFilterSerializedType;
  organizer: searchFilterSerializedType;
  startDatetimeFrom: searchFilterSerializedType;
  startDatetimeTo: searchFilterSerializedType;
  radiusInKm: searchFilterSerializedType;
  minCapacity: searchFilterSerializedType;
  minLeftTickets: searchFilterSerializedType;
}

export const getEvents = async (
  data: IEventSearchFiltersSerialized,
  signal: AbortSignal,
) => {
  const params = createSearchParams(data);
  return api.get("/events", { params, signal });
};

export const getEvent = async (eventId: string, signal: AbortSignal) => {
  const data = await api.get<EventDetailsDto>(`/events/${eventId}`, { signal });
  return data.data;
};

export const addTicketToCart = async (req: CreateTicketRequest) => {
  await api.post("/tickets/add-to-cart", req);
};

export const getCart = async (signal: AbortSignal) =>
  (await api.get<TicketDto[]>("/tickets/cart", { signal })).data;

export interface IGetOrderBillingDetailsListFiltersSerialized
  extends
    Record<string, string>,
    IPageableResourceSearchFiltersSerializedBase {}

export type IGetOrderBillingDetailsListResult =
  PageableResponse<OrderBillingDetailsListItemDto>;
export const getOrderBillingDetailsList = async ({
  filters,
  signal,
}: {
  filters: IGetOrderBillingDetailsListFiltersSerialized;
  signal: AbortSignal;
}) => {
  const params = createSearchParams(filters);
  const data = await api.get<IGetOrderBillingDetailsListResult>(
    "/users/me/billing-details",
    { params, signal },
  );
  return data?.data;
};

export type IGetOrderBillingDetailsByIdResult = OrderBillingDetailsDto;
export const getOrderBillingDetailsById = async (
  id: string,
  signal: AbortSignal,
) => {
  const data = await api.get<IGetOrderBillingDetailsByIdResult>(
    `/users/me/billing-details/${id}`,
    {
      signal,
    },
  );
  return data?.data;
};

export const createOrderBillingDetails = async (
  data: CreateOrderBillingDetailsRequest,
) => {
  await timeout(5000);
  await api.post("/users/me/billing-details", data);
};

export interface IUpdateOrderBillingDetailsRequest {
  id: string;
  data: CreateOrderBillingDetailsRequest;
}
export const updateOrderBillingDetails = async ({
  id,
  data,
}: IUpdateOrderBillingDetailsRequest) => {
  await api.put(`/users/me/billing-details/${id}`, data);
};

export const deleteOrderBillingDetails = async (id: string) => {
  await api.delete(`/users/me/billing-details/${id}`);
};

export const setDefaultOrderBillingDetails = async (id: string) => {
  await api.patch(`/users/me/billing-details/${id}/default`);
};

export const reserveCart = async () => {
  await api.post("/tickets/cart/reservation");
};

export const checkoutOrder = async (data: CheckoutRequest) => {
  const res = await api.post<CheckoutResponse>("/orders/checkout", data);
  return res?.data;
};

export const getOrderInfoBySessionIdAfterCheckout = async (
  sessionId: string,
  signal: AbortSignal,
) => {
  const res = await api.get<BriefUserOrderDto>(
    `/orders/by-session/${encodeURIComponent(sessionId)}`,
    { signal },
  );
  return res.data;
};

export interface IGetOrdersFiltersSerialized
  extends Record<string, string>, IPageableResourceSearchFiltersSerializedBase {
  orderStatus: searchFilterSerializedType;
  minTotalPrice: searchFilterSerializedType;
  maxTotalPrice: searchFilterSerializedType;
  userOrderNumber: searchFilterSerializedType;
  minTicketsCount: searchFilterSerializedType;
  maxTicketsCount: searchFilterSerializedType;
}

export type IGetOrdersResult = PageableResponse<BriefUserOrderDto>;

export const getOrders = async ({
  filters,
  signal,
}: {
  filters: IGetOrdersFiltersSerialized;
  signal: AbortSignal;
}) => {
  const params = createSearchParams(filters);
  const res = await api.get<IGetOrdersResult>("/orders", { params, signal });
  return res.data;
};

export const getOrderDetailsById = async (
  orderId: string,
  signal: AbortSignal,
) => {
  const res = await api.get<UserOrderDetailsDto>(
    `/orders/${encodeURIComponent(orderId)}`,
    { signal },
  );
  return res.data;
};
