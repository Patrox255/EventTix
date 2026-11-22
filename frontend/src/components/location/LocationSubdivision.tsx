import {
  client,
  createLocationSectionSubdivision,
  getLocationSectionSubdivisionById,
  getSeatedSectionSeatsDataById,
  type ILocationDto,
  type ILocationsListSubdivisionInfo,
  type IQueryClientMeta,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { Card, CardContent } from "../ui/card";
import { useMutation, useQuery } from "@tanstack/react-query";
import {
  getLocationByIdQueryKey,
  getLocationSectionSubdivisionByIdQueryKey,
  getSeatedSectionSeatsDataByIdQueryKey,
} from "@/lib/queryKeys";
import {
  calculateCellSize,
  cn,
  determineNextCreatedSubdivisionName,
  extractErrorData,
  formatZodErrors,
  generateNewNumberId,
  LOCATION_SUBDIVISION_SECTIONS_DEFAULT_COLORS,
} from "@/lib/utils";
import ErrorAlert from "../generic/ErrorAlert";
import { useContext, useEffect, useMemo, useRef, useState } from "react";
import { motion } from "motion/react";
import LocationSubdivisionGridSection from "./LocationSubdivisionGridSection";
import LocationSubdivisionSectionsInfoCtxProvider, {
  LocationSubdivisionSectionsInfoCtx,
  LocationSubdivisionSectionsType,
  type OnSeatClick,
  type OnStandingSectionClick,
  type RenderSectionTooltipExtra,
} from "@/store/LocationSubdivisionSectionsInfoCtx";
import {
  HammerIcon,
  HandIcon,
  MinusIcon,
  PencilIcon,
  PlusIcon,
  SaveIcon,
  Trash2,
  Undo,
} from "lucide-react";
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectLabel,
  SelectTrigger,
  SelectValue,
} from "../ui/select";
import LocationSubdivisionGridCell from "./LocationSubdivisionGridCell";
import IconBaseBtn from "../generic/IconBaseBtn";
import LocationSubdivisionSkeleton from "./LocationSubdivisionSkeleton";
import { isEqual } from "lodash";
import LocationSubdivisionCreateCtxProvider, {
  DEFAULT_SUBDIVISION_GRID_DEFINITION,
  getLocationSectionCellsDrawingModesBasedOnCurrentData,
  LocationSubdivisionCreateCtx,
  SeatedSectionRenderMode,
  seatedSectionRenderModeArray,
} from "@/store/LocationSubdivisionCreateCtx";
import SubdivisionSelectEntry from "./LocationSubdivisionSelectEntry";
import {
  LocationSeatedSectionBaseSchema,
  LocationStandingSectionDtoSchema,
  type ILocationGridCell,
  type ILocationGridDefinition,
  type ILocationSeatDto,
  type ILocationSeatedSectionDto,
  type ILocationSeatedSectionWithSeatsDto,
  type ILocationSectionSubdivisionDto,
  type ILocationStandingSectionDto,
} from "@/lib/zodValidationSchemas";
import { produce } from "immer";
import InputLabel from "../generic/InputLabel";
import { toast } from "sonner";
import SubdivisionTooltip from "./LocationSubdivisionTooltip";
import LocationSubdivisionGridContainer from "./LocationSubdivisionGridContainer";
import LocationSubdivisionCreateDialog from "./LocationSubdivisionCreateDialog";
import { InstructionList, type Instruction } from "../generic/InstructionList";
import LocationSubdivisionIcon from "./LocationSubdivisionIcon";
import { deserializeNumberStable } from "@/hooks/useManageDebouncedAndSavedVal";
import FunctionalButton from "../generic/FunctionalButton";
import { useGridSelection } from "@/hooks/LocationSubdivision/useGridSelection";
import {
  createdSubdivisionToCreateLocationSectionSubdivisionRequest,
  generateHandleUpdateSectionFn,
  getGridCellsOrSeatsUponChangeCommit,
  getHoveredSeat,
  LocationSubdivisionGridDimensionsChange,
  subdivisionOrSeatedSectionGridDimensionsChangeFnGenerator,
} from "@/lib/locationSectionSubdivisionUtils";
import LocationSubdivisionSeatGridCell from "./LocationSubdivisionSeatGridCell";
import GridDimensionsController from "./GridDimensionsController";
import LocationSubdivisionEditSeatDialog from "./LocationSubdivisionEditSeatDialog";
import useManageSubdivisionSectionChanges from "@/hooks/LocationSubdivision/useManageSubdivisionSectionChanges";
import type { CreateLocationSectionSubdivisionRequest } from "@/generated/api/types";

const SAME_NAME_TOAST_DELAY = 3000;
const DEFAULT_CREATE_SUBDIVISION_ERROR_MESSAGE =
  "Failed to create subdivision. Check the notification for details.";

