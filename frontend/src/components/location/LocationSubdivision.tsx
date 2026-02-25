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
  determineNextCreatedSubdivisionName,
  determineNextName,
  extractErrorData,
  generateNewNumberId,
} from "@/lib/utils";
import ErrorAlert from "../ErrorAlert";
import { useContext, useEffect, useRef, useState } from "react";
import { motion } from "motion/react";
import LocationSubdivisionGridSection from "./LocationSubdivisionGridSection";
import LocationSubdivisionSectionsInfoCtxProvider, {
  LocationSubdivisionSectionsInfoCtx,
  type ILocationSubdivisionSectionsInfoCtxSubdivisionEntryData,
} from "@/store/LocationSubdivisionSectionsInfoCtx";
import { MinusIcon, PlusIcon, Undo } from "lucide-react";
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectLabel,
  SelectTrigger,
  SelectValue,
} from "../ui/select";
import LocationSubdivisionGridCell from "./LocationSubdivisionGridCell";
import IconBaseBtn from "../IconBaseBtn";
import LocationSubdivisionSkeleton from "./LocationSubdivisionSkeleton";
import { isEqual } from "lodash";
import {
  DEFAULT_SUBDIVISION_GRID_DEFINITION,
  LocationSubdivisionCreateCtx,
  type setCreatedSubdivisions,
} from "@/store/LocationSubdivisionCreateCtx";
import SubdivisionSelectEntry from "./LocationSubdivisionSelectEntry";
import FunctionalButton from "../FunctionalButton";
import type {
  ILocationGridDefinition,
  ILocationSeatedSectionDto,
  ILocationSeatedSectionWithSeatsDto,
  ILocationSectionSubdivisionDto,
} from "@/lib/zodValidationSchemas";
import { produce } from "immer";
import InputLabel from "../InputLabel";
import { toast } from "sonner";
import { Label } from "../ui/label";
import SubdivisionTooltip from "./LocationSubdivisionTooltip";
import LocationSubdivisionGridContainer from "./LocationSubdivisionGridContainer";
import LocationSubdivisionCreateDialog from "./LocationSubdivisionCreateDialog";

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
  } = useContext(LocationSubdivisionSectionsInfoCtx);

  const sameNameToastDelay = useRef<boolean | null>(null);

  const {
    canCreate,
    createdSubdivisions,
    curCreatedSubdivisionIndex,
    setCreatedSubdivisions,
    setCurCreatedSubdivisionIndex,
  } = useContext(LocationSubdivisionCreateCtx);
  const curCreatedSubdivision =
    curCreatedSubdivisionIndex !== null
      ? createdSubdivisions[curCreatedSubdivisionIndex]
      : null;

  const selectedSeatedSection =
    selectedSectionEntry &&
    selectedSectionEntry.type === "seated" &&
    selectedSectionEntry.section
      ? (selectedSectionEntry.section as
          | ILocationSeatedSectionWithSeatsDto
          | ILocationSeatedSectionDto)
      : null;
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
      !selectedSectionEntry.createdByUser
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

  const content = selectedSeatedSection ? (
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
          <LocationSubdivisionGridCell
            x={seat.coordinateX}
            y={seat.coordinateY}
            color={selectedSeatedSection.color}
            delayByIndex={false}
            overallIndex={index}
            key={`${selectedSeatedSection.id}-seat-${seat.id}`}
          />
        ))}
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
          {selectedSeatedSection && (
            <>
              <nav>
                <IconBaseBtn
                  Icon={Undo}
                  size="sm"
                  variant="ghost"
                  onClick={setSelectedSectionEntry.bind(null, null)}
                />
              </nav>
              <header className="text-sm font-medium text-accent-foreground">
                Seated section: {selectedSeatedSection.name}
              </header>
            </>
          )}
          <LocationSubdivisionGridContainer
            gridDefinitionDimensions={curGridDefinitionDimensions}
          >
            <motion.div
              className={`absolute top-0 left-0 z-20`}
              style={{
                backgroundImage: `radial-gradient(circle, #cbd5e1 1px, transparent 1px)`,
                backgroundSize: "24px 24px",
              }}
              animate={{
                width: curGridDefinitionDimensions.x * 24,
                height: curGridDefinitionDimensions.y * 24,
              }}
            />
            {content}
            <SubdivisionTooltip />
          </LocationSubdivisionGridContainer>
        </article>
        {canCreate && (
          <nav className="location-subdivision-create-menu flex flex-col h-full justify-start items-center">
            <FunctionalButton
              variant={"ghost"}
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
            {curCreatedSubdivision && (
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
          </nav>
        )}
      </CardContent>
    </Card>
  );
}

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
  const { setSelectedSectionEntry, subdivisionEntryData } = useContext(
    LocationSubdivisionSectionsInfoCtx,
  );
  const curCreatedSubdivision =
    curCreatedSubdivisionIndex !== null
      ? createdSubdivisions[curCreatedSubdivisionIndex]
      : null;

  return (
    <Select
      value={`${curCreatedSubdivision ? curCreatedSubdivisionIndex : subdivisionIndex}#${curCreatedSubdivision ? curCreatedSubdivision.name : subdivisionEntryData ? subdivisionEntryData.name : ""}`}
      onValueChange={(value) => {
        const [index, name] = value.split("#");
        const relatedCreatedSubdivisionIndex = createdSubdivisions.findIndex(
          (sub) => sub.name === name,
        );
        // Here I assume that subdivisions have unique names
        if (relatedCreatedSubdivisionIndex !== -1)
          setCurCreatedSubdivisionIndex(relatedCreatedSubdivisionIndex);
        else {
          setSubdivisionIndexSafe(index);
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
              key={subdivision.id}
              index={index + ""}
              name={subdivision.name}
            />
          ))}
        </SelectGroup>
        <SelectGroup>
          <SelectLabel>Proposed Subdivisions</SelectLabel>
          {createdSubdivisions.map((subdivision, index) => (
            <SubdivisionSelectEntry
              key={subdivision.name}
              index={index + ""}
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
