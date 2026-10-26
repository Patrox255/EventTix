import {
  LocationSubdivisionSectionsInfoCtx,
  type LocationSubdivisionSectionsType,
} from "@/store/LocationSubdivisionSectionsInfoCtx";
import { useContext } from "react";
import LocationSubdivisionGridCell, {
  DEFAULT_CELL_SIZE,
} from "./LocationSubdivisionGridCell";
import type { ILocationGridCell } from "@/lib/zodValidationSchemas";

export default function LocationSubdivisionGridSection({
  id,
  cells,
  color,
  cellSize = DEFAULT_CELL_SIZE,
  type,
}: {
  id: string;
  cells: ILocationGridCell[];
  color: string;
  cellSize?: number;
  type: LocationSubdivisionSectionsType;
}) {
  const { activeSectionEntry, selectedSectionEntry } = useContext(
    LocationSubdivisionSectionsInfoCtx,
  );
  const isHovered =
    (activeSectionEntry !== null &&
      activeSectionEntry.section?.id === id &&
      activeSectionEntry.type === type) ||
    (selectedSectionEntry !== null &&
      selectedSectionEntry.section?.id === id &&
      selectedSectionEntry.type === type);

  return cells.map((cell, index) => (
    <LocationSubdivisionGridCell
      key={`${type}-${id}-${cell.x}-${cell.y}`}
      x={cell.x}
      y={cell.y}
      isHovered={isHovered}
      cellSize={cellSize}
      color={color}
      overallIndex={index}
    />
  ));
}
