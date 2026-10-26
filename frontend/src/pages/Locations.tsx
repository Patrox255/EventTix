import { useMemo } from "react";
import {
  Search,
  Users,
  MapIcon,
  ArchiveRestoreIcon,
  SearchX,
} from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { Label } from "@/components/ui/label";
import { Slider } from "@/components/ui/slider";
import {
  getLocations,
  type ILocationSearchFiltersSerialized,
  type IGetLocationsResponse,
  type tanstackBackendErrorType,
  getCoordinatesObj,
  COORDINATES_SEARCH_PARAMS_KEYS,
  type IQueryClientMeta,
} from "@/lib/http";
import FunctionalButton from "@/components/generic/FunctionalButton";
import {
  deserializePageNumberStable,
  extractErrorData,
  serializePageNumberStable,
} from "@/lib/utils";
import { useQuery } from "@tanstack/react-query";
import {
  deserializeNumberStable,
  serializeNumberStable,
  useStateWithDebouncedAndSavedVal,
} from "@/hooks/useManageDebouncedAndSavedVal";
import { type AxiosResponse } from "axios";
import { LocationResultCard } from "@/components/location/LocationResultCard";
import ErrorAlert from "@/components/generic/ErrorAlert";
import Loader from "@/components/generic/Loader";
import {
  Sheet,
  SheetContent,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from "@/components/ui/sheet";
import GetMyLocation from "@/components/location/GetMyLocation";
import InputLabel from "@/components/generic/InputLabel";
import LocationSearchMapComponent from "@/components/location/LocationSearchMapComponent";
import { getLocationsQueryKey } from "@/lib/queryKeys";
import { Link } from "react-router";
import SearchResultsPagesWithPageSizeSelect from "@/components/search-results/SearchResultsPagesWithPageSizeSelect";
import SearchResultsFilterContainer from "@/components/search-results/SearchResultsFilterContainer";
import RadiusInKmFilterComponent from "@/components/map/RadiusInKmFilterComponent";

interface ILocationsSearchFilters {
  city: string;
  // latitude and longitude are provided as strings in order for smoother typing experience as they are the only numeric values
  // with input fields.
  latitude: string;
  longitude: string;
  radiusInKm: number;
  minCapacity: number;
}

const DEFAULT_LOCATIONS_SEARCH_ERR = "Failed to fetch locations.";

const defaultFilters: ILocationsSearchFilters = {
  city: "",
  radiusInKm: 100,
  minCapacity: 10,
  latitude: "",
  longitude: "",
};

const LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX = "locations-search-";

export default function Locations() {
  const {
    val: city,
    getSerializedDebouncedValStable: getCitySerializedStable,
    setVal: setCity,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.city, {
    entryName: `${LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX}city`,
    defaultValIfNotSavedAtAll: "",
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: radiusInKm,
    getSerializedDebouncedValStable: getRadiusInKmSerializedStable,
    setVal: setRadiusInKm,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.radiusInKm, {
    entryName: `${LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX}radiusInKm`,
    defaultValIfNotSavedAtAll: defaultFilters.radiusInKm,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
    serializeStable: serializeNumberStable,
    deserializeStable: deserializeNumberStable,
  });

  const {
    val: minCapacity,
    getSerializedDebouncedValStable: getMinCapacitySerializedStable,
    setVal: setMinCapacity,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.minCapacity, {
    entryName: `${LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX}minCapacity`,
    defaultValIfNotSavedAtAll: defaultFilters.minCapacity,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
    serializeStable: serializeNumberStable,
    deserializeStable: deserializeNumberStable,
  });

  const {
    val: latitude,
    getSerializedDebouncedValStable: getLatitudeSerializedStable,
    setValInstantlyStable: setLatitudeInstantlyStable,
    setVal: setLatitude,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.latitude, {
    entryName: `${LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX}latitude`,
    defaultValIfNotSavedAtAll: defaultFilters.latitude,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: longitude,
    getSerializedDebouncedValStable: getLongitudeSerializedStable,
    setValInstantlyStable: setLongitudeInstantlyStable,
    setVal: setLongitude,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.longitude, {
    entryName: `${LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX}longitude`,
    defaultValIfNotSavedAtAll: defaultFilters.longitude,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });
  const {
    debouncedVal: page,
    getSerializedDebouncedValStable: getPageSerializedStable,
    setValInstantlyStable: setPage,
  } = useStateWithDebouncedAndSavedVal(1, {
    entryName: `${LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX}page`,
    defaultValIfNotSavedAtAll: 1,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
    serializeStable: serializePageNumberStable,
    deserializeStable: deserializePageNumberStable,
  });
  const {
    debouncedVal: pageSize,
    getSerializedDebouncedValStable: getPageSizeSerializedStable,
    setValInstantlyStable: setPageSize,
  } = useStateWithDebouncedAndSavedVal(10, {
    entryName: `${LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX}pageSize`,
    defaultValIfNotSavedAtAll: 10,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
    serializeStable: serializeNumberStable,
    deserializeStable: deserializeNumberStable,
  });

  const resetFilters = () => {
    setCity(defaultFilters.city);
    setRadiusInKm(defaultFilters.radiusInKm);
    setMinCapacity(defaultFilters.minCapacity);
    setLatitude(defaultFilters.latitude);
    setLongitude(defaultFilters.longitude);
    setPage(1);
    setPageSize(10);
  };

  const filtersSerialized = useMemo<ILocationSearchFiltersSerialized>(
    () => ({
      city: getCitySerializedStable(),
      ...getCoordinatesObj(
        getLatitudeSerializedStable(),
        getLongitudeSerializedStable(),
      ),
      radiusInKm: getRadiusInKmSerializedStable(),
      minCapacity: getMinCapacitySerializedStable(),
      page: getPageSerializedStable(),
      size: getPageSizeSerializedStable(),
    }),
    [
      getCitySerializedStable,
      getMinCapacitySerializedStable,
      getRadiusInKmSerializedStable,
      getLatitudeSerializedStable,
      getLongitudeSerializedStable,
      getPageSerializedStable,
      getPageSizeSerializedStable,
    ],
  );

  const { data, isLoading, error } = useQuery<
    AxiosResponse<IGetLocationsResponse>,
    tanstackBackendErrorType
  >({
    queryKey: getLocationsQueryKey(filtersSerialized),
    queryFn: async ({ signal, queryKey }) =>
      getLocations(
        queryKey[1] as unknown as ILocationSearchFiltersSerialized,
        signal,
      ),
    meta: {
      showToastError: true,
      defaultErrorMesssage: DEFAULT_LOCATIONS_SEARCH_ERR,
    } as IQueryClientMeta,
    retry: 2,
  });
  const errorData = extractErrorData(error);
  const { content: locations, totalPages } = data?.data || {};

  return (
    <article className="flex flex-col w-full gap-4 justify-center items-center">
      <Card className="w-full bg-background/95">
        <CardContent className="p-6">
          <div className="flex gap-6 flex-wrap items-end w-full">
            <SearchResultsFilterContainer>
              <InputLabel
                htmlFor="city"
                visibleLabel={
                  <>
                    <Search className="w-4 h-4" /> City
                  </>
                }
                val={city}
                onChange={(newVal) => setCity(newVal)}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer
              entryName="minCapacity"
              errors={errorData?.errors}
            >
              <div className="flex justify-between gap-4 items-center">
                <Label className="flex items-center gap-4">
                  <Users className="w-4 h-4" /> Min. people capacity
                </Label>
                <span className="text-sm font-medium">
                  {isNaN(minCapacity) ? "Disabled" : minCapacity}
                </span>
                <FunctionalButton
                  variant="ghost"
                  onClick={() =>
                    setMinCapacity(
                      isNaN(minCapacity) ? defaultFilters.minCapacity : NaN,
                    )
                  }
                >
                  {isNaN(minCapacity) ? "Enable" : "Disable"}
                </FunctionalButton>
              </div>
              <Slider
                value={[minCapacity || defaultFilters.minCapacity]}
                max={5000}
                min={10}
                step={10}
                onValueChange={([val]) => setMinCapacity(val)}
              />
            </SearchResultsFilterContainer>

            <RadiusInKmFilterComponent
              radiusInKm={radiusInKm}
              setRadiusInKm={setRadiusInKm}
              defaultRadiusInKm={defaultFilters.radiusInKm}
            />

            <SearchResultsFilterContainer>
              <FunctionalButton variant="ghost" onClick={resetFilters}>
                <ArchiveRestoreIcon className="w-4 h-4 mr-2" /> Reset
              </FunctionalButton>
            </SearchResultsFilterContainer>
            <SearchResultsFilterContainer>
              <GetMyLocation
                onCoordinatesRetrieved={(coords) => {
                  setLatitudeInstantlyStable(
                    serializeNumberStable(coords.latitude),
                  );
                  setLongitudeInstantlyStable(
                    serializeNumberStable(coords.longitude),
                  );
                }}
              />
              <article className="flex flex-row justify-center items-center gap-4">
                <SearchResultsFilterContainer
                  entryName={COORDINATES_SEARCH_PARAMS_KEYS.LATITUDE}
                  errors={errorData?.errors}
                  customAlertFieldVisibleName="Latitude"
                >
                  <InputLabel
                    htmlFor="search-location-latitude"
                    visibleLabel="Latitude"
                    val={latitude}
                    onChange={setLatitude}
                  />
                </SearchResultsFilterContainer>
                <SearchResultsFilterContainer
                  entryName={COORDINATES_SEARCH_PARAMS_KEYS.LONGITUDE}
                  errors={errorData?.errors}
                >
                  <InputLabel
                    htmlFor="search-location-longitude"
                    visibleLabel="Longitude"
                    val={longitude}
                    onChange={setLongitude}
                  />
                </SearchResultsFilterContainer>
              </article>
            </SearchResultsFilterContainer>
            <Sheet>
              <SheetTrigger asChild>
                <FunctionalButton variant="outline" className="flex gap-2">
                  <MapIcon className="h-4 w-4" />
                  Show map
                </FunctionalButton>
              </SheetTrigger>

              <SheetContent side="right" className="w-[60%] p-0">
                <SheetHeader className="p-4 flex flex-col items-center gap-4">
                  <SheetTitle>Geographic Overview</SheetTitle>
                  <RadiusInKmFilterComponent
                    radiusInKm={radiusInKm}
                    setRadiusInKm={setRadiusInKm}
                    className="w-full"
                    defaultRadiusInKm={defaultFilters.radiusInKm}
                  />
                  {isLoading && <Loader />}
                </SheetHeader>

                <div className="h-full w-full bg-slate-100">
                  <LocationSearchMapComponent
                    locations={locations}
                    latitude={deserializeNumberStable(latitude) ?? NaN}
                    longitude={deserializeNumberStable(longitude) ?? NaN}
                    radiusInKm={radiusInKm}
                    isLoading={isLoading}
                    setLatitude={(val) =>
                      setLatitude(serializeNumberStable(val))
                    }
                    setLongitude={(val) =>
                      setLongitude(serializeNumberStable(val))
                    }
                  />
                </div>
              </SheetContent>
            </Sheet>
          </div>
        </CardContent>
      </Card>
      {(data?.data || isLoading) && (
        <Card className="w-full p-4 flex flex-col justify-center items-center">
          {isLoading ? (
            <Loader />
          ) : (
            <>
              {data?.data && data?.data.content.length > 0 ? (
                <article className="w-full p-4 grid grid-cols-[repeat(auto-fit,minmax(300px,1fr))] gap-6 justify-items-center">
                  {data?.data.content.map((loc) => (
                    <Link
                      to={`/locations/${loc.id}`}
                      state={{ location: loc }}
                      key={`location-result-card-${loc.id}`}
                    >
                      <LocationResultCard key={loc.id} location={loc} />
                    </Link>
                  ))}
                </article>
              ) : (
                <div className="flex flex-col items-center justify-center p-12 text-center border-2 border-dashed rounded-xl bg-muted/30">
                  <div className="p-4 bg-background rounded-full shadow-sm mb-4">
                    <SearchX className="h-10 w-10 text-muted-foreground" />
                  </div>
                  <h3 className="text-xl font-semibold italic">
                    No locations found
                  </h3>
                  <p className="text-muted-foreground mt-2 max-w-xs">
                    We couldn't find any results matching your current filters
                    or search radius.
                  </p>
                  <FunctionalButton
                    variant="outline"
                    className="mt-6"
                    onClick={resetFilters}
                  >
                    Clear all filters
                  </FunctionalButton>
                </div>
              )}
              <SearchResultsPagesWithPageSizeSelect
                page={page}
                setPage={setPage}
                totalPages={totalPages}
                pageSize={pageSize}
                setPageSize={setPageSize}
              />
            </>
          )}
        </Card>
      )}
      {errorData && (
        <article>
          <ErrorAlert
            title={errorData.error || DEFAULT_LOCATIONS_SEARCH_ERR}
            description="Please make sure that the selected filters are valid."
          />
        </article>
      )}
    </article>
  );
}
