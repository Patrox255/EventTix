import ErrorAlert from "@/components/generic/ErrorAlert";

export default function NotFound() {
  return (
    <header className="flex justify-center items-center">
      <ErrorAlert
        title="Could not find the specified resource"
        description="The requested resource was not found on the server."
      />
    </header>
  );
}
