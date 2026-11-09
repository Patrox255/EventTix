import { useState } from "react";
import { useMutation } from "@tanstack/react-query";
import { useNavigate } from "react-router";
import FunctionalButton from "@/components/generic/FunctionalButton";
import BillingDetails from "@/components/billing-details/BillingDetails";
import {
  checkoutOrder,
  type IQueryClientMeta,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { ArrowLeft } from "lucide-react";
import type { CheckoutResponse } from "@/generated/api/types";
import { BillingDetailsSelectionCtxProvider } from "@/store/BillingDetailsSelectionCtx";

export default function Checkout() {
  const [selectedId, setSelectedId] = useState<bigint | null>(null);
  const navigate = useNavigate();

  const checkoutMutation = useMutation<
    CheckoutResponse,
    tanstackBackendErrorType,
    bigint
  >({
    mutationFn: (billingDetailsId: bigint) =>
      checkoutOrder({ billingDetailsId }),
    onSuccess: (response) => {
      window.location.href = response.checkoutUrl;
    },
    meta: {
      showToastError: true,
      defaultErrorMesssage: "Checkout failed. Please try again later.",
    } as IQueryClientMeta,
  });

  return (
    <div className="w-full max-w-5xl mx-auto space-y-6">
      <div className="space-y-1">
        <FunctionalButton
          variant="ghost"
          onClick={() => navigate("/cart")}
          className="-ml-4 mb-2"
        >
          <ArrowLeft className="w-4 h-4 mr-2" /> Back to Cart
        </FunctionalButton>
        <h1 className="text-3xl font-extrabold tracking-tight">Checkout</h1>
        <p className="text-muted-foreground">
          Select your billing address to proceed to payment.
        </p>
      </div>

      <BillingDetailsSelectionCtxProvider
        selectable={true}
        selectedId={selectedId}
        onSelect={setSelectedId}
      >
        <div className="bg-card p-6 rounded-xl border">
          <BillingDetails disableModification={true} />
        </div>
      </BillingDetailsSelectionCtxProvider>

      <div className="flex justify-end pt-4">
        <FunctionalButton
          size="lg"
          onClick={() => selectedId && checkoutMutation.mutate(selectedId)}
          disabled={!selectedId || checkoutMutation.isPending}
          showLoadingStatusInstead={checkoutMutation.isPending}
          className="w-full md:w-auto"
        >
          Proceed to Payment
        </FunctionalButton>
      </div>
    </div>
  );
}
