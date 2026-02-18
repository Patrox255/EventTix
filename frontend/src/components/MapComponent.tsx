/* eslint-disable react-refresh/only-export-components */
import { MapContainer, TileLayer, Marker, Popup, useMap } from "react-leaflet";
import L, { latLng } from "leaflet";
import { useContext, useEffect, useRef, type ReactNode } from "react";
import "leaflet/dist/leaflet.css";
import markerIcon from "leaflet/dist/images/marker-icon.png";
import markerShadow from "leaflet/dist/images/marker-shadow.png";
import { isEqual } from "lodash";
import type { ILocationCoordinates } from "./location/GetMyLocation";
import { renderToString } from "react-dom/server";
import { MapPin, type LucideIcon } from "lucide-react";
import { testCtx } from "./location/LocationSearchMapComponent";

const DEFAULT_ICON = L.icon({
  iconUrl: markerIcon,
  shadowUrl: markerShadow,
  iconSize: [25, 41],
  iconAnchor: [12, 41],
});
L.Marker.prototype.options.icon = DEFAULT_ICON;

function ResizeMap() {
  const map = useMap();
  useEffect(() => {
    const observer = new ResizeObserver(() => {
      map.invalidateSize();
    });
    const mapContainer = map.getContainer();
    observer.observe(mapContainer);

    return () => observer.unobserve(mapContainer);
  }, [map]);
  return null;
}

function SetBounds<T extends ILocationCoordinates>({
  locations,
}: {
  locations: T[];
}) {
  const map = useMap();
  const prevLocationsRef = useRef<T[]>(undefined);
  const { isLoading } = useContext(testCtx);

  useEffect(() => {
    console.log(
      isLoading,
      JSON.stringify(prevLocationsRef.current),
      JSON.stringify(locations),
      isEqual(prevLocationsRef.current, locations),
    );
    if (isEqual(prevLocationsRef.current, locations)) return;
    prevLocationsRef.current = locations;
    if (!locations || locations.length === 0) return;

    const points = locations
      .filter(
        (loc) =>
          loc.latitude !== undefined &&
          !isNaN(loc.latitude) &&
          loc.longitude !== undefined &&
          !isNaN(loc.longitude),
      )
      .map((loc) => latLng(loc.latitude, loc.longitude));
    if (points.length === 0) return;

    const bounds = L.latLngBounds(points);
    map.fitBounds(bounds, {
      padding: [50, 50],
      maxZoom: 15,
    });
  }, [isLoading, locations, map]);

  return null;
}

export type customIconForMarkerFn<T extends ILocationCoordinates> = (
  loc: T,
) => L.DivIcon;

export const defaultIconForMarkerInnerContentGenerator = (
  Icon: LucideIcon,
  colorClass?: string,
  size?: number,
) => (
  <div className={`relative ${colorClass}`}>
    <Icon size={size} />
  </div>
);

export const defaultCustomIconForMarkerGenerator =
  <T extends ILocationCoordinates>(
    {
      Icon,
      colorClass,
      size,
    }: {
      Icon: LucideIcon;
      colorClass?: string;
      size: number;
    } = {
      Icon: MapPin,
      colorClass: "text-red",
      size: 32,
    },
  ): customIconForMarkerFn<T> =>
  () => {
    const iconHtml = renderToString(
      defaultIconForMarkerInnerContentGenerator(Icon, colorClass, size),
    );
    return L.divIcon({
      html: iconHtml,
      className: "custom-leaflet-div-icon",
      iconSize: [size, size],
      iconAnchor: [size / 2, size],
      popupAnchor: [0, -size],
    });
  };

const DEFAULT_CENTER = [52.23, 21.01];

const MapComponent = <
  T extends ILocationCoordinates & {
    header: string;
    id: string;
  },
>({
  locations,
  iconGenerator = defaultCustomIconForMarkerGenerator({
    Icon: MapPin,
    colorClass: "text-red",
    size: 32,
  }),
  children,
}: {
  locations?: T[];
  iconGenerator?: customIconForMarkerFn<T>;
  children?: ReactNode;
}) => {
  return (
    <MapContainer
      center={latLng(DEFAULT_CENTER[0], DEFAULT_CENTER[1])}
      zoom={6}
      style={{ height: "100%", width: "100%" }}
    >
      <ResizeMap />
      <SetBounds
        locations={
          locations?.map((loc) => ({
            latitude: loc.latitude,
            longitude: loc.longitude,
          })) || []
        }
      />
      {children}

      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
      />

      {locations?.map((loc) => {
        const position =
          loc.latitude && loc.longitude
            ? latLng(loc.latitude, loc.longitude)
            : null;

        if (!position) return null;

        return (
          <Marker key={loc.id} position={position} icon={iconGenerator(loc)}>
            <Popup>
              <div className="p-1">
                <h3 className="font-bold">{loc.header}</h3>
              </div>
            </Popup>
          </Marker>
        );
      })}
    </MapContainer>
  );
};

export default MapComponent;
