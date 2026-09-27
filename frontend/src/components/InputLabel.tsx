import { Input } from "./ui/input";
import type { ReactNode } from "react";
import { Label } from "./ui/label";
import { cn } from "@/lib/utils";
import FieldValidationErrorAlert from "./FieldValidationErrorAlert";

export default function InputLabel({
  htmlFor,
  visibleLabel,
  fieldName,
  inputProps,
  onChange,
  val,
  className,
  children,
  errors,
}: {
  htmlFor: string;
  visibleLabel?: ReactNode;
  fieldName?: string;
  inputProps?: React.InputHTMLAttributes<HTMLInputElement>;
  onChange?: (newVal: string) => void;
  val?: string;
  className?: string;
  children?: ReactNode;
  errors?: string[];
}) {
  const classNameToSet = cn("flex flex-col gap-2 items-center", className);

  return (
    <article className={classNameToSet}>
      <Label htmlFor={htmlFor}>{visibleLabel}</Label>
      <div className="flex justify-center items-center gap-2">
        <Input
          name={fieldName}
          {...inputProps}
          onChange={(e) => onChange?.(e.currentTarget.value)}
          value={val ?? ""}
          id={htmlFor}
        />
        {children}
      </div>
      {errors && errors.length > 0 && (
        <FieldValidationErrorAlert
          errors={errors}
          fieldVisibleName={visibleLabel as string}
        />
      )}
    </article>
  );
}