function LocationSubdivisionInner({
  subdivisionGridDefinitionDimensions,
  locationId,
  onSuccessfullyCreated,
}: {
  subdivisionGridDefinitionDimensions: ILocationGridDefinition;
  locationId: string;
  onSuccessfullyCreated: (newIdx: number) => void;
}) {
  const {
    seatedSections,
    standingSections,
    selectedSectionEntry,
    setSelectedSectionEntry,
    subdivisionEntryData,
    curSeatedSectionSeatsData,
    setCurSeatedSectionSeatsData,
    curLocationSubdivisionsInfo,
    highlightedGridCellEntry,
  } = useContext(LocationSubdivisionSectionsInfoCtx);

  const sameNameToastDelay = useRef<boolean | null>(null);

  const {
    canCreate,
    createdSubdivisions,
    curCreatedSubdivisionIndex,
    setCreatedSubdivisions,
    setCurCreatedSubdivisionIndex,
    locationCellsDrawingMode,
    setLocationCellsDrawingMode,
    seatedSectionRenderMode,
    setSeatedSectionRenderMode,
    beforeOperationState,
    setBeforeOperationState,
    seatBeingEdited,
    setSeatBeingEdited,
  } = useContext(LocationSubdivisionCreateCtx);
  const curCreatedSubdivision =
    curCreatedSubdivisionIndex !== null
      ? createdSubdivisions[curCreatedSubdivisionIndex]
      : null;

  const selectedSeatedSection =
    selectedSectionEntry &&
    selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED &&
    selectedSectionEntry.section
      ? (selectedSectionEntry.section as
          | ILocationSeatedSectionWithSeatsDto
          | ILocationSeatedSectionDto)
      : null;
  const selectedStandingSection =
    selectedSectionEntry &&
    selectedSectionEntry.type === LocationSubdivisionSectionsType.STANDING &&
    selectedSectionEntry.section
      ? (selectedSectionEntry.section as ILocationStandingSectionDto)
      : null;
  const hoveredSeat = getHoveredSeat(
    selectedSectionEntry,
    highlightedGridCellEntry,
    curSeatedSectionSeatsData,
    curCreatedSubdivisionIndex !== null,
    seatedSectionRenderMode,
    selectedSectionEntry,
  );
  const curGridDefinitionDimensions =
    selectedSectionEntry?.type === LocationSubdivisionSectionsType.SEATED &&
    seatedSectionRenderMode === SeatedSectionRenderMode.SEATS
      ? selectedSeatedSection!.gridDefinition!
      : subdivisionGridDefinitionDimensions;

  const { isLoading, error, data } = useQuery<
    ILocationSeatedSectionWithSeatsDto,
    tanstackBackendErrorType
  >({
    queryKey: getSeatedSectionSeatsDataByIdQueryKey(
      selectedSeatedSection?.id ?? "",
      subdivisionEntryData?.id ?? "",
    ),
    enabled:
      selectedSeatedSection?.id &&
      selectedSectionEntry &&
      !selectedSectionEntry.isEditable
        ? true
        : false,
    queryFn: ({ signal, queryKey }) =>
      getSeatedSectionSeatsDataById(
        queryKey[3] as string,
        queryKey[1] as string,
        signal,
      ),
  });
  const errorData = extractErrorData(error);
  useEffect(() => {
    if (isLoading) return;
    if (isEqual(curSeatedSectionSeatsData, data?.seats)) return;

    setCurSeatedSectionSeatsData(data?.seats ?? null);
  }, [
    curSeatedSectionSeatsData,
    data?.seats,
    isLoading,
    setCurSeatedSectionSeatsData,
  ]);

  const sectionValidationErrors = useMemo(() => {
    if (!selectedSectionEntry) return null;
    const schema =
      selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED
        ? LocationSeatedSectionBaseSchema
        : LocationStandingSectionDtoSchema;
    const res = schema.safeParse(selectedSectionEntry.section);
    if (res.success) return {};
    else return formatZodErrors(res.error);
  }, [selectedSectionEntry]);

  const handleUpdateSection = generateHandleUpdateSectionFn(
    setCreatedSubdivisions,
    setSelectedSectionEntry,
  );
  const createdSubdivisionGridDefinitionChangeFn =
    subdivisionOrSeatedSectionGridDimensionsChangeFnGenerator({
      type: LocationSubdivisionGridDimensionsChange.SUBDIVISION,
      curCreatedSubdivisionIndex,
      setCreatedSubdivisions,
    });
  const createdSeatedSectionGridDefinitionChangeFn =
    subdivisionOrSeatedSectionGridDimensionsChangeFnGenerator({
      type: LocationSubdivisionGridDimensionsChange.SEATED_SECTION,
      handleUpdateSection,
      curCreatedSubdivisionIndex,
      curSelectedSectionEntry: selectedSectionEntry,
    });

  const {
    previewCells,
    handleCellClick,
    handleCellHover,
    cancelSelection,
    anchor,
  } = useGridSelection(
    (cells, anchor, isContinuousDrag) => {
      if (!selectedSectionEntry || curCreatedSubdivisionIndex === null) return;

      const currentSubdivision =
        createdSubdivisions[curCreatedSubdivisionIndex];
      const currentGridCells = selectedSectionEntry.section.gridCells;
      const { data, isHandlingSeats } = getGridCellsOrSeatsUponChangeCommit({
        selectedSectionEntry,
        currentSubdivision,
        anchor,
        changeCommitCells: cells,
        currentGridCells,
        setBeforeOperationState,
        seatedSectionRenderMode,
        beforeOperationState,
        isContinuousDrag,
      });

      if (isHandlingSeats) {
        handleUpdateSection(
          "seats",
          data as ILocationSeatDto[],
          selectedSectionEntry,
          curCreatedSubdivisionIndex,
        );
      } else {
        handleUpdateSection(
          "gridCells",
          data as ILocationGridCell[],
          selectedSectionEntry,
          curCreatedSubdivisionIndex,
        );
      }
    },
    (cell) => {
      if (
        !selectedSectionEntry ||
        curCreatedSubdivisionIndex === null ||
        !selectedSeatedSection ||
        seatedSectionRenderMode !== SeatedSectionRenderMode.SEATS
      )
        return;
      const curSeats =
        (selectedSeatedSection as ILocationSeatedSectionWithSeatsDto).seats ??
        [];
      const clickedSeat = curSeats.find(
        (seat) => seat.coordinateX === cell.x && seat.coordinateY === cell.y,
      );
      if (!clickedSeat) return;
      setSeatBeingEdited(clickedSeat);
    },
    locationCellsDrawingMode,
    curGridDefinitionDimensions,
  );
  const validPreviewCells = useMemo(() => {
    if (!selectedSectionEntry || curCreatedSubdivisionIndex === null) return [];
    const currentSubdivision = createdSubdivisions[curCreatedSubdivisionIndex];
    const currentGridCells = selectedSectionEntry.section.gridCells;
    const { data, isHandlingSeats } = getGridCellsOrSeatsUponChangeCommit({
      anchor,
      changeCommitCells: previewCells,
      currentGridCells,
      currentSubdivision,
      selectedSectionEntry,
      seatedSectionRenderMode,
      getOnlyNewlyAddedCells: true,
    });
    return data.map((cell) => ({
      x: isHandlingSeats
        ? (cell as ILocationSeatDto).coordinateX
        : (cell as ILocationGridCell).x,
      y: isHandlingSeats
        ? (cell as ILocationSeatDto).coordinateY
        : (cell as ILocationGridCell).y,
    }));
  }, [
    anchor,
    createdSubdivisions,
    curCreatedSubdivisionIndex,
    previewCells,
    seatedSectionRenderMode,
    selectedSectionEntry,
  ]);
  const dynamicDrawingModeInstructions = useMemo<Instruction[]>(() => {
    if (!selectedSectionEntry) {
      return [
        {
          title: "Add section",
          description: "Click on an empty grid cell to add a new section.",
          icon: <PlusIcon className="w-4 h-4" />,
        },
        {
          title: "Select section",
          description:
            "Click on a grid cell which belongs to a section to select it and view its details.",
          icon: <HammerIcon className="w-4 h-4" />,
        },
      ];
    }

    const continuouseDragInstruction: Instruction = {
      title: "Continuous Draw",
      description:
        "Click and drag to continuously add or remove cells to the section.",
      icon: <HandIcon className="w-4 h-4" />,
    };

    if (
      selectedSectionEntry &&
      selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED &&
      seatedSectionRenderMode === SeatedSectionRenderMode.SEATS
    ) {
      return [
        {
          title: "Seat Management",
          description:
            "Click on seats to select them or use tools to generate a seating layout.",
          icon: <HammerIcon className="w-4 h-4" />,
        },
        {
          title: "Edit Seat Label",
          description:
            "Click on a seat to edit its label. You can also remove the custom label if needed.",
          icon: <PencilIcon className="w-4 h-4" />,
        },
        {
          ...continuouseDragInstruction,
          description:
            "Click and drag to continuously add or remove seats to the section.",
        },
      ];
    }

    const instructions = [];

    if (locationCellsDrawingMode === "manual") {
      instructions.push({
        title: "Manual Draw",
        description:
          "Click individual cells to add them to the section. Click an owned cell to erase it.",
        icon: <HammerIcon className="w-4 h-4" />,
      });
      instructions.push(continuouseDragInstruction);
    } else if (locationCellsDrawingMode === "line") {
      instructions.push({
        title: "Draw Line",
        description: anchor
          ? "Move the cursor to preview the line. Click again to confirm and draw."
          : "Click a starting cell to begin drawing a straight line.",
        icon: <MinusIcon className="w-4 h-4" />,
      });
    } else if (locationCellsDrawingMode === "radius") {
      instructions.push({
        title: "Draw Radius",
        description: anchor
          ? "Move the cursor to adjust the radius size. Click again to confirm and fill the circle."
          : "Click a cell to set the center point of the circle.",
        icon: <PlusIcon className="w-4 h-4" />,
      });
    }

    if (locationCellsDrawingMode !== "manual") {
      instructions.push({
        title: "Cancel Shape",
        description:
          "Press ESC or click the Cancel button to abort drawing the current shape.",
        icon: <Undo className="w-4 h-4" />,
      });
    }

    return instructions;
  }, [
    selectedSectionEntry,
    seatedSectionRenderMode,
    locationCellsDrawingMode,
    anchor,
  ]);

  const gridViewportRef = useRef<HTMLDivElement>(null);
  const [availableGridWidth, setAvailableGridWidth] = useState(0);

  useEffect(() => {
    const element = gridViewportRef.current;
    if (!element) return;

    const observer = new ResizeObserver(([entry]) => {
      setAvailableGridWidth(entry.contentRect.width);
    });

    observer.observe(element);

    return () => {
      observer.disconnect();
    };
  }, []);
  const cellSize = calculateCellSize(
    availableGridWidth,
    curGridDefinitionDimensions.x,
  );

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (selectedSectionEntry?.isEditable && anchor && e.key === "Escape") {
        cancelSelection();
      }
    };
    document.addEventListener("keydown", handleKeyDown);
    return () => {
      document.removeEventListener("keydown", handleKeyDown);
    };
  }, [anchor, cancelSelection, selectedSectionEntry?.isEditable]);

  const curSelectedSectionIdentifier = `${selectedSectionEntry?.type}-${selectedSectionEntry?.section.id}`;
  // We want to reset the beforeOperationGridCells whenever the selected section or the render mode in case of seated sections changes,
  // so that we don't accidentally use stale data when switching between sections.
  useEffect(() => {
    setBeforeOperationState(null);
  }, [
    setBeforeOperationState,
    seatedSectionRenderMode,
    curSelectedSectionIdentifier,
  ]);

  const {
    handleChangeSectionType,
    handleDeleteSection,
    handleRemoveCustomSeatNumber,
    handleRevertLastChange,
    handleSaveCustomSeatNumber,
  } = useManageSubdivisionSectionChanges({
    selectedSectionEntry,
    curCreatedSubdivisionIndex,
    setCreatedSubdivisions,
    setSelectedSectionEntry,
    beforeOperationState,
    handleUpdateSection,
    setBeforeOperationState,
    setSeatBeingEdited,
    seatBeingEdited,
  });

  const {
    isPending: isCreatingSubdivision,
    mutate: createLocationSectionSubdivisionMutate,
    error: createSubdivisionRawError,
  } = useMutation<
    void,
    tanstackBackendErrorType,
    CreateLocationSectionSubdivisionRequest
  >({
    mutationFn: createLocationSectionSubdivision,
    onSuccess: async (data, variables) => {
      toast.success("Subdivision created successfully");
      const curLocationData = client.getQueryData<ILocationDto>(
        getLocationByIdQueryKey(locationId),
      );
      console.log(`curLocationData: `, curLocationData);
      await client.invalidateQueries({
        queryKey: getLocationByIdQueryKey(locationId),
      });
      const updatedLocation = client.getQueryData<ILocationDto>(
        getLocationByIdQueryKey(locationId),
      );
      console.log(`updatedLocation: `, updatedLocation);
      setCreatedSubdivisions(
        produce((draft) => {
          const curSubdivision = draft[curCreatedSubdivisionIndex!];
          if (curSubdivision) {
            draft.splice(curCreatedSubdivisionIndex!, 1);
          }
        }),
      );
      setCurCreatedSubdivisionIndex(null);
      setSelectedSectionEntry(null);

      if (updatedLocation) {
        const newIdx = updatedLocation.subdivisionsInfo.findIndex(
          (sub) => sub.name === variables.name,
        );
        if (newIdx !== -1) {
          onSuccessfullyCreated(newIdx);
        }
      }
    },
    meta: {
      showToastError: true,
      defaultErrorMesssage: DEFAULT_CREATE_SUBDIVISION_ERROR_MESSAGE,
    } as IQueryClientMeta,
  });
  const createSubdivisionError = extractErrorData(createSubdivisionRawError);
  const createSubdivisionErrorToShow = createSubdivisionError?.error
    ? createSubdivisionError.error
    : createSubdivisionError?.errors
      ? "The provided subdivision data is invalid. Please try again and if the issue persists, contact support or create the subdivision once again."
      : null;
  if (createSubdivisionError?.errors) {
    console.error(
      "Failed to create subdivision due to validation errors:",
      createSubdivisionError.errors,
    );
  }
  const handleSaveLocationSubdivision = () => {
    if (curCreatedSubdivisionIndex === null) return;
    const curSubdivision = createdSubdivisions[curCreatedSubdivisionIndex];
    if (!curSubdivision) return;
    const createRequest =
      createdSubdivisionToCreateLocationSectionSubdivisionRequest(
        curSubdivision,
        locationId,
      );
    createLocationSectionSubdivisionMutate(createRequest);
  };

  if (!curGridDefinitionDimensions) return null;

  const selectedSectionEntrySwitchType =
    selectedSectionEntry?.type !== undefined
      ? selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED
        ? LocationSubdivisionSectionsType.STANDING
        : LocationSubdivisionSectionsType.SEATED
      : null;
  const showSeatsView =
    selectedSeatedSection &&
    seatedSectionRenderMode === SeatedSectionRenderMode.SEATS;
  const isSectionEditable = selectedSectionEntry?.isEditable ?? false;

  const content = showSeatsView ? (
    <>
      {!selectedSectionEntry?.isEditable ? (
        <>
          {isLoading && <LocationSubdivisionSkeleton />}
          {errorData && (
            <ErrorAlert
              title="Failed to load seats data for selected seated section"
              description={errorData.error}
            />
          )}
          {data &&
            data.seats.map((seat, index) => (
              <LocationSubdivisionSeatGridCell
                hoveredSeat={hoveredSeat}
                seat={seat}
                index={index}
                key={`${selectedSeatedSection.id}-seat-${seat.coordinateX}-${seat.coordinateY}`}
                selectedSeatedSection={selectedSeatedSection}
                cellSize={cellSize}
              />
            ))}
        </>
      ) : (
        <>
          {(
            selectedSectionEntry!.section as ILocationSeatedSectionWithSeatsDto
          ).seats?.map((seat, index) => (
            <LocationSubdivisionSeatGridCell
              hoveredSeat={hoveredSeat}
              seat={seat}
              index={index}
              key={`${selectedSeatedSection.id}-seat-${seat.coordinateX}-${seat.coordinateY}`}
              selectedSeatedSection={selectedSeatedSection}
              cellSize={cellSize}
            />
          ))}
        </>
      )}
    </>
  ) : (
    <>
      {seatedSections.map((section) => (
        <LocationSubdivisionGridSection
          key={`seated-section-${section.id}`}
          id={section.id}
          cells={section.gridCells}
          color={section.color}
          cellSize={cellSize}
          type="seated"
        />
      ))}
      {standingSections.map((section) => (
        <LocationSubdivisionGridSection
          key={`standing-section-${section.id}`}
          id={section.id}
          cells={section.gridCells}
          color={section.color}
          cellSize={cellSize}
          type="standing"
        />
      ))}
    </>
  );

  return (
    <>
      <Card className="w-full min-w-0">
        <CardContent className="flex min-w-0 flex-col items-stretch gap-4 xl:flex-row">
          <article className="flex w-full min-w-0 flex-col items-center gap-4 padding-8">
            {(selectedSeatedSection || selectedStandingSection) && (
              <>
                <nav className="flex justify-between w-full items-center mb-4 flex-wrap gap-4">
                  <IconBaseBtn
                    Icon={Undo}
                    size="sm"
                    variant="ghost"
                    onClick={() => {
                      setSelectedSectionEntry(null);
                      setSeatedSectionRenderMode(SeatedSectionRenderMode.GRID);
                    }}
                  />
                  <div className="flex gap-4 items-center">
                    {selectedSectionEntry?.type ===
                      LocationSubdivisionSectionsType.SEATED && (
                      <div className="flex bg-muted p-1 rounded-md gap-1 border">
                        {seatedSectionRenderModeArray.map((mode) => (
                          <FunctionalButton
                            variant={
                              seatedSectionRenderMode === mode
                                ? "default"
                                : "ghost"
                            }
                            size="sm"
                            onClick={() => setSeatedSectionRenderMode?.(mode)}
                            key={mode}
                          >
                            {mode.replace(mode[0], mode[0].toUpperCase())}
                          </FunctionalButton>
                        ))}
                      </div>
                    )}

                    {isSectionEditable && (
                      <>
                        <div className="flex bg-muted p-1 rounded-md gap-1 border">
                          {getLocationSectionCellsDrawingModesBasedOnCurrentData(
                            selectedSectionEntry,
                          ).map((mode) => (
                            <FunctionalButton
                              variant={
                                locationCellsDrawingMode === mode
                                  ? "default"
                                  : "ghost"
                              }
                              size="sm"
                              onClick={() =>
                                setLocationCellsDrawingMode?.(mode)
                              }
                              key={mode}
                            >
                              {mode.replace(mode[0], mode[0].toUpperCase())}
                            </FunctionalButton>
                          ))}
                        </div>
                        <div className="w-px bg-border mx-1 my-1" />
                        {anchor && (
                          <FunctionalButton
                            variant="ghost"
                            size="sm"
                            onClick={cancelSelection}
                          >
                            Cancel Shape
                          </FunctionalButton>
                        )}

                        <FunctionalButton
                          variant="ghost"
                          size="sm"
                          onClick={handleRevertLastChange}
                          disabled={!beforeOperationState}
                          className={
                            !beforeOperationState
                              ? "opacity-50"
                              : "text-amber-500"
                          }
                        >
                          <Undo className="w-4 h-4 mr-2" />
                          Revert
                        </FunctionalButton>
                      </>
                    )}
                  </div>

                  <header className="text-sm font-medium text-accent-foreground">
                    {selectedSeatedSection && (
                      <>Seated section: {selectedSeatedSection.name}</>
                    )}
                    {selectedStandingSection && (
                      <>Standing section: {selectedStandingSection.name}</>
                    )}
                  </header>
                </nav>
              </>
            )}
            <div
              ref={gridViewportRef}
              className="w-full min-w-0 overflow-x-auto overscroll-x-contain"
            >
              <LocationSubdivisionGridContainer
                gridDefinitionDimensions={curGridDefinitionDimensions}
                onGridCellClick={handleCellClick}
                onGridCellHover={handleCellHover}
                cellSize={cellSize}
              >
                <motion.div
                  className={`absolute top-0 left-0 z-20 [--grid-dot:#1e293b] dark:[--grid-dot:#cbd5e1]`}
                  style={{
                    backgroundImage: `radial-gradient(circle, var(--grid-dot) 1px, transparent 1px)`,
                    backgroundSize: `${cellSize}px ${cellSize}px`,
                  }}
                  animate={{
                    width: curGridDefinitionDimensions.x * cellSize,
                    height: curGridDefinitionDimensions.y * cellSize,
                  }}
                />
                {content}
                {selectedSectionEntry &&
                  (selectedSectionEntry.type ===
                    LocationSubdivisionSectionsType.SEATED ||
                    selectedSectionEntry.type ===
                      LocationSubdivisionSectionsType.STANDING) &&
                  validPreviewCells?.map((cell) => (
                    <LocationSubdivisionGridCell
                      isPreviewCell={true}
                      x={cell.x}
                      y={cell.y}
                      color={selectedSectionEntry.section.color}
                      key={`${selectedSectionEntry.section.id}-preview-${cell.x}-${cell.y}`}
                      cellSize={cellSize}
                    />
                  ))}

                <SubdivisionTooltip />
              </LocationSubdivisionGridContainer>
            </div>
            {curCreatedSubdivisionIndex !== null &&
              dynamicDrawingModeInstructions.length > 0 && (
                <InstructionList
                  instructions={dynamicDrawingModeInstructions}
                />
              )}
          </article>
          {canCreate && (
            <nav className="location-subdivision-create-menu flex flex-col h-full justify-start items-center">
              <FunctionalButton
                variant={"default"}
                onClick={() => {
                  setCreatedSubdivisions((prev) => [
                    ...prev,
                    {
                      name: determineNextCreatedSubdivisionName([
                        ...prev.map((sub) => sub.name),
                        ...curLocationSubdivisionsInfo.map((sub) => sub.name),
                      ]),
                      active: true,
                      gridDefinition: DEFAULT_SUBDIVISION_GRID_DEFINITION,
                      maxCapacity: 0,
                      seatedSections: [],
                      standingSections: [],
                      id: generateNewNumberId(createdSubdivisions),
                    },
                  ]);
                  setCurCreatedSubdivisionIndex(createdSubdivisions.length);
                }}
                className="mb-6"
              >
                Create a new subdivision
              </FunctionalButton>
              {curCreatedSubdivision && !selectedSectionEntry && (
                <article className="location-subdivision-control-menu flex flex-col justify-center items-center gap-4">
                  <InputLabel
                    val={curCreatedSubdivision.name}
                    htmlFor="new-subdivision-name"
                    visibleLabel="Subdivision name"
                    onChange={(newVal) => {
                      setCreatedSubdivisions(
                        produce((draft) => {
                          const curSubdivision =
                            draft[curCreatedSubdivisionIndex!];
                          const sameNameCreatedSubdivision = draft.find(
                            (sub) =>
                              sub.name === newVal &&
                              sub.id !== curSubdivision.id,
                          );
                          const sameNameExistingSubdivision =
                            curLocationSubdivisionsInfo.find(
                              (sub) => sub.name === newVal,
                            );

                          if (
                            !sameNameCreatedSubdivision &&
                            !sameNameExistingSubdivision
                          ) {
                            curSubdivision.name = newVal;
                          }

                          if (sameNameToastDelay.current) return;

                          if (sameNameCreatedSubdivision) {
                            toast.error(
                              `Subdivision with name "${newVal}" already exists among created subdivisions. Please choose a different name.`,
                              { duration: SAME_NAME_TOAST_DELAY },
                            );
                          }
                          if (sameNameExistingSubdivision) {
                            toast.error(
                              `Subdivision with name "${newVal}" already exists among existing subdivisions. Please choose a different name.`,
                              { duration: SAME_NAME_TOAST_DELAY },
                            );
                          }
                          sameNameToastDelay.current = true;
                          setTimeout(
                            () => (sameNameToastDelay.current = false),
                            SAME_NAME_TOAST_DELAY,
                          );

                          return draft;
                        }),
                      );
                    }}
                  />
                  <GridDimensionsController
                    curGridDefinition={curGridDefinitionDimensions}
                    onChange={createdSubdivisionGridDefinitionChangeFn}
                  />
                  <div className="w-full h-px bg-border my-2" />
                  <FunctionalButton
                    variant="default"
                    className="w-full"
                    disabled={isCreatingSubdivision}
                    onClick={handleSaveLocationSubdivision}
                    showLoadingStatusInstead={isCreatingSubdivision}
                  >
                    <div className="flex justify-center items-center gap-2">
                      <SaveIcon className="w-4 h-4 mr-2" />
                      Save & publish subdivision
                    </div>
                  </FunctionalButton>
                  {createSubdivisionErrorToShow !== null && (
                    <ErrorAlert
                      title="Error creating subdivision"
                      description={createSubdivisionErrorToShow}
                    />
                  )}
                </article>
              )}
              {curCreatedSubdivision && selectedSectionEntry && (
                <>
                  <article className="location-subdivision-section-edit-menu flex flex-col justify-start items-start gap-6 w-full p-4 border rounded-lg bg-card">
                    <header className="flex justify-between items-center w-full gap-4">
                      <h3 className="font-semibold text-primary capitalize">
                        {selectedSectionEntry.type} section
                      </h3>
                      <FunctionalButton
                        onClick={() => {
                          setSelectedSectionEntry(null);
                          handleChangeSectionType();
                        }}
                      >
                        Change type to{" "}
                        {selectedSectionEntrySwitchType?.replace(
                          selectedSectionEntrySwitchType[0],
                          selectedSectionEntrySwitchType[0].toUpperCase(),
                        )}{" "}
                        <LocationSubdivisionIcon
                          type={selectedSectionEntrySwitchType!}
                          bgOn={true}
                        />
                      </FunctionalButton>
                      <FunctionalButton
                        variant="destructive"
                        size="icon"
                        onClick={handleDeleteSection}
                      >
                        <Trash2 className="w-4 h-4" />
                      </FunctionalButton>
                    </header>

                    <div className="w-full space-y-4">
                      <InputLabel
                        htmlFor="edit-section-name"
                        visibleLabel="Section Name"
                        val={selectedSectionEntry.section.name}
                        onChange={(newVal) =>
                          handleUpdateSection(
                            "name",
                            newVal,
                            selectedSectionEntry,
                            curCreatedSubdivisionIndex,
                          )
                        }
                        errors={sectionValidationErrors?.["name"]}
                      />
                      <div className="flex flex-col gap-2 w-full justify-center items-center">
                        <div className="flex items-center gap-2">
                          <InputLabel
                            htmlFor="edit-section-color"
                            visibleLabel="Color Identifier"
                            val={selectedSectionEntry.section.color}
                            onChange={(newVal) =>
                              handleUpdateSection(
                                "color",
                                newVal,
                                selectedSectionEntry,
                                curCreatedSubdivisionIndex,
                              )
                            }
                            inputProps={{
                              type: "color",
                              className:
                                "h-10 w-20 p-1 cursor-pointer block bg-background",
                            }}
                            errors={sectionValidationErrors?.["color"]}
                          >
                            {" "}
                            <span className="text-sm font-mono text-muted-foreground">
                              {selectedSectionEntry.section.color}
                            </span>
                          </InputLabel>
                        </div>
                        <div className="flex flex-wrap gap-2 mt-2">
                          {LOCATION_SUBDIVISION_SECTIONS_DEFAULT_COLORS.map(
                            (color) => {
                              const isSelected =
                                selectedSectionEntry.section.color === color;

                              return (
                                <button
                                  key={color}
                                  type="button"
                                  aria-label={`Select color ${color}`}
                                  onClick={() =>
                                    handleUpdateSection(
                                      "color",
                                      color,
                                      selectedSectionEntry,
                                      curCreatedSubdivisionIndex,
                                    )
                                  }
                                  className={cn(
                                    "h-6 w-6 rounded-full border border-black/10 shadow-sm transition-all hover:scale-110",
                                    isSelected &&
                                      "ring-2 ring-primary ring-offset-2 ring-offset-background",
                                  )}
                                  style={{ backgroundColor: color }}
                                />
                              );
                            },
                          )}
                        </div>
                        {selectedSectionEntry.type ===
                          LocationSubdivisionSectionsType.STANDING && (
                          <InputLabel
                            htmlFor="edit-section-capacity"
                            visibleLabel="Max Capacity"
                            val={String(
                              (
                                selectedSectionEntry.section as ILocationStandingSectionDto
                              ).maxCapacity,
                            )}
                            onChange={(newVal) => {
                              const parsedNewVal =
                                deserializeNumberStable(newVal);
                              handleUpdateSection(
                                "maxCapacity" as keyof ILocationStandingSectionDto,
                                parsedNewVal === undefined
                                  ? newVal
                                  : parsedNewVal,
                                selectedSectionEntry,
                                curCreatedSubdivisionIndex,
                              );
                            }}
                            errors={sectionValidationErrors?.["maxCapacity"]}
                          />
                        )}
                        {showSeatsView &&
                          // When showSeatsView is true, it means that the selected section is a seated section, thereofre it has grid definition
                          // though just for the sake of Typescript I have to check for it here as well.
                          selectedSeatedSection?.gridDefinition && (
                            <GridDimensionsController
                              curGridDefinition={
                                selectedSeatedSection?.gridDefinition
                              }
                              onChange={
                                createdSeatedSectionGridDefinitionChangeFn
                              }
                              customTitle="Seated section grid dimensions"
                            />
                          )}
                      </div>
                    </div>
                  </article>
                </>
              )}
            </nav>
          )}
        </CardContent>
      </Card>
      <LocationSubdivisionEditSeatDialog
        handleSaveCustomSeatName={handleSaveCustomSeatNumber}
        seatBeingEdited={seatBeingEdited}
        setSeatBeingEdited={setSeatBeingEdited}
        handleRemoveCustomSeatName={handleRemoveCustomSeatNumber}
      />
    </>
  );
}

