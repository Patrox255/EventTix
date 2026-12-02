// The methods below are equivalent of the ones on the backend that are used to determine the seat numbers. Because this isn't
// a critical part of the application, I went up and implemented them in the frontend therefore the creator can see the seat numbers

import {
  filterGridCellsNotToOverlapWithSections,
  LocationSubdivisionSectionsType,
  type ILocationSubdivisionSectionsInfoCtxActiveSectionEntry,
  type ILocationSubdivisionSectionsInfoCtxSetSelectedSectionEntry,
} from "@/store/LocationSubdivisionSectionsInfoCtx";
import type {
  ILocationGridCell,
  ILocationGridDefinition,
  ILocationSeatDto,
  ILocationSeatedSectionDto,
  ILocationSeatedSectionWithSeatsDto,
  ILocationSectionSubdivisionCreateDto,
  ILocationStandingSectionDto,
} from "./zodValidationSchemas";
import {
  SeatedSectionRenderMode,
  type BeforeOperationState,
  type setCreatedSubdivisions,
  type SetSeatBeingEdited,
} from "@/store/LocationSubdivisionCreateCtx";
import { produce } from "immer";
import zod from "zod";
import { toast } from "sonner";
import {
  type CreateSeatRequest,
  type CreateLocationSectionSubdivisionRequest,
} from "@/generated/api/types";

export type handleUpdateSectionFn = (
  field:
    | keyof ILocationStandingSectionDto
    | keyof ILocationSeatedSectionDto
    | keyof ILocationSeatedSectionWithSeatsDto,
  value: string | number | boolean | object,
  selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null,
  curCreatedSubdivisionIndex: number | null,
) => void;

export const generateHandleUpdateSectionFn: (
  setCreatedSubdivisions: setCreatedSubdivisions,
  setSelectedSectionEntry: ILocationSubdivisionSectionsInfoCtxSetSelectedSectionEntry,
) => handleUpdateSectionFn =
  (setCreatedSubdivisions, setSelectedSectionEntry) =>
  (field, value, selectedSectionEntry, curCreatedSubdivisionIndex) => {
    if (!selectedSectionEntry || curCreatedSubdivisionIndex === null) return;

    setCreatedSubdivisions(
      produce((draft) => {
        const sub = draft[curCreatedSubdivisionIndex];
        const sectionList =
          selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED
            ? sub.seatedSections
            : sub.standingSections;
        const section = sectionList.find(
          (s) => s.id === selectedSectionEntry.section.id,
        );
        if (section) {
          // @ts-expect-error - Dynamic field assignment for brevity
          section[field] = value;
        }
      }),
    );

    setSelectedSectionEntry((prev) => {
      if (!prev) return null;
      return {
        ...prev,
        section: {
          ...prev.section,
          [field]: value,
        },
      };
    });
  };
const gridDefinitionDtoValidationSchema = zod.object({
  x: zod.coerce.number().int().positive(),
  y: zod.coerce.number().int().positive(),
});
const validateGridDefinitionDto = (gridDefinition: ILocationGridDefinition) => {
  const res = gridDefinitionDtoValidationSchema.safeParse(gridDefinition);
  if (res.success) return res.data;
  else return null;
};
const validateGridCellsAgainstGridDefinition = (
  gridCells: ILocationGridCell[],
  gridDefinition: ILocationGridDefinition,
) =>
  gridCells.filter(
    (cell) => cell.x < gridDefinition.x && cell.y < gridDefinition.y,
  );
type AnyLocationSection =
  | ILocationSeatedSectionDto
  | ILocationStandingSectionDto
  | ILocationSeatedSectionWithSeatsDto;
const validateSectionWithinGridDefinition = <T extends AnyLocationSection>(
  section: T,
  gridDefinition: ILocationGridDefinition,
): T => {
  const sectionGridCells = section.gridCells;
  const newGridCells = validateGridCellsAgainstGridDefinition(
    sectionGridCells,
    gridDefinition,
  );
  return { ...section, gridCells: newGridCells };
};

export const LocationSubdivisionGridDimensionsChange = {
  SUBDIVISION: "subdivision",
  SEATED_SECTION: "seated_section",
} as const;
// type LocationSubdivisionGridDimensionsChangeType =
//   (typeof LocationSubdivisionGridDimensionsChange)[keyof typeof LocationSubdivisionGridDimensionsChange];

type LocationSubdivisionGridDimensionsChangeArgs =
  | {
      type: typeof LocationSubdivisionGridDimensionsChange.SUBDIVISION;
      setCreatedSubdivisions: setCreatedSubdivisions;
      curCreatedSubdivisionIndex: number | null;
    }
  | {
      type: typeof LocationSubdivisionGridDimensionsChange.SEATED_SECTION;
      handleUpdateSection: handleUpdateSectionFn;
      curSelectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null;
      curCreatedSubdivisionIndex: number | null;
    };
