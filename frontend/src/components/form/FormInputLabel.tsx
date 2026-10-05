import { type ReactNode } from "react";
import FormWithErrorHandlingInputWrapperCtxProvider, {
  useFormWithErrorHandlingInputWrapperCtx,
} from "@/store/FormWithErrorHandlingInputWrapperCtx";
import { useFormWithErrorHandlingCtx } from "@/store/FormWithErrorHandlingCtx";
import InputLabel from "../generic/InputLabel";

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
    <>
      <InputLabel
        fieldName={fieldName}
        visibleLabel={visibleLabel ?? visibleName}
        htmlFor={htmlFor}
        onChange={(val) => setVal(val)}
        inputProps={inputProps}
        val={rawFieldVal}
      />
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
