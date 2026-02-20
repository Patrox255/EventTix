import { cn } from "@/lib/utils";
import type { LucideIcon } from "lucide-react";

export default function IconBase({
  children,
  containerClassName = "",
  Icon,
  noBg = false,
}: {
  children?: React.ReactNode;
  containerClassName?: string;
  Icon: LucideIcon;
  noBg?: boolean;
}) {
  const containerClasses = cn(
    "p-2 rounded-lg",
    !noBg && "bg-primary/10",
    containerClassName,
  );
  return (
    <div className={containerClasses}>
      <Icon className="w-4 h-4 text-primary" />
      {children}
    </div>
  );
}