export type LocationSubdivisionOrSeatedSectionGridDimensionsChangeFn = (
  getNewVal: (curVal: ILocationGridDefinition) => ILocationGridDefinition,
) => void;
export const subdivisionOrSeatedSectionGridDimensionsChangeFnGenerator: (
  args: LocationSubdivisionGridDimensionsChangeArgs,
) => LocationSubdivisionOrSeatedSectionGridDimensionsChangeFn =
  (args) => (getNewVal) => {
    if (args.type === LocationSubdivisionGridDimensionsChange.SUBDIVISION) {
      args.setCreatedSubdivisions(
        produce((draft) => {
          const curSubdivision = draft[args.curCreatedSubdivisionIndex!];
          const newGridDefinition = getNewVal(curSubdivision.gridDefinition);
          const validatedGridDefinition =
            validateGridDefinitionDto(newGridDefinition);
          if (validatedGridDefinition === null) {
            toast.error("Please enter a valid number for grid dimension.");
            return;
          }
          curSubdivision.gridDefinition = validatedGridDefinition;
          curSubdivision.seatedSections = curSubdivision.seatedSections.map(
            (seatedSection) =>
              validateSectionWithinGridDefinition(
                seatedSection,
                validatedGridDefinition,
              ),
          );
          curSubdivision.standingSections = curSubdivision.standingSections.map(
            (standingSection) =>
              validateSectionWithinGridDefinition(
                standingSection,
                validatedGridDefinition,
              ),
          );
        }),
      );
    } else if (
      args.type === LocationSubdivisionGridDimensionsChange.SEATED_SECTION
    ) {
      if (
        !args.curSelectedSectionEntry ||
        args.curSelectedSectionEntry.type !==
          LocationSubdivisionSectionsType.SEATED
      )
        return;
      const newGridDefinition = getNewVal(
        (
          args.curSelectedSectionEntry!
            .section as ILocationSeatedSectionWithSeatsDto
        ).gridDefinition,
      );
      const validatedGridDefinition =
        validateGridDefinitionDto(newGridDefinition);
      if (validatedGridDefinition === null) {
        toast.error("Please enter a valid number for grid dimension.");
        return;
      }
      const seats = (
        args.curSelectedSectionEntry
          .section as ILocationSeatedSectionWithSeatsDto
      ).seats;
      const validSeatsGridCells = validateGridCellsAgainstGridDefinition(
        seats.map<ILocationGridCell>((seat) => ({
          x: seat.coordinateX,
          y: seat.coordinateY,
        })),
        validatedGridDefinition,
      );
      const validSeatGridCellIdentificatorsSet = new Set<string>(
        validSeatsGridCells.map((cell) => `${cell.x},${cell.y}`),
      );
      const validSeats = seats.filter((seat) =>
        validSeatGridCellIdentificatorsSet.has(
          `${seat.coordinateX},${seat.coordinateY}`,
        ),
      );

      args.handleUpdateSection(
        "gridDefinition",
        validatedGridDefinition,
        args.curSelectedSectionEntry,
        args.curCreatedSubdivisionIndex,
      );
      args.handleUpdateSection(
        "seats",
        validSeats,
        args.curSelectedSectionEntry,
        args.curCreatedSubdivisionIndex,
      );
    }
  };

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
  seatedSectionRenderMode: SeatedSectionRenderMode | undefined,
  selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null,
) {
  return (
    (activeSectionEntry?.type === "seated" &&
      highlightedGridCellEntry &&
      seatedSectionRenderMode === SeatedSectionRenderMode.SEATS &&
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

const generateSeatNumbersForSeats = (
  seats: ILocationSeatDto[],
): Map<string, string> => {
  const seatsGridCells = seats
    .filter(
      (seat) =>
        seat.hasCustomName === false || seat.hasCustomName === undefined,
    )
    .map<ILocationGridCell>((seat) => ({
      x: seat.coordinateX,
      y: seat.coordinateY,
    }));
  return generateSeatNumbers(seatsGridCells);
};
// const updateSeatsWithGeneratedSeatNumbers = (
//   seats: ILocationSeatDto[],
// ): ILocationSeatDto[] => {
//   const seatNumbers = generateSeatNumbersForSeats(seats);
//   return seats.map((seat) => {
//     const seatNumber = seatNumbers.get(
//       `${seat.coordinateX},${seat.coordinateY}`,
//     );
//     return seatNumber ? { ...seat, seatNumber } : seat;
//   });
// };
export const getGridCellsOrSeatsUponChangeCommit: ({
  anchor,
  changeCommitCells,
  currentGridCells,
  selectedSectionEntry,
  currentSubdivision,
  beforeOperationState,
  setBeforeOperationState,
  seatedSectionRenderMode,
  getOnlyNewlyAddedCells,
  isContinuousDrag,
}: {
  selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null;
  seatedSectionRenderMode: SeatedSectionRenderMode | undefined;
  currentSubdivision: ILocationSectionSubdivisionCreateDto;
  currentGridCells: ILocationGridCell[];
  anchor: ILocationGridCell | null;
  changeCommitCells: ILocationGridCell[];
  setBeforeOperationState?: React.Dispatch<
    React.SetStateAction<BeforeOperationState | null>
  >;
  beforeOperationState?: BeforeOperationState | null;
  getOnlyNewlyAddedCells?: boolean;
  isContinuousDrag?: boolean;
}) => {
  data: ILocationSeatDto[] | ILocationGridCell[];
  isHandlingSeats: boolean;
} = ({
  selectedSectionEntry,
  currentSubdivision,
  currentGridCells,
  anchor,
  changeCommitCells,
  beforeOperationState,
  setBeforeOperationState,
  seatedSectionRenderMode,
  getOnlyNewlyAddedCells = false,
  isContinuousDrag = false,
}) => {
  const isHandlingSeats =
    selectedSectionEntry?.type === LocationSubdivisionSectionsType.SEATED &&
    seatedSectionRenderMode === SeatedSectionRenderMode.SEATS;
  const currentSeats = isHandlingSeats
    ? ((selectedSectionEntry.section as ILocationSeatedSectionWithSeatsDto)
        .seats ?? [])
    : [];
  const currentSeatsGridCells = currentSeats.map((seat) => ({
    x: seat.coordinateX,
    y: seat.coordinateY,
  }));
  const getCurrentGridCells = () =>
    isHandlingSeats ? currentSeatsGridCells : currentGridCells;
  // In case we only want to get the newly added cells (currently only during the preview process upon hovering the mouse with
  // specific drawing mode), then we set the cells to be checked to only the newly added cells, then we will filter them
  // against the current grid cells and the other sections' grid cells to get only the valid ones.
  let newGridCells = getOnlyNewlyAddedCells
    ? [...changeCommitCells]
    : isHandlingSeats
      ? [...currentSeatsGridCells]
      : [...currentGridCells];
  if (!isContinuousDrag) {
    setBeforeOperationState?.(
      isHandlingSeats
        ? {
            field: "seats",
            data: [...currentSeats],
          }
        : {
            field: "grid",
            data: [...currentGridCells],
          },
    );
  }

  let baseCellsForErasing = getCurrentGridCells();
  // In case of continuous drag, we want to use the beforeOperationState to get the base cells for erasing, as the current grid cells
  // might have changed during the drag.
  if (isContinuousDrag && beforeOperationState) {
    baseCellsForErasing = isHandlingSeats
      ? (beforeOperationState.data as ILocationSeatDto[]).map((seat) => ({
          x: seat.coordinateX,
          y: seat.coordinateY,
        }))
      : (beforeOperationState.data as ILocationGridCell[]);
  }
  const isErasing =
    anchor &&
    baseCellsForErasing.some((c) => c.x === anchor.x && c.y === anchor.y);

  const updateCells = (cell: ILocationGridCell) => {
    const isAlreadyOurs = getCurrentGridCells().some(
      (curCell) => curCell.x === cell.x && curCell.y === cell.y,
    );
    if (isErasing && isAlreadyOurs) {
      newGridCells = newGridCells.filter(
        (curCell) => !(curCell.x === cell.x && curCell.y === cell.y),
      );
    } else if (!isErasing && !isAlreadyOurs) {
      // As it was explained above, if we only want to get the newly added cells, then we don't add the current grid cells
      // to the newGridCells array. Instead we only rely on the filtering.
      if (!getOnlyNewlyAddedCells) newGridCells = [...newGridCells, cell];
    }
  };

  // In case of handling seats, we don't need to check for overlapping with other sections,
  // as the seats are only relevant to the current seated section.
  if (isHandlingSeats) {
    changeCommitCells.forEach((cell) => updateCells(cell));
    const seatNumbersMap = generateSeatNumbers(newGridCells);

    return {
      isHandlingSeats: true,
      data: newGridCells.map<ILocationSeatDto>((c) => {
        const existingSeat = (
          selectedSectionEntry?.section as ILocationSeatedSectionWithSeatsDto
        ).seats.find((s) => s.coordinateX === c.x && s.coordinateY === c.y);
        return {
          coordinateX: c.x,
          coordinateY: c.y,
          seatNumber: existingSeat?.hasCustomName
            ? existingSeat.seatNumber
            : (seatNumbersMap.get(`${c.x},${c.y}`) ?? ""),
          id: "",
          hasCustomName: existingSeat?.hasCustomName ?? false,
        };
      }),
    };
  }

  filterGridCellsNotToOverlapWithSections(
    changeCommitCells,
    currentSubdivision,
    selectedSectionEntry,
  ).forEach((cell) => {
    updateCells(cell);
  });
  return {
    isHandlingSeats: false,
    data: newGridCells,
  };
};

export const handleSaveCustomSeatNumberGenerator =
  ({
    seatBeingEdited,
    selectedSectionEntry,
    handleUpdateSection,
    setSeatBeingEdited,
    curCreatedSubdivisionIndex,
  }: {
    seatBeingEdited: ILocationSeatDto | null;
    selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null;
    handleUpdateSection: handleUpdateSectionFn;
    setSeatBeingEdited: SetSeatBeingEdited;
    curCreatedSubdivisionIndex: number | null;
  }) =>
  (newSeatNumber: string) => {
    const section = selectedSectionEntry?.section;
    if (!seatBeingEdited || !section) return;

    const currentSeats =
      (section as ILocationSeatedSectionWithSeatsDto).seats ?? [];
    // Here we generate the seat numbers for the seats excluding the one being edited, to ensure that the new seat number doesn't conflict with existing ones.
    // Besides that there is of course logic for excluding other seats that have custom names, as they are not to be changed.
    const seatsWithoutEditedSeatGenerateNumbers = generateSeatNumbersForSeats(
      currentSeats.filter((seat) => seat !== seatBeingEdited),
    );
    const newSeatsList = currentSeats.map((seat) =>
      seat === seatBeingEdited
        ? { ...seatBeingEdited, seatNumber: newSeatNumber, hasCustomName: true }
        : {
            ...seat,
            seatNumber:
              seatsWithoutEditedSeatGenerateNumbers.get(
                `${seat.coordinateX},${seat.coordinateY}`,
              ) ?? seat.seatNumber,
          },
    );
    handleUpdateSection(
      "seats",
      newSeatsList,
      selectedSectionEntry,
      curCreatedSubdivisionIndex,
    );
    setSeatBeingEdited(null);
    toast.success("Seat number updated successfully.");
  };

export const handleRemoveCustomSeatNumberGenerator =
  ({
    seatBeingEdited,
    selectedSectionEntry,
    handleUpdateSection,
    setSeatBeingEdited,
    curCreatedSubdivisionIndex,
  }: {
    seatBeingEdited: ILocationSeatDto | null;
    selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null;
    handleUpdateSection: handleUpdateSectionFn;
    setSeatBeingEdited: SetSeatBeingEdited;
    curCreatedSubdivisionIndex: number | null;
  }) =>
  () => {
    const section = selectedSectionEntry?.section;
    if (!seatBeingEdited || !section) return;

    const currentSeats =
      (section as ILocationSeatedSectionWithSeatsDto).seats ?? [];
    let newSeats = currentSeats.map((seat) =>
      seat === seatBeingEdited
        ? { ...seatBeingEdited, hasCustomName: false }
        : seat,
    );
    const foundRelatedSeat = currentSeats.find(
      (seat) => seat === seatBeingEdited,
    );
    if (!foundRelatedSeat) return;
    const seatsWithoutEditedSeatGenerateNumbers =
      generateSeatNumbersForSeats(newSeats);
    newSeats = newSeats.map((seat) => ({
      ...seat,
      seatNumber:
        seatsWithoutEditedSeatGenerateNumbers.get(
          `${seat.coordinateX},${seat.coordinateY}`,
        ) ?? seat.seatNumber,
    }));
    handleUpdateSection(
      "seats",
      newSeats,
      selectedSectionEntry,
      curCreatedSubdivisionIndex,
    );
    setSeatBeingEdited(null);
    toast.success("Seat number updated successfully.");
  };

export const createdSubdivisionToCreateLocationSectionSubdivisionRequest = (
  subdivision: ILocationSectionSubdivisionCreateDto,
  locationId: string,
): CreateLocationSectionSubdivisionRequest => ({
  name: subdivision.name,
  gridDefinition: subdivision.gridDefinition,
  seatedSectionRequests: subdivision.seatedSections.map((section) => ({
    gridCells: section.gridCells,
    gridDefinition: section.gridDefinition,
    name: section.name,
    color: section.color,
    seatRequests: section.seats.map<CreateSeatRequest>((seat) => ({
      coordinateX: seat.coordinateX,
      coordinateY: seat.coordinateY,
      seatNumber: seat.seatNumber,
      seatedSectionId: BigInt(section.id),
    })),
    locationSectionSubdivisionId: BigInt(subdivision.id),
  })),
  standingSectionRequests: subdivision.standingSections.map((section) => ({
    ...section,
    locationSectionSubdivisionId: BigInt(subdivision.id),
  })),
  locationId,
});
