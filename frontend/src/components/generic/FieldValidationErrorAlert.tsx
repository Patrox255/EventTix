import ErrorAlert from "./ErrorAlert";

export default function FieldValidationErrorAlert({
  fieldVisibleName,
  errors,
}: {
  fieldVisibleName: string;
  errors?: string[];
}) {
  const distinctErrors = [...new Set(errors || [])];
  if (distinctErrors.length === 0) return null;
  return (
    <ErrorAlert
      title={`${fieldVisibleName} not valid`}
      description={
        <ul className="mt-2 flex flex-col gap-1.5">
          {distinctErrors.map((error, index) => (
            <li
              key={index}
              className="flex items-start gap-2 text-sm opacity-90 leading-snug"
            >
              <span className="mt-1.5 h-1.5 w-1.5 shrink-0 rounded-full bg-current opacity-60" />
              <span>{error}</span>
            </li>
          ))}
        </ul>
      }
    />
  );
}
