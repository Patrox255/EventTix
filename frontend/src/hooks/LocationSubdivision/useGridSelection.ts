import { getValidatedGridCellsAgainstGridDefinition } from "@/lib/utils";
import { LocationSectionCellsDrawingMode } from "@/store/LocationSubdivisionCreateCtx";
import { useMemo, useState } from "react";

export type GridCell = { x: number; y: number };

// Brasenham's line algorithm implementation to get all the grid cells between two points
const getLineCells = (p0: GridCell, p1: GridCell): GridCell[] => {
  const cells: GridCell[] = [];
  const dx = Math.abs(p1.x - p0.x);
  const dy = Math.abs(p1.y - p0.y);
  const sx = p0.x < p1.x ? 1 : -1;
  const sy = p0.y < p1.y ? 1 : -1;
  let err = dx - dy;
  const current = { ...p0 };

  while (true) {
    cells.push({ ...current });
    if (current.x === p1.x && current.y === p1.y) break;
    const e2 = 2 * err;
    if (e2 > -dy) {
      err -= dy;
      current.x += sx;
    }
    if (e2 < dx) {
      err += dx;
      current.y += sy;
    }
  }
  return cells;
};

const getRadiusCells = (center: GridCell, edge: GridCell): GridCell[] => {
  const cells: GridCell[] = [];
  const r2 = Math.pow(edge.x - center.x, 2) + Math.pow(edge.y - center.y, 2);
  const rCeil = Math.ceil(Math.sqrt(r2));

  for (let x = center.x - rCeil; x <= center.x + rCeil; x++) {
    for (let y = center.y - rCeil; y <= center.y + rCeil; y++) {
      const d2 = Math.pow(x - center.x, 2) + Math.pow(y - center.y, 2);
      if (d2 <= r2) {
        cells.push({ x, y });
      }
    }
  }
  return cells;
};

export const useGridSelection = (
  onCommit: (cells: GridCell[], anchor: GridCell) => void,
  curMode: LocationSectionCellsDrawingMode,
  gridDefinition: { x: number; y: number },
) => {
  const [anchor, setAnchor] = useState<GridCell | null>(null);
  const [hover, setHover] = useState<GridCell | null>(null);

  const handleCellClick = (x: number, y: number) => {
    const clickedCell = { x, y };
    if (curMode === LocationSectionCellsDrawingMode.MANUAL) {
      onCommit([clickedCell], clickedCell);
      return;
    }
    if (!anchor) {
      setAnchor(clickedCell);
    } else {
      const cells =
        curMode === LocationSectionCellsDrawingMode.LINE
          ? getLineCells(anchor, clickedCell)
          : getRadiusCells(anchor, clickedCell);
      const res = getValidatedGridCellsAgainstGridDefinition(
        cells,
        gridDefinition,
      );
      onCommit(res, anchor);
      setAnchor(null);
      setHover(null);
    }
  };
  const handleCellHover = (x: number, y: number) => {
    const hoveredCell = { x, y };
    setHover(hoveredCell);
  };
  const cancelSelection = () => setAnchor(null);

  const previewCells = useMemo(() => {
    if (!anchor || !hover) {
      return curMode === LocationSectionCellsDrawingMode.MANUAL && hover
        ? [hover]
        : [];
    }
    let cells: GridCell[] = [];
    if (curMode === LocationSectionCellsDrawingMode.LINE) {
      cells = getLineCells(anchor, hover);
    }
    if (curMode === LocationSectionCellsDrawingMode.RADIUS) {
      cells = getRadiusCells(anchor, hover);
    }
    return getValidatedGridCellsAgainstGridDefinition(cells, gridDefinition);
  }, [anchor, hover, curMode, gridDefinition]);

  return {
    anchor,
    previewCells,
    handleCellClick,
    handleCellHover,
    cancelSelection,
  };
};
