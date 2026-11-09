/* eslint-disable react-refresh/only-export-components */
import ErrorAlert from "@/components/generic/ErrorAlert";
import { INPUT_LABEL_CHECKBOX_CHECKED_STRING } from "@/components/generic/InputLabel";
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

/**
 * This function preapres formData inside function passed to FormWithErrorHandling onSubmit prop for submission to backend.
 * It is intended to change all of the checkbox fields to boolean values, since FormDataEntryValue is always a string.
 */
export const prepareCheckBoxFieldsForFormSubmission = <
  TData extends Record<string, FormDataEntryValue>,
  TCheckBoxKeys extends keyof TData,
>(
  formData: TData,
  checkBoxFields: TCheckBoxKeys[],
): Omit<TData, TCheckBoxKeys> & Record<TCheckBoxKeys, boolean> => {
  const result: Record<string, unknown> = {};

  for (const [key, value] of Object.entries(formData)) {
    if (checkBoxFields.includes(key as TCheckBoxKeys)) {
      result[key] = value === INPUT_LABEL_CHECKBOX_CHECKED_STRING;
    } else {
      result[key] = value;
    }
  }

  return result as Omit<TData, TCheckBoxKeys> & Record<TCheckBoxKeys, boolean>;
};

/**
 * This function prepares forced field values for form rendering in terms of checkbox fields.
 * As forced field values are required to be strings, this function converts incoming boolean values to the string "on" for
 * checked checkboxes and an empty string for unchecked checkboxes, which is then appropriately handled within the InputLabel component if
 * its type is "checkbox".
 */
export const prepareForcedFieldValsForFormRenderingInTermsOfCheckboxFields: <
  TKey extends string,
>(
  defaultValues: Record<TKey, string | boolean>,
  checkBoxFields: string[],
) => Record<string, string> = (defaultValues, checkBoxFields) => {
  const result: Record<string, string> = {};

  for (const [key, value] of Object.entries(defaultValues)) {
    if (checkBoxFields.includes(key)) {
      result[key] =
        typeof value === "boolean" && value === true
          ? INPUT_LABEL_CHECKBOX_CHECKED_STRING
          : "";
    } else {
      result[key] = value as string;
    }
  }

  return result;
};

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
