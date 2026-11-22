import type { HTMLAttributes } from "react";
import EventTixIcon from "@/assets/eventtix-icon.svg?react";
import { cn } from "@/lib/utils";

type EventTixLogoProps = HTMLAttributes<HTMLSpanElement> & {
  variant?: "full" | "icon";
  iconClassName?: string;
  textClassName?: string;
};

/**
 * Renders the EventTix vector icon imported from `src/assets/eventtix-icon.svg`
 * via `vite-plugin-svgr` alongside a native TSX wordmark, both driven by live
 * shadcn CSS-variable tokens.
 */
export default function EventTixLogo({
  variant = "full",
  className,
  iconClassName,
  textClassName,
  ...props
}: EventTixLogoProps) {
  const isFull = variant === "full";

  return (
    <span
      className={cn(
        "inline-flex items-center gap-3 sm:gap-3.5 select-none",
        className,
      )}
      {...props}
    >
      <EventTixIcon
        aria-hidden={isFull || undefined}
        aria-label={isFull ? undefined : "EventTix"}
        className={cn(
          "h-full w-auto shrink-0 [--logo-primary:var(--brand-cyan)] [--logo-blue:var(--brand-blue)] [--logo-accent:var(--brand-accent)] [--logo-surface:var(--foreground)] dark:[--logo-surface:var(--card)]",
          iconClassName,
        )}
      />
      {isFull && (
        <span
          className={cn(
            "font-sans text-[2rem] sm:text-[2.3rem] font-extrabold tracking-[-0.035em] leading-none",
            textClassName,
          )}
        >
          <span className="text-foreground">Event</span>
          <span
            className="bg-clip-text text-transparent [--tix-start:var(--brand-cyan)] [--tix-end:var(--brand-blue)]"
            style={{
              backgroundImage:
                "linear-gradient(90deg, var(--tix-start) 0%, color-mix(in oklch, var(--tix-start) 55%, var(--tix-end)) 55%, color-mix(in oklch, var(--tix-start) 30%, var(--tix-end)) 100%)",
            }}
          >
            Tix
          </span>
        </span>
      )}
    </span>
  );
}
