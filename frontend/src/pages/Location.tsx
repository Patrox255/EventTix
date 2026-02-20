import { LocationOverview } from "@/components/location/LocationOverview";
import type { ISearchResultsLocationDto } from "@/lib/http";
import { useLocation, useParams } from "react-router";

export default function Location() {
  const { state } = useLocation();
  const locationFromProps = state?.location as
    | ISearchResultsLocationDto
    | undefined;
  const { locationId } = useParams() as {
    locationId?: string;
  };

  return (
    <LocationOverview
      locationFromProps={locationFromProps}
      locationId={locationId}
    />
  );
}
