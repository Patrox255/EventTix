import { LocateIcon } from "lucide-react";
import FunctionalButton from "../generic/FunctionalButton";
import { useState } from "react";
import ErrorAlert from "../generic/ErrorAlert";
import { toast } from "sonner";
import { getUserLocationPromise } from "@/lib/utils";

export interface ILocationCoordinates {
  latitude: number;
  longitude: number;
}

export default function GetMyLocation({
  onCoordinatesRetrieved,
  onError,
}: {
  onCoordinatesRetrieved?: (coords: ILocationCoordinates) => void;
  onError?: (errorMsg: string) => void;
}) {
  const [errorMsg, setErrorMsg] = useState("");
  const setCoordinates = useState<ILocationCoordinates | undefined>(
    undefined,
  )[1];
  const [isLoading, setIsLoading] = useState(false);

  const handleGetLocation = async () => {
    setErrorMsg("");
    try {
      setIsLoading(true);
      const res = await getUserLocationPromise();
      setCoordinates(res);
      toast.info("Location retrieved successfully!");
      onCoordinatesRetrieved?.(res);
    } catch (error) {
      const msg = `${
        (error as Error)?.message ||
        "An unexpected error occurred while getting your location."
      } Please allow location access and try again.`;
      setErrorMsg(msg);
      toast.error(msg);
      onError?.(msg);
    }
    setIsLoading(false);
  };

  return (
    <div className="flex flex-col items-center justify-center gap-4">
      <FunctionalButton
        showLoadingStatusInstead={isLoading}
        onClick={handleGetLocation}
        disabled={isLoading}
      >
        <LocateIcon className="h-4 w-4" />
        Get my location
      </FunctionalButton>
      {errorMsg && (
        <ErrorAlert
          description={errorMsg}
          title="Failed to retrieve your location!"
        />
      )}
    </div>
  );
}
