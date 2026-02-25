/* eslint-disable react-refresh/only-export-components */
import useManageDebouncedAndSavedVal, {
  genDeserializeObjectStable,
  serializeObjectStable,
} from "@/hooks/useManageDebouncedAndSavedVal";
import {
  LocationSectionSubdivisionCreateDtoSchema,
  type ILocationGridDefinition,
  type ILocationSeatedSectionWithSeatsDto,
  type ILocationSectionSubdivisionCreateDto,
  type ILocationStandingSectionDto,
} from "@/lib/zodValidationSchemas";
import { createContext, useState } from "react";
import z from "zod";
import type {
  ILocationSubdivisionSectionsInfoCtxActiveSectionEntry,
  LocationSubdivisionSectionsType,
} from "./LocationSubdivisionSectionsInfoCtx";

export const DEFAULT_SUBDIVISION_AND_SECTIONS_CREATED_BY_USER_ID =
  "created-by-user-default-id";
export type createdSubdivisions = ILocationSectionSubdivisionCreateDto[];
export const DEFAULT_SUBDIVISION_GRID_DEFINITION: ILocationGridDefinition = {
  x: 5,
  y: 5,
};
export type setCreatedSubdivisions = React.Dispatch<
  React.SetStateAction<createdSubdivisions>
>;
export const SubdivisionCreateDialogMode = {
  CREATE_NEW_SECTION_TYPE: "create-new-section-type",
} as const;
export type SubdivisionCreateDialogMode =
  (typeof SubdivisionCreateDialogMode)[keyof typeof SubdivisionCreateDialogMode];

export type ILocationSubdivisionCreateCtxDialogInformation = {
  mode: SubdivisionCreateDialogMode;
} | null;

export type LocationSectionCurrentlyBeingEdited = {
  section: ILocationSeatedSectionWithSeatsDto | ILocationStandingSectionDto;
  type: LocationSubdivisionSectionsType;
} | null;

export interface ILocationSubdivisionCreateCtx extends ILocationSubdivisionCreateCtxPropsPart {
  createdSubdivisions: createdSubdivisions;
  setCreatedSubdivisions: setCreatedSubdivisions;
  curCreatedSubdivisionIndex: number | null;
  setCurCreatedSubdivisionIndex: React.Dispatch<
    React.SetStateAction<number | null>
  >;
  currentlyEditedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null;
  setCurrentlyEditedSectionEntry: React.Dispatch<
    React.SetStateAction<ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null>
  >;
  sectionCurrentlyBeingEdited: LocationSectionCurrentlyBeingEdited;
  setSectionCurrentlyBeingEdited: React.Dispatch<
    React.SetStateAction<LocationSectionCurrentlyBeingEdited>
  >;
  dialogInformation: ILocationSubdivisionCreateCtxDialogInformation;
  setDialogInformation: React.Dispatch<
    React.SetStateAction<ILocationSubdivisionCreateCtxDialogInformation>
  >;
}

interface ILocationSubdivisionCreateCtxPropsPart {
  canCreate?: boolean;
}

export const LocationSubdivisionCreateCtx =
  createContext<ILocationSubdivisionCreateCtx>({
    createdSubdivisions: [],
    setCreatedSubdivisions: () => {},
    curCreatedSubdivisionIndex: null,
    setCurCreatedSubdivisionIndex: () => {},
    canCreate: false,
    currentlyEditedSectionEntry: null,
    setCurrentlyEditedSectionEntry: () => {},
    sectionCurrentlyBeingEdited: null,
    setSectionCurrentlyBeingEdited: () => {},
    dialogInformation: null,
    setDialogInformation: () => {},
  });

const deserializeCreatedSubdivisionsStable = genDeserializeObjectStable(
  z.array(LocationSectionSubdivisionCreateDtoSchema),
);

export default function LocationSubdivisionCreateCtxProvider({
  children,
  ...props
}: {
  children: React.ReactNode;
} & ILocationSubdivisionCreateCtxPropsPart) {
  const [createdSubdivisions, setCreatedSubdivisions] =
    useState<createdSubdivisions>([]);
  const [createdSubdivisionsDebounced, setCreatedSubdivisionsDebounced] =
    useState<createdSubdivisions>([]);
  const [currentlyEditedSectionEntry, setCurrentlyEditedSectionEntry] =
    useState<ILocationSubdivisionSectionsInfoCtxActiveSectionEntry | null>(
      null,
    );

  const [sectionCurrentlyBeingEdited, setSectionCurrentlyBeingEdited] =
    useState<LocationSectionCurrentlyBeingEdited>(null);
  const [curCreatedSubdivisionIndex, setCurCreatedSubdivisionIndex] = useState<
    number | null
  >(null);
  const [dialogInformation, setDialogInformation] =
    useState<ILocationSubdivisionCreateCtxDialogInformation>(null);

  useManageDebouncedAndSavedVal({
    val: createdSubdivisions,
    debouncedVal: createdSubdivisionsDebounced,
    setValDebouncedStable: setCreatedSubdivisionsDebounced,
    setValStable: setCreatedSubdivisions,
    entryName: "location-edit-created-subdivisions",
    defaultValIfNotSavedAtAll: [],
    saveValInSearchParams: false,
    saveValInLocalStorage: true,
    serializeStable: serializeObjectStable,
    deserializeStable: deserializeCreatedSubdivisionsStable,
  });

  return (
    <LocationSubdivisionCreateCtx.Provider
      value={{
        createdSubdivisions,
        setCreatedSubdivisions,
        curCreatedSubdivisionIndex,
        setCurCreatedSubdivisionIndex,
        currentlyEditedSectionEntry,
        setCurrentlyEditedSectionEntry,
        dialogInformation,
        setDialogInformation,
        sectionCurrentlyBeingEdited,
        setSectionCurrentlyBeingEdited,
        ...props,
      }}
    >
      {children}
    </LocationSubdivisionCreateCtx.Provider>
  );
}
