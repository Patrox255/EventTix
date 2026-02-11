import FormWithErrorHandlingCtxProvider, {
  type IFormWithErrorHandlingCtxProps,
} from "@/store/FormWithErrorHandlingCtx";
import type { ReactNode } from "react";

export type FormWithErrorHandlingSubmitFn<T> = (
  data: Record<string, FormDataEntryValue>,
) => T;

export default function FormWithErrorHandling<T>({
  children,
  onSubmit,
  ctxProps,
  ...props
}: {
  children?: ReactNode;
  onSubmit?: FormWithErrorHandlingSubmitFn<T>;
  ctxProps: IFormWithErrorHandlingCtxProps;
} & Omit<React.FormHTMLAttributes<HTMLFormElement>, "onSubmit">) {
  const onSubmitInner = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const formData = new FormData(e.currentTarget);
    const obj = Object.fromEntries(formData.entries());
    onSubmit?.(obj);
  };

  return (
    <FormWithErrorHandlingCtxProvider {...ctxProps}>
      <form
        onSubmit={onSubmitInner}
        className="flex flex-col gap-4 justify-center items-center w-full"
        {...props}
      >
        {children}
      </form>
    </FormWithErrorHandlingCtxProvider>
  );
}
