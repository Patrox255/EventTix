import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { login, type ApiErrorData, type ILoginRequestData } from "@/lib/http";
import { useMutation } from "@tanstack/react-query";
import type { AxiosError, AxiosResponse } from "axios";
import { client, router } from "@/main";
import { getAuthUserQueryKey } from "@/lib/queryKeys";
import FormWithErrorHandling, {
  type FormWithErrorHandlingSubmitFn,
} from "@/components/form/FormWithErrorHandling";
import InputLabel from "@/components/form/InputLabel";
import type { FormWithErrorHandlingDefaultValues } from "@/store/FormWithErrorHandlingCtx";
import { toast } from "sonner";
import { extractErrorData } from "@/lib/utils";
import FunctionalButton from "@/components/FunctionalButton";

const defaultLoginValues: FormWithErrorHandlingDefaultValues = {
  username: "testos",
  password: "Password1!",
};

export default function Login() {
  const {
    isPending,
    mutate,
    error: apiError,
  } = useMutation<
    AxiosResponse<string>,
    AxiosError<ApiErrorData>,
    ILoginRequestData
  >({
    mutationFn: login,
    onSuccess: (data) => {
      localStorage.setItem("access-token", data.data);
      client.invalidateQueries({ queryKey: getAuthUserQueryKey() });
      router.navigate("/");
      toast.success("Logged in successfully.");
    },
    onError: (e) => {
      const message = extractErrorData(e)?.error;
      toast.error(
        message ||
          "Failed to log in. Please check your credentials and try again.",
      );
    },
  });

  const handleLogin: FormWithErrorHandlingSubmitFn<void> = (data) => {
    mutate(data as unknown as ILoginRequestData);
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
            }}
          >
            <InputLabel
              fieldName="username"
              visibleName="Username"
              placeholder="your username"
            />
            <InputLabel
              fieldName="password"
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
