import { LocationSubdivisionSectionsType } from "@/store/LocationSubdivisionSectionsInfoCtx";
import IconBase from "../generic/IconBase";
import { Armchair, PersonStanding } from "lucide-react";

export default function LocationSubdivisionIcon({
  type,
  bgOn,
}: {
  type: LocationSubdivisionSectionsType;
  bgOn: boolean;
}) {
  return (
    <IconBase
      Icon={
        type === LocationSubdivisionSectionsType.SEATED
          ? Armchair
          : PersonStanding
      }
      noBg={bgOn}
      className="text-primary-foreground"
    />
  );
}
