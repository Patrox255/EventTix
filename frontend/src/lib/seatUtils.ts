// The methods below are equivalent of the ones on the backend that are used to determine the seat numbers. Because this isn't
// a critical part of the application, I went up and implemented them in the frontend therefore the creator can see the seat numbers

import {
  LocationSubdivisionSectionsType,
  type ILocationSubdivisionSectionsInfoCtxActiveSectionEntry,
} from "@/store/LocationSubdivisionSectionsInfoCtx";
import type {
  ILocationGridCell,
  ILocationSeatDto,
  ILocationSeatedSectionWithSeatsDto,
} from "./zodValidationSchemas";

// as he/she is creating the location, hence the seat numbers can be also edited on the fly.
export function toAlphabetBase(val: number): string {
  let curVal = val + 1;
  let result = "";

  while (curVal > 0) {
    const remainder = (curVal - 1) % 26;
    result = String.fromCharCode(65 + remainder) + result;
    curVal = Math.floor((curVal - 1) / 26);
  }

  return result;
}

export function isSeatNumberValid(seatNumber: string): boolean {
  const regex = /^[A-Za-z]+[0-9]+$/;
  return regex.test(seatNumber);
}

export function generateSeatNumbers(
  selectedCells: ILocationGridCell[],
): Map<string, string> {
  const result = new Map<string, string>();

  const rows = [...new Set(selectedCells.map((cell) => cell.y))].sort(
    (a, b) => a - b,
  );
  rows.forEach((row, rowIndex) => {
    const cellsInRow = selectedCells
      .filter((cell) => cell.y === row)
      .sort((a, b) => a.x - b.x);
    cellsInRow.forEach((cell, columnIndex) => {
      const rowLabel = toAlphabetBase(rowIndex);
      const seatNumber = `${rowLabel}${columnIndex + 1}`;

      result.set(`${cell.x},${cell.y}`, seatNumber);
    });
  });
  return result;
}

export function getHoveredSeat(
  activeSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null,
  highlightedGridCellEntry: ILocationGridCell | null,
  curSeatedSectionSeatsData: ILocationSeatDto[] | null,
  isEditingSubdivision: boolean,
  selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null,
) {
  return (
    (activeSectionEntry?.type === "seated" &&
      highlightedGridCellEntry &&
      ((curSeatedSectionSeatsData &&
        curSeatedSectionSeatsData.find(
          (seat) =>
            seat.coordinateX === highlightedGridCellEntry.x &&
            seat.coordinateY === highlightedGridCellEntry.y,
        )) ||
        (isEditingSubdivision &&
          selectedSectionEntry?.type ===
            LocationSubdivisionSectionsType.SEATED &&
          (
            selectedSectionEntry?.section as ILocationSeatedSectionWithSeatsDto
          )?.seats?.find(
            (seat) =>
              seat.coordinateX === highlightedGridCellEntry.x &&
              seat.coordinateY === highlightedGridCellEntry.y,
          )))) ||
    null
  );
}
