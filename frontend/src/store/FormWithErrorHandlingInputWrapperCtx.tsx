/* eslint-disable react-refresh/only-export-components */
import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useState,
  type ReactNode,
} from "react";
import {
  useFormWithErrorHandlingCtx,
  type fieldErrorsVal,
} from "./FormWithErrorHandlingCtx";
import { useSearchParams } from "react-router";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { AlertCircleIcon } from "lucide-react";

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
    <Alert variant="destructive">
      <AlertCircleIcon />
      <AlertTitle>{visibleName} not valid</AlertTitle>
      <AlertDescription>
        <ul>
          {errors?.map((error, index) => (
            <li key={index}>{error}</li>
          ))}
        </ul>
      </AlertDescription>
    </Alert>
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
  const [searchParams, setSearchParams] = useSearchParams();
  const val = fieldVals?.[name];
  const debouncedVal = debouncedFieldVals?.[name];
  const setVal = useCallback(
    (newVal: string) => {
      setFieldVals?.((prev) => ({ ...prev, [name]: newVal }));
    },
    [setFieldVals, name],
  );
  const setValInstantly = useCallback(
    (newVal: string) => {
      setVal(newVal);
      setDebouncedFieldVals?.((prev) => ({ ...prev, [name]: newVal }));
      if (saveFieldValInSearchParams)
        setSearchParams((prev) => {
          prev.set(`${formName}-${name}`, newVal);
          return prev;
        });
      if (saveFieldValInLocalStorage)
        localStorage.setItem(`${formName}-${name}`, newVal);
    },
    // Added this due to setSearchParams reference being changed upon re-render
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [
      setVal,
      setDebouncedFieldVals,
      saveFieldValInSearchParams,
      saveFieldValInLocalStorage,
      formName,
      name,
    ],
  );

  useEffect(() => {
    const debouncingTimer = setTimeout(() => {
      setValInstantly(val);
    }, 1000);
    return () => {
      clearTimeout(debouncingTimer);
    };
  }, [val, name, setDebouncedFieldVals, setValInstantly]);

  const forcedVal = forcedFieldVals?.[name];
  const hasTheValBeenInitialized = debouncedVal !== undefined;
  // I use this to prevent overriding the field val from search params or local storage with the forced val acting as a default value
  const [
    initializedUsingSearchParamsOrLocalStorage,
    setInitializedUsingSearchParamsOrLocalStorage,
  ] = useState(false);
  useEffect(() => {
    const valFromSearchParams = saveFieldValInSearchParams
      ? (searchParams.get(`${formName}-${name}`) ?? undefined)
      : undefined;
    const valFromLocalStorage = saveFieldValInLocalStorage
      ? (localStorage.getItem(`${formName}-${name}`) ?? undefined)
      : undefined;
    const val = hasTheValBeenInitialized
      ? forcedVal
      : valFromSearchParams || valFromLocalStorage || forcedVal;
    if (val !== undefined && !initializedUsingSearchParamsOrLocalStorage) {
      if (
        !hasTheValBeenInitialized &&
        (valFromSearchParams || valFromLocalStorage)
      ) {
        setInitializedUsingSearchParamsOrLocalStorage(true);
      }
      setValInstantly(val);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    forcedVal,
    formName,
    hasTheValBeenInitialized,
    name,
    saveFieldValInSearchParams,
    saveFieldValInLocalStorage,
    setValInstantly,
  ]);

  return (
    <FormWithErrorHandlingInputWrapperCtx.Provider
      value={{
        name,
        rawFieldVal: val,
        debouncedRawFieldVal: debouncedVal,
        setVal,
        setValInstantly,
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
