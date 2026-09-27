import type {
  ILocationSeatDto,
  ILocationSeatedSectionDto,
  ILocationSeatedSectionWithSeatsDto,
} from "@/lib/zodValidationSchemas";
import LocationSubdivisionGridCell from "./LocationSubdivisionGridCell";

export default function LocationSubdivisionSeatGridCell({
  seat,
  selectedSeatedSection,
  index,
  hoveredSeat,
}: {
  seat: ILocationSeatDto;
  selectedSeatedSection:
    | ILocationSeatedSectionWithSeatsDto
    | ILocationSeatedSectionDto;
  index: number;
  hoveredSeat: ILocationSeatDto | null;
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
    />
  );
}
