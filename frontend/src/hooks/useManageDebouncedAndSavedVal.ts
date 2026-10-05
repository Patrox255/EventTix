import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { useSearchParams } from "react-router";
import { isEqual } from "lodash";
import type { z, ZodTypeAny } from "zod";
import { getValidNumberFromStrOrNull } from "@/lib/utils";

const defaultSerializeStable = <T>(val?: T): string => String(val);
const defaultDeserializeStable = <T>(str: string | null): T | undefined =>
  (str as unknown as T) ?? undefined;

export type deserializeType<T> = (str: string | null) => T | undefined;
export type serializeType<T> = (val?: T) => string;

export const serializeNumberStable: serializeType<number> = (val) =>
  val === undefined || isNaN(val) ? "" : String(val);
export const deserializeNumberStable: deserializeType<number> = (str) => {
  const parsedNum = getValidNumberFromStrOrNull(str ?? "");
  if (parsedNum === null) {
    return undefined;
  }

  return parsedNum;
};

export const serializeObjectStable = <T>(val?: T) => JSON.stringify(val);
export const genDeserializeObjectStable: <Y extends ZodTypeAny>(
  zodSchema: Y,
) => deserializeType<z.infer<Y>> = (zodSchema) => (str) => {
  if (str === null) return undefined;

  try {
    const obj = JSON.parse(str);
    const parsed = zodSchema.safeParse(obj);

    if (parsed.success) {
      return parsed.data;
    }

    return undefined;
    // eslint-disable-next-line @typescript-eslint/no-unused-vars
  } catch (_) {
    return undefined;
  }
};

export interface IUseManageDebouncedAndSavedValPropsBesidesValRelated<T> {
  saveValInLocalStorage?: boolean;
  saveValInSearchParams?: boolean;
  serializeStable?: serializeType<T>;
  deserializeStable?: deserializeType<T>;
  entryName?: string;
  debouncingTime?: number;
  defaultValIfNotSavedAtAll?: T;
}

export const useStateWithDebouncedAndSavedVal = <T>(
  initialVal: T,
  props: IUseManageDebouncedAndSavedValPropsBesidesValRelated<T>,
) => {
  const [val, setVal] = useState<T>(initialVal);
  const [debouncedVal, setDebouncedVal] = useState<T>(initialVal);
  const manageDebouncedAndSavedValReturnVals = useManageDebouncedAndSavedVal({
    ...props,
    val,
    debouncedVal,
    setValStable: setVal,
    setValDebouncedStable: setDebouncedVal,
  });
  return {
    ...manageDebouncedAndSavedValReturnVals,
    val,
    debouncedVal,
    setVal,
  };
};

export default function useManageDebouncedAndSavedVal<T>({
  saveValInLocalStorage,
  saveValInSearchParams,
  val,
  debouncedVal,
  setValDebouncedStable,
  setValStable,
  serializeStable = defaultSerializeStable,
  deserializeStable = defaultDeserializeStable,
  entryName = "unknown",
  debouncingTime = 1000,
  defaultValIfNotSavedAtAll,
}: IUseManageDebouncedAndSavedValPropsBesidesValRelated<T> & {
  val: T;
  debouncedVal: T;
  setValStable: (newVal: T) => void;
  setValDebouncedStable: (newVal: T) => void;
}) {
  const [searchParams, setSearchParams] = useSearchParams();
  const setValInstantlyStable = useCallback(
    (newVal: T) => {
      setValStable(newVal);
      setValDebouncedStable(newVal);
      if (saveValInSearchParams) {
        const currentParams = new URLSearchParams(window.location.search);
        const stringVal = serializeStable(newVal);
        currentParams.set(entryName, stringVal);
        setSearchParams(currentParams, { replace: true });
      }
      if (saveValInLocalStorage)
        localStorage.setItem(entryName, serializeStable(newVal));
    },
    // Added this due to setSearchParams reference being changed upon re-render
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [
      setValStable,
      setValDebouncedStable,
      saveValInSearchParams,
      saveValInLocalStorage,
      serializeStable,
    ],
  );

  const prevValRef = useRef<T>(val);
  useEffect(() => {
    if (isEqual(prevValRef.current, val)) return;

    prevValRef.current = val;
    const debouncingTimer = setTimeout(() => {
      setValInstantlyStable(val);
    }, debouncingTime);
    return () => {
      clearTimeout(debouncingTimer);
    };
  }, [
    val,
    entryName,
    setValDebouncedStable,
    setValInstantlyStable,
    debouncingTime,
  ]);

  const isInitialized = useRef(false);
  useEffect(() => {
    if (isInitialized.current) return;

    const valFromSearchParams = saveValInSearchParams
      ? deserializeStable(searchParams.get(entryName))
      : undefined;
    const valFromLocalStorage = saveValInLocalStorage
      ? deserializeStable(localStorage.getItem(entryName))
      : undefined;
    const val =
      valFromSearchParams ?? valFromLocalStorage ?? defaultValIfNotSavedAtAll;

    if (val !== undefined) {
      setValInstantlyStable(val);
    }
    isInitialized.current = true;

    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    entryName,
    saveValInSearchParams,
    saveValInLocalStorage,
    setValInstantlyStable,
    deserializeStable,
    defaultValIfNotSavedAtAll,
  ]);

  // This value is intended to be primarly used to get the serialized debounced data in order to be then sent to the backend,
  // therefore this is the place where I ensure that NaN values are completely omitted in the serialized version so that backend can treat
  // them properly.
  const serializedDebouncedVal = useMemo(
    () =>
      typeof debouncedVal === "number" && isNaN(debouncedVal)
        ? ""
        : serializeStable(debouncedVal),
    [serializeStable, debouncedVal],
  );

  const getSerializedDebouncedValStable = useCallback(
    () => serializedDebouncedVal,
    [serializedDebouncedVal],
  );

  return { setValInstantlyStable, getSerializedDebouncedValStable };
}
