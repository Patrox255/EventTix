import type { ILocationSeatDto } from "@/lib/zodValidationSchemas";
import InputLabel from "../generic/InputLabel";
import { Button } from "../ui/button";
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "../ui/dialog";
import { useEffect, useRef } from "react";

export default function LocationSubdivisionEditSeatDialog({
  seatBeingEdited,
  setSeatBeingEdited,
  handleSaveCustomSeatName,
  handleRemoveCustomSeatName,
}: {
  seatBeingEdited: ILocationSeatDto | null;
  setSeatBeingEdited: React.Dispatch<
    React.SetStateAction<ILocationSeatDto | null>
  >;
  handleSaveCustomSeatName: (newSeatNumber: string) => void;
  handleRemoveCustomSeatName: () => void;
}) {
  const inputRef = useRef<HTMLInputElement>(null);
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (!inputRef.current || inputRef.current !== document.activeElement) {
        return;
      }

      if (e.key === "Enter") {
        handleSaveCustomSeatName(inputRef.current?.value || "");
      }
    };
    window.addEventListener("keydown", handleKeyDown);
    return () => {
      window.removeEventListener("keydown", handleKeyDown);
    };
  }, [handleSaveCustomSeatName]);

  return (
    <Dialog
      open={seatBeingEdited !== null}
      onOpenChange={(open) => !open && setSeatBeingEdited(null)}
    >
      <DialogContent>
        <DialogHeader>
          <DialogTitle>
            Edit Seat Label (Row: {seatBeingEdited?.coordinateY}, Col:{" "}
            {seatBeingEdited?.coordinateX})
          </DialogTitle>
        </DialogHeader>

        <div className="flex flex-col gap-4 py-4">
          <InputLabel
            htmlFor="custom-seat-name"
            inputProps={{
              autoFocus: true,
              defaultValue: seatBeingEdited?.seatNumber,
            }}
            ref={inputRef}
          >
            Seat Number / Identifier
          </InputLabel>
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={() => setSeatBeingEdited(null)}>
            Cancel
          </Button>
          <Button
            onClick={() => {
              if (!inputRef.current) {
                return;
              }
              handleSaveCustomSeatName(inputRef.current.value);
            }}
          >
            Save changes
          </Button>
          <Button
            variant="destructive"
            onClick={() => {
              handleRemoveCustomSeatName();
            }}
          >
            Remove Custom Name
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
