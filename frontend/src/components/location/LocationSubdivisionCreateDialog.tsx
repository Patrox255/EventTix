import { useContext, type ReactNode } from "react";
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogTitle,
} from "../ui/dialog";
import {
  LocationSubdivisionCreateCtx,
  SubdivisionCreateDialogMode,
  type ILocationSubdivisionCreateCtxDialogInformation,
} from "@/store/LocationSubdivisionCreateCtx";
import FunctionalButton from "../generic/FunctionalButton";
import { produce } from "immer";
import {
  LocationSubdivisionSectionsInfoCtx,
  LocationSubdivisionSectionsType,
} from "@/store/LocationSubdivisionSectionsInfoCtx";
import type { ILocationGridDefinition } from "@/lib/zodValidationSchemas";
import {
  determineNextSectionName,
  generateNewNumberId,
  LOCATION_SUBDIVISION_SECTIONS_DEFAULT_COLORS,
} from "@/lib/utils";
import LocationSubdivisionIcon from "./LocationSubdivisionIcon";

type dialogInformationModeToOnCloseFuncType = (
  setDialogInformation: React.Dispatch<
    React.SetStateAction<ILocationSubdivisionCreateCtxDialogInformation>
  >,
) => void;

const dialogInformationModeToOnCloseFunc: Partial<
  Record<SubdivisionCreateDialogMode, dialogInformationModeToOnCloseFuncType>
> = {};

// eslint-disable-next-line react-refresh/only-export-components
export const DEFAULT_SEATED_SECTION_GRID_DEFINITION: ILocationGridDefinition = {
  x: 5,
  y: 5,
};
export const DEFAULT_STANDING_SECTION_MAX_CAPACITY = 100;

export default function LocationSubdivisionCreateDialog() {
  const {
    dialogInformation,
    setDialogInformation,
    setCreatedSubdivisions,
    curCreatedSubdivisionIndex,
  } = useContext(LocationSubdivisionCreateCtx);
  const { seatedSections, standingSections, highlightedGridCellEntry } =
    useContext(LocationSubdivisionSectionsInfoCtx);
  const curOnCloseFunc = () => {
    const onCloseFuncFromMap =
      (dialogInformation?.mode &&
        dialogInformationModeToOnCloseFunc[dialogInformation?.mode]) ??
      null;
    if (onCloseFuncFromMap) onCloseFuncFromMap(setDialogInformation);
    setDialogInformation(null);
  };

  let content: ReactNode = null;
  switch (dialogInformation?.mode) {
    case SubdivisionCreateDialogMode.CREATE_NEW_SECTION_TYPE:
      content = (
        <>
          <DialogTitle>Section Creation</DialogTitle>
          <DialogDescription>
            Choose the type of section to create
          </DialogDescription>
          <article className="flex w-full justify-center items-center gap-4">
            {[
              LocationSubdivisionSectionsType.SEATED,
              LocationSubdivisionSectionsType.STANDING,
            ].map((type) => (
              <FunctionalButton
                key={type}
                onClick={() => {
                  if (
                    highlightedGridCellEntry?.x === undefined ||
                    highlightedGridCellEntry?.y === undefined
                  ) {
                    // Should not happen, but just in case
                    return;
                  }
                  const freeColors =
                    LOCATION_SUBDIVISION_SECTIONS_DEFAULT_COLORS.filter(
                      (color) =>
                        ![...standingSections, ...seatedSections].some(
                          (section) => section.color === color,
                        ),
                    );
                  const freeColor =
                    freeColors.length > 0
                      ? freeColors[0]
                      : LOCATION_SUBDIVISION_SECTIONS_DEFAULT_COLORS[0];
                  setCreatedSubdivisions(
                    produce((draft) => {
                      const curSubdivision = draft[curCreatedSubdivisionIndex!];
                      if (type === LocationSubdivisionSectionsType.SEATED) {
                        curSubdivision.seatedSections.push({
                          active: true,
                          color: freeColor,
                          gridCells: [
                            {
                              x: highlightedGridCellEntry.x,
                              y: highlightedGridCellEntry.y,
                            },
                          ],
                          gridDefinition:
                            DEFAULT_SEATED_SECTION_GRID_DEFINITION,
                          name: determineNextSectionName(
                            curSubdivision.seatedSections,
                            "seated",
                          ),
                          id: generateNewNumberId(
                            curSubdivision.seatedSections,
                          ),
                          seats: [],
                        });
                        return;
                      }
                      curSubdivision.standingSections.push({
                        active: true,
                        color: freeColor,
                        maxCapacity: DEFAULT_STANDING_SECTION_MAX_CAPACITY,
                        gridCells: [
                          {
                            x: highlightedGridCellEntry.x,
                            y: highlightedGridCellEntry.y,
                          },
                        ],
                        name: determineNextSectionName(
                          curSubdivision.standingSections,
                          "standing",
                        ),
                        id: generateNewNumberId(
                          curSubdivision.standingSections,
                        ),
                      });
                    }),
                  );
                  curOnCloseFunc();
                }}
              >
                {type.replace(type[0], type[0].toUpperCase())}{" "}
                <LocationSubdivisionIcon type={type} bgOn={false} />
              </FunctionalButton>
            ))}
          </article>
          <DialogFooter>
            <DialogClose>Cancel creating new section</DialogClose>
          </DialogFooter>
        </>
      );
      break;
  }

  return (
    <Dialog
      open={!!dialogInformation}
      onOpenChange={(open) => {
        if (!open) {
          curOnCloseFunc();
        }
      }}
    >
      <DialogContent>{content}</DialogContent>
    </Dialog>
  );
}
