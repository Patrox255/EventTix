import type {
  ILocationGridDefinition,
  ILocationSeatedSectionDto,
} from "@/lib/zodValidationSchemas";
import { LocationSubdivisionCreateCtx } from "@/store/LocationSubdivisionCreateCtx";
import { LocationSubdivisionSectionsInfoCtx } from "@/store/LocationSubdivisionSectionsInfoCtx";
import { produce } from "immer";
import { motion } from "motion/react";
import { useContext } from "react";

export default function LocationSubdivisionGridContainer({
  children,
  gridDefinitionDimensions,
}: {
  children: React.ReactNode;
  gridDefinitionDimensions: ILocationGridDefinition;
}) {
  const {
    setActiveSectionEntry,
    seatedSections,
    standingSections,
    activeSectionEntry,
    setMousePos,
    highlightedGridCellEntry,
    setSelectedSectionEntry,
    setHighlightedGridCellEntry,
    selectedSectionEntry,
  } = useContext(LocationSubdivisionSectionsInfoCtx);

  const { curCreatedSubdivisionIndex, setDialogInformation } = useContext(
    LocationSubdivisionCreateCtx,
  );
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
        setHighlightedGridCellEntry({ x, y });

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
        if (isEditingSubdivision && !activeSectionEntry?.section) {
          setDialogInformation({
            mode: "create-new-section-type",
          });
          return;
        }

        if (
          !activeSectionEntry?.section ||
          activeSectionEntry.type === "standing"
        )
          return;
        const seatedSection = activeSectionEntry.section as
          | ILocationSeatedSectionDto
          | ILocationSeatedSectionDto;
        setSelectedSectionEntry({
          createdByUser: false,
          section: seatedSection,
          type: "seated",
        });
      }}
    >
      {children}
    </motion.div>
  );
}
