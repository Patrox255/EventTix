import {
  getLocationSectionSubdivisionById,
  type ILocationDto,
  type ILocationSectionSubdivisionDto,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { Card, CardContent } from "../ui/card";
import { useQuery } from "@tanstack/react-query";
import { getLocationSectionSubdivisionByIdQueryKey } from "@/lib/queryKeys";
import { extractErrorData } from "@/lib/utils";
import { Skeleton } from "../ui/skeleton";
import ErrorAlert from "../ErrorAlert";
import { useState } from "react";
import { motion } from "motion/react";
import LocationSubdivisionGridSection from "./LocationSubdivisionGridSection";

export default function LocationSubdivision({
  location,
}: {
  location: ILocationDto;
}) {
  const [subdivisionIndex, setSubdivisionIndex] = useState(0);
  const setSubdivisionIndexSafe = (index: number) => {
    if (index >= 0 && index < location.subdivisionIds.length) {
      setSubdivisionIndex(index);
    }
  };

  const locationSectionSubdivisionId =
    location.subdivisionIds.length > 0
      ? location.subdivisionIds[subdivisionIndex]
      : "";

  const {
    data: locationSectionSubdivision,
    error,
    isLoading,
  } = useQuery<ILocationSectionSubdivisionDto, tanstackBackendErrorType>({
    queryKey: getLocationSectionSubdivisionByIdQueryKey(
      locationSectionSubdivisionId,
    ),
    queryFn: ({ signal }) =>
      getLocationSectionSubdivisionById(locationSectionSubdivisionId, signal),
    enabled: location.subdivisionIds.length > 0,
  });

  const errorData = extractErrorData(error);

  if (isLoading) {
    return (
      <div>
        {Array.from({ length: 6 }).map((_, index) => (
          <Skeleton key={index} className="h-4 w-[500px] mb-4" />
        ))}
      </div>
    );
  }

  if (errorData) {
    return (
      <ErrorAlert
        title={"Location subdivision loading error"}
        description={
          errorData.error ||
          "An error occurred while loading location subdivision details."
        }
      />
    );
  }

  const gridDefinitionDimensions = [
    locationSectionSubdivision?.gridDefinition.x || 0,
    locationSectionSubdivision?.gridDefinition.y || 0,
  ];

  return (
    <Card>
      <CardContent>
        <motion.div
          className={`subdivision-grid-container relative`}
          animate={{
            width: gridDefinitionDimensions[0] * 24,
            height: gridDefinitionDimensions[1] * 24,
          }}
        >
          <motion.div
            className={`absolute top-0 left-0 z-20`}
            style={{
              backgroundImage: `radial-gradient(circle, #cbd5e1 1px, transparent 1px)`,
              backgroundSize: "24px 24px",
            }}
            animate={{
              width: gridDefinitionDimensions[0] * 24,
              height: gridDefinitionDimensions[1] * 24,
            }}
          />
          {locationSectionSubdivision?.seatedSections.map((section) => (
            <LocationSubdivisionGridSection
              key={`seated-section-${section.id}`}
              id={section.id}
              cells={section.gridCells}
              color={section.color}
            />
          ))}
          {locationSectionSubdivision?.standingSections.map((section) => (
            <LocationSubdivisionGridSection
              key={`standing-section-${section.id}`}
              id={section.id}
              cells={section.gridCells}
              color={section.color}
            />
          ))}
        </motion.div>
      </CardContent>
    </Card>
  );
}
