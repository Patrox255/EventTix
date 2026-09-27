import {
  getLocationSectionSubdivisionById,
  getSeatedSectionSeatsDataById,
  type ILocationDto,
  type ILocationsListSubdivisionInfo,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { Card, CardContent } from "../ui/card";
import { useQuery } from "@tanstack/react-query";
import {
  getLocationSectionSubdivisionByIdQueryKey,
  getSeatedSectionSeatsDataByIdQueryKey,
} from "@/lib/queryKeys";
import {
  cn,
  determineNextCreatedSubdivisionName,
  extractErrorData,
  formatZodErrors,
  generateNewNumberId,
  LOCATION_SUBDIVISION_SECTIONS_DEFAULT_COLORS,
} from "@/lib/utils";
import ErrorAlert from "../ErrorAlert";
import {
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
} from "react";
import { motion } from "motion/react";
import LocationSubdivisionGridSection from "./LocationSubdivisionGridSection";
import LocationSubdivisionSectionsInfoCtxProvider, {
  filterGridCellsNotToOverlapWithSections,
  isOccupiedBySections,
  LocationSubdivisionSectionsInfoCtx,
  LocationSubdivisionSectionsType,
  type ILocationSubdivisionSectionsInfoCtxSubdivisionEntryData,
} from "@/store/LocationSubdivisionSectionsInfoCtx";
import { HammerIcon, MinusIcon, PlusIcon, Trash2, Undo } from "lucide-react";
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectLabel,
  SelectTrigger,
  SelectValue,
} from "../ui/select";
import LocationSubdivisionGridCell, {
  DEFAULT_CELL_SIZE,
} from "./LocationSubdivisionGridCell";
import IconBaseBtn from "../IconBaseBtn";
import LocationSubdivisionSkeleton from "./LocationSubdivisionSkeleton";
import { before, isEqual } from "lodash";
import {
  DEFAULT_SUBDIVISION_GRID_DEFINITION,
  LocationSectionCellsDrawingModeArray,
  LocationSubdivisionCreateCtx,
  SeatedSectionRenderMode,
  seatedSectionRenderModeArray,
  type setCreatedSubdivisions,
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
  type ILocationSectionBase,
  type ILocationSectionSubdivisionDto,
  type ILocationStandingSectionDto,
} from "@/lib/zodValidationSchemas";
import { produce } from "immer";
import InputLabel from "../InputLabel";
import { toast } from "sonner";
import { Label } from "../ui/label";
import SubdivisionTooltip from "./LocationSubdivisionTooltip";
import LocationSubdivisionGridContainer from "./LocationSubdivisionGridContainer";
import LocationSubdivisionCreateDialog, {
  DEFAULT_SEATED_SECTION_GRID_DEFINITION,
  DEFAULT_STANDING_SECTION_MAX_CAPACITY,
} from "./LocationSubdivisionCreateDialog";
import { InstructionList, type Instruction } from "../InstructionList";
import LocationSubdivisionIcon from "./LocationSubdivisionIcon";
import { deserializeNumberStable } from "@/hooks/useManageDebouncedAndSavedVal";
import FunctionalButton from "../FunctionalButton";
import {
  useGridSelection,
  type GridCell,
} from "@/hooks/LocationSubdivision/useGridSelection";
import { generateSeatNumbers, getHoveredSeat } from "@/lib/seatUtils";
import LocationSubdivisionSeatGridCell from "./LocationSubdivisionSeatGridCell";

const SAME_NAME_TOAST_DELAY = 3000;

const gridSubdivisionGridDimensionsChangeFnGenerator: (
  property: keyof ILocationGridDefinition,
  setCreatedSubdivisions: setCreatedSubdivisions,
  curCreatedSubdivisionIndex: number | null,
) => (newVal: string) => void =
  (property, setCreatedSubdivisions, curCreatedSubdivisionIndex) =>
  (newVal) => {
    const newValNumber = parseInt(newVal);
    if (isNaN(newValNumber) || newValNumber <= 0)
      return toast.error("Please enter a valid number for grid dimension.");
    setCreatedSubdivisions(
      produce((draft) => {
        const curSubdivision = draft[curCreatedSubdivisionIndex!];
        curSubdivision.gridDefinition[property] = newValNumber;
      }),
    );
  };

