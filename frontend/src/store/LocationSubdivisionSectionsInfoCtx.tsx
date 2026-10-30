/* eslint-disable react-refresh/only-export-components */
import type { ILocationsListSubdivisionInfo } from "@/lib/http";
import {
  type ILocationSeatDto,
  type ILocationSeatedSectionDto,
  type ILocationSeatedSectionWithSeatsDto,
  type ILocationSectionBase,
  type ILocationSectionSubdivisionCreateDto,
  type ILocationStandingSectionDto,
} from "@/lib/zodValidationSchemas";
import { createContext, useState, type ReactNode } from "react";

export const LocationSubdivisionSectionsType = {
  STANDING: "standing",
  SEATED: "seated",
} as const;

export type LocationSubdivisionSectionsType =
  (typeof LocationSubdivisionSectionsType)[keyof typeof LocationSubdivisionSectionsType];

export type RenderSectionTooltipExtra = (
  entry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry,
) => ReactNode;

export type LocationSubdivisionSectionsInfoCtxGridCellEntry = {
  x: number;
  y: number;
};

export interface ILocationSubdivisionSectionsInfoCtxSubdivisionEntryData {
  id: string;
  name: string;
}

export type OnSeatClick = (
  seat: ILocationSeatDto,
  section: ILocationSeatedSectionDto | ILocationSeatedSectionWithSeatsDto,
) => void;
export type OnStandingSectionClick = (
  section: ILocationStandingSectionDto,
) => void;

interface ILocationSubdivisionSectionsInfoCtxPropsPart {
  seatedSections: (
    | ILocationSeatedSectionDto
    | ILocationSeatedSectionWithSeatsDto
  )[];
  standingSections: ILocationStandingSectionDto[];
  subdivisionEntryData: ILocationSubdivisionSectionsInfoCtxSubdivisionEntryData | null;
  curLocationSubdivisionsInfo: ILocationsListSubdivisionInfo[];
  renderSectionTooltipExtra?: RenderSectionTooltipExtra;
  onSeatClick?: OnSeatClick;
  onStandingSectionClick?: OnStandingSectionClick;
}

export interface ILocationSubdivisionSectionsInfoCtxActiveSectionEntry {
  type: LocationSubdivisionSectionsType;
  section:
    | ILocationSeatedSectionDto
    | ILocationStandingSectionDto
    | ILocationSeatedSectionWithSeatsDto;
}
export type ILocationSubdivisionSectionsInfoCtxSetSelectedSectionEntry =
  React.Dispatch<
    React.SetStateAction<ILocationSubdivisionSectionsInfoCtxActiveSectionEntryWithCreateInfo | null>
  >;

export interface ILocationSubdivisionSectionsInfoCtxActiveSectionEntryWithCreateInfo extends ILocationSubdivisionSectionsInfoCtxActiveSectionEntry {
  isEditable: boolean;
}

export interface ILocationSubdivisionSectionsInfoCtx extends ILocationSubdivisionSectionsInfoCtxPropsPart {
  highlightedGridCellEntry: LocationSubdivisionSectionsInfoCtxGridCellEntry | null;
  setHighlightedGridCellEntry: (
    sectionEntry: LocationSubdivisionSectionsInfoCtxGridCellEntry | null,
  ) => void;
  mousePos: { x: number; y: number } | null;
  setMousePos: (pos: { x: number; y: number } | null) => void;
  selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntryWithCreateInfo | null;
  setSelectedSectionEntry: ILocationSubdivisionSectionsInfoCtxSetSelectedSectionEntry;
  activeSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null;
  setActiveSectionEntry: React.Dispatch<
    React.SetStateAction<ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null>
  >;
  curSeatedSectionSeatsData: ILocationSeatDto[] | null;
  setCurSeatedSectionSeatsData: React.Dispatch<
    React.SetStateAction<ILocationSeatDto[] | null>
  >;
}

export const LocationSubdivisionSectionsInfoCtx =
  createContext<ILocationSubdivisionSectionsInfoCtx>({
    highlightedGridCellEntry: null,
    setHighlightedGridCellEntry: () => {},
    seatedSections: [],
    standingSections: [],
    mousePos: null,
    setMousePos: () => {},
    selectedSectionEntry: null,
    setSelectedSectionEntry: () => {},
    activeSectionEntry: null,
    setActiveSectionEntry: () => {},
    subdivisionEntryData: null,
    curSeatedSectionSeatsData: null,
    setCurSeatedSectionSeatsData: () => {},
    curLocationSubdivisionsInfo: [],
  });

export const isOccupiedBySections = (
  cellToCheck: LocationSubdivisionSectionsInfoCtxGridCellEntry,
  sections: ILocationSectionBase[],
  sectionsType: LocationSubdivisionSectionsType,
  selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null,
) =>
  sections.some(
    (section) =>
      section.gridCells.some(
        (cell) => cell.x === cellToCheck.x && cell.y === cellToCheck.y,
      ) &&
      (section.id !== selectedSectionEntry?.section.id ||
        sectionsType !== selectedSectionEntry?.type),
  );

export const filterGridCellsNotToOverlapWithSections = (
  gridCells: LocationSubdivisionSectionsInfoCtxGridCellEntry[],
  currentSubdivision: ILocationSectionSubdivisionCreateDto,
  selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null,
) => {
  return gridCells.filter((cell) => {
    const isOccupiedByOtherSections =
      isOccupiedBySections(
        cell,
        currentSubdivision.seatedSections,
        LocationSubdivisionSectionsType.SEATED,
        selectedSectionEntry,
      ) ||
      isOccupiedBySections(
        cell,
        currentSubdivision.standingSections,
        LocationSubdivisionSectionsType.STANDING,
        selectedSectionEntry,
      );
    if (isOccupiedByOtherSections) return false;
    return true;
  });
};

export default function LocationSubdivisionSectionsInfoCtxProvider({
  children,
  ...props
}: {
  children?: ReactNode;
} & ILocationSubdivisionSectionsInfoCtxPropsPart) {
  const [highlightedGridCellEntry, setHighlightedGridCellEntry] =
    useState<LocationSubdivisionSectionsInfoCtxGridCellEntry | null>(null);
  const [mousePos, setMousePos] = useState<{ x: number; y: number } | null>(
    null,
  );
  const [selectedSectionEntry, setSelectedSectionEntry] =
    useState<ILocationSubdivisionSectionsInfoCtxActiveSectionEntryWithCreateInfo | null>(
      null,
    );
  const [activeSectionEntry, setActiveSectionEntry] =
    useState<ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null>(
      null,
    );
  const [curSeatedSectionSeatsData, setCurSeatedSectionSeatsData] = useState<
    ILocationSeatDto[] | null
  >(null);

  return (
    <LocationSubdivisionSectionsInfoCtx.Provider
      value={{
        highlightedGridCellEntry,
        setHighlightedGridCellEntry,
        mousePos,
        setMousePos,
        selectedSectionEntry,
        setSelectedSectionEntry,
        activeSectionEntry,
        setActiveSectionEntry,
        curSeatedSectionSeatsData,
        setCurSeatedSectionSeatsData,
        ...props,
      }}
    >
      {children}
    </LocationSubdivisionSectionsInfoCtx.Provider>
  );
}
