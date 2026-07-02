import { api } from "@/lib/axios";
import { MutationCache, QueryCache, QueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { extractErrorData } from "./utils";
import type { AxiosError } from "axios";
import type {
  ILocationSeatedSectionWithSeatsDto,
  ILocationSectionSubdivisionDto,
} from "./zodValidationSchemas";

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

export type searchFilterSerializedType = string;

export interface IPageableResourceSearchFiltersSeriazliedBase {
  page: searchFilterSerializedType;
  size: searchFilterSerializedType;
}

export interface ILocationSearchFiltersSerialized
  extends Record<string, string>, IPageableResourceSearchFiltersSeriazliedBase {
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

export interface ILocationsListSubdivisionInfo {
  id: string;
  name: string;
}

export interface ILocationDto {
  id: string;
  name: string;
  city: string;
  address: string;
  postalCode: string;
  maxCapacity: number;
  latitude: number;
  longitude: number;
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

// export interface ILocationSeatDto {
//   id: string;
//   seatNumber: string;
//   coordinateX: number;
//   coordinateY: number;
// }

// export interface ILocationGridCell {
//   x: number;
//   y: number;
// }

// export interface ILocationGridDefinition {
//   x: number;
//   y: number;
// }

// export interface ILocationSeatedSectionDtoBase {
//   id: string;
//   name: string;
//   active: boolean;
//   gridCells: ILocationGridCell[];
//   gridDefinition: ILocationGridDefinition;
//   color: string;
// }

// export interface ILocationSeatedSectionDto extends ILocationSeatedSectionDtoBase {
//   seatsNumber: number;
// }

// export interface ILocationSeatedSectionWithSeatsDto extends ILocationSeatedSectionDtoBase {
//   seats: ILocationSeatDto[];
// }

// export interface ILocationStandingSectionDto {
//   id: string;
//   name: string;
//   maxCapacity: number;
//   active: boolean;
//   gridCells: ILocationGridCell[];
//   color: string;
// }

// export interface ILocationSectionSubdivisionBaseDto {
//   id: string;
//   name: string;
//   active: boolean;
//   gridDefinition: ILocationGridDefinition;
//   maxCapacity: number;
//   standingSections: ILocationStandingSectionDto[];
// }

// export interface ILocationSectionSubdivisionDto extends ILocationSectionSubdivisionBaseDto {
//   seatedSections: ILocationSeatedSectionDto[];
// }

// export interface ILocationSectionSubdivisionCreateDto extends ILocationSectionSubdivisionBaseDto {
//   seatedSections: ILocationSeatedSectionWithSeatsDto[];
// }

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
