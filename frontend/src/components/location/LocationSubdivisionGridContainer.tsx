import { getValidatedGridCellsAgainstGridDefinition } from "@/lib/utils";
import type {
  ILocationGridDefinition,
  ILocationSeatedSectionDto,
  ILocationStandingSectionDto,
  ILocationUnknownSection,
} from "@/lib/zodValidationSchemas";
import {
  LocationSectionCellsDrawingMode,
  LocationSubdivisionCreateCtx,
  SeatedSectionRenderMode,
} from "@/store/LocationSubdivisionCreateCtx";
import {
  LocationSubdivisionSectionsInfoCtx,
  LocationSubdivisionSectionsType,
} from "@/store/LocationSubdivisionSectionsInfoCtx";
import { motion } from "motion/react";
import { useContext } from "react";

export default function LocationSubdivisionGridContainer({
  children,
  gridDefinitionDimensions,
  cellSize,
  onGridCellClick,
  onGridCellHover,
}: {
  children: React.ReactNode;
  gridDefinitionDimensions: ILocationGridDefinition;
  onGridCellClick?: (x: number, y: number) => void;
  onGridCellHover?: (x: number, y: number, isMouseDown: boolean) => void;
  cellSize: number;
}) {
  const {
    setActiveSectionEntry,
    seatedSections,
    standingSections,
    activeSectionEntry,
    setMousePos,
    setSelectedSectionEntry,
    highlightedGridCellEntry,
    setHighlightedGridCellEntry,
    selectedSectionEntry,
    curSeatedSectionSeatsData,
    onSeatClick,
    onStandingSectionClick,
  } = useContext(LocationSubdivisionSectionsInfoCtx);

  const {
    curCreatedSubdivisionIndex,
    setDialogInformation,
    setLocationCellsDrawingMode,
    setSeatedSectionRenderMode,
    seatedSectionRenderMode,
  } = useContext(LocationSubdivisionCreateCtx);
  const isEditingSubdivision = curCreatedSubdivisionIndex !== null;

  return (
    <motion.div
      className={`subdivision-grid-container relative bg-slate-200 dark:bg-transparent`}
      animate={{
        width: gridDefinitionDimensions.x * cellSize,
        height: gridDefinitionDimensions.y * cellSize,
      }}
      onMouseMove={(e) => {
        const rect = e.currentTarget.getBoundingClientRect();
        setMousePos({
          x: e.clientX,
          y: e.clientY,
        });
        const x = Math.floor((e.clientX - rect.left) / cellSize);
        const y = Math.floor((e.clientY - rect.top) / cellSize);
        if (
          getValidatedGridCellsAgainstGridDefinition(
            [{ x, y }],
            gridDefinitionDimensions,
          ).length === 0
        )
          return;
        setHighlightedGridCellEntry({ x, y });
        onGridCellHover?.(x, y, e.buttons === 1);

        if (selectedSectionEntry) return;

        const relatedSection = [...seatedSections, ...standingSections].find(
          (section) =>
            section.gridCells.some((cell) => cell.x === x && cell.y === y),
        );
        if (relatedSection) {
          const isSeated =
            (relatedSection as ILocationSeatedSectionDto).gridDefinition !==
            undefined;
          setActiveSectionEntry({
            type: isSeated ? "seated" : "standing",
            section: relatedSection,
          });
        } else {
          setActiveSectionEntry(null);
        }
      }}
      // This logic has to be in onMouseDown as the order matters here because of the dragging logic in the useGridSelection hook,
      // where the dragging information is cleared on mouse up.
      onMouseDown={() => {
        if (selectedSectionEntry?.isEditable && highlightedGridCellEntry) {
          onGridCellClick?.(
            highlightedGridCellEntry.x,
            highlightedGridCellEntry.y,
          );
          return;
        }
      }}
      onClick={() => {
        // Because of the click logic above here we only want to handle the selecting of a section case or creating a new one.
        if (selectedSectionEntry?.isEditable && highlightedGridCellEntry) {
          return;
        }

        if (!isEditingSubdivision && selectedSectionEntry) {
          if (
            selectedSectionEntry.type ===
              LocationSubdivisionSectionsType.SEATED &&
            seatedSectionRenderMode === SeatedSectionRenderMode.SEATS &&
            highlightedGridCellEntry
          ) {
            const seat = curSeatedSectionSeatsData?.find(
              (s) =>
                s.coordinateX === highlightedGridCellEntry.x &&
                s.coordinateY === highlightedGridCellEntry.y,
            );
            if (seat) {
              onSeatClick?.(
                seat,
                selectedSectionEntry.section as ILocationSeatedSectionDto,
              );
            }
          }
          return;
        }

        if (isEditingSubdivision && !activeSectionEntry?.section) {
          setDialogInformation({
            mode: "create-new-section-type",
          });
          return;
        }

        if (!activeSectionEntry?.section) return;
        // If a section is already selected, we don't want to select another one.
        if (selectedSectionEntry) return;
        // When we are not in editing mode there is no need to select a standing section.
        if (
          !isEditingSubdivision &&
          activeSectionEntry.type === LocationSubdivisionSectionsType.STANDING
        ) {
          onStandingSectionClick?.(
            activeSectionEntry.section as ILocationStandingSectionDto,
          );
          return;
        }

        const relatedSection =
          activeSectionEntry.section as ILocationUnknownSection;
        setSelectedSectionEntry({
          isEditable: isEditingSubdivision,
          section: relatedSection,
          type: activeSectionEntry.type,
        });
        if (isEditingSubdivision) {
          setLocationCellsDrawingMode?.(LocationSectionCellsDrawingMode.MANUAL);
        }
        setSeatedSectionRenderMode?.(SeatedSectionRenderMode.SEATS);
      }}
    >
      {children}
    </motion.div>
  );
}
