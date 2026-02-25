/* eslint-disable react-refresh/only-export-components */
import type { ILocationsListSubdivisionInfo } from "@/lib/http";
import type {
  ILocationSeatDto,
  ILocationSeatedSectionDto,
  ILocationSeatedSectionWithSeatsDto,
  ILocationStandingSectionDto,
} from "@/lib/zodValidationSchemas";
import { createContext, useState, type ReactNode } from "react";

export type LocationSubdivisionSectionsType = "standing" | "seated";

export type LocationSubdivisionSectionsInfoCtxGridCellEntry = {
  x: number;
  y: number;
};

export interface ILocationSubdivisionSectionsInfoCtxSubdivisionEntryData {
  id: string;
  name: string;
}

interface ILocationSubdivisionSectionsInfoCtxPropsPart {
  seatedSections: (
    | ILocationSeatedSectionDto
    | ILocationSeatedSectionWithSeatsDto
  )[];
  standingSections: ILocationStandingSectionDto[];
  subdivisionEntryData: ILocationSubdivisionSectionsInfoCtxSubdivisionEntryData | null;
  curLocationSubdivisionsInfo: ILocationsListSubdivisionInfo[];
}

export interface ILocationSubdivisionSectionsInfoCtxActiveSectionEntry {
  type: LocationSubdivisionSectionsType;
  section:
    | ILocationSeatedSectionDto
    | ILocationStandingSectionDto
    | ILocationSeatedSectionWithSeatsDto;
}

interface ILocationSubdivisionSectionsInfoCtxActiveSectionEntryWithCreateInfo extends ILocationSubdivisionSectionsInfoCtxActiveSectionEntry {
  createdByUser: boolean;
}

export interface ILocationSubdivisionSectionsInfoCtx extends ILocationSubdivisionSectionsInfoCtxPropsPart {
  highlightedGridCellEntry: LocationSubdivisionSectionsInfoCtxGridCellEntry | null;
  setHighlightedGridCellEntry: (
    sectionEntry: LocationSubdivisionSectionsInfoCtxGridCellEntry | null,
  ) => void;
  mousePos: { x: number; y: number } | null;
  setMousePos: (pos: { x: number; y: number } | null) => void;
  selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntryWithCreateInfo | null;
  setSelectedSectionEntry: (
    entry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntryWithCreateInfo | null,
  ) => void;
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
