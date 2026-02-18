/* eslint-disable react-refresh/only-export-components */
import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  type ReactNode,
} from "react";
import {
  useFormWithErrorHandlingCtx,
  type fieldErrorsVal,
} from "./FormWithErrorHandlingCtx";
import useManageDebouncedAndSavedVal from "@/hooks/useManageDebouncedAndSavedVal";
import FieldValidationErrorAlert from "@/components/FieldValidationErrorAlert";

interface IFormWithErrorHandlingInputWrapperCtxProps {
  name: string;
  visibleName: string;
}

interface IFormWithErrorHandlingInputWrapperCtx extends IFormWithErrorHandlingInputWrapperCtxProps {
  rawFieldVal: string;
  debouncedRawFieldVal: string;
  setVal: (val: string) => void;
  setValInstantly: (val: string) => void;
}

const DEFAULT_INPUT_WRAPPER_CTX_INPUT_NAME = "unknown";
export const FormWithErrorHandlingInputWrapperCtx =
  createContext<IFormWithErrorHandlingInputWrapperCtx>({
    name: DEFAULT_INPUT_WRAPPER_CTX_INPUT_NAME,
    rawFieldVal: "",
    debouncedRawFieldVal: "",
    setVal: () => {},
    setValInstantly: () => {},
    visibleName: DEFAULT_INPUT_WRAPPER_CTX_INPUT_NAME,
  });

export const useFormWithErrorHandlingInputWrapperCtx = () => {
  const contextVals = useContext(FormWithErrorHandlingInputWrapperCtx);
  if (contextVals.name === DEFAULT_INPUT_WRAPPER_CTX_INPUT_NAME) {
    throw new Error(
      "useFormWithErrorHandlingInputWrapperCtx must be used within a FormWithErrorHandlingInputWrapperCtxProvider",
    );
  }
  return contextVals;
};

export type FieldErrorsComponentType = React.ComponentType<{
  errors: fieldErrorsVal;
}>;
const DefaultFormErrorComponent: FieldErrorsComponentType = ({ errors }) => {
  const { visibleName } = useContext(FormWithErrorHandlingInputWrapperCtx);

  return (
    <FieldValidationErrorAlert fieldVisibleName={visibleName} errors={errors} />
  );
};

export default function FormWithErrorHandlingInputWrapperCtxProvider({
  children,
  name,
  saveFieldValsInSearchParamsProps,
  saveFieldValsInLocalStorageProps,
  FieldErrorsComponent = DefaultFormErrorComponent,
  ...props
}: {
  children: ReactNode;
  saveFieldValsInLocalStorageProps?: boolean;
  saveFieldValsInSearchParamsProps?: boolean;
  FieldErrorsComponent?: FieldErrorsComponentType;
} & IFormWithErrorHandlingInputWrapperCtxProps) {
  const {
    setFieldVals,
    setDebouncedFieldVals,
    fieldVals,
    debouncedFieldVals,
    forcedFieldVals,
    globalSaveFieldValsInSearchParams,
    globalSaveFieldValsInLocalStorage,
    formName,
    fieldErrors,
  } = useFormWithErrorHandlingCtx();
  const validationErrors = fieldErrors[name];
  const saveFieldValInLocalStorage =
    saveFieldValsInLocalStorageProps ?? globalSaveFieldValsInLocalStorage;
  const saveFieldValInSearchParams =
    saveFieldValsInSearchParamsProps ?? globalSaveFieldValsInSearchParams;
  const val = fieldVals?.[name];
  const debouncedVal = debouncedFieldVals?.[name];
  const setValStable = useCallback(
    (newVal: string) => {
      setFieldVals?.((prev) => ({ ...prev, [name]: newVal }));
    },
    [setFieldVals, name],
  );
  const setValDebouncedStable = useCallback(
    (newVal: string) => {
      setDebouncedFieldVals?.((prev) => ({ ...prev, [name]: newVal }));
    },
    [name, setDebouncedFieldVals],
  );

  const forcedVal = forcedFieldVals?.[name];
  const { setValInstantlyStable } = useManageDebouncedAndSavedVal({
    val,
    debouncedVal,
    setValStable,
    setValDebouncedStable,
    saveValInLocalStorage: saveFieldValInLocalStorage,
    saveValInSearchParams: saveFieldValInSearchParams,
    entryName: `${formName}-${name}`,
    defaultValIfNotSavedAtAll: forcedVal,
  });

  console.log(
    `Rendering input wrapper for ${name} with val: ${val} and debouncedVal: ${debouncedVal}`,
  );
  useEffect(() => {
    console.log(forcedVal);
  }, [forcedVal]);

  return (
    <FormWithErrorHandlingInputWrapperCtx.Provider
      value={{
        name,
        rawFieldVal: val,
        debouncedRawFieldVal: debouncedVal,
        setVal: setValStable,
        setValInstantly: setValInstantlyStable,
        ...props,
      }}
    >
      {children}
      {validationErrors && validationErrors.length > 0 && (
        <FieldErrorsComponent errors={validationErrors} />
      )}
    </FormWithErrorHandlingInputWrapperCtx.Provider>
  );
}
