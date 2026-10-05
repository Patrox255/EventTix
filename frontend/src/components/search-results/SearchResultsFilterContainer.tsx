import { cn } from "@/lib/utils";
import FieldValidationErrorAlert from "../generic/FieldValidationErrorAlert";
import type { ReactNode } from "react";

export default function SearchResultsFilterContainer({
  children,
  className,
  errors,
  entryName,
  customAlertFieldVisibleName,
}: {
  children: ReactNode;
  className?: string;
  errors?: Record<string, string[]>;
  entryName?: string;
  customAlertFieldVisibleName?: string;
}) {
  const relatedErrors = (errors && entryName && errors[entryName]) || undefined;
  return (
    <section
      className={cn(
        "grow flex justify-center items-center flex-col gap-4",
        className,
      )}
    >
      {children}
      {relatedErrors && (
        <FieldValidationErrorAlert
          fieldVisibleName={
            customAlertFieldVisibleName || entryName || "Unknown field"
          }
          errors={relatedErrors}
        />
      )}
    </section>
  );
}
