/* eslint-disable react-refresh/only-export-components */
import ErrorAlert from "@/components/generic/ErrorAlert";
import type { ApiErrorData } from "@/lib/http";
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
  // This is useful when we want to save most fields in localStorage or search params, but not all of them.
  // For example, we might want to save the username but not the password, just like it works in the login form.
  fieldsOmittedFromGlobalSave?: string[];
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
  <ErrorAlert
    description="Please make sure that you provided us with the correct information and try
      again."
    title={error || "An error occurred"}
  />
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
