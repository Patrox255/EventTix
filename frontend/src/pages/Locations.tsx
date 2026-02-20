import { useEffect, useMemo, type ReactNode } from "react";
import {
  Search,
  Users,
  Navigation,
  MapIcon,
  ArchiveRestoreIcon,
  SearchX,
} from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { Label } from "@/components/ui/label";
import { Slider } from "@/components/ui/slider";
import {
  getLocations,
  type ApiErrorData,
  type ILocationSearchFiltersSerialized,
  type IGetLocationsResponse,
  type tanstackBackendErrorType,
} from "@/lib/http";
import FunctionalButton from "@/components/FunctionalButton";
import {
  cn,
  deserializePageNumberStable,
  extractErrorData,
  numberValToInputLabelString,
  serializePageNumberStable,
  stringValFromInputLabelToNumber,
} from "@/lib/utils";
import { useQuery } from "@tanstack/react-query";
import {
  deserializeNumberStable,
  serializeNumberStable,
  useStateWithDebouncedAndSavedVal,
} from "@/hooks/useManageDebouncedAndSavedVal";
import { AxiosError, type AxiosResponse } from "axios";
import { LocationResultCard } from "@/components/location/LocationResultCard";
import ErrorAlert from "@/components/ErrorAlert";
import Loader from "@/components/Loader";
import FieldValidationErrorAlert from "@/components/FieldValidationErrorAlert";
import {
  Sheet,
  SheetContent,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from "@/components/ui/sheet";
import GetMyLocation from "@/components/location/GetMyLocation";
import InputLabel from "@/components/InputLabel";
import LocationSearchMapComponent from "@/components/location/LocationSearchMapComponent";
import SearchResultsPages from "@/components/search-results/SearchResultsPages";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { getLocationsQueryKey } from "@/lib/queryKeys";
import { Link } from "react-router";

const SearchResultsFilterContainer = ({
  children,
  className,
  errors,
  entryName,
}: {
  children: ReactNode;
  className?: string;
  errors?: Record<string, string[]>;
  entryName?: string;
}) => {
  const relatedErrors = (errors && entryName && errors[entryName]) || undefined;
  return (
    <section
      className={cn(
        "grow flex justify-center items-center flex-col gap-4",
        className,
      )}
    >
      {children}
      {relatedErrors && (
        <FieldValidationErrorAlert
          fieldVisibleName={entryName || "Unknown field"}
          errors={relatedErrors}
        />
      )}
    </section>
  );
};

interface ILocationsSearchFilters {
  city: string;
  latitude: number;
  longitude: number;
  radiusInKm: number;
  minCapacity: number;
}

const DEFAULT_LOCATIONS_SEARCH_ERR = "Failed to fetch locations.";

const defaultFilters: ILocationsSearchFilters = {
  city: "",
  radiusInKm: 100,
  minCapacity: 10,
  latitude: NaN,
  longitude: NaN,
};

const LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX = "locations-search-";

const RadiusInKmFilterComponent = ({
  radiusInKm,
  setRadiusInKm,
  className,
}: {
  radiusInKm: number;
  setRadiusInKm: (val: number) => void;
  className?: string;
}) => (
  <SearchResultsFilterContainer className={className}>
    <div className="flex justify-between gap-4 items-center">
      <Label className="flex items-center gap-4">
        <Navigation className="w-4 h-4" /> Radius (km)
      </Label>
      <span className="text-sm font-medium">
        {isNaN(radiusInKm) ? "Disabled" : `${radiusInKm} km`}
      </span>
      <FunctionalButton
        variant="ghost"
        onClick={() =>
          isNaN(radiusInKm)
            ? setRadiusInKm(defaultFilters.radiusInKm)
            : setRadiusInKm(NaN)
        }
      >
        {isNaN(radiusInKm) ? "Enable" : "Disable"}
      </FunctionalButton>
    </div>
    <Slider
      value={[radiusInKm || 10]}
      min={10}
      max={10000}
      step={10}
      onValueChange={([val]) => setRadiusInKm(val)}
    />
  </SearchResultsFilterContainer>
);

export default function Locations() {
  const {
    val: city,
    debouncedVal: cityDebounced,
    getSerializedDebouncedValStable: getCitySerializedStable,
    setValInstantlyStable: setCityInstantlyStable,
    setVal: setCity,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.city, {
    entryName: `${LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX}city`,
    defaultValIfNotSavedAtAll: "",
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: radiusInKm,
    debouncedVal: radiusInKmDebounced,
    getSerializedDebouncedValStable: getRadiusInKmSerializedStable,
    setValInstantlyStable: setRadiusInKmInstantlyStable,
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
    debouncedVal: minCapacityDebounced,
    getSerializedDebouncedValStable: getMinCapacitySerializedStable,
    setValInstantlyStable: setMinCapacityInstantlyStable,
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
    debouncedVal: latitudeDebounced,
    getSerializedDebouncedValStable: getLatitudeSerializedStable,
    setValInstantlyStable: setLatitudeInstantlyStable,
    setVal: setLatitude,
  } = useStateWithDebouncedAndSavedVal(NaN, {
    entryName: `${LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX}latitude`,
    defaultValIfNotSavedAtAll: defaultFilters.latitude,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
    serializeStable: serializeNumberStable,
    deserializeStable: deserializeNumberStable,
  });

  const {
    val: longitude,
    debouncedVal: longitudeDebounced,
    getSerializedDebouncedValStable: getLongitudeSerializedStable,
    setValInstantlyStable: setLongitudeInstantlyStable,
    setVal: setLongitude,
  } = useStateWithDebouncedAndSavedVal(NaN, {
    entryName: `${LOCATIONS_SEARCH_RESULTS_ENTRY_PREFIX}longitude`,
    defaultValIfNotSavedAtAll: defaultFilters.longitude,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
    serializeStable: serializeNumberStable,
    deserializeStable: deserializeNumberStable,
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
      latitude: getLatitudeSerializedStable(),
      longitude: getLongitudeSerializedStable(),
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
    },
    retry: 2,
  });
  const errorData = extractErrorData(error);
  const { content: locations, totalElements, totalPages } = data?.data || {};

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
            />

            <SearchResultsFilterContainer>
              <FunctionalButton variant="ghost" onClick={resetFilters}>
                <ArchiveRestoreIcon className="w-4 h-4 mr-2" /> Reset
              </FunctionalButton>
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer>
              <GetMyLocation
                onCoordinatesRetrieved={(coords) => {
                  setLatitudeInstantlyStable(coords.latitude);
                  setLongitudeInstantlyStable(coords.longitude);
                }}
              />
              <article className="flex flex-row justify-center items-center gap-4">
                <InputLabel
                  htmlFor="search-location-latitude"
                  visibleLabel="Latitude"
                  val={numberValToInputLabelString(latitude)}
                  onChange={(newVal) => {
                    setLatitude(stringValFromInputLabelToNumber(newVal));
                  }}
                />
                <InputLabel
                  htmlFor="search-location-longitude"
                  visibleLabel="Longitude"
                  val={numberValToInputLabelString(longitude)}
                  onChange={(newVal) => {
                    setLongitude(stringValFromInputLabelToNumber(newVal));
                  }}
                />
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
                  />
                  {isLoading && <Loader />}
                </SheetHeader>

                <div className="h-full w-full bg-slate-100">
                  <LocationSearchMapComponent
                    locations={locations}
                    latitude={latitude}
                    longitude={longitude}
                    radiusInKm={radiusInKm}
                    isLoading={isLoading}
                    setLatitude={setLatitude}
                    setLongitude={setLongitude}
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
                    <Link to={`/locations/${loc.id}`} state={{ location: loc }}>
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
              <SearchResultsPages
                curPage={page}
                setCurPage={setPage}
                totalPages={totalPages}
              >
                <div className="flex items-center gap-2">
                  <span className="text-sm text-muted-foreground whitespace-nowrap">
                    Show:
                  </span>
                  <Select
                    value={String(pageSize)}
                    onValueChange={(val) => setPageSize(Number(val))}
                  >
                    <SelectTrigger>
                      <SelectValue placeholder="10" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="10">10</SelectItem>
                      <SelectItem value="20">20</SelectItem>
                      <SelectItem value="50">50</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              </SearchResultsPages>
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
