/* eslint-disable react-refresh/only-export-components */
import { createContext, useContext, type ReactNode } from "react";

interface IBillingDetailsSelectionCtx {
  selectable: boolean;
  selectedId?: bigint | null;
  onSelect: (id: bigint) => void;
}

export const BillingDetailsSelectionCtx =
  createContext<IBillingDetailsSelectionCtx | null>(null);

export const useBillingDetailsSelectionCtx = () =>
  useContext(BillingDetailsSelectionCtx);

export function BillingDetailsSelectionCtxProvider({
  children,
  selectable,
  selectedId,
  onSelect,
}: IBillingDetailsSelectionCtx & {
  children: ReactNode;
}) {
  return (
    <BillingDetailsSelectionCtx.Provider
      value={{
        selectable,
        selectedId,
        onSelect,
      }}
    >
      {children}
    </BillingDetailsSelectionCtx.Provider>
  );
}
