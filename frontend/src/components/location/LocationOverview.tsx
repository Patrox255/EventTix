import {
  getLocationById,
  type ILocationDto,
  type IQueryClientMeta,
  type ISearchResultsLocationDto,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { Card, CardContent, CardHeader, CardTitle } from "../ui/card";
import FunctionalButton from "../generic/FunctionalButton";
import { Copy, Globe, MapIcon, MapPin, Navigation } from "lucide-react";
import { useQuery } from "@tanstack/react-query";
import { getLocationByIdQueryKey } from "@/lib/queryKeys";
import { Skeleton } from "../ui/skeleton";
import ErrorAlert from "../generic/ErrorAlert";
import { extractErrorData, numberValToInputLabelString } from "@/lib/utils";
import IconBase from "../generic/IconBase";
import LocationSubdivision from "./LocationSubdivision";
import LocationSubdivisionCreateCtxProvider from "@/store/LocationSubdivisionCreateCtx";
import { Badge } from "../ui/badge";

const LOCATION_DETAILS_STALE_TIME_IF_PROVIDED_BY_PROPS = 1000 * 30;

export const LocationOverview = ({
  locationFromProps,
  locationId,
}: {
  locationFromProps?: ISearchResultsLocationDto;
  locationId?: string;
}) => {
  const {
    data: location,
    error,
    isLoading,
  } = useQuery<ILocationDto, tanstackBackendErrorType>({
    queryKey: getLocationByIdQueryKey(locationId || ""),
    queryFn: ({ signal }) => getLocationById(locationId || "", signal),
    enabled: locationId !== undefined,
    meta: {
      showToastError: true,
      defaultErrorMesssage: "Failed to load location details",
    } as IQueryClientMeta,
    initialData: locationFromProps,
    staleTime: locationFromProps
      ? LOCATION_DETAILS_STALE_TIME_IF_PROVIDED_BY_PROPS
      : 0,
  });

  const copyToClipboard = (text: string) => {
    navigator.clipboard.writeText(text);
  };
  const errorData = extractErrorData(error);

  if (isLoading) {
    return (
      <div className="space-y-4 p-4">
        <Skeleton className="h-24 w-[400px]" />
        <Skeleton className="h-16 w-[200px]" />
        <div className="space-y-2">
          <Skeleton className="h-4 w-full" />
          <Skeleton className="h-4 w-full" />
          <Skeleton className="h-8 w-[400px]" />
        </div>
      </div>
    );
  }

  if (errorData) {
    return (
      <ErrorAlert
        title="Error loading location details"
        description={errorData.error || "An unexpected error occurred."}
      />
    );
  }

  if (!location) {
    return <h1>Location not found</h1>;
  }

  return (
    <article className="w-full flex flex-col justify-center items-center gap-8">
      <Card className="w-full max-w-md overflow-hidden border-l-4 border-l-primary transition-all duration-300 hover:border-primary/50 hover:bg-accent/10">
        <CardHeader className="pb-2">
          <div className="flex justify-between items-start">
            <Badge className="mb-2 font-mono text-[10px]">
              ID: {location.id.substring(0, 8)}...
            </Badge>
            <FunctionalButton
              variant="ghost"
              size="icon"
              className="h-8 w-8 text-muted-foreground"
              onClick={() =>
                copyToClipboard(`${location.latitude}, ${location.longitude}`)
              }
            >
              <Copy className="h-4 w-4" />
            </FunctionalButton>
          </div>
          <CardTitle className="text-2xl font-bold text-primary">
            {location.name}
          </CardTitle>
        </CardHeader>

        <CardContent className="space-y-4">
          <div className="flex items-center gap-3">
            <IconBase Icon={MapPin} />
            <div>
              <p className="text-sm font-medium leading-none mb-1">Address</p>
              <p className="text-sm text-muted-foreground">
                {location.address}
              </p>
              <p className="text-sm text-muted-foreground">
                {location.postalCode} {location.city}
              </p>
            </div>
          </div>

          <hr className="border-border" />

          <div className="grid grid-cols-2 gap-4">
            <div className="flex items-center gap-2">
              <IconBase Icon={Navigation} />
              <div>
                <p className="text-[10px] uppercase text-muted-foreground font-bold leading-tight">
                  Latitude
                </p>
                <p className="text-sm font-mono">
                  {numberValToInputLabelString(location.latitude)}
                </p>
              </div>
            </div>

            <div className="flex items-center gap-2">
              <IconBase Icon={Globe} />
              <div>
                <p className="text-[10px] uppercase text-muted-foreground font-bold leading-tight">
                  Longitude
                </p>
                <p className="text-sm font-mono">
                  {numberValToInputLabelString(location.longitude)}
                </p>
              </div>
            </div>
          </div>

          <FunctionalButton
            variant="outline"
            className="w-full mt-2 group"
            onClick={() =>
              window.open(
                `https://www.google.com/maps?q=${location.latitude},${location.longitude}`,
                "_blank",
              )
            }
          >
            <MapIcon className="mr-2 h-4 w-4 group-hover:text-primary transition-colors" />
            Open in External Maps
          </FunctionalButton>
        </CardContent>
      </Card>
      <LocationSubdivisionCreateCtxProvider
        canCreate={location.isLocationManager}
      >
        <LocationSubdivision location={location} />
      </LocationSubdivisionCreateCtxProvider>
    </article>
  );
};
