import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import {
  client,
  login,
  type IQueryClientMeta,
  type tanstackBackendErrorType,
} from "@/lib/http";
import { useMutation } from "@tanstack/react-query";
import type { AxiosResponse } from "axios";
import { router } from "@/main";
import { getAuthUserQueryKey } from "@/lib/queryKeys";
import FormWithErrorHandling, {
  type FormWithErrorHandlingSubmitFn,
} from "@/components/form/FormWithErrorHandling";
import FormInputLabel from "@/components/form/FormInputLabel";
import type { FormWithErrorHandlingDefaultValues } from "@/store/FormWithErrorHandlingCtx";
import { toast } from "sonner";
import { extractErrorData } from "@/lib/utils";
import FunctionalButton from "@/components/generic/FunctionalButton";
import type { LoginUserRequest } from "@/generated/api/types";
import { setAccessToken } from "@/lib/axios";

const defaultLoginValues: FormWithErrorHandlingDefaultValues = {
  username: "testos",
  password: "Password1!",
};

const PASSWORD_FIELD_NAME = "password";

export default function Login() {
  const {
    isPending,
    mutate,
    error: apiError,
  } = useMutation<
    AxiosResponse<string>,
    tanstackBackendErrorType,
    LoginUserRequest
  >({
    mutationFn: login,
    onSuccess: (data) => {
      setAccessToken(data.data);
      client.invalidateQueries({ queryKey: getAuthUserQueryKey() });
      router.navigate("/");
      toast.success("Logged in successfully.");
    },
    meta: {
      showToastError: true,
      defaultErrorMesssage: "Login failed. Please check your credentials.",
    } as IQueryClientMeta,
  });

  const handleLogin: FormWithErrorHandlingSubmitFn<void> = (data) => {
    mutate(data as unknown as LoginUserRequest);
  };

  return (
    <div className="flex items-center justify-center">
      <Card className="w-full max-w-md">
        <CardHeader>
          <CardTitle className="text-2xl text-center">Login</CardTitle>
        </CardHeader>
        <CardContent>
          <FormWithErrorHandling
            onSubmit={handleLogin}
            className="space-y-4"
            ctxProps={{
              formName: "login-form",
              apiError: extractErrorData(apiError),
              forcedFieldVals: defaultLoginValues,
              globalSaveFieldValsInLocalStorage: true,
              fieldsOmittedFromGlobalSave: [PASSWORD_FIELD_NAME],
            }}
          >
            <FormInputLabel
              fieldName="username"
              visibleName="Username"
              placeholder="your username"
            />
            <FormInputLabel
              fieldName={PASSWORD_FIELD_NAME}
              visibleName="Password"
              type="password"
            />
            <FunctionalButton
              type="submit"
              disabled={isPending}
              showLoadingStatusInstead={isPending}
              className="w-full"
            >
              Log in
            </FunctionalButton>
          </FormWithErrorHandling>
        </CardContent>
      </Card>
    </div>
  );
}
