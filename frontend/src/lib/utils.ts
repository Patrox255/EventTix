import type { AxiosError } from "axios";
import { clsx, type ClassValue } from "clsx";
import { twMerge } from "tailwind-merge";
import type { ApiErrorData } from "./http";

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

export const extractErrorData = (error: AxiosError<ApiErrorData> | null) => {
  return error?.response?.data || null;
};
