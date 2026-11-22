import {
  ensureSectionColorContrastOnLight,
  hexToRgba,
} from "@/lib/utils";
import { useIsDarkMode } from "@/hooks/useIsDarkMode";
import { motion } from "motion/react";

export const DEFAULT_CELL_SIZE = 24;
export const MIN_CELL_SIZE = 12;

export default function LocationSubdivisionGridCell({
  x,
  y,
  isHovered = false,
  cellSize = DEFAULT_CELL_SIZE,
  color: rawColor,
  overallIndex,
  delayByIndex = true,
  isPreviewCell = false,
}: {
  x: number;
  y: number;
  isHovered?: boolean;
  cellSize?: number;
  color: string;
  overallIndex?: number;
  delayByIndex?: boolean;
  isPreviewCell?: boolean;
}) {
  const isDark = useIsDarkMode();
  // In light mode the grid has a gray background, so pale section colors get darkened to stay visible.
  const color = isDark ? rawColor : ensureSectionColorContrastOnLight(rawColor);

  return (
    <motion.div
      className="absolute z-10"
      style={{
        left: x * cellSize,
        top: y * cellSize,
        width: cellSize,
        height: cellSize,
        opacity: isDark ? 0.5 : 0.8,
        border: `1px solid ${color}`,
        pointerEvents: "none",
      }}
      initial={false}
      animate={
        isHovered
          ? {
              backgroundColor: [
                hexToRgba(color, 0.3),
                hexToRgba(color, 0.7),
                hexToRgba(color, 0.3),
              ],
              scale: [1, 1.1, 1],
            }
          : {
              backgroundColor: isPreviewCell
                ? hexToRgba(color, 0.4)
                : hexToRgba(color, 0.5),
              scale: 1,
            }
      }
      transition={
        isHovered
          ? {
              duration: 1,
              repeat: Infinity,
              ease: "easeInOut",
              delay: overallIndex && delayByIndex ? overallIndex * 0.02 : 0,
            }
          : { duration: 0.2 }
      }
    />
  );
}
