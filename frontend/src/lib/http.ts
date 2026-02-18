import { api } from "@/axios";
import { MutationCache, QueryCache, QueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { extractErrorData } from "./utils";
import type { AxiosError } from "axios";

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
      console.log(`queryMeta: ${query.meta}`);
      generateErrorToastWhenQueryError(
        extractErrorData(error as AxiosError<ApiErrorData>) || {},
        query.meta || {},
      );
    },
  }),
  mutationCache: new MutationCache({
    onError: (error, _, __, mutation) => {
      console.log(`mutationMeta: ${mutation.meta}`);
      generateErrorToastWhenQueryError(
        extractErrorData(error as AxiosError<ApiErrorData>) || {},
        mutation.meta || {},
      );
    },
  }),
});

export interface ApiErrorData {
  error?: string;
  errors?: Record<string, string[]>;
}

export interface ILoginRequestData {
  username: string;
  password: string;
}
export const login = async (data: ILoginRequestData) => {
  return api.post("/users/login", data);
};

export const logout = async () => {
  return api.post("/users/refresh-token/logout");
};

export const initCSRF = async () => {
  return api.get("/users/csrf-init");
};

export type searchFilterSerializedType = string;

export interface ILocationSearchFiltersSerialized extends Record<string, string> {
  city: searchFilterSerializedType;
  latitude: searchFilterSerializedType;
  longitude: searchFilterSerializedType;
  radiusInKm: searchFilterSerializedType;
  minCapacity: searchFilterSerializedType;
}

export interface PageableResponse<T> {
  totalPages: number;
  totalElements: number;
  content: T[];
}

export interface ISearchResultsLocationDto {
  id: string;
  name: string;
  city: string;
  address: string;
  postalCode: string;
  distanceInKm: number | null;
  maxCapacity: number;
  latitude: number;
  longitude: number;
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
