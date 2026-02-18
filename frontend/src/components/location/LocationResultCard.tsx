import { MapIcon, MapPin, Navigation, Users } from "lucide-react";
import { Card, CardContent } from "../ui/card";
import type { ISearchResultsLocationDto } from "@/lib/http";

export const LocationResultCard = ({
  location,
}: {
  location: ISearchResultsLocationDto;
}) => {
  return (
    <Card className="cursor-pointer border-l-4 border-l-primary mx-auto">
      <CardContent className="p-5">
        <div className="flex justify-between items-start">
          <div className="space-y-1">
            <h3 className="text-xl font-bold text-primary">{location.name}</h3>
            <div className="flex items-center text-muted-foreground text-sm">
              <MapPin className="w-4 h-4 mr-1" />
              <span>
                {location.city}, {location.address}
              </span>
            </div>
          </div>

          {location.distanceInKm && (
            <div className="bg-secondary px-3 py-1 rounded-full flex items-center text-xs font-semibold">
              <Navigation className="w-3 h-3 mr-1 text-foreground fill-current" />
              {location.distanceInKm.toFixed(1)} km
            </div>
          )}
        </div>

        <div className="mt-6 flex items-center gap-6">
          <div className="flex items-center gap-2">
            <div className="p-2 bg-primary/10 rounded-lg">
              <Users className="w-4 h-4 text-primary" />
            </div>
            <div>
              <p className="text-xs text-muted-foreground uppercase tracking-wider font-bold">
                Max Capacity
              </p>
              <p className="text-sm font-semibold">
                {location.maxCapacity.toLocaleString()} people
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <div className="p-2 bg-primary/10 rounded-lg">
              <MapIcon className="w-4 h-4 text-primary" />
            </div>
            <div>
              <p className="text-xs text-muted-foreground uppercase tracking-wider font-bold">
                Coordinates
              </p>
              <p className="text-sm font-semibold">
                {location.latitude.toFixed(3)}, {location.longitude.toFixed(3)}
              </p>
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  );
};
