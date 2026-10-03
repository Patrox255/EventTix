import { getValidatedGridCellsAgainstGridDefinition } from "@/lib/utils";
import type {
  ILocationGridDefinition,
  ILocationSeatedSectionDto,
  ILocationUnknownSection,
} from "@/lib/zodValidationSchemas";
import {
  LocationSectionCellsDrawingMode,
  LocationSubdivisionCreateCtx,
  SeatedSectionRenderMode,
} from "@/store/LocationSubdivisionCreateCtx";
import { LocationSubdivisionSectionsInfoCtx } from "@/store/LocationSubdivisionSectionsInfoCtx";
import { motion } from "motion/react";
import { useContext } from "react";
import { DEFAULT_CELL_SIZE } from "./LocationSubdivisionGridCell";

export default function LocationSubdivisionGridContainer({
  children,
  gridDefinitionDimensions,
  onGridCellClick,
  onGridCellHover,
}: {
  children: React.ReactNode;
  gridDefinitionDimensions: ILocationGridDefinition;
  onGridCellClick?: (x: number, y: number) => void;
  onGridCellHover?: (x: number, y: number, isMouseDown: boolean) => void;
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
  } = useContext(LocationSubdivisionSectionsInfoCtx);

  const {
    curCreatedSubdivisionIndex,
    setDialogInformation,
    setLocationCellsDrawingMode,
    setSeatedSectionRenderMode,
  } = useContext(LocationSubdivisionCreateCtx);
  const isEditingSubdivision = curCreatedSubdivisionIndex !== null;

  return (
    <motion.div
      className={`subdivision-grid-container relative`}
      animate={{
        width: gridDefinitionDimensions.x * DEFAULT_CELL_SIZE,
        height: gridDefinitionDimensions.y * DEFAULT_CELL_SIZE,
      }}
      onMouseMove={(e) => {
        const rect = e.currentTarget.getBoundingClientRect();
        setMousePos({
          x: e.clientX,
          y: e.clientY,
        });
        const x = Math.floor((e.clientX - rect.left) / DEFAULT_CELL_SIZE);
        const y = Math.floor((e.clientY - rect.top) / DEFAULT_CELL_SIZE);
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

        if (isEditingSubdivision && !activeSectionEntry?.section) {
          setDialogInformation({
            mode: "create-new-section-type",
          });
          return;
        }

        if (!activeSectionEntry?.section || !isEditingSubdivision) return;
        const relatedSection =
          activeSectionEntry.section as ILocationUnknownSection;
        setSelectedSectionEntry({
          isEditable: isEditingSubdivision,
          section: relatedSection,
          type: activeSectionEntry.type,
        });
        setLocationCellsDrawingMode?.(LocationSectionCellsDrawingMode.MANUAL);
        setSeatedSectionRenderMode?.(SeatedSectionRenderMode.SEATS);
      }}
    >
      {children}
    </motion.div>
  );
}
