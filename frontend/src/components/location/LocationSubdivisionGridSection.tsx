import type { ILocationGridCell } from "@/lib/http";

export default function LocationSubdivisionGridSection({
  id,
  cells,
  color,
  cellSize = 24,
}: {
  id: string;
  cells: ILocationGridCell[];
  color: string;
  cellSize?: number;
}) {
  return cells.map((cell) => (
    <div
      key={`${id}-${cell.x}-${cell.y}`}
      className="absolute z-10 opacity-40"
      style={{
        left: cell.x * cellSize,
        top: cell.y * cellSize,
        width: cellSize,
        height: cellSize,
        backgroundColor: color,
        opacity: 0.5,
        border: `1px solid ${color}`,
      }}
    />
  ));
}
