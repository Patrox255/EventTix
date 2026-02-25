import { Input } from "./ui/input";
import type { ReactNode } from "react";
import { Label } from "./ui/label";
import { cn } from "@/lib/utils";

export default function InputLabel({
  htmlFor,
  visibleLabel,
  fieldName,
  inputProps,
  onChange,
  val,
  className,
}: {
  htmlFor: string;
  visibleLabel?: ReactNode;
  fieldName?: string;
  inputProps?: React.InputHTMLAttributes<HTMLInputElement>;
  onChange?: (newVal: string) => void;
  val?: string;
  className?: string;
}) {
  const classNameToSet = cn("flex flex-col gap-2 items-center", className);

  return (
    <article className={classNameToSet}>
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
