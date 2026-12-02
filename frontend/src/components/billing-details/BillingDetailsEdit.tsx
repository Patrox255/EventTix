import { useParams, useNavigate } from "react-router";
import { useQuery, useMutation } from "@tanstack/react-query";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { ArrowLeft } from "lucide-react";
import FunctionalButton from "@/components/generic/FunctionalButton";
import LoaderWithText from "@/components/generic/LoaderWithText";
import {
  getOrderBillingDetailsById,
  createOrderBillingDetails,
  updateOrderBillingDetails,
  client,
  type tanstackBackendErrorType,
  type IUpdateOrderBillingDetailsRequest,
  type IQueryClientMeta,
} from "@/lib/http";
import {
  BILLING_DETAILS_LIST_BASE_QUERY_KEY,
  getBillingDetailsByIdQueryKey,
} from "@/lib/queryKeys";
import { extractErrorData } from "@/lib/utils";
import { toast } from "sonner";
import { RoutePath } from "@/main";
import OrderBillingDetailsForm from "./OrderBillingDetailsForm";
import type { CreateOrderBillingDetailsRequest } from "@/generated/api/types";
import { PROFILE_TAB_ENTRY_NAME, ProfileTab } from "@/pages/Profile";

export default function BillingDetailsEdit() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const isEditMode = !!id;
  const billingTabUrl = `/${RoutePath.PROFILE}?${PROFILE_TAB_ENTRY_NAME}=${ProfileTab.BILLING}`;

  const { data, isLoading } = useQuery({
    queryKey: getBillingDetailsByIdQueryKey(id!),
    queryFn: ({ signal }) => getOrderBillingDetailsById(id!, signal),
    enabled: isEditMode,
  });

  const createMutation = useMutation<
    void,
    tanstackBackendErrorType,
    CreateOrderBillingDetailsRequest
  >({
    mutationFn: createOrderBillingDetails,
    onSuccess: () => {
      toast.success("Billing details added successfully.");
      client.invalidateQueries({
        queryKey: [BILLING_DETAILS_LIST_BASE_QUERY_KEY],
      });
      navigate(billingTabUrl);
    },
    meta: {
      showToastError: true,
      defaultErrorMesssage:
        "Couldn't add billing details according to the provided data. Please verify the input.",
    } as IQueryClientMeta,
  });

  const updateMutation = useMutation<
    void,
    tanstackBackendErrorType,
    IUpdateOrderBillingDetailsRequest
  >({
    mutationFn: updateOrderBillingDetails,
    onSuccess: () => {
      toast.success("Billing details updated successfully.");
      client.invalidateQueries({
        queryKey: [BILLING_DETAILS_LIST_BASE_QUERY_KEY],
      });
      client.invalidateQueries({
        queryKey: getBillingDetailsByIdQueryKey(id!),
      });
      navigate(billingTabUrl);
    },
    meta: {
      showToastError: true,
      defaultErrorMesssage:
        "Couldn't update billing details according to the provided data. Please verify the input.",
    } as IQueryClientMeta,
  });

  const handleSubmit = (data: CreateOrderBillingDetailsRequest) => {
    if (isEditMode) {
      updateMutation.mutate({
        id: id!,
        data,
      });
    } else {
      createMutation.mutate(data);
    }
  };

  const currentMutation = isEditMode ? updateMutation : createMutation;
  const apiError = extractErrorData(currentMutation.error);

  if (isEditMode && isLoading)
    return <LoaderWithText text="Loading profile..." />;

  return (
    <div className="w-full max-w-3xl mx-auto space-y-4">
      <FunctionalButton
        variant="ghost"
        onClick={() => navigate(billingTabUrl)}
        className="-ml-4"
      >
        <ArrowLeft className="w-4 h-4 mr-2" /> Back to Billing
      </FunctionalButton>

      <Card>
        <CardHeader>
          <CardTitle className="text-2xl">
            {isEditMode ? "Edit Billing Details" : "Add Billing Details"}
          </CardTitle>
        </CardHeader>
        <CardContent>
          <OrderBillingDetailsForm
            initialData={data}
            onSubmit={handleSubmit}
            isPending={currentMutation.isPending}
            apiError={apiError}
          />
        </CardContent>
      </Card>
    </div>
  );
}
