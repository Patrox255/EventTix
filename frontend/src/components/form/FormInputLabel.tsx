import { type ReactNode } from "react";
import FormWithErrorHandlingInputWrapperCtxProvider, {
  useFormWithErrorHandlingInputWrapperCtx,
} from "@/store/FormWithErrorHandlingInputWrapperCtx";
import { useFormWithErrorHandlingCtx } from "@/store/FormWithErrorHandlingCtx";
import InputLabel from "../generic/InputLabel";
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "../ui/select";

type FormInputLabelOption = {
  value: string;
  label: string;
};

type props = {
  fieldName: string;
  visibleLabel?: ReactNode;
  options?: FormInputLabelOption[];
  // This is a bit of a hack, but it works. It is possible to use the same component for both input and select elements.
  type?: HTMLInputElement["type"] | "select";
} & React.InputHTMLAttributes<HTMLInputElement | HTMLSelectElement>;

const InputLabelInner = ({
  fieldName,
  visibleLabel,
  options,
  ...inputProps
}: props) => {
  const { rawFieldVal, setVal, visibleName } =
    useFormWithErrorHandlingInputWrapperCtx();
  const { formName } = useFormWithErrorHandlingCtx();
  const htmlFor = `form-field-${formName}-${fieldName}`;

  return (
    <>
      <InputLabel
        fieldName={fieldName}
        visibleLabel={visibleLabel ?? visibleName}
        htmlFor={htmlFor}
        onChange={(val) => setVal(val)}
        inputProps={{
          ...inputProps,
          // In case of using it as a select element, we need to hide the input element and show the select element instead.
          className:
            inputProps.type === "select" ? "hidden" : inputProps.className,
        }}
        val={rawFieldVal}
      >
        {inputProps.type === "select" && options && (
          <Select
            name={fieldName}
            value={rawFieldVal || ""}
            onValueChange={(val) => setVal(val)}
          >
            <SelectTrigger id={htmlFor}>
              <SelectValue placeholder="Select an option" />
            </SelectTrigger>
            <SelectContent
              className="max-h-60 overflow-y-auto"
              position="popper"
            >
              <SelectGroup className="max-h-60 overflow-y-auto">
                {options?.map((opt) => (
                  <SelectItem key={opt.value} value={opt.value}>
                    {opt.label}
                  </SelectItem>
                ))}
              </SelectGroup>
            </SelectContent>
          </Select>
        )}
      </InputLabel>
    </>
  );
};

export default function FormInputLabel({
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
