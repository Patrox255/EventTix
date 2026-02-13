import { cn } from "@/lib/utils";
import { Button } from "./ui/button";
import { Loader2 } from "lucide-react";

export default function FunctionalButton({
  children,
  disabled = false,
  className,
  type = "button",
  showLoadingStatusInstead = false,
  ...props
}: {
  children: React.ReactNode;
  className?: string;
  disabled?: boolean;
  showLoadingStatusInstead?: boolean;
  type?: React.ButtonHTMLAttributes<HTMLButtonElement>["type"];
} & React.ComponentProps<typeof Button>) {
  className = cn(disabled ? "cursor-not-allowed" : "cursor-pointer", className);

  return (
    <Button type={type} disabled={disabled} {...props} className={className}>
      {showLoadingStatusInstead ? (
        <Loader2 className="animate-spin h-4 w-4" />
      ) : (
        children
      )}
    </Button>
  );
}
