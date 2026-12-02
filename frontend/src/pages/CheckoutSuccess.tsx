import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import {
  CheckCircle2,
  Clock,
  RefreshCw,
  RotateCcw,
  Ticket,
  XCircle,
} from "lucide-react";
import ErrorAlert from "@/components/generic/ErrorAlert";
import FunctionalButton from "@/components/generic/FunctionalButton";
import LoaderWithText from "@/components/generic/LoaderWithText";
import { Badge } from "@/components/ui/badge";
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  briefUserOrderDtoStatusEnum,
  type BriefUserOrderDto,
} from "@/generated/api/types";
import {
  getOrderInfoBySessionIdAfterCheckout,
  type tanstackBackendErrorType,
} from "@/lib/http";
import {
  CART_QUERY_KEY_PREFIX,
  getOrderCheckoutSuccessInfoQueryKey,
} from "@/lib/queryKeys";
import { extractErrorData, formatDateTime, toUsdPrice } from "@/lib/utils";
import { RoutePath } from "@/main";
import { useAppSelector } from "@/store/redux";

const POLL_INTERVAL_MS = 1500;
const MAX_POLL_ATTEMPTS = 10;

function OrderSummaryDetails({ order }: { order: BriefUserOrderDto }) {
  return (
    <div className="divide-y rounded-lg border bg-muted/30">
      <div className="flex items-center justify-between px-4 py-3 text-sm">
        <span className="text-muted-foreground">Order number</span>
        <span className="font-mono font-semibold">{order.userOrderNumber}</span>
      </div>
      <div className="flex items-center justify-between px-4 py-3 text-sm">
        <span className="text-muted-foreground">Tickets</span>
        <span className="flex items-center gap-1.5 font-medium">
          <Ticket className="h-4 w-4 text-muted-foreground" />
          {order.ticketsCount}{" "}
          {order.ticketsCount === BigInt(1) ? "ticket" : "tickets"}
        </span>
      </div>
      <div className="flex items-center justify-between px-4 py-3 text-sm">
        <span className="text-muted-foreground">Total</span>
        <span className="text-base font-bold text-primary">
          {toUsdPrice(order.totalPrice)}
        </span>
      </div>
      <div className="flex items-center justify-between px-4 py-3 text-sm">
        <span className="text-muted-foreground">Payment provider</span>
        <span className="font-medium">{order.paymentProvider}</span>
      </div>
    </div>
  );
}

