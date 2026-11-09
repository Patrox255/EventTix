import { useParams, useNavigate } from "react-router";
import { useQuery } from "@tanstack/react-query";
import {
  Calendar,
  Clock,
  MapPin,
  Building2,
  Users,
  Tag,
  ArrowLeft,
  Share2,
  MapIcon,
  ShieldCheck,
  InfoIcon,
} from "lucide-react";
import {
  Card,
  CardContent,
  CardHeader,
  CardTitle,
  CardDescription,
} from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import FunctionalButton from "@/components/generic/FunctionalButton";
import IconBase from "@/components/generic/IconBase";
import ErrorAlert from "@/components/generic/ErrorAlert";
import {
  getEvent,
  type IQueryClientMeta,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { extractErrorData, formatDateTime, toUsdPrice } from "@/lib/utils";
import { toast } from "sonner";
import type {
  EventDetailsDto,
  EventSectionDetailsDto,
} from "@/generated/api/types";
import { getEventByIdQueryKey } from "@/lib/queryKeys";
import { Badge } from "@/components/ui/badge";
import { useCallback, useMemo, useState } from "react";
import { getSectionKey, mapEventToSubdivision } from "@/lib/eventUtils";
import type {
  OnSeatClick,
  OnStandingSectionClick,
  RenderSectionTooltipExtra,
} from "@/store/LocationSubdivisionSectionsInfoCtx";
import LocationSubdivision from "@/components/location/LocationSubdivision";
import type { AddToCartTarget } from "@/components/cart/AddToCartDialog";
import AddToCartDialog from "@/components/cart/AddToCartDialog";

function EventSectionPriceInfo({
  eventSection,
}: {
  eventSection: EventSectionDetailsDto;
}) {
  const hasDiscount = eventSection.effectivePrice < eventSection.price;
  return (
    <div className="flex flex-col gap-1 border-t pt-2 mt-2 text-xs text-foreground">
      {eventSection.active ? (
        <span className="font-semibold">
          {hasDiscount && (
            <s className="text-muted-foreground mr-1">
              {toUsdPrice(eventSection.price)}
            </s>
          )}
          {toUsdPrice(eventSection.effectivePrice)}
        </span>
      ) : (
        <span className="font-semibold text-destructive">Not on sale</span>
      )}
      <span className="text-muted-foreground">
        Tickets limit: {eventSection.maxTicketsNumber}
      </span>
    </div>
  );
}

export default function EventPage() {
  const { eventId } = useParams<{ eventId: string }>();
  const navigate = useNavigate();
  const [cartTarget, setCartTarget] = useState<AddToCartTarget | null>(null);

  const {
    data: event,
    isLoading,
    error,
  } = useQuery<EventDetailsDto, tanstackBackendErrorType>({
    queryKey: getEventByIdQueryKey(eventId || ""),
    queryFn: ({ signal }) => getEvent(eventId || "", signal),
    enabled: eventId !== undefined,
    meta: {
      showToastError: true,
      defaultErrorMesssage: "Failed to load event details",
    } as IQueryClientMeta,
  });

  const eventSubdivisionMapped = useMemo(
    () => (event ? mapEventToSubdivision(event) : null),
    [event],
  );

  const renderSectionTooltipExtra = useCallback<RenderSectionTooltipExtra>(
    (entry) => {
      const eventSection =
        eventSubdivisionMapped?.eventSectionsByKey[
          getSectionKey(entry.type, entry.section.id)
        ];
      return eventSection ? (
        <EventSectionPriceInfo eventSection={eventSection} />
      ) : null;
    },
    [eventSubdivisionMapped],
  );

  const errorData = extractErrorData(error);

  const handleShare = () => {
    navigator.clipboard.writeText(window.location.href);
    toast.success("Event link copied to clipboard!");
  };

  const handleSeatClick = useCallback<OnSeatClick>(
    (seat, section) =>
      setCartTarget({
        kind: "seat",
        seat,
        section,
        eventSection:
          eventSubdivisionMapped?.eventSectionsByKey[
            getSectionKey("seated", section.id)
          ],
      }),
    [eventSubdivisionMapped],
  );
  const handleStandingClick = useCallback<OnStandingSectionClick>(
    (section) =>
      setCartTarget({
        kind: "standing",
        section,
        eventSection:
          eventSubdivisionMapped?.eventSectionsByKey[
            getSectionKey("standing", section.id)
          ],
      }),
    [eventSubdivisionMapped],
  );

  if (isLoading) {
    return (
      <div className="w-full max-w-7xl mx-auto space-y-6 animate-pulse">
        <Skeleton className="h-10 w-32" />
        <Skeleton className="h-48 w-full rounded-2xl" />
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <Skeleton className="lg:col-span-2 h-125 rounded-2xl" />
          <Skeleton className="h-100 rounded-2xl" />
        </div>
      </div>
    );
  }

  if (errorData || !event || !eventSubdivisionMapped) {
    return (
      <div className="w-full max-w-2xl mx-auto py-12">
        <ErrorAlert
          title="Event Not Found"
          description={
            errorData?.error ||
            "We couldn't load the event details. Please check the URL and try again."
          }
        />
        <FunctionalButton
          variant="outline"
          className="mt-4"
          onClick={() => navigate("/events")}
        >
          <ArrowLeft className="w-4 h-4 mr-2" /> Back to all events
        </FunctionalButton>
      </div>
    );
  }

  const start = formatDateTime(event.startDatetime);
  const end = event.endDatetime ? formatDateTime(event.endDatetime) : null;

  const lowestPrice = event.eventSections?.length
    ? Math.min(...event.eventSections.map((s) => s.effectivePrice))
    : null;

  return (
    <article className="w-full max-w-7xl mx-auto flex flex-col gap-8 pb-16">
      <div className="flex justify-between items-center">
        <FunctionalButton
          variant="ghost"
          size="sm"
          className="text-muted-foreground hover:text-foreground"
          onClick={() => navigate(-1)}
        >
          <ArrowLeft className="w-4 h-4 mr-2" /> Back
        </FunctionalButton>

        <FunctionalButton variant="outline" size="sm" onClick={handleShare}>
          <Share2 className="w-4 h-4 mr-2" /> Share Event
        </FunctionalButton>
      </div>

      <Card className="border-l-4 border-l-primary overflow-hidden shadow-sm">
        <CardHeader className="p-6 md:p-8 space-y-4">
          <div className="flex flex-wrap justify-between items-start gap-4">
            <div className="space-y-2 max-w-3xl">
              <div className="flex items-center gap-2">
                <Badge
                  variant="outline"
                  className="font-medium text-primary border-primary/30"
                >
                  <Building2 className="w-3.5 h-3.5 mr-1" />
                  {event.organizer.name}
                </Badge>
                {event.eventStatus && (
                  <Badge className="uppercase text-[10px] tracking-wider">
                    {event.eventStatus}
                  </Badge>
                )}
              </div>

              <CardTitle className="text-3xl md:text-4xl font-extrabold tracking-tight">
                {event.title}
              </CardTitle>

              <CardDescription className="text-base text-muted-foreground leading-relaxed">
                {event.summary}
              </CardDescription>
            </div>

            {lowestPrice !== null && (
              <div className="bg-primary/10 border border-primary/20 rounded-xl p-4 flex flex-col items-end shrink-0">
                <span className="text-xs text-muted-foreground uppercase font-semibold">
                  Tickets from
                </span>
                <span className="text-2xl font-black text-primary">
                  {toUsdPrice(lowestPrice)}
                </span>
              </div>
            )}
          </div>

          <hr className="border-border/60" />

          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4 pt-2 text-sm">
            <div className="flex items-center gap-3">
              <IconBase Icon={Calendar} />
              <div>
                <p className="font-semibold text-foreground">
                  {typeof start === "object" ? start.date : start}
                </p>
                {typeof start === "object" && (
                  <p className="text-xs text-muted-foreground flex items-center gap-1 mt-0.5">
                    <Clock className="w-3 h-3" />
                    {start.time}{" "}
                    {end && typeof end === "object" ? `– ${end.time}` : ""}
                  </p>
                )}
              </div>
            </div>

            <div className="flex items-center gap-3">
              <IconBase Icon={MapPin} />
              <div className="truncate">
                <p className="font-semibold text-foreground truncate">
                  {event.location.name}
                </p>
                <p className="text-xs text-muted-foreground truncate">
                  {event.location.city}, {event.location.address}
                </p>
              </div>
            </div>

            <div className="flex items-center gap-3">
              <IconBase Icon={Users} />
              <div>
                <p className="font-semibold text-foreground">
                  {event.maxCapacity > 0
                    ? event.maxCapacity.toLocaleString()
                    : "TBD"}
                </p>
                <p className="text-xs text-muted-foreground">Total Capacity</p>
              </div>
            </div>
          </div>
        </CardHeader>
      </Card>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8 items-start">
        <div className="lg:col-span-2 flex flex-col gap-8">
          {event.detailedDescription && (
            <Card>
              <CardHeader className="pb-3 border-b border-border/50">
                <CardTitle className="text-xl flex items-center gap-2">
                  <InfoIcon className="w-5 h-5 text-primary" /> About the Event
                </CardTitle>
              </CardHeader>
              <CardContent className="pt-4">
                <p className="text-muted-foreground whitespace-pre-line leading-relaxed">
                  {event.detailedDescription}
                </p>
              </CardContent>
            </Card>
          )}

          <section className="space-y-4">
            <div className="flex justify-between items-center">
              <div>
                <h3 className="text-xl font-bold flex items-center gap-2">
                  <MapIcon className="w-5 h-5 text-primary" /> Venue Layout &
                  Seating
                </h3>
                <p className="text-sm text-muted-foreground">
                  Layout:{" "}
                  {event.locationSectionSubdivision?.name || "Not specified"}
                </p>
              </div>
            </div>

            <Card className="flex flex-col items-center justify-center p-12 text-center border-2 border-dashed bg-muted/20">
              <div className="text-muted-foreground italic">
                <LocationSubdivision
                  subdivision={eventSubdivisionMapped?.subdivision}
                  renderSectionTooltipExtra={renderSectionTooltipExtra}
                  onSeatClick={handleSeatClick}
                  onStandingSectionClick={handleStandingClick}
                />

                <EventSectionsList eventSections={event.eventSections} />
              </div>
            </Card>
          </section>
        </div>

        <aside className="space-y-6">
          <Card>
            <CardHeader className="pb-3">
              <CardTitle className="text-lg flex items-center gap-2">
                <Tag className="w-4 h-4 text-primary" /> Ticket Categories
              </CardTitle>
              <CardDescription>
                {event.ticketsAvailable !== undefined ? (
                  <span className="font-semibold text-primary">
                    {event.ticketsAvailable} tickets left
                  </span>
                ) : (
                  "Available admission types"
                )}
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-3">
              {event.eventSections && event.eventSections.length > 0 ? (
                event.eventSections.map((sec, idx) => {
                  return (
                    <div
                      key={sec.id || idx}
                      className="p-3.5 rounded-lg border border-border/70 bg-card hover:bg-accent/30 transition-colors flex justify-between items-center"
                    >
                      <div className="space-y-0.5">
                        <span className="font-semibold text-sm">
                          {sec.standingSection
                            ? sec.standingSection.name
                            : sec.seatedSection?.name || "Standard Admission"}
                        </span>
                        <div className="flex items-center gap-2 text-xs text-muted-foreground">
                          <span>Max tickets: {sec.maxTicketsNumber}</span>
                          {sec.discount > 0 && (
                            <Badge
                              variant="secondary"
                              className="text-[10px] px-1 py-0 h-4"
                            >
                              -{(sec.discount * 100).toFixed(0)}%
                            </Badge>
                          )}
                        </div>
                      </div>

                      <div className="text-right">
                        <span className="font-bold text-base text-primary">
                          {toUsdPrice(sec.effectivePrice)}
                        </span>
                        {sec.discount > 0 && (
                          <p className="text-xs line-through text-muted-foreground">
                            {toUsdPrice(sec.price)}
                          </p>
                        )}
                      </div>
                    </div>
                  );
                })
              ) : (
                <p className="text-sm text-muted-foreground italic">
                  No ticket categories announced yet.
                </p>
              )}

              <FunctionalButton
                className="w-full mt-4"
                size="lg"
                onClick={() => {
                  navigate("/cart");
                }}
              >
                Go to cart
              </FunctionalButton>
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="pb-3">
              <CardTitle className="text-lg flex items-center gap-2">
                <MapPin className="w-4 h-4 text-primary" /> Venue Information
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4 text-sm">
              <div>
                <p className="font-semibold text-foreground">
                  {event.location.name}
                </p>
                <p className="text-muted-foreground">
                  {event.location.address}
                </p>
                <p className="text-muted-foreground">
                  {event.location.postalCode} {event.location.city}
                </p>
              </div>

              <FunctionalButton
                variant="outline"
                className="w-full"
                onClick={() =>
                  window.open(
                    `https://www.google.com/maps?q=${event.location.latitude},${event.location.longitude}`,
                    "_blank",
                  )
                }
              >
                <MapIcon className="w-4 h-4 mr-2" /> Open in Google Maps
              </FunctionalButton>
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="pb-3">
              <CardTitle className="text-lg flex items-center gap-2">
                <ShieldCheck className="w-4 h-4 text-primary" /> Verified
                Organizer
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-2 text-sm">
              <p className="font-semibold text-foreground">
                {event.organizer.name}
              </p>
              {event.organizer.summary && (
                <p className="text-xs text-muted-foreground">
                  {event.organizer.summary}
                </p>
              )}
            </CardContent>
          </Card>
        </aside>
      </div>

      <AddToCartDialog
        eventId={event.id}
        target={cartTarget}
        onClose={() => setCartTarget(null)}
      />
    </article>
  );
}

function EventSectionsList({
  eventSections,
}: {
  eventSections: EventSectionDetailsDto[];
}) {
  return (
    <Card className="w-full max-w-3xl">
      <CardContent className="grid gap-3 p-4">
        {eventSections.map((es) => {
          const section = es.seatedSection ?? es.standingSection;
          if (!section) return null;
          return (
            <div
              key={es.id}
              className="flex items-center justify-between gap-4 text-sm"
            >
              <div className="flex items-center gap-2">
                <span
                  className="h-3 w-3 rounded-full"
                  style={{ backgroundColor: section.color }}
                />
                <span className="font-medium">{section.name}</span>
                <span className="text-muted-foreground">
                  {es.seatedSection ? "Seated" : "Standing"}
                </span>
              </div>
              <div className="flex items-center gap-4">
                <span className="text-muted-foreground">
                  Limit: {es.maxTicketsNumber}
                </span>
                <span className="font-semibold">
                  {es.active ? toUsdPrice(es.effectivePrice) : "Not on sale"}
                </span>
              </div>
            </div>
          );
        })}
      </CardContent>
    </Card>
  );
}