const PROPOSED_SUBDIVISION_ID_PREFIX = "proposed";
const EXISTING_SUBDIVISION_ID_PREFIX = "existing";

const LocationSubdivisionSelect = ({
  setSubdivisionIndexSafe,
  subdivisionIndex,
  subdivisionsInfo,
}: {
  subdivisionIndex: number;
  setSubdivisionIndexSafe: (index: string) => void;
  subdivisionsInfo: ILocationsListSubdivisionInfo[];
}) => {
  const {
    createdSubdivisions,
    setCurCreatedSubdivisionIndex,
    curCreatedSubdivisionIndex,
    canCreate,
  } = useContext(LocationSubdivisionCreateCtx);
  const { setSelectedSectionEntry } = useContext(
    LocationSubdivisionSectionsInfoCtx,
  );

  let selectValue;
  if (curCreatedSubdivisionIndex !== null) {
    selectValue = `${PROPOSED_SUBDIVISION_ID_PREFIX}-${curCreatedSubdivisionIndex}`;
  } else {
    selectValue = `${EXISTING_SUBDIVISION_ID_PREFIX}-${subdivisionIndex}`;
  }

  return (
    <Select
      value={selectValue}
      onValueChange={(value) => {
        const splitVal = value.split("-");
        const type = splitVal[0];
        const index = !isNaN(parseInt(splitVal[1]))
          ? parseInt(splitVal[1])
          : null;
        if (index === null) return;

        if (type === PROPOSED_SUBDIVISION_ID_PREFIX) {
          setCurCreatedSubdivisionIndex(index);
        } else {
          setSubdivisionIndexSafe(index + "");
          setCurCreatedSubdivisionIndex(null);
        }

        setSelectedSectionEntry(null);
      }}
    >
      <SelectTrigger className="max-w-70 w-1/2">
        <SelectValue />
      </SelectTrigger>
      <SelectContent>
        <SelectGroup>
          <SelectLabel>Approved Subdivisions</SelectLabel>
          {subdivisionsInfo.map((subdivision, index) => (
            <SubdivisionSelectEntry
              value={`${EXISTING_SUBDIVISION_ID_PREFIX}-${index}`}
              key={subdivision.id}
              name={subdivision.name}
            />
          ))}
        </SelectGroup>
        {canCreate && (
          <SelectGroup>
            <SelectLabel>Proposed Subdivisions</SelectLabel>
            {createdSubdivisions.map((subdivision, index) => (
              <SubdivisionSelectEntry
                value={`${PROPOSED_SUBDIVISION_ID_PREFIX}-${index}`}
                key={subdivision.name}
                name={subdivision.name}
              />
            ))}
          </SelectGroup>
        )}
      </SelectContent>
    </Select>
  );
};

