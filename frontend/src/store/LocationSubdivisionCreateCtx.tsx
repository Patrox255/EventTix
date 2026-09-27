/* eslint-disable react-refresh/only-export-components */
import useManageDebouncedAndSavedVal, {
  genDeserializeObjectStable,
  serializeObjectStable,
} from "@/hooks/useManageDebouncedAndSavedVal";
import {
  LocationSectionSubdivisionCreateDtoSchema,
  type ILocationGridCell,
  type ILocationGridDefinition,
  type ILocationSeatedSectionWithSeatsDto,
  type ILocationSectionSubdivisionCreateDto,
  type ILocationStandingSectionDto,
} from "@/lib/zodValidationSchemas";
import { createContext, useState } from "react";
import z from "zod";
import { LocationSubdivisionSectionsType } from "./LocationSubdivisionSectionsInfoCtx";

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

export const LocationSectionCellsDrawingMode = {
  MANUAL: "manual",
  LINE: "line",
  RADIUS: "radius",
};
export const LocationSectionCellsDrawingModeArray = Object.values(
  LocationSectionCellsDrawingMode,
);
export type LocationSectionCellsDrawingMode =
  (typeof LocationSectionCellsDrawingMode)[keyof typeof LocationSectionCellsDrawingMode];

export const SeatedSectionRenderMode = {
  SEATS: "seats",
  GRID: "grid",
};
export const seatedSectionRenderModeArray = Object.values(
  SeatedSectionRenderMode,
);
export type SeatedSectionRenderMode =
  (typeof SeatedSectionRenderMode)[keyof typeof SeatedSectionRenderMode];

export interface ILocationSubdivisionCreateCtx extends ILocationSubdivisionCreateCtxPropsPart {
  createdSubdivisions: createdSubdivisions;
  setCreatedSubdivisions: setCreatedSubdivisions;
  curCreatedSubdivisionIndex: number | null;
  setCurCreatedSubdivisionIndex: React.Dispatch<
    React.SetStateAction<number | null>
  >;
  dialogInformation: ILocationSubdivisionCreateCtxDialogInformation;
  setDialogInformation: React.Dispatch<
    React.SetStateAction<ILocationSubdivisionCreateCtxDialogInformation>
  >;
  locationCellsDrawingMode: LocationSectionCellsDrawingMode;
  setLocationCellsDrawingMode: React.Dispatch<
    React.SetStateAction<LocationSectionCellsDrawingMode>
  >;
  seatedSectionRenderMode?: SeatedSectionRenderMode;
  setSeatedSectionRenderMode: React.Dispatch<
    React.SetStateAction<SeatedSectionRenderMode | undefined>
  >;
  beforeOperationGridCells: ILocationGridCell[] | null;
  setBeforeOperationGridCells: React.Dispatch<
    React.SetStateAction<ILocationGridCell[] | null>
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
    dialogInformation: null,
    setDialogInformation: () => {},
    locationCellsDrawingMode: LocationSectionCellsDrawingMode.MANUAL,
    setLocationCellsDrawingMode: () => {},
    seatedSectionRenderMode: undefined,
    setSeatedSectionRenderMode: () => {},
    beforeOperationGridCells: null,
    setBeforeOperationGridCells: () => {},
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
  const [curCreatedSubdivisionIndex, setCurCreatedSubdivisionIndex] = useState<
    number | null
  >(null);
  const [dialogInformation, setDialogInformation] =
    useState<ILocationSubdivisionCreateCtxDialogInformation>(null);
  const [locationCellsDrawingMode, setLocationCellsDrawingMode] =
    useState<LocationSectionCellsDrawingMode>(
      LocationSectionCellsDrawingMode.MANUAL,
    );
  const [seatedSectionRenderMode, setSeatedSectionRenderMode] = useState<
    SeatedSectionRenderMode | undefined
  >(undefined);
  const [beforeOperationGridCells, setBeforeOperationGridCells] = useState<
    ILocationGridCell[] | null
  >(null);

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
        dialogInformation,
        setDialogInformation,
        locationCellsDrawingMode,
        setLocationCellsDrawingMode,
        seatedSectionRenderMode,
        setSeatedSectionRenderMode,
        beforeOperationGridCells,
        setBeforeOperationGridCells,
        ...props,
      }}
    >
      {children}
    </LocationSubdivisionCreateCtx.Provider>
  );
}
