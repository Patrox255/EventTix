import { getHoveredSeat } from "@/lib/locationSectionSubdivisionUtils";
import type {
  ILocationSeatedSectionDto,
  ILocationSeatedSectionWithSeatsDto,
  ILocationStandingSectionDto,
} from "@/lib/zodValidationSchemas";
import { LocationSubdivisionCreateCtx } from "@/store/LocationSubdivisionCreateCtx";
import { LocationSubdivisionSectionsInfoCtx } from "@/store/LocationSubdivisionSectionsInfoCtx";
import { Armchair, PersonStanding } from "lucide-react";
import { useContext } from "react";

export default function SubdivisionTooltip() {
  const {
    activeSectionEntry,
    mousePos,
    highlightedGridCellEntry,
    selectedSectionEntry,
    curSeatedSectionSeatsData,
    renderSectionTooltipExtra,
  } = useContext(LocationSubdivisionSectionsInfoCtx);
  const { curCreatedSubdivisionIndex, seatedSectionRenderMode } = useContext(
    LocationSubdivisionCreateCtx,
  );
  const isEditingSubdivision = curCreatedSubdivisionIndex !== null;

  const hoveredSeat = getHoveredSeat(
    activeSectionEntry,
    highlightedGridCellEntry,
    curSeatedSectionSeatsData,
    isEditingSubdivision,
    seatedSectionRenderMode,
    selectedSectionEntry,
  );

  if (
    !mousePos ||
    ((!activeSectionEntry || !activeSectionEntry.section) && !hoveredSeat)
  )
    return null;

  if (!hoveredSeat && selectedSectionEntry?.section?.id) return null;
  if (hoveredSeat && !selectedSectionEntry?.section?.id) return null;

  const hoveredSection = activeSectionEntry?.section;
  const isSeated = activeSectionEntry?.type === "seated";

  return (
    <div
      className="pointer-events-none fixed z-30 rounded-md border bg-popover px-3 py-1.5 text-sm text-popover-foreground shadow-md animate-in fade-in"
      style={{
        left: mousePos.x,
        top: mousePos.y,
        translate: "-50% -120%",
      }}
      key={`tooltip-${hoveredSection ? hoveredSection.id : hoveredSeat!.id}`}
    >
      {hoveredSection && !selectedSectionEntry?.section?.id && (
        <div className="flex flex-col">
          <div className="flex items-center justify-between gap-4">
            <span className="font-bold text-sm leading-none">
              {hoveredSection.name}
            </span>
            {isSeated ? (
              <div className="flex items-center gap-1">
                <Armchair className="w-3 h-3" /> Seated
              </div>
            ) : (
              <div className="flex items-center gap-1">
                <PersonStanding className="w-3 h-3" /> Standing
              </div>
            )}
          </div>

          <div className="flex flex-col text-[10px] text-muted-foreground border-t pt-2">
            <span>
              Capacity:
              {isSeated
                ? isEditingSubdivision
                  ? (hoveredSection as ILocationSeatedSectionWithSeatsDto).seats
                      .length
                  : (hoveredSection as ILocationSeatedSectionDto).seatsNumber
                : (hoveredSection as ILocationStandingSectionDto).maxCapacity}
            </span>
            {isSeated && (
              <span className="text-xs text-foreground mt-2 tracking-tight">
                Click to display overview of seats within the section
              </span>
            )}
            {activeSectionEntry &&
              renderSectionTooltipExtra?.(activeSectionEntry)}
          </div>
        </div>
      )}
      {hoveredSeat && (
        <div className="flex flex-col">
          <div className="flex items-center justify-center gap-4">
            <span className="font-bold text-sm leading-none">
              Seat {hoveredSeat.seatNumber}
            </span>
          </div>
        </div>
      )}
    </div>
  );
}
