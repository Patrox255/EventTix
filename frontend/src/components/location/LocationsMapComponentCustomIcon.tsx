import { renderToString } from "react-dom/server";
import { type customIconForMarkerFn } from "../map/MapComponent";
import { MapPin, User, type LucideProps } from "lucide-react";
import L from "leaflet";
import type { ILocationCoordinates } from "./GetMyLocation";

const lucideIconProps: LucideProps = {
  size: 32,
  fill: "currentColor",
  opacity: 0.8,
};

const LocationsMapComponentCustomIcon: customIconForMarkerFn<
  ILocationCoordinates & {
    isUser?: boolean;
  }
> = (loc) => {
  const Icon = loc.isUser ? User : MapPin;

  const iconHtml = renderToString(
    <div className="relative fill-current">
      {loc.isUser && (
        <span className="absolute inset-0 rounded-full bg-blue-400 animate-ping opacity-75"></span>
      )}
      <div className="text-primary">
        <Icon {...lucideIconProps} />
      </div>
    </div>,
  );

  return L.divIcon({
    html: iconHtml,
    className: "custom-leaflet-div-icon",
    iconSize: [32, 32],
    iconAnchor: [16, 32],
    popupAnchor: [0, -32],
  });
};

export default LocationsMapComponentCustomIcon;
