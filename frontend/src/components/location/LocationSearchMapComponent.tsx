import type { ISearchResultsLocationDto } from "@/lib/http";
import MapComponent from "../MapComponent";
import LocationsMapComponentCustomIcon from "./LocationsMapComponentCustomIcon";
import { Circle } from "react-leaflet";
import { LatLng } from "leaflet";
import { createContext } from "react";

export const testCtx = createContext<{ isLoading: boolean }>({
  isLoading: false,
});

export default function LocationSearchMapComponent({
  locations,
  latitude,
  longitude,
  radiusInKm,
}: {
  locations?: ISearchResultsLocationDto[];
  latitude: number;
  longitude: number;
  radiusInKm: number;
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
                id: "user-location",
                isUser: true,
              },
            ]
          : []),
      ]}
      iconGenerator={LocationsMapComponentCustomIcon}
    >
      {providedUserLocation && !isNaN(radiusInKm) && (
        <Circle
          center={[latitude, longitude]}
          radius={radiusInKm * 1000}
          pathOptions={{
            fillColor: "blue",
            color: "",
          }}
        />
      )}
    </MapComponent>
  );
}
