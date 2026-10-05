import { cn } from "@/lib/utils";
import { Button } from "../ui/button";
import Loader from "./Loader";
import { forwardRef } from "react";

const FunctionalButton = forwardRef<
  HTMLButtonElement,
  {
    children: React.ReactNode;
    className?: string;
    disabled?: boolean;
    showLoadingStatusInstead?: boolean;
    type?: React.ButtonHTMLAttributes<HTMLButtonElement>["type"];
  } & React.ComponentProps<typeof Button>
>(
  (
    {
      children,
      disabled = false,
      className,
      type = "button",
      showLoadingStatusInstead = false,
      ...props
    },
    ref,
  ) => {
    className = cn(
      disabled ? "cursor-not-allowed" : "cursor-pointer",
      className,
    );

    return (
      <Button
        type={type}
        disabled={disabled}
        {...props}
        className={className}
        ref={ref}
      >
        {showLoadingStatusInstead ? <Loader /> : children}
      </Button>
    );
  },
);

export default FunctionalButton;
