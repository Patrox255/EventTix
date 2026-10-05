import type { ILocationGridDefinition } from "@/lib/zodValidationSchemas";
import InputLabel from "../generic/InputLabel";
import { Label } from "../ui/label";
import IconBaseBtn from "../generic/IconBaseBtn";
import { MinusIcon, PlusIcon } from "lucide-react";
import type { LocationSubdivisionOrSeatedSectionGridDimensionsChangeFn } from "@/lib/locationSectionSubdivisionUtils";

export default function GridDimensionsController({
  curGridDefinition,
  onChange,
  customTitle = "Subdivision dimensions",
}: {
  curGridDefinition: ILocationGridDefinition;
  onChange: LocationSubdivisionOrSeatedSectionGridDimensionsChangeFn;
  customTitle?: string;
}) {
  return (
    <article className="flex flex-col justify-center items-center gap-2">
      <Label className="text-lg py-4">{customTitle}</Label>
      <article className="flex justify-center items-center gap-2 flex-wrap">
        {(["x", "y"] as (keyof ILocationGridDefinition)[]).map((property) => {
          return (
            <article
              className="flex justify-center items-center gap-2 flex-wrap"
              key={property}
            >
              <InputLabel
                htmlFor={`create-subdivision-grid-dimensions-${property}`}
                className="items-center"
                val={String(curGridDefinition[property])}
                onChange={(newVal) =>
                  onChange((curDefinition) => ({
                    ...curDefinition,
                    [property]: newVal,
                  }))
                }
                visibleLabel={property === "x" ? "Width" : "Height"}
              />
              <article className="flex justify-center items-center flex-col gap-2 flex-wrap">
                <IconBaseBtn
                  Icon={MinusIcon}
                  onClick={() =>
                    onChange((curDefinition) => ({
                      ...curDefinition,
                      [property]: curDefinition[property] - 1,
                    }))
                  }
                  size="xs"
                />
                <IconBaseBtn
                  Icon={PlusIcon}
                  onClick={() =>
                    onChange((curDefinition) => ({
                      ...curDefinition,
                      [property]: curDefinition[property] + 1,
                    }))
                  }
                  size="xs"
                />
              </article>
            </article>
          );
        })}
      </article>
    </article>
  );
}
