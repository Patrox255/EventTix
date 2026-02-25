import { Skeleton } from "../ui/skeleton";

export default function LocationSubdivisionSkeleton() {
  return (
    <div>
      {Array.from({ length: 6 }).map((_, index) => (
        <Skeleton key={index} className="h-4 w-[500px] mb-4" />
      ))}
    </div>
  );
}
