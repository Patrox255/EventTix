import { MapIcon, MapPin, Navigation, Users } from "lucide-react";
import { Card, CardContent } from "../ui/card";
import type { ISearchResultsLocationDto } from "@/lib/http";
import IconBase from "../generic/IconBase";

export const LocationResultCard = ({
  location,
}: {
  location: ISearchResultsLocationDto;
}) => {
  return (
    <Card className="cursor-pointer border-l-4 border-l-primary mx-auto hover:shadow-lg transition-all duration-300 hover:border-l-primary/50 hover:bg-accent/80">
      <CardContent className="p-5">
        <div className="flex justify-between items-start">
          <div className="space-y-1">
            <h3 className="text-xl font-bold text-primary">{location.name}</h3>
            <div className="flex items-center">
              <IconBase Icon={MapPin} noBg />
              <span className="ml-1 text-muted-foreground text-sm">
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
            <IconBase Icon={Users} />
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
            <IconBase Icon={MapIcon} />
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
