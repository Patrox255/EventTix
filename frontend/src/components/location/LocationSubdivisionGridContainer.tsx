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

export default function LocationSubdivisionGridContainer({
  children,
  gridDefinitionDimensions,
  onGridCellClick,
  onGridCellHover,
}: {
  children: React.ReactNode;
  gridDefinitionDimensions: ILocationGridDefinition;
  onGridCellClick?: (x: number, y: number) => void;
  onGridCellHover?: (x: number, y: number) => void;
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
        width: gridDefinitionDimensions.x * 24,
        height: gridDefinitionDimensions.y * 24,
      }}
      onMouseMove={(e) => {
        const rect = e.currentTarget.getBoundingClientRect();
        setMousePos({
          x: e.clientX,
          y: e.clientY,
        });
        const x = Math.floor((e.clientX - rect.left) / 24);
        const y = Math.floor((e.clientY - rect.top) / 24);
        if (
          getValidatedGridCellsAgainstGridDefinition(
            [{ x, y }],
            gridDefinitionDimensions,
          ).length === 0
        )
          return;
        setHighlightedGridCellEntry({ x, y });
        onGridCellHover?.(x, y);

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
      onClick={() => {
        if (selectedSectionEntry?.isEditable && highlightedGridCellEntry) {
          onGridCellClick?.(
            highlightedGridCellEntry.x,
            highlightedGridCellEntry.y,
          );
          return;
        }
        if (isEditingSubdivision && !activeSectionEntry?.section) {
          setDialogInformation({
            mode: "create-new-section-type",
          });
          return;
        }

        if (
          !activeSectionEntry?.section ||
          (activeSectionEntry.type === "standing" && !isEditingSubdivision)
        )
          return;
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
