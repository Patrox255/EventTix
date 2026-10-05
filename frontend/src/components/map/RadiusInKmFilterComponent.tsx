import { Navigation } from "lucide-react";
import SearchResultsFilterContainer from "../search-results/SearchResultsFilterContainer";
import { Label } from "../ui/label";
import FunctionalButton from "../generic/FunctionalButton";
import { Slider } from "../ui/slider";

export default function RadiusInKmFilterComponent({
  radiusInKm,
  setRadiusInKm,
  className,
  defaultRadiusInKm,
}: {
  radiusInKm: number;
  setRadiusInKm: (val: number) => void;
  className?: string;
  defaultRadiusInKm: number;
}) {
  return (
    <SearchResultsFilterContainer className={className}>
      <div className="flex justify-between gap-4 items-center">
        <Label className="flex items-center gap-4">
          <Navigation className="w-4 h-4" /> Radius (km)
        </Label>
        <span className="text-sm font-medium">
          {isNaN(radiusInKm) ? "Disabled" : `${radiusInKm} km`}
        </span>
        <FunctionalButton
          variant="ghost"
          onClick={() =>
            isNaN(radiusInKm)
              ? setRadiusInKm(defaultRadiusInKm)
              : setRadiusInKm(NaN)
          }
        >
          {isNaN(radiusInKm) ? "Enable" : "Disable"}
        </FunctionalButton>
      </div>
      <Slider
        value={[radiusInKm || 10]}
        min={10}
        max={10000}
        step={10}
        onValueChange={([val]) => setRadiusInKm(val)}
      />
    </SearchResultsFilterContainer>
  );
}
