import { useMemo, useState } from "react";
import { Link, useNavigate, useParams } from "react-router";
import { useQuery } from "@tanstack/react-query";
import {
  Armchair,
  ArrowLeft,
  Building2,
  Calendar,
  Clock,
  Copy,
  CreditCard,
  MapPin,
  PersonStanding,
  QrCode,
  Ticket,
} from "lucide-react";
import { toast } from "sonner";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Badge } from "@/components/ui/badge";
import { Skeleton } from "@/components/ui/skeleton";
import ErrorAlert from "@/components/generic/ErrorAlert";
import FunctionalButton from "@/components/generic/FunctionalButton";
import IconBase from "@/components/generic/IconBase";
import {
  userOrderDetailsDtoStatusEnum,
  type OrderGeneralTicketDto,
  type UserOrderDetailsDto,
} from "@/generated/api/types";
import {
  getOrderDetailsById,
  type IQueryClientMeta,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { getOrderDetailsByIdQueryKey } from "@/lib/queryKeys";
import { extractErrorData, formatDateTime, toUsdPrice } from "@/lib/utils";
import { RoutePath } from "@/main";
import { PROFILE_TAB_ENTRY_NAME, ProfileTab } from "@/pages/Profile";
import { useAppSelector } from "@/store/redux";

interface IOrderEventGroup {
  eventId: string;
  event: OrderGeneralTicketDto["eventDetails"];
  tickets: OrderGeneralTicketDto[];
  totalInCents: number;
}

const toCents = (val: number) => Math.round(val * 100);

const groupOrderTicketsByEvent = (
  tickets: OrderGeneralTicketDto[],
): IOrderEventGroup[] => {
  const groups = new Map<string, IOrderEventGroup>();

  tickets.forEach((ticket) => {
    const eventId = ticket.eventDetails.id;
    let group = groups.get(eventId);
    if (!group) {
      group = {
        eventId,
        event: ticket.eventDetails,
        tickets: [],
        totalInCents: 0,
      };
      groups.set(eventId, group);
    }
    group.tickets.push(ticket);
    group.totalInCents += toCents(ticket.effectivePrice);
  });

  return [...groups.values()];
};

const getStatusBadgeVariant = (status: UserOrderDetailsDto["status"]) => {
  switch (status) {
    case userOrderDetailsDtoStatusEnum.PAID:
      return "default" as const;
    case userOrderDetailsDtoStatusEnum.EXPIRED:
      return "destructive" as const;
    case userOrderDetailsDtoStatusEnum.PENDING:
    case userOrderDetailsDtoStatusEnum.REFUNDED:
    default:
      return "secondary" as const;
  }
};

export default function OrderDetails() {
  const { orderId } = useParams<{ orderId: string }>();
  const navigate = useNavigate();
  const userInfo = useAppSelector((state) => state.AccessToken.userInfo);
  const [selectedQrTicket, setSelectedQrTicket] =
    useState<OrderGeneralTicketDto | null>(null);

  const ordersTabUrl = `/${RoutePath.PROFILE}?${PROFILE_TAB_ENTRY_NAME}=${ProfileTab.ORDERS}`;

  const {
    data: order,
    isLoading,
    error,
  } = useQuery<UserOrderDetailsDto, tanstackBackendErrorType>({
    queryKey: getOrderDetailsByIdQueryKey(orderId ?? ""),
    queryFn: ({ signal }) => getOrderDetailsById(orderId!, signal),
    enabled: Boolean(userInfo && orderId),
    retry: false,
    meta: {
      showToastError: true,
      defaultErrorMesssage: "Failed to load order details.",
    } as IQueryClientMeta,
  });

  const eventGroups = useMemo(
    () => groupOrderTicketsByEvent(order?.tickets ?? []),
    [order?.tickets],
  );

  const copyToClipboard = (text: string, label: string) => {
    navigator.clipboard.writeText(text);
    toast.success(`${label} copied to clipboard.`);
  };

  if (!userInfo) {
    return (
      <div className="flex flex-col items-center gap-4 py-12 text-center">
        <p className="text-muted-foreground">
          Log in to view your order details.
        </p>
        <FunctionalButton onClick={() => navigate(`/${RoutePath.LOGIN}`)}>
          Log in
        </FunctionalButton>
      </div>
    );
  }

  if (isLoading) {
    return (
      <div className="w-full max-w-4xl mx-auto space-y-6">
        <Skeleton className="h-9 w-36" />
        <Skeleton className="h-44 w-full rounded-xl" />
        <Skeleton className="h-56 w-full rounded-xl" />
      </div>
    );
  }

  const errorData = extractErrorData(error);
  if (errorData || !order) {
    return (
      <div className="w-full max-w-2xl mx-auto space-y-4 py-12">
        <ErrorAlert
          title="Order not found"
          description={
            errorData?.error ||
            "We could not load details for this order. Please try again."
          }
        />
        <FunctionalButton
          variant="outline"
          onClick={() => navigate(ordersTabUrl)}
        >
          <ArrowLeft className="mr-2 h-4 w-4" /> Back to Orders
        </FunctionalButton>
      </div>
    );
  }

  const formattedExpiry = formatDateTime(order.expiresAt);
  const expiryLabel =
    typeof formattedExpiry === "object"
      ? `${formattedExpiry.date}, ${formattedExpiry.time}`
      : formattedExpiry;
  const ticketsCount = order.tickets?.length ?? 0;

  return (
    <article className="w-full max-w-4xl mx-auto flex flex-col gap-6 self-start">
      <div className="flex items-center justify-between gap-4">
        <FunctionalButton
          variant="ghost"
          size="sm"
          className="-ml-2 text-muted-foreground hover:text-foreground"
          onClick={() => navigate(ordersTabUrl)}
        >
          <ArrowLeft className="mr-2 h-4 w-4" /> Back to Orders
        </FunctionalButton>
      </div>

      <Card className="border-l-4 border-l-primary overflow-hidden">
        <CardHeader className="space-y-4">
          <div className="flex flex-wrap items-start justify-between gap-4">
            <div className="space-y-1">
              <div className="flex items-center gap-2">
                <span className="text-xs uppercase tracking-wider text-muted-foreground font-semibold">
                  Order
                </span>
                <Badge
                  variant={getStatusBadgeVariant(order.status)}
                  className="uppercase text-[10px] tracking-wider"
                >
                  {order.status}
                </Badge>
              </div>
              <CardTitle className="flex items-center gap-2 font-mono text-2xl md:text-3xl font-extrabold">
                {order.userOrderNumber}
                <FunctionalButton
                  variant="ghost"
                  size="icon"
                  className="h-8 w-8 text-muted-foreground"
                  aria-label="Copy order number"
                  onClick={() =>
                    copyToClipboard(order.userOrderNumber, "Order number")
                  }
                >
                  <Copy className="h-4 w-4" />
                </FunctionalButton>
              </CardTitle>
              <CardDescription className="font-mono text-xs">
                ID: {order.id}
              </CardDescription>
            </div>

            <div className="bg-primary/10 border border-primary/20 rounded-xl px-4 py-3 flex flex-col items-end shrink-0">
              <span className="text-xs uppercase font-semibold text-muted-foreground">
                Total paid
              </span>
              <span className="text-2xl font-black text-primary">
                {toUsdPrice(order.totalPrice)}
              </span>
            </div>
          </div>

          <hr className="border-border/60" />

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 text-sm">
            <div className="flex items-center gap-3">
              <IconBase Icon={Ticket} />
              <div>
                <p className="font-semibold text-foreground">
                  {ticketsCount} {ticketsCount === 1 ? "ticket" : "tickets"}
                </p>
                <p className="text-xs text-muted-foreground">In this order</p>
              </div>
            </div>

            <div className="flex items-center gap-3">
              <IconBase Icon={CreditCard} />
              <div>
                <p className="font-semibold text-foreground">
                  {order.paymentProvider}
                </p>
                <p className="text-xs text-muted-foreground">
                  Payment provider
                </p>
              </div>
            </div>

            <div className="flex items-center gap-3">
              <IconBase Icon={Clock} />
              <div>
                <p className="font-semibold text-foreground">{expiryLabel}</p>
                <p className="text-xs text-muted-foreground">
                  {order.status === userOrderDetailsDtoStatusEnum.PENDING
                    ? "Session expires at"
                    : "Checkout session time"}
                </p>
              </div>
            </div>
          </div>
        </CardHeader>
      </Card>

      <section className="space-y-4">
        <h2 className="text-xl font-bold tracking-tight">Tickets</h2>

        {eventGroups.length === 0 ? (
          <Card className="p-8 text-center bg-muted/20 border-dashed">
            <p className="text-muted-foreground">
              {order.status === userOrderDetailsDtoStatusEnum.EXPIRED
                ? "This order expired and its reserved tickets were released."
                : "No tickets are attached to this order."}
            </p>
          </Card>
        ) : (
          eventGroups.map((group) => {
            const start = formatDateTime(group.event.startDatetime);
            return (
              <Card key={group.eventId}>
                <CardHeader className="space-y-2 border-b pb-4">
                  <div className="flex flex-wrap items-start justify-between gap-2">
                    <div className="space-y-1">
                      <CardTitle className="text-xl">
                        <Link
                          to={`/events/${group.eventId}`}
                          className="hover:text-primary transition-colors"
                        >
                          {group.event.title}
                        </Link>
                      </CardTitle>
                      <CardDescription className="flex items-center gap-1.5 text-primary/80 font-medium">
                        <Building2 className="h-3.5 w-3.5" />
                        {group.event.organizer}
                      </CardDescription>
                    </div>
                    {group.event.eventStatus && (
                      <Badge
                        variant="outline"
                        className="uppercase text-[10px] tracking-wider"
                      >
                        {group.event.eventStatus}
                      </Badge>
                    )}
                  </div>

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
                  {group.tickets.map((ticket, index) => {
                    const isSeated = Boolean(ticket.seatNumber);
                    const hasDiscount = ticket.price > ticket.effectivePrice;
                    const canShowQr =
                      order.status === userOrderDetailsDtoStatusEnum.PAID &&
                      Boolean(ticket.qrToken);

                    return (
                      <div
                        key={ticket.id}
                        className="flex flex-wrap items-center justify-between gap-4 px-6 py-4"
                      >
                        <div className="flex items-center gap-3 min-w-0">
                          <IconBase
                            Icon={isSeated ? Armchair : PersonStanding}
                          />
                          <div className="min-w-0">
                            <p className="font-semibold flex items-center gap-2 flex-wrap">
                              <span>
                                {isSeated
                                  ? `Seat ${ticket.seatNumber}`
                                  : `Standing ticket #${index + 1}`}
                              </span>
                              {hasDiscount && ticket.discount > 0 && (
                                <Badge
                                  variant="secondary"
                                  className="text-[10px]"
                                >
                                  -{(ticket.discount * 100).toFixed(0)}%
                                </Badge>
                              )}
                            </p>
                            <p className="text-xs text-muted-foreground">
                              {ticket.sectionName} ·{" "}
                              {isSeated ? "Seated section" : "Standing section"}
                            </p>
                          </div>
                        </div>

                        <div className="flex items-center gap-4 ml-auto">
                          {canShowQr && (
                            <FunctionalButton
                              variant="outline"
                              size="sm"
                              onClick={() => setSelectedQrTicket(ticket)}
                            >
                              <QrCode className="mr-2 h-4 w-4" />
                              Ticket pass
                            </FunctionalButton>
                          )}

                          <div className="text-right min-w-20">
                            <p className="font-semibold">
                              {toUsdPrice(ticket.effectivePrice)}
                            </p>
                            {hasDiscount && (
                              <p className="text-xs text-muted-foreground line-through">
                                {toUsdPrice(ticket.price)}
                              </p>
                            )}
                          </div>
                        </div>
                      </div>
                    );
                  })}

                  <div className="flex items-center justify-between px-6 py-3 text-sm bg-muted/20">
                    <span className="text-muted-foreground">Event total</span>
                    <span className="font-semibold">
                      {toUsdPrice(group.totalInCents / 100)}
                    </span>
                  </div>
                </CardContent>
              </Card>
            );
          })
        )}
      </section>

      <Dialog
        open={selectedQrTicket !== null}
        onOpenChange={(open) => !open && setSelectedQrTicket(null)}
      >
        <DialogContent>
          {selectedQrTicket && (
            <>
              <DialogHeader>
                <DialogTitle>
                  {selectedQrTicket.seatNumber
                    ? `Seat ${selectedQrTicket.seatNumber}`
                    : "Standing Ticket"}
                </DialogTitle>
                <DialogDescription>
                  {selectedQrTicket.eventDetails.title} ·{" "}
                  {selectedQrTicket.sectionName}
                </DialogDescription>
              </DialogHeader>

              <div className="flex flex-col items-center gap-4 py-4">
                <div className="flex h-36 w-36 items-center justify-center rounded-xl border-2 border-dashed bg-muted/30">
                  <QrCode className="h-20 w-20 text-primary" />
                </div>

                <div className="w-full rounded-lg border bg-muted/40 p-3 flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <p className="text-[10px] uppercase font-semibold text-muted-foreground">
                      Entry token
                    </p>
                    <p className="font-mono text-xs break-all">
                      {selectedQrTicket.qrToken}
                    </p>
                  </div>
                  <FunctionalButton
                    variant="ghost"
                    size="icon"
                    aria-label="Copy ticket token"
                    onClick={() =>
                      copyToClipboard(
                        selectedQrTicket.qrToken ?? "",
                        "Ticket token",
                      )
                    }
                  >
                    <Copy className="h-4 w-4" />
                  </FunctionalButton>
                </div>
              </div>

              <DialogFooter>
                <FunctionalButton
                  variant="outline"
                  onClick={() => setSelectedQrTicket(null)}
                >
                  Close
                </FunctionalButton>
              </DialogFooter>
            </>
          )}
        </DialogContent>
      </Dialog>
    </article>
  );
}
