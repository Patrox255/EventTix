import ErrorAlert from "./ErrorAlert";

export default function FieldValidationErrorAlert({
  fieldVisibleName,
  errors,
}: {
  fieldVisibleName: string;
  errors?: string[];
}) {
  return (
    <ErrorAlert
      title={fieldVisibleName + " not valid"}
      description={
        <ul>
          {errors?.map((error, index) => (
            <li key={index}>{error}</li>
          ))}
        </ul>
      }
    />
  );
}
