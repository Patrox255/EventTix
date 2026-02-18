import { useCallback, useMemo, type ReactNode } from "react";
import {
  Search,
  Users,
  Navigation,
  MapIcon,
  ArchiveRestoreIcon,
} from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Slider } from "@/components/ui/slider";
import {
  getLocations,
  type ApiErrorData,
  type ILocationSearchFiltersSerialized,
  type IGetLocationsResponse,
} from "@/lib/http";
import FunctionalButton from "@/components/FunctionalButton";
import {
  cn,
  extractErrorData,
  numberValToInputLabelString,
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
import MapComponent from "@/components/MapComponent";
import {
  Sheet,
  SheetContent,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from "@/components/ui/sheet";
import GetMyLocation from "@/components/location/GetMyLocation";
import InputLabel from "@/components/InputLabel";
import LocationsMapComponentCustomIcon from "@/components/location/LocationsMapComponentCustomIcon";
import LocationSearchMapComponent, {
  testCtx,
} from "@/components/location/LocationSearchMapComponent";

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
}: {
  radiusInKm: number;
  setRadiusInKm: (val: number) => void;
}) => (
  <SearchResultsFilterContainer>
    <div className="flex justify-between gap-4">
      <Label className="flex items-center gap-4">
        <Navigation className="w-4 h-4" /> Radius (km)
      </Label>
      <span className="text-sm font-medium">{radiusInKm} km</span>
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

  const filtersSerialized = useMemo<ILocationSearchFiltersSerialized>(
    () => ({
      city: getCitySerializedStable(),
      latitude: getLatitudeSerializedStable(),
      longitude: getLongitudeSerializedStable(),
      radiusInKm: getRadiusInKmSerializedStable(),
      minCapacity: getMinCapacitySerializedStable(),
    }),
    [
      getCitySerializedStable,
      getMinCapacitySerializedStable,
      getRadiusInKmSerializedStable,
      getLatitudeSerializedStable,
      getLongitudeSerializedStable,
    ],
  );

  const { data, isLoading, error } = useQuery<
    AxiosResponse<IGetLocationsResponse>,
    AxiosError<ApiErrorData>
  >({
    queryKey: ["locations", filtersSerialized],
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
  const locations = data?.data?.content || undefined;

  console.log(isLoading, JSON.stringify(locations));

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
                  {isNaN(minCapacity) ? "" : minCapacity}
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
                disabled={isNaN(minCapacity)}
              />
            </SearchResultsFilterContainer>

            <RadiusInKmFilterComponent
              radiusInKm={radiusInKm}
              setRadiusInKm={setRadiusInKm}
            />

            <SearchResultsFilterContainer>
              <FunctionalButton
                variant="ghost"
                onClick={() => {
                  setCity(defaultFilters.city);
                  setRadiusInKm(defaultFilters.radiusInKm);
                  setMinCapacity(defaultFilters.minCapacity);
                  setLatitude(defaultFilters.latitude);
                  setLongitude(defaultFilters.longitude);
                }}
              >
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
                <SheetHeader className="p-4">
                  <SheetTitle>Geographic Overview</SheetTitle>
                  <RadiusInKmFilterComponent
                    radiusInKm={radiusInKm}
                    setRadiusInKm={setRadiusInKm}
                  />
                </SheetHeader>

                <div className="h-full w-full bg-slate-100">
                  {!isLoading && (
                    <testCtx.Provider value={{ isLoading: isLoading }}>
                      <LocationSearchMapComponent
                        locations={locations}
                        latitude={latitude}
                        longitude={longitude}
                        radiusInKm={radiusInKm}
                      />
                    </testCtx.Provider>
                  )}
                </div>
              </SheetContent>
            </Sheet>
          </div>
        </CardContent>
      </Card>
      {(data?.data || isLoading) && (
        <Card className="w-full p-4 grid grid-cols-[repeat(auto-fit,minmax(300px,1fr))] gap-6 justify-items-center">
          {data?.data && data?.data.content.length > 0 ? (
            data?.data.content.map((loc) => (
              <LocationResultCard key={loc.id} location={loc} />
            ))
          ) : (
            <p>No suitable locations found</p>
          )}
          {isLoading && <Loader />}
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
