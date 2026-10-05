import { cn } from "@/lib/utils";
import type { IconBaseProps } from "./IconBase";
import IconBase from "./IconBase";
import Loader from "./Loader";

type IconBaseBtnVariant = "primary" | "ghost" | "outline";
type IconBaseBtnSize = "sm" | "md" | "lg" | "xs";
const variants: Record<IconBaseBtnVariant, string> = {
  primary: "bg-primary/10 text-primary hover:bg-primary/20 border-transparent",
  ghost:
    "bg-transparent text-muted-foreground hover:bg-muted hover:text-foreground border-transparent",
  outline:
    "bg-background border-input hover:bg-accent hover:text-accent-foreground border",
};

const sizes: Record<IconBaseBtnSize, string> = {
  xs: "p-0.5",
  sm: "p-1.5",
  md: "p-2",
  lg: "p-3",
};

export default function IconBaseBtn({
  variant = "primary",
  size = "md",
  className,
  disabled = false,
  showLoadingStatusInstead = false,
  Icon,
  onClick,
}: {
  variant?: IconBaseBtnVariant;
  size?: IconBaseBtnSize;
  className?: string;
  disabled?: boolean;
  showLoadingStatusInstead?: boolean;
  Icon: IconBaseProps["Icon"];
  onClick?: (event: React.MouseEvent<HTMLButtonElement, MouseEvent>) => void;
}) {
  return (
    <button
      className={cn(
        "flex items-center justify-center rounded-lg transition-all border",
        variants[variant],
        sizes[size],
        className,
        disabled && "opacity-50 cursor-not-allowed",
        !disabled && "cursor-pointer",
      )}
      onClick={(e) => {
        e.preventDefault();
        if (disabled) return;
        onClick?.(e);
      }}
    >
      {showLoadingStatusInstead ? <Loader /> : <IconBase noBg Icon={Icon} containerClassName={sizes[size]} />}
    </button>
  );
}
