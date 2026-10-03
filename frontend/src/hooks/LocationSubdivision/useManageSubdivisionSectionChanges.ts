import {
  DEFAULT_SEATED_SECTION_GRID_DEFINITION,
  DEFAULT_STANDING_SECTION_MAX_CAPACITY,
} from "@/components/location/LocationSubdivisionCreateDialog";
import {
  handleRemoveCustomSeatNumberGenerator,
  type handleUpdateSectionFn,
} from "@/lib/locationSectionSubdivisionUtils";
import { handleSaveCustomSeatNumberGenerator } from "@/lib/locationSectionSubdivisionUtils";
import { generateNewNumberId } from "@/lib/utils";
import type {
  ILocationSeatDto,
  ILocationSeatedSectionWithSeatsDto,
  ILocationStandingSectionDto,
} from "@/lib/zodValidationSchemas";
import type {
  BeforeOperationState,
  setCreatedSubdivisions,
  SetSeatBeingEdited,
} from "@/store/LocationSubdivisionCreateCtx";
import {
  LocationSubdivisionSectionsType,
  type ILocationSubdivisionSectionsInfoCtxActiveSectionEntryWithCreateInfo,
  type ILocationSubdivisionSectionsInfoCtxSetSelectedSectionEntry,
} from "@/store/LocationSubdivisionSectionsInfoCtx";
import { produce } from "immer";
import { toast } from "sonner";

export default function useManageSubdivisionSectionChanges({
  selectedSectionEntry,
  curCreatedSubdivisionIndex,
  setCreatedSubdivisions,
  setSelectedSectionEntry,
  beforeOperationState,
  handleUpdateSection,
  setBeforeOperationState,
  setSeatBeingEdited,
  seatBeingEdited,
}: {
  selectedSectionEntry: ILocationSubdivisionSectionsInfoCtxActiveSectionEntryWithCreateInfo | null;
  curCreatedSubdivisionIndex: number | null;
  setCreatedSubdivisions: setCreatedSubdivisions;
  setSelectedSectionEntry: ILocationSubdivisionSectionsInfoCtxSetSelectedSectionEntry;
  beforeOperationState: BeforeOperationState | null;
  setBeforeOperationState: React.Dispatch<
    React.SetStateAction<BeforeOperationState | null>
  >;
  handleUpdateSection: handleUpdateSectionFn;
  seatBeingEdited: ILocationSeatDto | null;
  setSeatBeingEdited: SetSeatBeingEdited;
}) {
  const handleDeleteSection = () => {
    if (!selectedSectionEntry || curCreatedSubdivisionIndex === null) return;
    setCreatedSubdivisions(
      produce((draft) => {
        const sub = draft[curCreatedSubdivisionIndex];
        if (selectedSectionEntry.type === "seated") {
          sub.seatedSections = sub.seatedSections.filter(
            (section) => section.id !== selectedSectionEntry.section.id,
          );
        } else if (selectedSectionEntry.type === "standing") {
          sub.standingSections = sub.standingSections.filter(
            (section) => section.id !== selectedSectionEntry.section.id,
          );
        }
      }),
    );
    setSelectedSectionEntry(null);
    toast.success("Section deleted successfully.");
  };
  const handleChangeSectionType = () => {
    if (!selectedSectionEntry || curCreatedSubdivisionIndex === null) return;
    setCreatedSubdivisions(
      produce((draft) => {
        const sub = draft[curCreatedSubdivisionIndex];
        const relatedSectionList =
          selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED
            ? sub.seatedSections
            : sub.standingSections;
        const relatedSectionIndex = relatedSectionList.findIndex(
          (section) => section.id === selectedSectionEntry.section.id,
        );
        if (relatedSectionIndex === -1) return;

        let newSection:
          | ILocationSeatedSectionWithSeatsDto
          | ILocationStandingSectionDto;
        if (
          selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED
        ) {
          sub.seatedSections = sub.seatedSections.filter(
            (section) => section.id !== selectedSectionEntry.section.id,
          );
          newSection = {
            id: generateNewNumberId(sub.standingSections),
            name: selectedSectionEntry.section.name,
            color: selectedSectionEntry.section.color,
            gridCells: selectedSectionEntry.section.gridCells,
            maxCapacity: DEFAULT_STANDING_SECTION_MAX_CAPACITY,
            active: true,
          } as ILocationStandingSectionDto;
          sub.standingSections.push(newSection as ILocationStandingSectionDto);
        } else {
          sub.standingSections = sub.standingSections.filter(
            (section) => section.id !== selectedSectionEntry.section.id,
          );
          newSection = {
            id: generateNewNumberId(sub.seatedSections),
            name: selectedSectionEntry.section.name,
            color: selectedSectionEntry.section.color,
            gridCells: selectedSectionEntry.section.gridCells,
            gridDefinition: DEFAULT_SEATED_SECTION_GRID_DEFINITION,
            seats: [],
            active: true,
          } as ILocationSeatedSectionWithSeatsDto;
          sub.seatedSections.push(
            newSection as ILocationSeatedSectionWithSeatsDto,
          );
        }
        setSelectedSectionEntry((curEntry) => ({
          ...curEntry!,
          isEditable: true,
          type:
            selectedSectionEntry.type === LocationSubdivisionSectionsType.SEATED
              ? LocationSubdivisionSectionsType.STANDING
              : LocationSubdivisionSectionsType.SEATED,
          section: newSection,
        }));
      }),
    );
  };
  const handleRevertLastChange = () => {
    if (beforeOperationState && selectedSectionEntry) {
      if (beforeOperationState.field === "seats") {
        handleUpdateSection(
          "seats",
          beforeOperationState.data,
          selectedSectionEntry,
          curCreatedSubdivisionIndex,
        );
      } else if (beforeOperationState.field === "grid") {
        handleUpdateSection(
          "gridCells",
          beforeOperationState.data,
          selectedSectionEntry,
          curCreatedSubdivisionIndex,
        );
      }
      setBeforeOperationState(null);
      toast.success("Reverted last change.");
    }
  };
  const handleSaveCustomSeatNumber = handleSaveCustomSeatNumberGenerator({
    curCreatedSubdivisionIndex,
    handleUpdateSection,
    seatBeingEdited,
    selectedSectionEntry,
    setSeatBeingEdited,
  });
  const handleRemoveCustomSeatNumber = handleRemoveCustomSeatNumberGenerator({
    curCreatedSubdivisionIndex,
    handleUpdateSection,
    seatBeingEdited,
    selectedSectionEntry,
    setSeatBeingEdited,
  });

  return {
    handleDeleteSection,
    handleChangeSectionType,
    handleRevertLastChange,
    handleSaveCustomSeatNumber,
    handleRemoveCustomSeatNumber,
  };
}