type LocationModeProps = {
  location: ILocationDto;
  subdivision?: never;
  hideSelect?: boolean;
  renderSectionTooltipExtra?: never;
  onSeatClick?: never;
  onStandingSectionClick?: never;
};

type SubdivisionModeProps = {
  subdivision: ILocationSectionSubdivisionDto;
  location?: never;
  hideSelect?: never;
  renderSectionTooltipExtra?: RenderSectionTooltipExtra;
  onSeatClick?: OnSeatClick;
  onStandingSectionClick?: OnStandingSectionClick;
};

export type LocationSubdivisionProps = LocationModeProps | SubdivisionModeProps;

function StandaloneSubdivisionView({
  subdivision,
  renderSectionTooltipExtra,
  onSeatClick,
  onStandingSectionClick,
}: {
  subdivision: ILocationSectionSubdivisionDto;
  renderSectionTooltipExtra?: RenderSectionTooltipExtra;
  onSeatClick?: OnSeatClick;
  onStandingSectionClick?: OnStandingSectionClick;
}) {
  const subdivisionGridDefinitionDimensions: ILocationGridDefinition = {
    x: subdivision.gridDefinition.x,
    y: subdivision.gridDefinition.y,
  };

  return (
    <LocationSubdivisionCreateCtxProvider canCreate={false}>
      <LocationSubdivisionSectionsInfoCtxProvider
        seatedSections={subdivision.seatedSections || []}
        standingSections={subdivision.standingSections || []}
        subdivisionEntryData={{
          id: String(subdivision.id),
          name: subdivision.name,
        }}
        curLocationSubdivisionsInfo={[]}
        renderSectionTooltipExtra={renderSectionTooltipExtra}
        onSeatClick={onSeatClick}
        onStandingSectionClick={onStandingSectionClick}
      >
        <LocationSubdivisionInner
          subdivisionGridDefinitionDimensions={
            subdivisionGridDefinitionDimensions
          }
          locationId=""
          onSuccessfullyCreated={() => {}}
        />
      </LocationSubdivisionSectionsInfoCtxProvider>
    </LocationSubdivisionCreateCtxProvider>
  );
}

