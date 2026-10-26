import type {
  EventDetailsDto,
  EventSectionDetailsDto,
} from "@/generated/api/types";
import type {
  ILocationSectionSubdivisionDto,
  ILocationSeatedSectionDto,
  ILocationStandingSectionDto,
} from "./zodValidationSchemas";
import type { LocationSubdivisionSectionsType } from "@/store/LocationSubdivisionSectionsInfoCtx";

export const EVENT_INACTIVE_SECTION_COLOR = "#64748b";

export const getSectionKey = (
  type: LocationSubdivisionSectionsType,
  id: string | number,
) => `${type}-${id}`;

export type EventSectionsByKey = Record<string, EventSectionDetailsDto>;

export const mapEventToSubdivision = (event: EventDetailsDto) => {
  const info = event.locationSectionSubdivision;
  const seatedSections: ILocationSeatedSectionDto[] = [];
  const standingSections: ILocationStandingSectionDto[] = [];
  const eventSectionsByKey: EventSectionsByKey = {};

  event.eventSections.forEach((eventSection) => {
    const color = (original: string) =>
      eventSection.active ? original : EVENT_INACTIVE_SECTION_COLOR;

    if (eventSection.seatedSection) {
      const s = eventSection.seatedSection;
      const id = String(s.id);
      seatedSections.push({
        ...s,
        id,
        color: color(s.color),
        active: eventSection.active,
        seatsNumber: Number(s.seatsNumber),
      });
      eventSectionsByKey[getSectionKey("seated", id)] = eventSection;
    } else if (eventSection.standingSection) {
      const s = eventSection.standingSection;
      const id = String(s.id);
      standingSections.push({
        ...s,
        id,
        color: color(s.color),
        active: eventSection.active,
      });
      eventSectionsByKey[getSectionKey("standing", id)] = eventSection;
    }
  });

  const subdivision: ILocationSectionSubdivisionDto = {
    id: String(info.id),
    name: info.name,
    active: info.active,
    maxCapacity: info.maxCapacity,
    gridDefinition: info.gridDefinition,
    seatedSections,
    standingSections,
  };

  return { subdivision, eventSectionsByKey };
};
