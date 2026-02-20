import Loader from "./Loader";

export default function LoaderWithText({
  text = "Loading...",
}: {
  text: string;
}) {
  return (
    <div className="flex items-center gap-2 flex-col justify-center">
      <Loader />
      <p className="text-sm text-muted-foreground animate-pulse">{text}</p>
    </div>
  );
}
