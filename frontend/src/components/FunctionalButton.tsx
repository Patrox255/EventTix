import { cn } from "@/lib/utils";
import { Button } from "./ui/button";

export default function FunctionalButton({
  children,
  disabled = false,
  className,
  type = "button",
  ...props
}: {
  children: React.ReactNode;
  className?: string;
  disabled?: boolean;
  type?: React.ButtonHTMLAttributes<HTMLButtonElement>["type"];
} & React.ComponentProps<typeof Button>) {
  className = cn(disabled ? "cursor-not-allowed" : "cursor-pointer", className);

  return (
    <Button type={type} disabled={disabled} {...props} className={className}>
      {children}
    </Button>
  );
}
