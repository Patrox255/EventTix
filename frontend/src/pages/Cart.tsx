import { useMemo } from "react";
import { Link, useNavigate } from "react-router";
import {
  Armchair,
  Calendar,
  MapPin,
  PersonStanding,
  ShoppingCart,
} from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { Badge } from "@/components/ui/badge";
import ErrorAlert from "@/components/generic/ErrorAlert";
import FunctionalButton from "@/components/generic/FunctionalButton";
import type { TicketDto } from "@/generated/api/types";
import { useCart } from "@/hooks/cart/useCart";
import { extractErrorData, formatDateTime, toUsdPrice } from "@/lib/utils";
import { useAppSelector } from "@/store/redux";
import { useMutation } from "@tanstack/react-query";
import {
  reserveCart,
  type IQueryClientMeta,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { RoutePath } from "@/main";

interface ICartRow {
  key: string;
  isSeat: boolean;
  title: string;
  subtitle: string;
  color?: string;
  quantity: number;
  unitPrice: number;
  unitOriginalPrice: number;
}

interface ICartEventGroup {
  eventId: string;
  event: TicketDto["eventDetails"];
  rows: ICartRow[];
  totalInCents: number;
}

const toCents = (val: number) => Math.round(val * 100);

const groupCartByEvent = (tickets: TicketDto[]): ICartEventGroup[] => {
  const groups = new Map<string, ICartEventGroup>();

  tickets.forEach((ticket) => {
    const eventId = ticket.eventDetails.id;
    let group = groups.get(eventId);
    if (!group) {
      group = {
        eventId,
        event: ticket.eventDetails,
        rows: [],
        totalInCents: 0,
      };
      groups.set(eventId, group);
    }
    group.totalInCents += toCents(ticket.effectivePrice);

    if (ticket.seatDetails) {
      group.rows.push({
        key: ticket.id,
        isSeat: true,
        title: `Seat ${ticket.seatDetails.seatNumber}`,
        subtitle: ticket.seatedSectionDetails?.name ?? "Seated section",
        color: ticket.seatedSectionDetails?.color,
        quantity: 1,
        unitPrice: ticket.effectivePrice,
        unitOriginalPrice: ticket.price,
      });
      return;
    }

    const section = ticket.standingSectionDetails;
    const rowKey = `standing-${section?.id}`;
    const existingRow = group.rows.find((row) => row.key === rowKey);
    if (existingRow) {
      existingRow.quantity += 1;
      return;
    }
    group.rows.push({
      key: rowKey,
      isSeat: false,
      title: section?.name ?? "Standing ticket",
      subtitle: "Standing section",
      color: section?.color,
      quantity: 1,
      unitPrice: ticket.effectivePrice,
      unitOriginalPrice: ticket.price,
    });
  });

  return [...groups.values()];
};

export default function Cart() {
  const navigate = useNavigate();
  const userInfo = useAppSelector((state) => state.AccessToken.userInfo);
  const { data: tickets, isLoading, error } = useCart();
  const errorData = extractErrorData(error);

  const reserveCartMutation = useMutation<void, tanstackBackendErrorType>({
    mutationFn: reserveCart,
    onSuccess: () => {
      navigate(`/${RoutePath.CHECKOUT}`);
    },
    meta: {
      showToastError: true,
      defaultErrorMesssage:
        "Failed to reserve tickets. Some tickets might no longer be available.",
    } as IQueryClientMeta,
  });

  const groups = useMemo(() => groupCartByEvent(tickets ?? []), [tickets]);
  const totalInCents = groups.reduce((sum, g) => sum + g.totalInCents, 0);

  if (!userInfo) {
    return (
      <div className="flex flex-col items-center gap-4 py-12">
        <p className="text-muted-foreground">Log in to see your cart.</p>
        <FunctionalButton onClick={() => navigate("/login")}>
          Log in
        </FunctionalButton>
      </div>
    );
  }

  if (isLoading) {
    return (
      <div className="w-full max-w-3xl space-y-4">
        <Skeleton className="h-10 w-40" />
        <Skeleton className="h-40 w-full" />
        <Skeleton className="h-40 w-full" />
      </div>
    );
  }

  if (errorData) {
    return (
      <div className="w-full max-w-3xl">
        <ErrorAlert
          title="Failed to load your cart"
          description={errorData.error || "An unexpected error occurred."}
        />
      </div>
    );
  }

  if (groups.length === 0) {
    return (
      <div className="flex flex-col items-center gap-4 py-12 text-center">
        <ShoppingCart className="h-10 w-10 text-muted-foreground" />
        <h1 className="text-xl font-semibold">Your cart is empty</h1>
        <p className="max-w-xs text-muted-foreground">
          Open an event, pick a section or a seat and add it to the cart.
        </p>
        <FunctionalButton onClick={() => navigate("/events")}>
          Browse events
        </FunctionalButton>
      </div>
    );
  }

  return (
    <article className="flex w-full max-w-3xl flex-col gap-6">
      <h1 className="text-3xl font-extrabold tracking-tight">Your cart</h1>

      {groups.map((group) => {
        const start = formatDateTime(group.event.startDatetime);
        return (
          <Card key={group.eventId}>
            <CardHeader className="space-y-2 border-b pb-4">
              <CardTitle className="text-xl">
                <Link
                  to={`/events/${group.eventId}`}
                  className="hover:text-primary"
                >
                  {group.event.title}
                </Link>
              </CardTitle>
              <div className="flex flex-wrap gap-x-6 gap-y-1 text-sm text-muted-foreground">
                <span className="flex items-center gap-1.5">
                  <Calendar className="h-4 w-4" />
                  {typeof start === "object"
                    ? `${start.date}, ${start.time}`
                    : start}
                </span>
                {group.event.locationData && (
                  <span className="flex items-center gap-1.5">
                    <MapPin className="h-4 w-4" />
                    {group.event.locationData.name},{" "}
                    {group.event.locationData.city}
                  </span>
                )}
              </div>
            </CardHeader>
            <CardContent className="divide-y p-0">
              {group.rows.map((row) => (
                <div
                  key={row.key}
                  className="flex items-center justify-between gap-4 px-6 py-3"
                >
                  <div className="flex items-center gap-3">
                    <span
                      className="h-3 w-3 shrink-0 rounded-full"
                      style={{ backgroundColor: row.color }}
                    />
                    <div>
                      <p className="flex items-center gap-2 font-medium">
                        {row.title}
                        {row.quantity > 1 && (
                          <Badge variant="secondary">× {row.quantity}</Badge>
                        )}
                      </p>
                      <p className="flex items-center gap-1 text-xs text-muted-foreground">
                        {row.isSeat ? (
                          <Armchair className="h-3 w-3" />
                        ) : (
                          <PersonStanding className="h-3 w-3" />
                        )}
                        {row.subtitle}
                      </p>
                    </div>
                  </div>
                  <div className="text-right">
                    <p className="font-semibold">
                      {toUsdPrice(
                        (toCents(row.unitPrice) * row.quantity) / 100,
                      )}
                    </p>
                    {row.unitOriginalPrice > row.unitPrice && (
                      <p className="text-xs text-muted-foreground line-through">
                        {toUsdPrice(
                          (toCents(row.unitOriginalPrice) * row.quantity) / 100,
                        )}
                      </p>
                    )}
                  </div>
                </div>
              ))}
              <div className="flex items-center justify-between px-6 py-3 text-sm">
                <span className="text-muted-foreground">Event total</span>
                <span className="font-semibold">
                  {toUsdPrice(group.totalInCents / 100)}
                </span>
              </div>
            </CardContent>
          </Card>
        );
      })}

      <Card>
        <CardContent className="flex flex-wrap items-center justify-between gap-4 p-6">
          <div>
            <p className="text-sm text-muted-foreground">Total</p>
            <p className="text-2xl font-black text-primary">
              {toUsdPrice(totalInCents / 100)}
            </p>
          </div>
          <div className="flex flex-col items-end gap-1">
            <FunctionalButton
              size="lg"
              onClick={() => reserveCartMutation.mutate()}
              disabled={reserveCartMutation.isPending}
              showLoadingStatusInstead={reserveCartMutation.isPending}
            >
              Proceed to checkout
            </FunctionalButton>
          </div>
        </CardContent>
      </Card>
    </article>
  );
}