function LocationManagedSubdivisionView({
  location,
  hideSelect = false,
}: {
  location: ILocationDto;
  hideSelect?: boolean;
}) {
  const { createdSubdivisions, curCreatedSubdivisionIndex, canCreate } =
    useContext(LocationSubdivisionCreateCtx);
  const [subdivisionIndex, setSubdivisionIndex] = useState(0);

  const setSubdivisionIndexSafe = (index: string) => {
    const indexNum = parseInt(index);
    if (
      !isNaN(indexNum) &&
      indexNum >= 0 &&
      indexNum < location.subdivisionsInfo.length
    ) {
      setSubdivisionIndex(indexNum);
    }
  };

  const currentSubdivisionInfo = location.subdivisionsInfo[subdivisionIndex];
  const targetSubdivisionId = currentSubdivisionInfo
    ? String(currentSubdivisionInfo.id)
    : "";

  const {
    data: fetchedSubdivision,
    error,
    isLoading,
  } = useQuery<ILocationSectionSubdivisionDto, tanstackBackendErrorType>({
    queryKey: getLocationSectionSubdivisionByIdQueryKey(targetSubdivisionId),
    queryFn: ({ signal }) =>
      getLocationSectionSubdivisionById(targetSubdivisionId, signal),
    enabled: !!targetSubdivisionId && curCreatedSubdivisionIndex === null,
  });

  const errorData = extractErrorData(error);

  if (isLoading) return <LocationSubdivisionSkeleton />;
  if (errorData) {
    return (
      <ErrorAlert
        title="Location subdivision loading error"
        description={
          errorData.error ||
          "An error occurred while loading subdivision details."
        }
      />
    );
  }

  const activeSubdivision =
    curCreatedSubdivisionIndex !== null
      ? createdSubdivisions[curCreatedSubdivisionIndex]
      : fetchedSubdivision;

  const seatedSections = activeSubdivision?.seatedSections || [];
  const standingSections = activeSubdivision?.standingSections || [];
  const dimensions: ILocationGridDefinition = {
    x: activeSubdivision?.gridDefinition.x || 0,
    y: activeSubdivision?.gridDefinition.y || 0,
  };

  return (
    <LocationSubdivisionSectionsInfoCtxProvider
      seatedSections={seatedSections}
      standingSections={standingSections}
      subdivisionEntryData={
        currentSubdivisionInfo
          ? {
              id: String(currentSubdivisionInfo.id),
              name: currentSubdivisionInfo.name,
            }
          : null
      }
      curLocationSubdivisionsInfo={location.subdivisionsInfo}
    >
      {!hideSelect && location.subdivisionsInfo.length > 0 && (
        <LocationSubdivisionSelect
          subdivisionIndex={subdivisionIndex}
          setSubdivisionIndexSafe={setSubdivisionIndexSafe}
          subdivisionsInfo={location.subdivisionsInfo}
        />
      )}

      <LocationSubdivisionInner
        subdivisionGridDefinitionDimensions={dimensions}
        locationId={location.id}
        onSuccessfullyCreated={(newIdx) => setSubdivisionIndex(newIdx)}
      />

      {canCreate && <LocationSubdivisionCreateDialog />}
    </LocationSubdivisionSectionsInfoCtxProvider>
  );
}

export default function LocationSubdivision(props: LocationSubdivisionProps) {
  if (props.subdivision) {
    return (
      <StandaloneSubdivisionView
        subdivision={props.subdivision}
        renderSectionTooltipExtra={props.renderSectionTooltipExtra}
        onSeatClick={props.onSeatClick}
        onStandingSectionClick={props.onStandingSectionClick}
      />
    );
  }

  return (
    <LocationManagedSubdivisionView
      location={props.location}
      hideSelect={props.hideSelect}
    />
  );
}
