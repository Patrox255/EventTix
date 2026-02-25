import { cn } from "@/lib/utils";
import type { LucideIcon } from "lucide-react";

export interface IconBaseProps {
  containerClassName?: string;
  Icon: LucideIcon;
  noBg?: boolean;
}

export default function IconBase({
  children,
  containerClassName = "",
  Icon,
  noBg = false,
  className,
}: IconBaseProps & {
  children?: React.ReactNode;
  className?: string;
}) {
  const containerClasses = cn(
    "p-2 rounded-lg",
    !noBg && "bg-primary/10",
    containerClassName,
  );
  const iconClasses = cn("w-4 h-4 text-primary", className);
  return (
    <div className={containerClasses}>
      <Icon className={iconClasses} />
      {children}
    </div>
  );
}
