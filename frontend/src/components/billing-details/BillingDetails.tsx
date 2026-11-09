import { useMemo } from "react";
import { useQuery, useMutation } from "@tanstack/react-query";
import { useNavigate } from "react-router";
import { Edit, Plus, Trash2, CheckCircle } from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import FunctionalButton from "@/components/generic/FunctionalButton";
import SearchResultsPagesWithPageSizeSelect from "@/components/search-results/SearchResultsPagesWithPageSizeSelect";
import LoaderWithText from "@/components/generic/LoaderWithText";
import ErrorAlert from "@/components/generic/ErrorAlert";
import {
  getOrderBillingDetailsList,
  deleteOrderBillingDetails,
  setDefaultOrderBillingDetails,
  client,
  type IQueryClientMeta,
} from "@/lib/http";
import {
  BILLING_DETAILS_LIST_BASE_QUERY_KEY,
  getBillingDetailsListQueryKey,
} from "@/lib/queryKeys";
import {
  extractErrorData,
  deserializePageNumberStable,
  serializePageNumberStable,
  cn,
} from "@/lib/utils";
import {
  deserializeNumberStable,
  serializeNumberStable,
  useStateWithDebouncedAndSavedVal,
} from "@/hooks/useManageDebouncedAndSavedVal";
import { toast } from "sonner";
import type {
  IGetOrderBillingDetailsListFiltersSerialized,
  IGetOrderBillingDetailsListResult,
  tanstackBackendErrorType,
} from "@/lib/http";
import { useBillingDetailsSelectionCtx } from "@/store/BillingDetailsSelectionCtx";

const ENTRY_PREFIX = "billing-details-";

export default function BillingDetails({
  disableModification = false,
}: {
  disableModification?: boolean;
}) {
  const navigate = useNavigate();

  const selectionCtx = useBillingDetailsSelectionCtx();
  const isSelectable = selectionCtx?.selectable ?? false;
  const selectedId = selectionCtx?.selectedId;

  const {
    debouncedVal: page,
    getSerializedDebouncedValStable: getPageSerializedStable,
    setValInstantlyStable: setPage,
  } = useStateWithDebouncedAndSavedVal(1, {
    entryName: `${ENTRY_PREFIX}page`,
    defaultValIfNotSavedAtAll: 1,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
    serializeStable: serializePageNumberStable,
    deserializeStable: deserializePageNumberStable,
  });

  const {
    debouncedVal: pageSize,
    getSerializedDebouncedValStable: getPageSizeSerializedStable,
    setValInstantlyStable: setPageSize,
  } = useStateWithDebouncedAndSavedVal(10, {
    entryName: `${ENTRY_PREFIX}pageSize`,
    defaultValIfNotSavedAtAll: 10,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
    serializeStable: serializeNumberStable,
    deserializeStable: deserializeNumberStable,
  });

  const filtersSerialized =
    useMemo<IGetOrderBillingDetailsListFiltersSerialized>(
      () => ({
        page: getPageSerializedStable(),
        size: getPageSizeSerializedStable(),
      }),
      [getPageSerializedStable, getPageSizeSerializedStable],
    );

  const { data, isLoading, error } = useQuery<
    IGetOrderBillingDetailsListResult,
    tanstackBackendErrorType
  >({
    queryKey: getBillingDetailsListQueryKey(filtersSerialized),
    queryFn: ({ signal }) =>
      getOrderBillingDetailsList({ filters: filtersSerialized, signal }),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteOrderBillingDetails,
    onSuccess: () => {
      toast.success("Billing details deleted successfully");
      client.invalidateQueries({
        queryKey: [BILLING_DETAILS_LIST_BASE_QUERY_KEY],
      });
    },
    meta: { showToastError: true } as IQueryClientMeta,
  });

  const setDefaultMutation = useMutation({
    mutationFn: setDefaultOrderBillingDetails,
    onSuccess: () => {
      toast.success("Default address updated");
      client.invalidateQueries({
        queryKey: [BILLING_DETAILS_LIST_BASE_QUERY_KEY],
      });
    },
  });

  const errorData = extractErrorData(error);
  const details = data?.content || [];
  const totalPages = data?.totalPages;

  return (
    <div className="w-full max-w-5xl mx-auto space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold">Billing Details</h1>
        <FunctionalButton onClick={() => navigate("/profile/billing/new")}>
          <Plus className="w-4 h-4 mr-2" /> Add New
        </FunctionalButton>
      </div>

      {isLoading && <LoaderWithText text="Loading billing profiles..." />}
      {errorData && (
        <ErrorAlert
          title="Failed to load details"
          description={errorData.error}
        />
      )}

      {!isLoading && !errorData && details.length === 0 && (
        <Card className="p-8 text-center bg-muted/20 border-dashed">
          <p className="text-muted-foreground mb-4">
            You have no saved billing addresses yet.
          </p>
        </Card>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {details.map((item) => {
          const isSelected = isSelectable && selectedId === item.id;
          return (
            <Card
              key={item.id}
              className={cn(
                item.isDefault && !isSelectable ? "border-primary" : "",
                isSelectable
                  ? "cursor-pointer transition-all hover:border-primary/60 hover:shadow-md"
                  : "",
                isSelected
                  ? "border-primary ring-2 ring-primary bg-primary/5"
                  : "",
              )}
              onClick={() => {
                if (isSelectable && selectionCtx?.onSelect)
                  selectionCtx.onSelect(item.id);
              }}
            >
              <CardHeader className="pb-2 flex flex-row justify-between items-start">
                <div>
                  <CardTitle className="text-lg flex items-center gap-2">
                    {item.firstName} {item.lastName}
                    {item.isDefault && (
                      <Badge variant="default" className="text-[10px]">
                        Default
                      </Badge>
                    )}
                    {isSelected && (
                      <Badge
                        variant="secondary"
                        className="text-[10px] bg-primary/20 text-primary"
                      >
                        Selected
                      </Badge>
                    )}
                  </CardTitle>
                  {item.companyName && (
                    <p className="text-sm font-medium text-muted-foreground mt-1">
                      {item.companyName}
                    </p>
                  )}
                </div>
                {!disableModification && !isSelectable && (
                  <div className="flex gap-2">
                    {!item.isDefault && (
                      <FunctionalButton
                        variant="ghost"
                        size="icon"
                        title="Set as default"
                        onClick={() =>
                          setDefaultMutation.mutate(String(item.id))
                        }
                      >
                        <CheckCircle className="w-4 h-4 text-muted-foreground hover:text-primary" />
                      </FunctionalButton>
                    )}
                    <FunctionalButton
                      variant="ghost"
                      size="icon"
                      onClick={() =>
                        navigate(`/profile/billing/${item.id}/edit`)
                      }
                    >
                      <Edit className="w-4 h-4 text-muted-foreground" />
                    </FunctionalButton>
                    <FunctionalButton
                      variant="ghost"
                      size="icon"
                      onClick={() => deleteMutation.mutate(String(item.id))}
                    >
                      <Trash2 className="w-4 h-4 text-destructive" />
                    </FunctionalButton>
                  </div>
                )}
              </CardHeader>
              <CardContent className="text-sm text-muted-foreground space-y-1">
                <p>{item.street}</p>
                <p>{item.city}</p>
                <p>{item.email}</p>
              </CardContent>
            </Card>
          );
        })}
      </div>

      {details.length > 0 && (
        <SearchResultsPagesWithPageSizeSelect
          page={page}
          setPage={setPage}
          totalPages={totalPages}
          pageSize={pageSize}
          setPageSize={setPageSize}
        />
      )}
    </div>
  );
}
