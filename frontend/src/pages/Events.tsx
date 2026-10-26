import { useMemo } from "react";
import {
  Search,
  Users,
  ArchiveRestoreIcon,
  SearchX,
  CalendarDays,
  Building,
  UserCircle,
  Ticket,
  MapIcon,
} from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { Label } from "@/components/ui/label";
import { Slider } from "@/components/ui/slider";
import {
  getEvents,
  type IEventSearchFiltersSerialized,
  type tanstackBackendErrorType,
  getCoordinatesObj,
  COORDINATES_SEARCH_PARAMS_KEYS,
  type PageableResponse,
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
import ErrorAlert from "@/components/generic/ErrorAlert";
import Loader from "@/components/generic/Loader";
import GetMyLocation from "@/components/location/GetMyLocation";
import InputLabel from "@/components/generic/InputLabel";
import { getEventsQueryKey } from "@/lib/queryKeys";
import { Link } from "react-router";
import SearchResultsPagesWithPageSizeSelect from "@/components/search-results/SearchResultsPagesWithPageSizeSelect";
import { Input } from "@/components/ui/input";
import SearchResultsFilterContainer from "@/components/search-results/SearchResultsFilterContainer";
import RadiusInKmFilterComponent from "@/components/map/RadiusInKmFilterComponent";
import type { SearchResultsEventDto } from "@/generated/api/types";
import { EventSearchResultCard } from "@/components/event/EventSearchResultCard";

interface IEventsSearchFilters {
  title: string;
  city: string;
  locationName: string;
  organizer: string;
  startDatetimeFrom: string;
  startDatetimeTo: string;
  latitude: string;
  longitude: string;
  radiusInKm: number;
  minCapacity: number;
  minLeftTickets: number;
}

const DEFAULT_EVENTS_SEARCH_ERR = "Failed to fetch events.";

const defaultFilters: IEventsSearchFilters = {
  title: "",
  city: "",
  locationName: "",
  organizer: "",
  startDatetimeFrom: "",
  startDatetimeTo: "",
  radiusInKm: 100,
  minCapacity: 10,
  minLeftTickets: 0,
  latitude: "",
  longitude: "",
};

const EVENTS_SEARCH_RESULTS_ENTRY_PREFIX = "events-search-";

export default function Events() {
  const {
    val: title,
    getSerializedDebouncedValStable: getTitleSerializedStable,
    setVal: setTitle,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.title, {
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}title`,
    defaultValIfNotSavedAtAll: defaultFilters.title,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: city,
    getSerializedDebouncedValStable: getCitySerializedStable,
    setVal: setCity,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.city, {
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}city`,
    defaultValIfNotSavedAtAll: defaultFilters.city,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: locationName,
    getSerializedDebouncedValStable: getLocationNameSerializedStable,
    setVal: setLocationName,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.locationName, {
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}locationName`,
    defaultValIfNotSavedAtAll: defaultFilters.locationName,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: organizer,
    getSerializedDebouncedValStable: getOrganizerSerializedStable,
    setVal: setOrganizer,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.organizer, {
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}organizer`,
    defaultValIfNotSavedAtAll: defaultFilters.organizer,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: startDatetimeFrom,
    getSerializedDebouncedValStable: getStartDatetimeFromSerializedStable,
    setVal: setStartDatetimeFrom,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.startDatetimeFrom, {
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}startDatetimeFrom`,
    defaultValIfNotSavedAtAll: defaultFilters.startDatetimeFrom,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: startDatetimeTo,
    getSerializedDebouncedValStable: getStartDatetimeToSerializedStable,
    setVal: setStartDatetimeTo,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.startDatetimeTo, {
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}startDatetimeTo`,
    defaultValIfNotSavedAtAll: defaultFilters.startDatetimeTo,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: radiusInKm,
    getSerializedDebouncedValStable: getRadiusInKmSerializedStable,
    setVal: setRadiusInKm,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.radiusInKm, {
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}radiusInKm`,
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
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}minCapacity`,
    defaultValIfNotSavedAtAll: defaultFilters.minCapacity,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
    serializeStable: serializeNumberStable,
    deserializeStable: deserializeNumberStable,
  });

  const {
    val: minLeftTickets,
    getSerializedDebouncedValStable: getMinLeftTicketsSerializedStable,
    setVal: setMinLeftTickets,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.minLeftTickets, {
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}minLeftTickets`,
    defaultValIfNotSavedAtAll: defaultFilters.minLeftTickets,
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
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}latitude`,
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
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}longitude`,
    defaultValIfNotSavedAtAll: defaultFilters.longitude,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    debouncedVal: page,
    getSerializedDebouncedValStable: getPageSerializedStable,
    setValInstantlyStable: setPage,
  } = useStateWithDebouncedAndSavedVal(1, {
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}page`,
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
    entryName: `${EVENTS_SEARCH_RESULTS_ENTRY_PREFIX}pageSize`,
    defaultValIfNotSavedAtAll: 10,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
    serializeStable: serializeNumberStable,
    deserializeStable: deserializeNumberStable,
  });

  const resetFilters = () => {
    setTitle(defaultFilters.title);
    setCity(defaultFilters.city);
    setLocationName(defaultFilters.locationName);
    setOrganizer(defaultFilters.organizer);
    setStartDatetimeFrom(defaultFilters.startDatetimeFrom);
    setStartDatetimeTo(defaultFilters.startDatetimeTo);
    setRadiusInKm(defaultFilters.radiusInKm);
    setMinCapacity(defaultFilters.minCapacity);
    setMinLeftTickets(defaultFilters.minLeftTickets);
    setLatitude(defaultFilters.latitude);
    setLongitude(defaultFilters.longitude);
    setPage(1);
    setPageSize(10);
  };

  const filtersSerialized = useMemo<IEventSearchFiltersSerialized>(
    () => ({
      title: getTitleSerializedStable(),
      city: getCitySerializedStable(),
      locationName: getLocationNameSerializedStable(),
      organizer: getOrganizerSerializedStable(),
      startDatetimeFrom: getStartDatetimeFromSerializedStable(),
      startDatetimeTo: getStartDatetimeToSerializedStable(),
      ...getCoordinatesObj(
        getLatitudeSerializedStable(),
        getLongitudeSerializedStable(),
      ),
      radiusInKm: getRadiusInKmSerializedStable(),
      minCapacity: getMinCapacitySerializedStable(),
      minLeftTickets: getMinLeftTicketsSerializedStable(),
      page: getPageSerializedStable(),
      size: getPageSizeSerializedStable(),
    }),
    [
      getTitleSerializedStable,
      getCitySerializedStable,
      getLocationNameSerializedStable,
      getOrganizerSerializedStable,
      getStartDatetimeFromSerializedStable,
      getStartDatetimeToSerializedStable,
      getLatitudeSerializedStable,
      getLongitudeSerializedStable,
      getRadiusInKmSerializedStable,
      getMinCapacitySerializedStable,
      getMinLeftTicketsSerializedStable,
      getPageSerializedStable,
      getPageSizeSerializedStable,
    ],
  );

  const { data, isLoading, error } = useQuery<
    AxiosResponse<PageableResponse<SearchResultsEventDto>>,
    tanstackBackendErrorType
  >({
    queryKey: getEventsQueryKey(filtersSerialized),
    queryFn: async ({ signal, queryKey }) =>
      getEvents(
        queryKey[1] as unknown as IEventSearchFiltersSerialized,
        signal,
      ),
    meta: {
      showToastError: true,
      defaultErrorMesssage: DEFAULT_EVENTS_SEARCH_ERR,
    } as IQueryClientMeta,
    retry: 2,
  });
  const errorData = extractErrorData(error);
  const { totalPages } = data?.data || {};

  return (
    <article className="flex flex-col w-full gap-4 justify-center items-center">
      <Card className="w-full bg-background/95">
        <CardContent className="p-6">
          <div className="flex gap-6 flex-wrap items-end w-full">
            <SearchResultsFilterContainer>
              <InputLabel
                htmlFor="title"
                visibleLabel={
                  <>
                    <Search className="w-4 h-4" /> Event Title
                  </>
                }
                val={title}
                onChange={setTitle}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer>
              <InputLabel
                htmlFor="city"
                visibleLabel={
                  <>
                    <Building className="w-4 h-4" /> City
                  </>
                }
                val={city}
                onChange={setCity}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer>
              <InputLabel
                htmlFor="locationName"
                visibleLabel={
                  <>
                    <MapIcon className="w-4 h-4" /> Location Name
                  </>
                }
                val={locationName}
                onChange={setLocationName}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer>
              <InputLabel
                htmlFor="organizer"
                visibleLabel={
                  <>
                    <UserCircle className="w-4 h-4" /> Organizer
                  </>
                }
                val={organizer}
                onChange={setOrganizer}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer>
              <Label
                htmlFor="startDatetimeFrom"
                className="flex items-center gap-2 self-start mb-2"
              >
                <CalendarDays className="w-4 h-4" /> Date From
              </Label>
              <Input
                id="startDatetimeFrom"
                type="datetime-local"
                value={startDatetimeFrom}
                onChange={(e) => setStartDatetimeFrom(e.target.value)}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer>
              <Label
                htmlFor="startDatetimeTo"
                className="flex items-center gap-2 self-start mb-2"
              >
                <CalendarDays className="w-4 h-4" /> Date To
              </Label>
              <Input
                id="startDatetimeTo"
                type="datetime-local"
                value={startDatetimeTo}
                onChange={(e) => setStartDatetimeTo(e.target.value)}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer
              entryName="minCapacity"
              errors={errorData?.errors}
            >
              <div className="flex justify-between gap-4 items-center">
                <Label className="flex items-center gap-4">
                  <Users className="w-4 h-4" /> Min. Capacity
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
                max={100000}
                min={1}
                step={100}
                onValueChange={([val]) => setMinCapacity(val)}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer
              entryName="minLeftTickets"
              errors={errorData?.errors}
            >
              <div className="flex justify-between gap-4 items-center">
                <Label className="flex items-center gap-4">
                  <Ticket className="w-4 h-4" /> Min. Tickets Left
                </Label>
                <span className="text-sm font-medium">
                  {isNaN(minLeftTickets) ? "Disabled" : minLeftTickets}
                </span>
                <FunctionalButton
                  variant="ghost"
                  onClick={() =>
                    setMinLeftTickets(
                      isNaN(minLeftTickets)
                        ? defaultFilters.minLeftTickets
                        : NaN,
                    )
                  }
                >
                  {isNaN(minLeftTickets) ? "Enable" : "Disable"}
                </FunctionalButton>
              </div>
              <Slider
                value={[minLeftTickets || defaultFilters.minLeftTickets]}
                max={50000}
                min={0}
                step={10}
                onValueChange={([val]) => setMinLeftTickets(val)}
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
                  {data?.data.content.map((event) => (
                    <Link
                      to={`/events/${event.id}`}
                      state={{ event }}
                      key={`event-result-card-${event.id}`}
                    >
                      <EventSearchResultCard key={event.id} event={event} />
                    </Link>
                  ))}
                </article>
              ) : (
                <div className="flex flex-col items-center justify-center p-12 text-center border-2 border-dashed rounded-xl bg-muted/30">
                  <div className="p-4 bg-background rounded-full shadow-sm mb-4">
                    <SearchX className="h-10 w-10 text-muted-foreground" />
                  </div>
                  <h3 className="text-xl font-semibold italic">
                    No events found
                  </h3>
                  <p className="text-muted-foreground mt-2 max-w-xs">
                    We couldn't find any events matching your current filters or
                    search radius.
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
            title={errorData.error || DEFAULT_EVENTS_SEARCH_ERR}
            description="Please make sure that the selected filters are valid."
          />
        </article>
      )}
    </article>
  );
}
