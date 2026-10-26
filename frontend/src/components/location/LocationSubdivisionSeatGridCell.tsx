import type {
  ILocationSeatDto,
  ILocationSeatedSectionDto,
  ILocationSeatedSectionWithSeatsDto,
} from "@/lib/zodValidationSchemas";
import LocationSubdivisionGridCell, {
  DEFAULT_CELL_SIZE,
} from "./LocationSubdivisionGridCell";

export default function LocationSubdivisionSeatGridCell({
  seat,
  selectedSeatedSection,
  index,
  hoveredSeat,
  cellSize = DEFAULT_CELL_SIZE,
}: {
  seat: ILocationSeatDto;
  selectedSeatedSection:
    | ILocationSeatedSectionWithSeatsDto
    | ILocationSeatedSectionDto;
  index: number;
  hoveredSeat: ILocationSeatDto | null;
  cellSize?: number;
}) {
  return (
    <LocationSubdivisionGridCell
      x={seat.coordinateX}
      y={seat.coordinateY}
      color={selectedSeatedSection.color}
      delayByIndex={false}
      overallIndex={index}
      isHovered={
        hoveredSeat !== null &&
        hoveredSeat.coordinateX === seat.coordinateX &&
        hoveredSeat.coordinateY === seat.coordinateY
      }
      cellSize={cellSize}
    />
  );
}
