import { useState } from "react";
import { useNavigate } from "react-router";
import { useMutation } from "@tanstack/react-query";
import { MinusIcon, PlusIcon, ShoppingCart } from "lucide-react";
import { toast } from "sonner";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import FunctionalButton from "@/components/generic/FunctionalButton";
import type {
  CreateTicketRequest,
  EventSectionDetailsDto,
} from "@/generated/api/types";
import {
  addTicketToCart,
  client,
  type IQueryClientMeta,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { CART_QUERY_KEY_PREFIX } from "@/lib/queryKeys";
import { toUsdPrice } from "@/lib/utils";
import { useAppSelector } from "@/store/redux";
import type {
  ILocationSeatDto,
  ILocationSeatedSectionDto,
  ILocationSeatedSectionWithSeatsDto,
  ILocationStandingSectionDto,
} from "@/lib/zodValidationSchemas";

export type AddToCartTarget =
  | {
      kind: "seat";
      seat: ILocationSeatDto;
      section: ILocationSeatedSectionDto | ILocationSeatedSectionWithSeatsDto;
      eventSection?: EventSectionDetailsDto;
    }
  | {
      kind: "standing";
      section: ILocationStandingSectionDto;
      eventSection?: EventSectionDetailsDto;
    };

const MAX_STANDING_TICKETS_PER_ACTION = 10;

export default function AddToCartDialog({
  eventId,
  target,
  onClose,
}: {
  eventId: string;
  target: AddToCartTarget | null;
  onClose: () => void;
}) {
  const navigate = useNavigate();
  const userInfo = useAppSelector((state) => state.AccessToken.userInfo);
  const [quantity, setQuantity] = useState(1);

  const { mutate, isPending } = useMutation<
    void,
    tanstackBackendErrorType,
    CreateTicketRequest[]
  >({
    // The backend adds exactly one ticket per request, and checks availability for each of them, therefore
    // they are sent one after another instead of in parallel.
    mutationFn: async (requests) => {
      for (const request of requests) {
        await addTicketToCart(request);
      }
    },
    onSuccess: (_, requests) => {
      toast.success(
        requests.length === 1
          ? "Ticket added to the cart."
          : `${requests.length} tickets added to the cart.`,
        {
          action: { label: "View cart", onClick: () => navigate("/cart") },
        },
      );
      handleClose();
    },
    // Also after a partial failure (e.g. 3 out of 5 tickets added) the cart has to be refreshed.
    onSettled: () =>
      client.invalidateQueries({ queryKey: [CART_QUERY_KEY_PREFIX] }),
    meta: {
      showToastError: true,
      defaultErrorMesssage: "Failed to add the ticket to the cart",
    } as IQueryClientMeta,
  });

  const handleClose = () => {
    setQuantity(1);
    onClose();
  };

  const handleAdd = () => {
    if (!target) return;

    const request = (target.kind === "seat"
      ? { eventId, seatId: Number(target.seat.id), standingSectionId: null }
      : {
          eventId,
          standingSectionId: Number(target.section.id),
          seatId: null,
        }) as unknown as CreateTicketRequest;
    const requests = Array.from(
      { length: target.kind === "seat" ? 1 : quantity },
      () => request,
    );
    mutate(requests);
  };

  const eventSection = target?.eventSection;
  const isOnSale = eventSection?.active ?? false;
  const hasDiscount =
    !!eventSection && eventSection.effectivePrice < eventSection.price;
  const unitPrice = eventSection?.effectivePrice ?? 0;

  return (
    <Dialog
      open={target !== null}
      onOpenChange={(open) => !open && handleClose()}
    >
      <DialogContent>
        {target && (
          <>
            <DialogHeader>
              <DialogTitle>
                {target.kind === "seat"
                  ? `Seat ${target.seat.seatNumber}`
                  : target.section.name}
              </DialogTitle>
              <DialogDescription>
                {target.kind === "seat"
                  ? `${target.section.name} (seated section)`
                  : "Standing section"}
              </DialogDescription>
            </DialogHeader>

            <div className="flex flex-col gap-4 py-2">
              <div className="flex items-center justify-between">
                <span className="text-sm text-muted-foreground">Price</span>
                {isOnSale ? (
                  <span className="font-semibold">
                    {hasDiscount && (
                      <s className="mr-2 text-sm font-normal text-muted-foreground">
                        {toUsdPrice(eventSection!.price)}
                      </s>
                    )}
                    {toUsdPrice(unitPrice)}
                  </span>
                ) : (
                  <span className="font-semibold text-destructive">
                    Not on sale
                  </span>
                )}
              </div>

              {target.kind === "standing" && isOnSale && (
                <div className="flex items-center justify-between">
                  <span className="text-sm text-muted-foreground">Tickets</span>
                  <div className="flex items-center gap-3">
                    <FunctionalButton
                      variant="outline"
                      size="icon"
                      aria-label="Decrease the number of tickets"
                      disabled={quantity <= 1 || isPending}
                      onClick={() => setQuantity((q) => q - 1)}
                    >
                      <MinusIcon className="h-4 w-4" />
                    </FunctionalButton>
                    <span className="w-6 text-center font-medium">
                      {quantity}
                    </span>
                    <FunctionalButton
                      variant="outline"
                      size="icon"
                      aria-label="Increase the number of tickets"
                      disabled={
                        quantity >= MAX_STANDING_TICKETS_PER_ACTION || isPending
                      }
                      onClick={() => setQuantity((q) => q + 1)}
                    >
                      <PlusIcon className="h-4 w-4" />
                    </FunctionalButton>
                  </div>
                </div>
              )}

              {isOnSale && target.kind === "standing" && (
                <div className="flex items-center justify-between border-t pt-3">
                  <span className="text-sm text-muted-foreground">Total</span>
                  <span className="font-semibold">
                    {toUsdPrice(unitPrice * quantity)}
                  </span>
                </div>
              )}

              {/* TODO: Show whether the seat / section is still available once the backend exposes it. For now
                  availability is checked when the ticket is added to the cart. */}
            </div>

            <DialogFooter>
              <FunctionalButton variant="outline" onClick={handleClose}>
                Cancel
              </FunctionalButton>
              {userInfo ? (
                <FunctionalButton
                  disabled={!isOnSale || isPending}
                  showLoadingStatusInstead={isPending}
                  onClick={handleAdd}
                >
                  <ShoppingCart className="mr-2 h-4 w-4" />
                  Add to cart
                </FunctionalButton>
              ) : (
                <FunctionalButton onClick={() => navigate("/login")}>
                  Log in to buy tickets
                </FunctionalButton>
              )}
            </DialogFooter>
          </>
        )}
      </DialogContent>
    </Dialog>
  );
}
