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
import FunctionalButton from "../FunctionalButton";
import { Armchair, PersonStanding } from "lucide-react";
import IconBase from "../IconBase";
import { produce } from "immer";
import { LocationSubdivisionSectionsInfoCtx } from "@/store/LocationSubdivisionSectionsInfoCtx";
import type { ILocationGridDefinition } from "@/lib/zodValidationSchemas";
import {
  determineNextSectionName,
  generateNewNumberId,
  LOCATION_SUBDIVISION_SECTIONS_DEFAULT_COLORS,
} from "@/lib/utils";

type dialogInformationModeToOnCloseFuncType = (
  setDialogInformation: React.Dispatch<
    React.SetStateAction<ILocationSubdivisionCreateCtxDialogInformation>
  >,
) => void;

const dialogInformationModeToOnCloseFunc: Partial<
  Record<SubdivisionCreateDialogMode, dialogInformationModeToOnCloseFuncType>
> = {};

const DEFAULT_SEATED_SECTION_GRID_DEFINITION: ILocationGridDefinition = {
  x: 5,
  y: 5,
};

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
    case "create-new-section-type":
      content = (
        <>
          <DialogTitle>Section Creation</DialogTitle>
          <DialogDescription>
            Choose the type of section to create
          </DialogDescription>
          <article className="flex w-full justify-center items-center gap-4">
            {["Seated", "Standing"].map((type) => (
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
                      if (type === "Seated") {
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
                        maxCapacity: 100,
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
                {type}{" "}
                <IconBase
                  Icon={type === "Seated" ? Armchair : PersonStanding}
                  noBg
                  className="text-primary-foreground"
                />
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
        console.log("open changed", open);
        if (!open) {
          curOnCloseFunc();
        }
      }}
    >
      <DialogContent>{content}</DialogContent>
    </Dialog>
  );
}
