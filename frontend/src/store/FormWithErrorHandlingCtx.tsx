/* eslint-disable react-refresh/only-export-components */
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import type { ApiErrorData } from "@/lib/http";
import { AlertCircleIcon } from "lucide-react";
import {
  createContext,
  useContext,
  useState,
  type ReactNode,
  type SetStateAction,
} from "react";

export type FormWithErrorHandlingDefaultValues = Record<string, string>;

interface IFormWithErrorHandlingCtxPropsPart {
  formName: string;
  forcedFieldVals?: FormWithErrorHandlingDefaultValues;
  globalSaveFieldValsInLocalStorage?: boolean;
  globalSaveFieldValsInSearchParams?: boolean;
}

type mainErrorType = string | null;
export type fieldErrorsVal = string[] | undefined;

export interface IFormWithErrorHandlingCtxProps extends IFormWithErrorHandlingCtxPropsPart {
  apiError: ApiErrorData | null;
  FormErrorComponent?: React.ComponentType<{ error: mainErrorType }>;
}

const DEFAULT_FORM_NAME = "unknown";
type fieldValsType = Record<string, string>;
type setFieldValsType = React.Dispatch<SetStateAction<fieldValsType>>;

export const FormWithErrorHandlingCtx = createContext<
  {
    mainError: mainErrorType;
    fieldErrors: Record<string, fieldErrorsVal>;
    fieldVals: fieldValsType;
    debouncedFieldVals: fieldValsType;
    setFieldVals: setFieldValsType;
    setDebouncedFieldVals: setFieldValsType;
  } & IFormWithErrorHandlingCtxPropsPart
>({
  mainError: null,
  fieldErrors: {},
  formName: DEFAULT_FORM_NAME,
  fieldVals: {},
  forcedFieldVals: {},
  debouncedFieldVals: {},
  setFieldVals: () => {},
  setDebouncedFieldVals: () => {},
});

export const useFormWithErrorHandlingCtx = () => {
  const contextVals = useContext(FormWithErrorHandlingCtx);
  if (contextVals.formName === DEFAULT_FORM_NAME) {
    throw new Error(
      "useFormWithErrorHandlingCtx must be used within a FormWithErrorHandlingCtxProvider",
    );
  }
  return contextVals;
};

const DefaultFormErrorComponent = ({ error }: { error: mainErrorType }) => (
  <Alert variant="destructive">
    <AlertCircleIcon />
    <AlertTitle>{error}</AlertTitle>
    <AlertDescription>
      Please make sure that you provided us with the correct information and try
      again.
    </AlertDescription>
  </Alert>
);

export default function FormWithErrorHandlingCtxProvider({
  apiError,
  children,
  FormErrorComponent = DefaultFormErrorComponent,
  ...ctxVals
}: {
  children: ReactNode;
} & IFormWithErrorHandlingCtxProps) {
  const mainError = apiError?.error || null;
  const fieldErrors = apiError?.errors || {};
  const [fieldVals, setFieldVals] = useState<fieldValsType>({});
  const [debouncedFieldVals, setDebouncedFieldVals] = useState<fieldValsType>(
    {},
  );

  return (
    <FormWithErrorHandlingCtx.Provider
      value={{
        mainError,
        fieldErrors,
        fieldVals,
        debouncedFieldVals,
        setDebouncedFieldVals,
        setFieldVals,
        ...ctxVals,
      }}
    >
      <article className="flex flex-col gap-4">
        {children}
        {mainError && <FormErrorComponent error={mainError} />}
      </article>
    </FormWithErrorHandlingCtx.Provider>
  );
}
