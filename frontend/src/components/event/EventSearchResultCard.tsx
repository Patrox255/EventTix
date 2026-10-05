import {
  Calendar,
  MapPin,
  Users,
  Navigation,
  Building2,
  Clock,
  Badge,
} from "lucide-react";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import type { SearchResultsEventDto } from "@/generated/api/types/SearchResultsEventDto";
import { formatDateTime, numberValToInputLabelString } from "@/lib/utils";

export function EventSearchResultCard({
  event,
}: {
  event: SearchResultsEventDto;
}) {
  const start = formatDateTime(event.startDatetime);
  const end = event.endDatetime ? formatDateTime(event.endDatetime) : null;

  return (
    <Card className="w-full h-full flex flex-col overflow-hidden hover:shadow-md transition-all duration-200 border-border/50 hover:border-primary/30">
      <CardHeader className="pb-3">
        <div className="flex justify-between items-start gap-4">
          <div className="flex flex-col gap-1">
            <CardTitle className="text-xl font-bold line-clamp-2 leading-tight text-foreground">
              {event.title || "Untitled Event"}
            </CardTitle>
            <CardDescription className="flex items-center gap-1.5 mt-1 font-medium text-primary/80">
              <Building2 className="w-4 h-4" />
              <span className="line-clamp-1">
                {event.organizer || "Unknown Organizer"}
              </span>
            </CardDescription>
          </div>
          {event.eventStatus && (
            <Badge className="shrink-0 uppercase text-[10px] tracking-wider">
              {event.eventStatus.name}
            </Badge>
          )}
        </div>
      </CardHeader>

      <CardContent className="flex flex-col gap-4 grow">
        <div className="flex flex-col gap-3">
          <div className="flex items-start gap-2.5 text-sm">
            <div className="bg-primary/10 p-1.5 rounded-md text-primary mt-0.5 shrink-0">
              <Calendar className="w-4 h-4" />
            </div>
            <div className="flex flex-col">
              <span className="font-medium text-foreground">
                {typeof start === "object" ? start.date : start}
              </span>
              {typeof start === "object" && (
                <div className="flex items-center gap-1 text-muted-foreground mt-0.5">
                  <Clock className="w-3 h-3" />
                  <span>{start.time}</span>
                  {end && typeof end === "object" && (
                    <>
                      <span className="mx-0.5">-</span>
                      <span>
                        {start.date !== end.date
                          ? `${end.date} ${end.time}`
                          : end.time}
                      </span>
                    </>
                  )}
                </div>
              )}
            </div>
          </div>

          {event.locationData && (
            <div className="flex items-start gap-2.5 text-sm">
              <div className="bg-secondary p-1.5 rounded-md text-secondary-foreground mt-0.5 shrink-0">
                <MapPin className="w-4 h-4" />
              </div>
              <div className="flex flex-col">
                <span className="font-medium text-foreground line-clamp-1">
                  {event.locationData.name}
                </span>
                <span className="text-muted-foreground line-clamp-1 mt-0.5">
                  {event.locationData.city}
                  {event.locationData.address &&
                    `, ${event.locationData.address}`}
                </span>
              </div>
            </div>
          )}
        </div>

        <div className="mt-auto pt-4 flex flex-wrap items-center gap-x-4 gap-y-2 text-sm text-muted-foreground border-t border-border/50">
          {event.subdivisionMaxCapacity !== undefined &&
            event.subdivisionMaxCapacity > 0 && (
              <div
                className="flex items-center gap-1.5"
                title="Maximum Capacity"
              >
                <Users className="w-4 h-4" />
                <span className="font-medium">
                  {event.subdivisionMaxCapacity.toLocaleString()}
                </span>
              </div>
            )}

          {event.locationData?.distanceInKm !== undefined && (
            <div
              className="flex items-center gap-1.5 text-primary/80"
              title="Distance from you"
            >
              <Navigation className="w-4 h-4" />
              <span className="font-medium">
                {numberValToInputLabelString(event.locationData.distanceInKm)}{" "}
                km
              </span>
            </div>
          )}
        </div>
      </CardContent>
    </Card>
  );
}