function LocationSubdivisionInner({
  subdivisionGridDefinitionDimensions,
}: {
  subdivisionGridDefinitionDimensions: ILocationGridDefinition;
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
    beforeOperationGridCells,
    setBeforeOperationGridCells,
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
    selectedSectionEntry,
  );
  const curGridDefinitionDimensions =
    selectedSeatedSection?.gridDefinition ??
    subdivisionGridDefinitionDimensions;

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

  const handleUpdateSection = (
    field:
      | keyof ILocationStandingSectionDto
      | keyof ILocationSeatedSectionDto
      | keyof ILocationSeatedSectionWithSeatsDto,
    value: string | number | boolean | object,
  ) => {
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

  const {
    previewCells,
    handleCellClick,
    handleCellHover,
    cancelSelection,
    anchor,
  } = useGridSelection(
    (cells, anchor) => {
      if (!selectedSectionEntry || curCreatedSubdivisionIndex === null) return;

      const currentSubdivision =
        createdSubdivisions[curCreatedSubdivisionIndex];
      const currentGridCells = selectedSectionEntry.section.gridCells;
      const isHandlingSeats =
        selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED &&
        seatedSectionRenderMode === SeatedSectionRenderMode.SEATS;
      const currentSeatsGridCells = isHandlingSeats
        ? (
            (selectedSectionEntry.section as ILocationSeatedSectionWithSeatsDto)
              .seats ?? []
          ).map((seat) => ({ x: seat.coordinateX, y: seat.coordinateY }))
        : [];
      const isErasing = (
        isHandlingSeats ? currentSeatsGridCells : currentGridCells
      ).some((c) => c.x === anchor.x && c.y === anchor.y);
      console.log(`Seated section seats isErasing debug: `, {
        isHandlingSeats,
        currentSeatsGridCells,
        currentGridCells,
        anchor,
        isErasing,
      });
      let newGridCells = isHandlingSeats
        ? [...currentSeatsGridCells]
        : [...currentGridCells];
      setBeforeOperationGridCells([...currentGridCells]);

      const updateCells = (cell: ILocationGridCell) => {
        const isAlreadyOurs = currentGridCells.some(
          (curCell) => curCell.x === cell.x && curCell.y === cell.y,
        );
        if (isErasing && isAlreadyOurs) {
          newGridCells = newGridCells.filter(
            (curCell) => !(curCell.x === cell.x && curCell.y === cell.y),
          );
        } else if (!isErasing && !isAlreadyOurs) {
          newGridCells = [...newGridCells, cell];
        }
      };

      // In case of handling seats, we don't need to check for overlapping with other sections,
      // as the seats are only relevant to the current seated section.
      if (isHandlingSeats) {
        cells.forEach((cell) => updateCells(cell));
        const seatNumbersMap = generateSeatNumbers(newGridCells);
        console.log(
          `Before updating seats, newGridCells:`,
          currentSeatsGridCells,
        );
        console.log(`After updating seats, newGridCells:`, newGridCells);

        handleUpdateSection(
          "seats",
          newGridCells.map<ILocationSeatDto>((c) => ({
            coordinateX: c.x,
            coordinateY: c.y,
            seatNumber: seatNumbersMap.get(`${c.x},${c.y}`) ?? "",
            id: "",
          })),
        );
        return;
      }

      filterGridCellsNotToOverlapWithSections(
        cells,
        currentSubdivision,
        selectedSectionEntry,
      ).forEach((cell) => {
        updateCells(cell);
        handleUpdateSection("gridCells", newGridCells);
      });
    },
    locationCellsDrawingMode,
    curGridDefinitionDimensions,
  );
  const validPreviewCells = useMemo(() => {
    if (!selectedSectionEntry || curCreatedSubdivisionIndex === null) return [];
    const currentSubdivision = createdSubdivisions[curCreatedSubdivisionIndex];
    const currentGridCells = selectedSectionEntry.section.gridCells;
    const isErasing = anchor
      ? currentGridCells.some((c) => c.x === anchor.x && c.y === anchor.y)
      : false;

    return filterGridCellsNotToOverlapWithSections(
      previewCells,
      currentSubdivision,
      selectedSectionEntry,
    ).filter((cell) => {
      if (anchor) {
        const isAlreadyOurs = currentGridCells.some(
          (c) => c.x === cell.x && c.y === cell.y,
        );
        if (!isErasing && isAlreadyOurs) return false;
        if (isErasing && !isAlreadyOurs) return false;
      }
      return true;
    });
  }, [
    anchor,
    createdSubdivisions,
    curCreatedSubdivisionIndex,
    previewCells,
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

    if (seatedSectionRenderMode === SeatedSectionRenderMode.SEATS) {
      return [
        {
          title: "Seat Management",
          description:
            "Click on seats to select them or use tools to generate a seating layout.",
          icon: <HammerIcon className="w-4 h-4" />,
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
  // We want to reset the beforeOperationGridCells whenever the selected section changes,
  // so that we don't accidentally use stale data when switching between sections.
  useEffect(() => {
    setBeforeOperationGridCells(null);
  }, [setBeforeOperationGridCells, curSelectedSectionIdentifier]);

  if (!curGridDefinitionDimensions) return null;

  const createdSubdivisionGridDefinitionXDimensionChange =
    gridSubdivisionGridDimensionsChangeFnGenerator(
      "x",
      setCreatedSubdivisions,
      curCreatedSubdivisionIndex,
    );
  const createdSubdivisionGridDefinitionYDimensionChange =
    gridSubdivisionGridDimensionsChangeFnGenerator(
      "y",
      setCreatedSubdivisions,
      curCreatedSubdivisionIndex,
    );

  const handleDeleteSection = () => {
    if (!selectedSectionEntry || curCreatedSubdivisionIndex === null) return;
    setCreatedSubdivisions(
      produce((draft) => {
        const sub = draft[curCreatedSubdivisionIndex];
        if (selectedSectionEntry.type === "seated") {
          sub.seatedSections = sub.seatedSections.filter(
            (section) => section.id !== selectedSectionEntry.section.id,
          );
        } else if (selectedSectionEntry.type === "standing") {
          sub.standingSections = sub.standingSections.filter(
            (section) => section.id !== selectedSectionEntry.section.id,
          );
        }
      }),
    );
    setSelectedSectionEntry(null);
    toast.success("Section deleted successfully.");
  };
  const handleChangeSectionType = () => {
    if (!selectedSectionEntry || curCreatedSubdivisionIndex === null) return;
    setCreatedSubdivisions(
      produce((draft) => {
        const sub = draft[curCreatedSubdivisionIndex];
        const relatedSectionList =
          selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED
            ? sub.seatedSections
            : sub.standingSections;
        const relatedSectionIndex = relatedSectionList.findIndex(
          (section) => section.id === selectedSectionEntry.section.id,
        );
        if (relatedSectionIndex === -1) return;

        let newSection:
          | ILocationSeatedSectionWithSeatsDto
          | ILocationStandingSectionDto;
        if (
          selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED
        ) {
          sub.seatedSections = sub.seatedSections.filter(
            (section) => section.id !== selectedSectionEntry.section.id,
          );
          newSection = {
            id: generateNewNumberId(sub.standingSections),
            name: selectedSectionEntry.section.name,
            color: selectedSectionEntry.section.color,
            gridCells: selectedSectionEntry.section.gridCells,
            maxCapacity: DEFAULT_STANDING_SECTION_MAX_CAPACITY,
            active: true,
          } as ILocationStandingSectionDto;
          sub.standingSections.push(newSection as ILocationStandingSectionDto);
        } else {
          sub.standingSections = sub.standingSections.filter(
            (section) => section.id !== selectedSectionEntry.section.id,
          );
          newSection = {
            id: generateNewNumberId(sub.seatedSections),
            name: selectedSectionEntry.section.name,
            color: selectedSectionEntry.section.color,
            gridCells: selectedSectionEntry.section.gridCells,
            gridDefinition: DEFAULT_SEATED_SECTION_GRID_DEFINITION,
            seats: [],
            active: true,
          } as ILocationSeatedSectionWithSeatsDto;
          sub.seatedSections.push(
            newSection as ILocationSeatedSectionWithSeatsDto,
          );
        }
        setSelectedSectionEntry((curEntry) => ({
          ...curEntry!,
          isEditable: true,
          type:
            selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED
              ? LocationSubdivisionSectionsType.STANDING
              : LocationSubdivisionSectionsType.SEATED,
          section: newSection,
        }));
      }),
    );
  };
  const handleRevertLastChange = () => {
    if (beforeOperationGridCells && selectedSectionEntry) {
      handleUpdateSection("gridCells", beforeOperationGridCells);
      setBeforeOperationGridCells(null);
      toast.success("Reverted last change.");
    }
  };

  const selectedSectionEntrySwitchType =
    selectedSectionEntry?.type !== undefined
      ? selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED
        ? LocationSubdivisionSectionsType.STANDING
        : LocationSubdivisionSectionsType.SEATED
      : null;
  const showSeatsView =
    selectedSeatedSection &&
    seatedSectionRenderMode === SeatedSectionRenderMode.SEATS;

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
          type="seated"
        />
      ))}
      {standingSections.map((section) => (
        <LocationSubdivisionGridSection
          key={`standing-section-${section.id}`}
          id={section.id}
          cells={section.gridCells}
          color={section.color}
          type="standing"
        />
      ))}
    </>
  );

  return (
    <Card>
      <CardContent className="flex flex-row justify-center items-stretch gap-4">
        <article className="location-subdivision-main-wrapper flex flex-col justify-center items-center gap-4">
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

                  <div className="flex bg-muted p-1 rounded-md gap-1 border">
                    {LocationSectionCellsDrawingModeArray.map((mode) => (
                      <FunctionalButton
                        variant={
                          locationCellsDrawingMode === mode
                            ? "default"
                            : "ghost"
                        }
                        size="sm"
                        onClick={() => setLocationCellsDrawingMode?.(mode)}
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
                    disabled={!beforeOperationGridCells}
                    className={
                      !beforeOperationGridCells
                        ? "opacity-50"
                        : "text-amber-500"
                    }
                  >
                    <Undo className="w-4 h-4 mr-2" />
                    Revert
                  </FunctionalButton>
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
          <LocationSubdivisionGridContainer
            gridDefinitionDimensions={curGridDefinitionDimensions}
            onGridCellClick={handleCellClick}
            onGridCellHover={(x, y) => {
              if (
                selectedSectionEntry?.type ===
                  LocationSubdivisionSectionsType.SEATED &&
                seatedSectionRenderMode === SeatedSectionRenderMode.SEATS
              )
                return;
              handleCellHover(x, y);
            }}
          >
            <motion.div
              className={`absolute top-0 left-0 z-20`}
              style={{
                backgroundImage: `radial-gradient(circle, #cbd5e1 1px, transparent 1px)`,
                backgroundSize: `${DEFAULT_CELL_SIZE}px ${DEFAULT_CELL_SIZE}px`,
              }}
              animate={{
                width: curGridDefinitionDimensions.x * DEFAULT_CELL_SIZE,
                height: curGridDefinitionDimensions.y * DEFAULT_CELL_SIZE,
              }}
            />
            {content}
            {selectedSectionEntry &&
              ((selectedSectionEntry.type ===
                LocationSubdivisionSectionsType.SEATED &&
                seatedSectionRenderMode === SeatedSectionRenderMode.GRID) ||
                selectedSectionEntry.type ===
                  LocationSubdivisionSectionsType.STANDING) &&
              validPreviewCells?.map((cell) => (
                <LocationSubdivisionGridCell
                  isPreviewCell={true}
                  x={cell.x}
                  y={cell.y}
                  color={selectedSectionEntry.section.color}
                  key={`${selectedSectionEntry.section.id}-preview-${cell.x}-${cell.y}`}
                />
              ))}

            <SubdivisionTooltip />
          </LocationSubdivisionGridContainer>
          {curCreatedSubdivisionIndex !== null &&
            dynamicDrawingModeInstructions.length > 0 && (
              <InstructionList instructions={dynamicDrawingModeInstructions} />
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
                    name: determineNextCreatedSubdivisionName(prev),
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
                            sub.name === newVal && sub.id !== curSubdivision.id,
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
                <article className="flex flex-col justify-center items-center gap-2">
                  <Label>Subdivision dimensions</Label>
                  <article className="flex justify-center items-center gap-2 flex-wrap">
                    {(["x", "y"] as (keyof ILocationGridDefinition)[]).map(
                      (property) => {
                        return (
                          <article
                            className="flex justify-center items-center gap-2 flex-wrap"
                            key={property}
                          >
                            <InputLabel
                              htmlFor={`create-subdivision-grid-dimensions-${property}`}
                              className="items-center"
                              val={String(
                                curCreatedSubdivision.gridDefinition[property],
                              )}
                              onChange={
                                property === "x"
                                  ? createdSubdivisionGridDefinitionXDimensionChange
                                  : createdSubdivisionGridDefinitionYDimensionChange
                              }
                              visibleLabel={
                                property === "x" ? "Width" : "Height"
                              }
                            />
                            <article className="flex justify-center items-center flex-col gap-2 flex-wrap">
                              <IconBaseBtn
                                Icon={MinusIcon}
                                onClick={() =>
                                  property === "x"
                                    ? createdSubdivisionGridDefinitionXDimensionChange(
                                        String(
                                          curCreatedSubdivision.gridDefinition
                                            .x - 1,
                                        ),
                                      )
                                    : createdSubdivisionGridDefinitionYDimensionChange(
                                        String(
                                          curCreatedSubdivision.gridDefinition
                                            .y - 1,
                                        ),
                                      )
                                }
                                size="xs"
                              />
                              <IconBaseBtn
                                Icon={PlusIcon}
                                onClick={() =>
                                  property === "x"
                                    ? createdSubdivisionGridDefinitionXDimensionChange(
                                        String(
                                          curCreatedSubdivision.gridDefinition
                                            .x + 1,
                                        ),
                                      )
                                    : createdSubdivisionGridDefinitionYDimensionChange(
                                        String(
                                          curCreatedSubdivision.gridDefinition
                                            .y + 1,
                                        ),
                                      )
                                }
                                size="xs"
                              />
                            </article>
                          </article>
                        );
                      },
                    )}
                  </article>
                </article>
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
                      onChange={(newVal) => handleUpdateSection("name", newVal)}
                      errors={sectionValidationErrors?.["name"]}
                    />
                    <div className="flex flex-col gap-2 w-full justify-center items-center">
                      <div className="flex items-center gap-2">
                        <InputLabel
                          htmlFor="edit-section-color"
                          visibleLabel="Color Identifier"
                          val={selectedSectionEntry.section.color}
                          onChange={(newVal) =>
                            handleUpdateSection("color", newVal)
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
                                  handleUpdateSection("color", color)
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
                            );
                          }}
                          errors={sectionValidationErrors?.["maxCapacity"]}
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
  } = useContext(LocationSubdivisionCreateCtx);
  const { setSelectedSectionEntry } = useContext(
    LocationSubdivisionSectionsInfoCtx,
  );

  let selectValue = "";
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
      </SelectContent>
    </Select>
  );
};

export default function LocationSubdivision({
  location,
}: {
  location: ILocationDto;
}) {
  const { createdSubdivisions, curCreatedSubdivisionIndex } = useContext(
    LocationSubdivisionCreateCtx,
  );
  const [subdivisionIndex, setSubdivisionIndex] = useState(0);
  const setSubdivisionIndexSafe = (index: string) => {
    const indexNum = parseInt(index);
    if (isNaN(indexNum)) {
      return;
    }
    if (indexNum >= 0 && indexNum < location.subdivisionsInfo.length) {
      setSubdivisionIndex(indexNum);
    }
  };

  const currentSubdivision =
    location.subdivisionsInfo.length > 0
      ? location.subdivisionsInfo[subdivisionIndex]
      : null;
  const locationSectionSubdivisionEntry: ILocationSubdivisionSectionsInfoCtxSubdivisionEntryData | null =
    currentSubdivision
      ? {
          id: currentSubdivision.id,
          name: currentSubdivision.name,
        }
      : null;

  const {
    data: locationSectionSubdivision,
    error,
    isLoading,
  } = useQuery<ILocationSectionSubdivisionDto, tanstackBackendErrorType>({
    queryKey: getLocationSectionSubdivisionByIdQueryKey(
      locationSectionSubdivisionEntry?.id ?? "",
    ),
    queryFn: ({ signal }) =>
      getLocationSectionSubdivisionById(
        locationSectionSubdivisionEntry?.id ?? "",
        signal,
      ),
    enabled:
      location.subdivisionsInfo.length > 0 &&
      curCreatedSubdivisionIndex === null,
  });
  const errorData = extractErrorData(error);

  if (isLoading) {
    return <LocationSubdivisionSkeleton />;
  }

  if (errorData) {
    return (
      <ErrorAlert
        title={"Location subdivision loading error"}
        description={
          errorData.error ||
          "An error occurred while loading location subdivision details."
        }
      />
    );
  }

  const reasonedSubdivision =
    curCreatedSubdivisionIndex !== null
      ? createdSubdivisions[curCreatedSubdivisionIndex]
      : locationSectionSubdivision;
  const seatedSections = reasonedSubdivision?.seatedSections || [];
  const standingSections = reasonedSubdivision?.standingSections || [];
  const subdivisionGridDefinitionDimensions: ILocationGridDefinition = {
    x: reasonedSubdivision?.gridDefinition.x || 0,
    y: reasonedSubdivision?.gridDefinition.y || 0,
  };

  return (
    <LocationSubdivisionSectionsInfoCtxProvider
      seatedSections={seatedSections}
      standingSections={standingSections}
      subdivisionEntryData={locationSectionSubdivisionEntry}
      curLocationSubdivisionsInfo={location.subdivisionsInfo}
    >
      <LocationSubdivisionSelect
        subdivisionIndex={subdivisionIndex}
        setSubdivisionIndexSafe={setSubdivisionIndexSafe}
        subdivisionsInfo={location.subdivisionsInfo}
      />
      <LocationSubdivisionInner
        subdivisionGridDefinitionDimensions={
          subdivisionGridDefinitionDimensions
        }
      />
      <LocationSubdivisionCreateDialog />
    </LocationSubdivisionSectionsInfoCtxProvider>
  );
}
