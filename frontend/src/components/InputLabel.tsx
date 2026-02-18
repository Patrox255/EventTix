import { Input } from "./ui/input";
import type { ReactNode } from "react";
import { Label } from "./ui/label";

export default function InputLabel({
  htmlFor,
  visibleLabel,
  fieldName,
  inputProps,
  onChange,
  val,
}: {
  htmlFor: string;
  visibleLabel?: ReactNode;
  fieldName?: string;
  inputProps?: React.InputHTMLAttributes<HTMLInputElement>;
  onChange?: (newVal: string) => void;
  val?: string;
}) {
  return (
    <article className="flex flex-col gap-2 items-center">
      <Label htmlFor={htmlFor}>{visibleLabel}</Label>
      <Input
        name={fieldName}
        {...inputProps}
        onChange={(e) => onChange?.(e.currentTarget.value)}
        value={val ?? ""}
        id={htmlFor}
      />
    </article>
  );
}