export default function CheckoutSuccess() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [searchParams] = useSearchParams();
  const sessionId = searchParams.get("session_id")?.trim() ?? "";
  const userInfo = useAppSelector((state) => state.AccessToken.userInfo);
  const [pollCount, setPollCount] = useState(0);

  const {
    data: order,
    isLoading,
    isFetching,
    error,
    refetch,
  } = useQuery<BriefUserOrderDto, tanstackBackendErrorType>({
    queryKey: getOrderCheckoutSuccessInfoQueryKey(sessionId),
    queryFn: async ({ signal }) => {
      const res = await getOrderInfoBySessionIdAfterCheckout(sessionId, signal);
      setPollCount((prev) => prev + 1);
      return res;
    },
    enabled: Boolean(userInfo && sessionId),
    retry: false,
    refetchInterval: (query) => {
      if (
        query.state.data?.status === briefUserOrderDtoStatusEnum.PENDING &&
        pollCount < MAX_POLL_ATTEMPTS
      ) {
        return POLL_INTERVAL_MS;
      }
      return false;
    },
  });

  useEffect(() => {
    if (order?.status === briefUserOrderDtoStatusEnum.PAID) {
      // Refreshing cart content as the order has been successfully paid and the cart should be emptied.
      queryClient.invalidateQueries({ queryKey: [CART_QUERY_KEY_PREFIX] });
    }
  }, [order?.status, queryClient]);

  if (!userInfo) {
    return (
      <div className="flex flex-col items-center gap-4 py-12 text-center">
        <p className="text-muted-foreground">
          Log in to view your checkout confirmation.
        </p>
        <FunctionalButton onClick={() => navigate(`/${RoutePath.LOGIN}`)}>
          Log in
        </FunctionalButton>
      </div>
    );
  }

  if (!sessionId) {
    return (
      <div className="w-full max-w-lg space-y-4">
        <ErrorAlert
          title="Invalid checkout link"
          description="No payment session identifier was found in the URL."
        />
        <div className="flex gap-3">
          <FunctionalButton
            variant="outline"
            onClick={() => navigate(`/${RoutePath.CART}`)}
          >
            Back to Cart
          </FunctionalButton>
          <FunctionalButton onClick={() => navigate(`/${RoutePath.EVENTS}`)}>
            Browse Events
          </FunctionalButton>
        </div>
      </div>
    );
  }

  if (isLoading) {
    return (
      <Card className="w-full max-w-lg">
        <CardContent className="py-12">
          <LoaderWithText text="Confirming your payment..." />
        </CardContent>
      </Card>
    );
  }

  const errorData = extractErrorData(error);
  if (errorData || !order) {
    return (
      <div className="w-full max-w-lg space-y-4">
        <ErrorAlert
          title="Could not verify your order"
          description={
            errorData?.error ||
            "We could not find an order matching this payment session."
          }
        />
        <div className="flex gap-3">
          <FunctionalButton
            variant="outline"
            onClick={() => navigate(`/${RoutePath.CART}`)}
          >
            Back to Cart
          </FunctionalButton>
          <FunctionalButton onClick={() => navigate(`/${RoutePath.EVENTS}`)}>
            Browse Events
          </FunctionalButton>
        </div>
      </div>
    );
  }

  const isPollingTimedOut =
    order.status === briefUserOrderDtoStatusEnum.PENDING &&
    pollCount >= MAX_POLL_ATTEMPTS;

  if (order.status === briefUserOrderDtoStatusEnum.PENDING) {
    return (
      <Card className="w-full max-w-lg">
        <CardHeader className="text-center">
          <div className="mx-auto mb-2 flex h-12 w-12 items-center justify-center rounded-full bg-amber-500/10 text-amber-500">
            <Clock className="h-6 w-6" />
          </div>
          <div className="flex justify-center">
            <Badge variant="secondary">PENDING</Badge>
          </div>
          <CardTitle className="text-2xl">
            {isPollingTimedOut
              ? "Payment still processing"
              : "Confirming your payment..."}
          </CardTitle>
          <CardDescription>
            {isPollingTimedOut
              ? "We haven't received final confirmation from the payment provider yet. This usually resolves within a few seconds."
              : "Please wait while we finalize your order confirmation."}
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          {!isPollingTimedOut && (
            <div className="py-2">
              <LoaderWithText text="Waiting for payment confirmation..." />
            </div>
          )}
          <OrderSummaryDetails order={order} />
        </CardContent>
        <CardFooter className="flex flex-wrap justify-end gap-3">
          {isPollingTimedOut && (
            <FunctionalButton
              variant="outline"
              disabled={isFetching}
              onClick={() => {
                setPollCount(0);
                void refetch();
              }}
            >
              <RefreshCw
                className={`mr-2 h-4 w-4 ${isFetching ? "animate-spin" : ""}`}
              />
              Check Status Again
            </FunctionalButton>
          )}
          <FunctionalButton onClick={() => navigate(`/${RoutePath.EVENTS}`)}>
            Browse Events
          </FunctionalButton>
        </CardFooter>
      </Card>
    );
  }

  if (order.status === briefUserOrderDtoStatusEnum.EXPIRED) {
    const formattedExpiry = formatDateTime(order.expiresAt);
    const expiryLabel =
      typeof formattedExpiry === "object"
        ? `${formattedExpiry.date}, ${formattedExpiry.time}`
        : formattedExpiry;

    return (
      <Card className="w-full max-w-lg">
        <CardHeader className="text-center">
          <div className="mx-auto mb-2 flex h-12 w-12 items-center justify-center rounded-full bg-destructive/10 text-destructive">
            <XCircle className="h-6 w-6" />
          </div>
          <div className="flex justify-center">
            <Badge variant="destructive">EXPIRED</Badge>
          </div>
          <CardTitle className="text-2xl">Payment session expired</CardTitle>
          <CardDescription>
            This checkout session expired on {expiryLabel}. Any reserved tickets
            have been returned to your cart.
          </CardDescription>
        </CardHeader>
        <CardContent>
          <OrderSummaryDetails order={order} />
        </CardContent>
        <CardFooter className="flex flex-wrap justify-end gap-3">
          <FunctionalButton
            variant="outline"
            onClick={() => navigate(`/${RoutePath.EVENTS}`)}
          >
            Browse Events
          </FunctionalButton>
          <FunctionalButton onClick={() => navigate(`/${RoutePath.CART}`)}>
            Return to Cart
          </FunctionalButton>
        </CardFooter>
      </Card>
    );
  }

  if (order.status === briefUserOrderDtoStatusEnum.REFUNDED) {
    return (
      <Card className="w-full max-w-lg">
        <CardHeader className="text-center">
          <div className="mx-auto mb-2 flex h-12 w-12 items-center justify-center rounded-full bg-muted text-muted-foreground">
            <RotateCcw className="h-6 w-6" />
          </div>
          <div className="flex justify-center">
            <Badge variant="secondary">REFUNDED</Badge>
          </div>
          <CardTitle className="text-2xl">Order refunded</CardTitle>
          <CardDescription>
            Payment for this order has been refunded.
          </CardDescription>
        </CardHeader>
        <CardContent>
          <OrderSummaryDetails order={order} />
        </CardContent>
        <CardFooter className="flex justify-end">
          <FunctionalButton onClick={() => navigate(`/${RoutePath.EVENTS}`)}>
            Browse Events
          </FunctionalButton>
        </CardFooter>
      </Card>
    );
  }

  return (
    <Card className="w-full max-w-lg">
      <CardHeader className="text-center">
        <div className="mx-auto mb-2 flex h-12 w-12 items-center justify-center rounded-full bg-emerald-500/15 text-emerald-500">
          <CheckCircle2 className="h-6 w-6" />
        </div>
        <div className="flex justify-center">
          <Badge>PAID</Badge>
        </div>
        <CardTitle className="text-2xl">Payment successful!</CardTitle>
        <CardDescription>
          Thank you for your purchase. Your order has been confirmed.
        </CardDescription>
      </CardHeader>
      <CardContent>
        <OrderSummaryDetails order={order} />
      </CardContent>
      <CardFooter className="flex flex-wrap justify-end gap-3">
        <FunctionalButton onClick={() => navigate(`/${RoutePath.EVENTS}`)}>
          Browse Events
        </FunctionalButton>
        <FunctionalButton
          onClick={() =>
            navigate(
              `/${RoutePath.ORDER_DETAILS.replace(":orderId", order.id)}`,
            )
          }
        >
          View Order Details
        </FunctionalButton>
      </CardFooter>
    </Card>
  );
}
