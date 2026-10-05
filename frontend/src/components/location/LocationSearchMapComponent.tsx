import type { ISearchResultsLocationDto } from "@/lib/http";
import MapComponent from "../map/MapComponent";
import LocationsMapComponentCustomIcon from "./LocationsMapComponentCustomIcon";
import { Circle } from "react-leaflet";

const USER_LOCATION_ID = "user-location";
const omitReactingToChangeOfUserLocationStable = [USER_LOCATION_ID];

export default function LocationSearchMapComponent({
  locations,
  latitude,
  longitude,
  radiusInKm,
  isLoading,
  setLatitude,
  setLongitude,
}: {
  locations?: ISearchResultsLocationDto[];
  latitude: number;
  longitude: number;
  radiusInKm: number;
  isLoading?: boolean;
  setLatitude: (val: number) => void;
  setLongitude: (val: number) => void;
}) {
  const providedUserLocation = !isNaN(latitude) && !isNaN(longitude);

  return (
    <MapComponent
      locations={[
        ...(locations?.map((loc) => ({
          latitude: loc.latitude,
          longitude: loc.longitude,
          header: loc.name,
          id: loc.id,
          isUser: false,
        })) || []),
        ...(providedUserLocation
          ? [
              {
                latitude: latitude,
                longitude: longitude,
                header: "Your location",
                id: USER_LOCATION_ID,
                isUser: true,
              },
            ]
          : []),
      ]}
      setBoundsOmitReactingToSpecificLocationsIdsStable={
        omitReactingToChangeOfUserLocationStable
      }
      iconGenerator={LocationsMapComponentCustomIcon}
      isLoading={isLoading}
      onClick={(coords) => {
        setLatitude(coords.latitude);
        setLongitude(coords.longitude);
      }}
    >
      {providedUserLocation && !isNaN(radiusInKm) && (
        <Circle
          center={[latitude, longitude]}
          radius={radiusInKm * 1000}
          pathOptions={{
            fillColor: "blue",
            color: "",
            fillOpacity: 0.2,
          }}
        />
      )}
    </MapComponent>
  );
}
