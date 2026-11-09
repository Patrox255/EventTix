import FormWithErrorHandling, {
  type FormWithErrorHandlingSubmitFn,
} from "@/components/form/FormWithErrorHandling";
import FormInputLabel from "@/components/form/FormInputLabel";
import FunctionalButton from "@/components/generic/FunctionalButton";
import type { ApiErrorData } from "@/lib/http";
import type {
  CreateOrderBillingDetailsRequest,
  OrderBillingDetailsDto,
} from "@/generated/api/types";
import {
  prepareCheckBoxFieldsForFormSubmission,
  prepareForcedFieldValsForFormRenderingInTermsOfCheckboxFields,
} from "@/store/FormWithErrorHandlingCtx";
import countries from "i18n-iso-countries";
import enLocale from "i18n-iso-countries/langs/en.json";
import { useMemo } from "react";

countries.registerLocale(enLocale);
const IS_DEFAULT_FIELD_NAME = "isDefault";

function WrappedInput(props: React.ComponentProps<typeof FormInputLabel>) {
  return (
    <div className="flex flex-col w-full gap-4">
      <FormInputLabel {...props} />
    </div>
  );
}

export default function OrderBillingDetailsForm({
  initialData,
  onSubmit,
  isPending,
  apiError,
}: {
  initialData?: OrderBillingDetailsDto;
  onSubmit: (data: CreateOrderBillingDetailsRequest) => void;
  isPending: boolean;
  apiError: ApiErrorData | null;
}) {
  const handleSubmit: FormWithErrorHandlingSubmitFn<void> = (formData) => {
    const parsedData = prepareCheckBoxFieldsForFormSubmission(formData, [
      IS_DEFAULT_FIELD_NAME,
    ]);
    onSubmit(parsedData as unknown as CreateOrderBillingDetailsRequest);
  };

  const defaultValues = initialData
    ? {
        ...prepareForcedFieldValsForFormRenderingInTermsOfCheckboxFields(
          { ...initialData, id: initialData.id.toString() },
          [IS_DEFAULT_FIELD_NAME],
        ),
      }
    : undefined;

  const countryOptions = useMemo(() => {
    const countryObj = countries.getNames("en", { select: "official" });
    return Object.entries(countryObj)
      .map(([code, name]) => ({
        value: code,
        label: name,
      }))
      .sort((a, b) => a.label.localeCompare(b.label, "en"));
  }, []);

  return (
    <FormWithErrorHandling
      onSubmit={handleSubmit}
      className="w-full max-w-2xl mx-auto space-y-4"
      ctxProps={{
        formName: "billing-details-form",
        apiError: apiError,
        forcedFieldVals: defaultValues as Record<string, string>,
      }}
    >
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4 w-full">
        <WrappedInput fieldName="firstName" visibleName="First Name" />
        <WrappedInput fieldName="lastName" visibleName="Last Name" />
        <WrappedInput fieldName="email" visibleName="Email" type="email" />
        <WrappedInput
          fieldName="phoneNumber"
          visibleName="Phone Number"
          placeholder="+48..."
        />
        <WrappedInput
          fieldName="country"
          visibleName="Country"
          type="select"
          options={countryOptions}
        />
        <WrappedInput fieldName="city" visibleName="City" />
        <WrappedInput fieldName="postalCode" visibleName="Postal Code" />
        <WrappedInput fieldName="street" visibleName="Street Address" />
        <WrappedInput
          fieldName="state"
          visibleName="State / Province (Optional)"
        />
        <div className="md:col-span-2 grid grid-cols-1 md:grid-cols-2 gap-4 border-t pt-4 mt-2">
          <WrappedInput
            fieldName="companyName"
            visibleName="Company Name (Optional)"
          />
          <WrappedInput
            fieldName="taxId"
            visibleName="Tax ID / NIP (Optional)"
          />
        </div>
        <div className="md:col-span-2 flex items-center justify-center py-2">
          <WrappedInput
            fieldName="isDefault"
            visibleName="Set as default billing address"
            type="checkbox"
            className="flex-row-reverse justify-end gap-3"
          />
        </div>
      </div>

      <FunctionalButton
        type="submit"
        disabled={isPending}
        showLoadingStatusInstead={isPending}
        className="w-full mt-6"
      >
        {initialData ? "Save Changes" : "Add Billing Details"}
      </FunctionalButton>
    </FormWithErrorHandling>
  );
}
