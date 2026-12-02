import { useMemo } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  ArchiveRestoreIcon,
  DollarSign,
  Filter,
  Hash,
  SearchX,
  Ticket,
} from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import FunctionalButton from "@/components/generic/FunctionalButton";
import InputLabel from "@/components/generic/InputLabel";
import Loader from "@/components/generic/Loader";
import ErrorAlert from "@/components/generic/ErrorAlert";
import SearchResultsFilterContainer from "@/components/search-results/SearchResultsFilterContainer";
import SearchResultsPagesWithPageSizeSelect from "@/components/search-results/SearchResultsPagesWithPageSizeSelect";
import {
  briefUserOrderDtoStatusEnum,
  type BriefUserOrderDtoStatusEnumKey,
} from "@/generated/api/types";
import {
  getOrders,
  type IGetOrdersFiltersSerialized,
  type IGetOrdersResult,
  type IQueryClientMeta,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { getOrdersQueryKey } from "@/lib/queryKeys";
import {
  deserializePageNumberStable,
  extractErrorData,
  serializePageNumberStable,
} from "@/lib/utils";
import {
  deserializeNumberStable,
  serializeNumberStable,
  useStateWithDebouncedAndSavedVal,
} from "@/hooks/useManageDebouncedAndSavedVal";
import { OrderSearchResultCard } from "./OrderSearchResultCard";
import { Link } from "react-router";
import { RoutePath } from "@/main";

const ENTRY_PREFIX = "orders-search-";
const ALL_STATUSES_VALUE = "ALL";
const DEFAULT_ORDERS_SEARCH_ERR = "Failed to fetch orders.";

const ORDER_STATUS_OPTIONS = Object.values(
  briefUserOrderDtoStatusEnum,
) as BriefUserOrderDtoStatusEnumKey[];

const ORDER_STATUS_TO_FRIENDLY_LABEL: Record<
  BriefUserOrderDtoStatusEnumKey,
  string
> = {
  EXPIRED: "Expired",
  PAID: "Paid",
  PENDING: "Pending",
  REFUNDED: "Refunded",
};
const defaultFilters = {
  userOrderNumber: "",
  orderStatus: ALL_STATUSES_VALUE,
  minTotalPrice: "",
  maxTotalPrice: "",
  minTicketsCount: "",
  maxTicketsCount: "",
};

export default function Orders() {
  const {
    val: userOrderNumber,
    getSerializedDebouncedValStable: getUserOrderNumberSerializedStable,
    setVal: setUserOrderNumber,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.userOrderNumber, {
    entryName: `${ENTRY_PREFIX}userOrderNumber`,
    defaultValIfNotSavedAtAll: defaultFilters.userOrderNumber,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: orderStatus,
    getSerializedDebouncedValStable: getOrderStatusSerializedStable,
    setValInstantlyStable: setOrderStatus,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.orderStatus, {
    entryName: `${ENTRY_PREFIX}orderStatus`,
    defaultValIfNotSavedAtAll: defaultFilters.orderStatus,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: minTotalPrice,
    getSerializedDebouncedValStable: getMinTotalPriceSerializedStable,
    setVal: setMinTotalPrice,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.minTotalPrice, {
    entryName: `${ENTRY_PREFIX}minTotalPrice`,
    defaultValIfNotSavedAtAll: defaultFilters.minTotalPrice,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: maxTotalPrice,
    getSerializedDebouncedValStable: getMaxTotalPriceSerializedStable,
    setVal: setMaxTotalPrice,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.maxTotalPrice, {
    entryName: `${ENTRY_PREFIX}maxTotalPrice`,
    defaultValIfNotSavedAtAll: defaultFilters.maxTotalPrice,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: minTicketsCount,
    getSerializedDebouncedValStable: getMinTicketsCountSerializedStable,
    setVal: setMinTicketsCount,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.minTicketsCount, {
    entryName: `${ENTRY_PREFIX}minTicketsCount`,
    defaultValIfNotSavedAtAll: defaultFilters.minTicketsCount,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

  const {
    val: maxTicketsCount,
    getSerializedDebouncedValStable: getMaxTicketsCountSerializedStable,
    setVal: setMaxTicketsCount,
  } = useStateWithDebouncedAndSavedVal(defaultFilters.maxTicketsCount, {
    entryName: `${ENTRY_PREFIX}maxTicketsCount`,
    defaultValIfNotSavedAtAll: defaultFilters.maxTicketsCount,
    saveValInLocalStorage: true,
    saveValInSearchParams: true,
  });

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

  const resetFilters = () => {
    setUserOrderNumber(defaultFilters.userOrderNumber);
    setOrderStatus(defaultFilters.orderStatus);
    setMinTotalPrice(defaultFilters.minTotalPrice);
    setMaxTotalPrice(defaultFilters.maxTotalPrice);
    setMinTicketsCount(defaultFilters.minTicketsCount);
    setMaxTicketsCount(defaultFilters.maxTicketsCount);
    setPage(1);
    setPageSize(10);
  };

  const filtersSerialized = useMemo<IGetOrdersFiltersSerialized>(() => {
    const serializedStatus = getOrderStatusSerializedStable();
    return {
      userOrderNumber: getUserOrderNumberSerializedStable(),
      orderStatus:
        serializedStatus === ALL_STATUSES_VALUE ? "" : serializedStatus,
      minTotalPrice: getMinTotalPriceSerializedStable(),
      maxTotalPrice: getMaxTotalPriceSerializedStable(),
      minTicketsCount: getMinTicketsCountSerializedStable(),
      maxTicketsCount: getMaxTicketsCountSerializedStable(),
      page: getPageSerializedStable(),
      size: getPageSizeSerializedStable(),
    };
  }, [
    getUserOrderNumberSerializedStable,
    getOrderStatusSerializedStable,
    getMinTotalPriceSerializedStable,
    getMaxTotalPriceSerializedStable,
    getMinTicketsCountSerializedStable,
    getMaxTicketsCountSerializedStable,
    getPageSerializedStable,
    getPageSizeSerializedStable,
  ]);

  const { data, isLoading, error } = useQuery<
    IGetOrdersResult,
    tanstackBackendErrorType
  >({
    queryKey: getOrdersQueryKey(filtersSerialized),
    queryFn: ({ signal }) => getOrders({ filters: filtersSerialized, signal }),
    meta: {
      showToastError: true,
      defaultErrorMesssage: DEFAULT_ORDERS_SEARCH_ERR,
    } as IQueryClientMeta,
    retry: 2,
  });

  const errorData = extractErrorData(error);
  const orders = data?.content ?? [];
  const totalPages = data?.totalPages;

  return (
    <div className="w-full max-w-5xl mx-auto space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold">Orders</h1>
        <FunctionalButton variant="ghost" onClick={resetFilters}>
          <ArchiveRestoreIcon className="w-4 h-4 mr-2" /> Reset
        </FunctionalButton>
      </div>

      <Card className="w-full bg-background/95">
        <CardContent className="p-6">
          <div className="flex gap-6 flex-wrap items-end w-full">
            <SearchResultsFilterContainer
              entryName="userOrderNumber"
              errors={errorData?.errors}
              customAlertFieldVisibleName="Order Number"
            >
              <InputLabel
                htmlFor="orders-search-number"
                visibleLabel={
                  <span className="flex items-center gap-2">
                    <Hash className="w-4 h-4" /> Order Number
                  </span>
                }
                inputProps={{ placeholder: "ET-..." }}
                val={userOrderNumber}
                onChange={setUserOrderNumber}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer
              entryName="orderStatus"
              errors={errorData?.errors}
              customAlertFieldVisibleName="Status"
            >
              <div className="flex flex-col gap-2 items-center">
                <Label
                  htmlFor="orders-search-status"
                  className="flex items-center gap-2"
                >
                  <Filter className="w-4 h-4" /> Status
                </Label>
                <Select
                  value={orderStatus || ALL_STATUSES_VALUE}
                  onValueChange={setOrderStatus}
                >
                  <SelectTrigger id="orders-search-status" className="w-40">
                    <SelectValue placeholder="All statuses" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value={ALL_STATUSES_VALUE}>
                      All statuses
                    </SelectItem>
                    {ORDER_STATUS_OPTIONS.map((status) => (
                      <SelectItem key={status} value={status}>
                        {ORDER_STATUS_TO_FRIENDLY_LABEL[status]}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer
              entryName="minTotalPrice"
              errors={errorData?.errors}
              customAlertFieldVisibleName="Min. Price"
            >
              <InputLabel
                htmlFor="orders-search-min-price"
                visibleLabel={
                  <span className="flex items-center gap-2">
                    <DollarSign className="w-4 h-4" /> Min. Price
                  </span>
                }
                inputProps={{ type: "number", min: 0, step: "0.01" }}
                val={minTotalPrice}
                onChange={setMinTotalPrice}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer
              entryName="maxTotalPrice"
              errors={errorData?.errors}
              customAlertFieldVisibleName="Max. Price"
            >
              <InputLabel
                htmlFor="orders-search-max-price"
                visibleLabel={
                  <span className="flex items-center gap-2">
                    <DollarSign className="w-4 h-4" /> Max. Price
                  </span>
                }
                inputProps={{ type: "number", min: 0, step: "0.01" }}
                val={maxTotalPrice}
                onChange={setMaxTotalPrice}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer
              entryName="minTicketsCount"
              errors={errorData?.errors}
              customAlertFieldVisibleName="Min. Tickets"
            >
              <InputLabel
                htmlFor="orders-search-min-tickets"
                visibleLabel={
                  <span className="flex items-center gap-2">
                    <Ticket className="w-4 h-4" /> Min. Tickets
                  </span>
                }
                inputProps={{ type: "number", min: 0, step: 1 }}
                val={minTicketsCount}
                onChange={setMinTicketsCount}
              />
            </SearchResultsFilterContainer>

            <SearchResultsFilterContainer
              entryName="maxTicketsCount"
              errors={errorData?.errors}
              customAlertFieldVisibleName="Max. Tickets"
            >
              <InputLabel
                htmlFor="orders-search-max-tickets"
                visibleLabel={
                  <span className="flex items-center gap-2">
                    <Ticket className="w-4 h-4" /> Max. Tickets
                  </span>
                }
                inputProps={{ type: "number", min: 0, step: 1 }}
                val={maxTicketsCount}
                onChange={setMaxTicketsCount}
              />
            </SearchResultsFilterContainer>
          </div>
        </CardContent>
      </Card>

      {isLoading ? (
        <Card className="w-full p-8 flex justify-center items-center">
          <Loader />
        </Card>
      ) : errorData ? (
        <ErrorAlert
          title={errorData.error || DEFAULT_ORDERS_SEARCH_ERR}
          description="Please make sure that the selected filters are valid."
        />
      ) : orders.length > 0 ? (
        <div className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {orders.map((order) => (
              <Link
                to={`/${RoutePath.ORDER_DETAILS.replace(":orderId", order.id)}`}
                key={order.id}
                className="block"
              >
                <OrderSearchResultCard order={order} />
              </Link>
            ))}
          </div>

          <SearchResultsPagesWithPageSizeSelect
            page={page}
            setPage={setPage}
            totalPages={totalPages}
            pageSize={pageSize}
            setPageSize={setPageSize}
          />
        </div>
      ) : (
        <div className="flex flex-col items-center justify-center p-12 text-center border-2 border-dashed rounded-xl bg-muted/30">
          <div className="p-4 bg-background rounded-full shadow-sm mb-4">
            <SearchX className="h-10 w-10 text-muted-foreground" />
          </div>
          <h3 className="text-xl font-semibold italic">No orders found</h3>
          <p className="text-muted-foreground mt-2 max-w-xs">
            We couldn&apos;t find any orders matching your current filters.
          </p>
          <FunctionalButton
            variant="outline"
            className="mt-6"
            onClick={resetFilters}
          >
            Clear all filters
          </FunctionalButton>
        </div>
      )}
    </div>
  );
}
