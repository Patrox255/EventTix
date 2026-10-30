import { useQuery } from "@tanstack/react-query";
import type { TicketDto } from "@/generated/api/types";
import { getCart, type tanstackBackendErrorType } from "@/lib/http";
import { getCartQueryKey } from "@/lib/queryKeys";
import { useAppSelector } from "@/store/redux";

export const useCart = () => {
  const userInfo = useAppSelector((state) => state.AccessToken.userInfo);

  return useQuery<TicketDto[], tanstackBackendErrorType>({
    queryKey: getCartQueryKey(userInfo?.sub),
    queryFn: ({ signal }) => getCart(signal),
    enabled: !!userInfo,
    retry: false,
  });
};
