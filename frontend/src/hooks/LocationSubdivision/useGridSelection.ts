import { getValidatedGridCellsAgainstGridDefinition } from "@/lib/utils";
import { LocationSectionCellsDrawingMode } from "@/store/LocationSubdivisionCreateCtx";
import { useEffect, useMemo, useState } from "react";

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
  onCommit: (
    cells: GridCell[],
    anchor: GridCell,
    isContinuousDrag: boolean,
  ) => void,
  onEdit: (cell: GridCell) => void,
  curMode: LocationSectionCellsDrawingMode,
  gridDefinition: { x: number; y: number },
) => {
  const [anchor, setAnchor] = useState<GridCell | null>(null);
  const [hover, setHover] = useState<GridCell | null>(null);
  const [isDragging, setIsDragging] = useState(false);

  useEffect(() => {
    const handleMouseUp = () => {
      if (isDragging) {
        setIsDragging(false);
        setAnchor(null);
      }
    };
    window.addEventListener("mouseup", handleMouseUp);
    return () => {
      window.removeEventListener("mouseup", handleMouseUp);
    };
  }, [isDragging]);

  const handleCellClick = (x: number, y: number) => {
    const clickedCell = { x, y };
    if (curMode === LocationSectionCellsDrawingMode.MANUAL) {
      onCommit([clickedCell], clickedCell, false);
      setIsDragging(true);
      // Set the anchor to the clicked cell for continuous drag selection. In case of someone not dragging and for example then changing
      // the drawing mode, we will still set the anchor to null in the mouseup event listener above, so that the next click will start
      // a new selection.
      setAnchor(clickedCell);
      return;
    }
    if (curMode === LocationSectionCellsDrawingMode.EDIT) {
      onEdit(clickedCell);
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
      onCommit(res, anchor, false);
      setAnchor(null);
      setHover(null);
    }
  };
  const handleCellHover = (
    x: number,
    y: number,
    isMouseDown: boolean = false,
  ) => {
    const hoveredCell = { x, y };
    if (
      curMode === LocationSectionCellsDrawingMode.MANUAL &&
      isMouseDown &&
      anchor
    ) {
      onCommit([hoveredCell], anchor, true);
    }
    setHover(hoveredCell);
  };
  const cancelSelection = () => {
    setAnchor(null);
    setIsDragging(false);
  };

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
