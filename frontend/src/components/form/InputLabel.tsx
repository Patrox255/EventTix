import { Input } from "../ui/input";
import type { ReactNode } from "react";
import { Label } from "../ui/label";
import FormWithErrorHandlingInputWrapperCtxProvider, {
  useFormWithErrorHandlingInputWrapperCtx,
} from "@/store/FormWithErrorHandlingInputWrapperCtx";
import { useFormWithErrorHandlingCtx } from "@/store/FormWithErrorHandlingCtx";

type props = {
  fieldName: string;
  visibleLabel?: ReactNode;
} & React.InputHTMLAttributes<HTMLInputElement>;

const InputLabelInner = ({ fieldName, visibleLabel, ...inputProps }: props) => {
  const { rawFieldVal, setVal, visibleName } =
    useFormWithErrorHandlingInputWrapperCtx();
  const { formName } = useFormWithErrorHandlingCtx();
  const htmlFor = `form-field-${formName}-${fieldName}`;

  return (
    <article className="flex flex-col gap-2">
      <Label htmlFor={htmlFor}>{visibleLabel ?? visibleName}</Label>
      <Input
        name={fieldName}
        {...inputProps}
        onChange={(e) => setVal(e.currentTarget.value)}
        value={rawFieldVal ?? ""}
        id={htmlFor}
      />
    </article>
  );
};

export default function InputLabel({
  fieldName,
  visibleName,
  ...props
}: props & {
  visibleName: string;
}) {
  return (
    <FormWithErrorHandlingInputWrapperCtxProvider
      name={fieldName}
      visibleName={visibleName}
    >
      <InputLabelInner fieldName={fieldName} {...props} />
    </FormWithErrorHandlingInputWrapperCtxProvider>
  );
}
