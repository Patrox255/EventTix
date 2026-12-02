import { Clock, CreditCard, Ticket } from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import {
  briefUserOrderDtoStatusEnum,
  type BriefUserOrderDto,
} from "@/generated/api/types";
import { formatDateTime, toUsdPrice } from "@/lib/utils";

const getStatusBadgeVariant = (status: BriefUserOrderDto["status"]) => {
  switch (status) {
    case briefUserOrderDtoStatusEnum.PAID:
      return "default" as const;
    case briefUserOrderDtoStatusEnum.EXPIRED:
      return "destructive" as const;
    case briefUserOrderDtoStatusEnum.PENDING:
    case briefUserOrderDtoStatusEnum.REFUNDED:
    default:
      return "secondary" as const;
  }
};

export function OrderSearchResultCard({ order }: { order: BriefUserOrderDto }) {
  const formattedExpiry = formatDateTime(order.expiresAt);
  const expiryLabel =
    typeof formattedExpiry === "object"
      ? `${formattedExpiry.date}, ${formattedExpiry.time}`
      : formattedExpiry;

  return (
    <Card className="w-full h-full flex flex-col border-l-4 border-l-primary transition-all duration-200 hover:shadow-md hover:border-primary/50">
      <CardHeader className="pb-3 flex flex-row items-start justify-between gap-4">
        <div className="space-y-1">
          <p className="text-xs uppercase tracking-wider text-muted-foreground font-semibold">
            Order number
          </p>
          <CardTitle className="font-mono text-lg font-bold">
            {order.userOrderNumber}
          </CardTitle>
        </div>
        <Badge
          variant={getStatusBadgeVariant(order.status)}
          className="shrink-0 uppercase text-[10px] tracking-wider"
        >
          {order.status}
        </Badge>
      </CardHeader>

      <CardContent className="flex flex-col gap-3 grow text-sm">
        <div className="flex items-center justify-between">
          <span className="text-muted-foreground">Total</span>
          <span className="text-lg font-extrabold text-primary">
            {toUsdPrice(order.totalPrice)}
          </span>
        </div>

        <div className="flex flex-wrap items-center justify-between gap-2 pt-3 mt-auto border-t border-border/50 text-xs text-muted-foreground">
          <span className="flex items-center gap-1.5 font-medium text-foreground">
            <Ticket className="h-3.5 w-3.5 text-primary" />
            {order.ticketsCount}{" "}
            {order.ticketsCount === BigInt(1) ? "ticket" : "tickets"}
          </span>

          <span className="flex items-center gap-1.5">
            <CreditCard className="h-3.5 w-3.5" />
            {order.paymentProvider}
          </span>
        </div>

        {order.expiresAt && (
          <div className="flex items-center gap-1.5 text-xs text-muted-foreground">
            <Clock className="h-3.5 w-3.5 shrink-0" />
            <span>
              {order.status === briefUserOrderDtoStatusEnum.PENDING
                ? "Expires: "
                : "Session time: "}
              {expiryLabel}
            </span>
          </div>
        )}
      </CardContent>
    </Card>
  );
}
