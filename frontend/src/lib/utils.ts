import { clsx, type ClassValue } from "clsx";
import { twMerge } from "tailwind-merge";
import type { tanstackBackendErrorType } from "./http";
import {
  deserializeNumberStable,
  serializeNumberStable,
  type deserializeType,
  type serializeType,
} from "@/hooks/useManageDebouncedAndSavedVal";

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs));
}

export const getCookie = (name: string) => {
  const value = `; ${document.cookie}`;
  const parts = value.split(`; ${name}=`);
  if (parts.length === 2) return parts.pop()?.split(";").shift();
};

export const timeout = async (ms: number) =>
  await new Promise((resolve) => setTimeout(resolve, ms));

export const extractErrorData = (error: tanstackBackendErrorType | null) => {
  return error?.response?.data || null;
};

export const getUserLocationPromise = () =>
  new Promise<{ latitude: number; longitude: number }>((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error("Geolocation is not supported by your browser."));
    }
    navigator.geolocation.getCurrentPosition(
      (position) => {
        const { latitude, longitude } = position.coords;
        resolve({ latitude, longitude });
      },
      () => {
        reject(new Error("Unable to retrieve your location."));
      },
    );
  });

export const numberValToInputLabelString = (val: number) =>
  isNaN(val) ? "" : String(val);

export const stringValFromInputLabelToNumber = (val: string) => {
  const num = Number(val);
  return num;
};

export const serializePageNumberStable: serializeType<number> = (
  val?: number,
) => {
  return serializeNumberStable(val ? val - 1 : val);
};

export const deserializePageNumberStable: deserializeType<number> = (str) => {
  const num = deserializeNumberStable(str);
  return num !== undefined ? num + 1 : undefined;
};
