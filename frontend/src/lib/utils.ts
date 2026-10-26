import { clsx, type ClassValue } from "clsx";
import { twMerge } from "tailwind-merge";
import type { ApiErrorDataErrors, tanstackBackendErrorType } from "./http";
import {
  deserializeNumberStable,
  serializeNumberStable,
  type deserializeType,
  type serializeType,
} from "@/hooks/useManageDebouncedAndSavedVal";
import type { ILocationUnknownSection } from "./zodValidationSchemas";
import type { LocationSubdivisionSectionsType } from "@/store/LocationSubdivisionSectionsInfoCtx";
import type z from "zod";
import {
  DEFAULT_CELL_SIZE,
  MIN_CELL_SIZE,
} from "@/components/location/LocationSubdivisionGridCell";

const MAX_DISPLAYED_FLOATING_POINT_PRECISION = 3;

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
  isNaN(val) ? "" : String(val.toFixed(MAX_DISPLAYED_FLOATING_POINT_PRECISION));

export const getValidNumberFromStrOrNull: (val: string) => number | null = (
  val,
) => {
  const num = Number(val);
  if (isNaN(num) || !isFinite(num) || val === "") {
    return null;
  }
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

export const hexToRgba = (hex: string, alpha: number) => {
  const r = parseInt(hex.slice(1, 3), 16);
  const g = parseInt(hex.slice(3, 5), 16);
  const b = parseInt(hex.slice(5, 7), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
};

// Tries to generate name following the specific pattern which consists of baseName and an index.
export const determineNextName = (curNames: string[], baseName: string) => {
  let maxIndex: number | null = null;

  const nameRegex = new RegExp(`^${baseName}(?:\\s+(\\d+))?$`, "i");

  curNames.forEach((name) => {
    const match = name.match(nameRegex);
    if (match) {
      const index =
        match[1] && !isNaN(parseInt(match[1])) ? parseInt(match[1]) : null;
      maxIndex = index === null ? 0 : index;
    }
  });

  return `${baseName}${maxIndex !== null ? ` ${maxIndex + 1}` : ""}`;
};

export const determineNextCreatedSubdivisionName = (
  subdivisionNames: string[],
) => {
  return determineNextName(subdivisionNames, "New Subdivision");
};

export const determineNextSectionName = (
  curSections: ILocationUnknownSection[],
  type: LocationSubdivisionSectionsType,
) => {
  const baseName =
    type === "seated" ? "New Seated Section" : "New Standing Section";
  const curNames = curSections.map((section) => section.name);
  return determineNextName(curNames, baseName);
};

export const generateNewNumberId = <T extends { id: string }>(
  existingIdsObjs: T[],
) => {
  const existingIds = existingIdsObjs.map((obj) => obj.id);
  const numberIds = existingIds
    .map((id) => parseInt(id))
    .filter((num) => !isNaN(num));
  const maxId = numberIds.length > 0 ? Math.max(...numberIds) : -1;
  return String(maxId + 1);
};

export const LOCATION_SUBDIVISION_SECTIONS_DEFAULT_COLORS = [
  "#3b82f6",
  "#10b981",
  "#f59e0b",
  "#ef4444",
  "#8b5cf6",
  "#00d8e3",
  "#f43f5e",
  "#84cc16",
  "#a855f7",
  "#64748b",
];

export const formatZodErrors = (error: z.ZodError): ApiErrorDataErrors => {
  const formattedErrors: ApiErrorDataErrors = {};
  error.issues.forEach((issue) => {
    const field = issue.path.join(".");
    if (!formattedErrors[field]) {
      formattedErrors[field] = [];
    }
    formattedErrors[field].push(issue.message);
  });
  return formattedErrors;
};

export const getValidatedGridCellsAgainstGridDefinition = (
  gridCells: { x: number; y: number }[],
  gridDefinition: { x: number; y: number },
) => {
  return gridCells.filter(
    (cell) =>
      cell.x >= 0 &&
      cell.y >= 0 &&
      cell.x < gridDefinition.x &&
      cell.y < gridDefinition.y,
  );
};

export const formatDateTime = (dateStr?: string) => {
  if (!dateStr) return "TBD";
  const date = new Date(dateStr);
  return {
    date: date.toLocaleDateString(navigator.language, {
      month: "short",
      day: "numeric",
      year: "numeric",
    }),
    time: date.toLocaleTimeString(navigator.language, {
      hour: "2-digit",
      minute: "2-digit",
    }),
  };
};

export const formatPrice = (val: number) => val.toFixed(2);

export const toUsdPrice = (val: number) =>
  new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" }).format(
    val,
  );

export function calculateCellSize(
  availableWidth: number,
  gridWidth: number,
): number {
  if (gridWidth <= 0) {
    return DEFAULT_CELL_SIZE;
  }

  return Math.max(MIN_CELL_SIZE, Math.floor(availableWidth / gridWidth));
}
