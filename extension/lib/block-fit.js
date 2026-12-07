export const BOARD_SIZE = 5;

export const PIECE_SHAPES = [
  { id: "bar2", cells: [[0, 0], [0, 1]], colorIdx: 0 },
  { id: "i3", cells: [[0, 0], [0, 1], [0, 2]], colorIdx: 1 },
  { id: "corner3", cells: [[0, 0], [1, 0], [1, 1]], colorIdx: 2 },
  { id: "square4", cells: [[0, 0], [0, 1], [1, 0], [1, 1]], colorIdx: 3 },
  { id: "l4", cells: [[0, 0], [1, 0], [2, 0], [2, 1]], colorIdx: 1 },
  { id: "t4", cells: [[0, 0], [0, 1], [0, 2], [1, 1]], colorIdx: 2 },
  { id: "s4", cells: [[0, 1], [0, 2], [1, 0], [1, 1]], colorIdx: 0 },
];

export function normalizeCells(cells) {
  const minR = Math.min(...cells.map(([r]) => r));
  const minC = Math.min(...cells.map(([, c]) => c));
  return cells
    .map(([r, c]) => [r - minR, c - minC])
    .sort((a, b) => a[0] - b[0] || a[1] - b[1]);
}

export function rotateCells(cells) {
  const rotated = cells.map(([r, c]) => [c, -r]);
  return normalizeCells(rotated);
}

export function createEmptyBoard() {
  return Array.from({ length: BOARD_SIZE }, () => Array(BOARD_SIZE).fill(-1));
}

export function cloneBoard(board) {
  return board.map((row) => row.slice());
}

export function canPlacePiece(board, cells, originRow, originCol) {
  if (!Array.isArray(cells) || cells.length === 0) return false;
  for (const [dr, dc] of cells) {
    const r = originRow + dr;
    const c = originCol + dc;
    if (r < 0 || r >= BOARD_SIZE || c < 0 || c >= BOARD_SIZE) return false;
    if (board[r][c] !== -1) return false;
  }
  return true;
}

/**
 * Forgiving "Smart Snap" placement helper:
 * First checks exact origin `(tapRow, tapCol)`. If that does not fit (e.g., user tapped the
 * middle of a shape or near the right/bottom edge), shifts the origin by each cell offset so
 * the tapped square becomes part of the placed piece whenever valid.
 */
export function findNearestValidPlacement(board, cells, tapRow, tapCol) {
  if (!Array.isArray(cells) || cells.length === 0) return null;
  if (canPlacePiece(board, cells, tapRow, tapCol)) {
    return { originRow: tapRow, originCol: tapCol, snapped: false };
  }
  let best = null;
  let bestDist = Infinity;
  for (const [dr, dc] of cells) {
    const candR = tapRow - dr;
    const candC = tapCol - dc;
    if (canPlacePiece(board, cells, candR, candC)) {
      const dist = Math.abs(dr) + Math.abs(dc);
      if (dist < bestDist) {
        bestDist = dist;
        best = { originRow: candR, originCol: candC, snapped: true };
      }
    }
  }
  return best;
}

export function placePiece(board, cells, originRow, originCol, colorIdx = 0) {
  if (!canPlacePiece(board, cells, originRow, originCol)) {
    return null;
  }
  const next = cloneBoard(board);
  for (const [dr, dc] of cells) {
    next[originRow + dr][originCol + dc] = colorIdx;
  }

  const clearedRows = [];
  const clearedCols = [];

  for (let r = 0; r < BOARD_SIZE; r += 1) {
    if (next[r].every((cell) => cell !== -1)) {
      clearedRows.push(r);
    }
  }
  for (let c = 0; c < BOARD_SIZE; c += 1) {
    let full = true;
    for (let r = 0; r < BOARD_SIZE; r += 1) {
      if (next[r][c] === -1) {
        full = false;
        break;
      }
    }
    if (full) clearedCols.push(c);
  }

  for (const r of clearedRows) {
    for (let c = 0; c < BOARD_SIZE; c += 1) next[r][c] = -1;
  }
  for (const c of clearedCols) {
    for (let r = 0; r < BOARD_SIZE; r += 1) next[r][c] = -1;
  }

  const linesCleared = clearedRows.length + clearedCols.length;
  const points = cells.length * 10 + linesCleared * 50;

  return { board: next, clearedRows, clearedCols, linesCleared, points };
}

export function hasAnyValidPlacement(board, cells) {
  let variant = normalizeCells(cells);
  for (let rot = 0; rot < 4; rot += 1) {
    for (let r = 0; r < BOARD_SIZE; r += 1) {
      for (let c = 0; c < BOARD_SIZE; c += 1) {
        if (canPlacePiece(board, variant, r, c)) return true;
      }
    }
    variant = rotateCells(variant);
  }
  return false;
}

export function createBlockFitRound(rng = Math.random) {
  // Pick 3 random starter pieces ensuring a fun mix of sizes
  const shuffled = [...PIECE_SHAPES].sort(() => rng() - 0.5);
  const pieces = shuffled.slice(0, 3).map((shape, idx) => ({
    uid: `piece_${idx}_${shape.id}`,
    shapeId: shape.id,
    cells: normalizeCells(shape.cells),
    colorIdx: shape.colorIdx,
    placed: false,
  }));

  // Lightly seed 4-6 warm starter blocks around edges while guaranteeing at least one piece fits cleanly
  const board = createEmptyBoard();
  const candidates = [];
  for (let r = 0; r < BOARD_SIZE; r += 1) {
    for (let c = 0; c < BOARD_SIZE; c += 1) {
      if (r === 0 || r === BOARD_SIZE - 1 || c === 0 || c === BOARD_SIZE - 1) {
        candidates.push([r, c]);
      }
    }
  }
  candidates.sort(() => rng() - 0.5);
  const seedTarget = 4 + Math.floor(rng() * 3);
  let placedSeeds = 0;
  for (const [r, c] of candidates) {
    if (placedSeeds >= seedTarget) break;
    board[r][c] = placedSeeds % 4;
    // Keep at least two pieces immediately placeable so the round never stalls on start
    const placeableCount = pieces.filter((p) => hasAnyValidPlacement(board, p.cells)).length;
    if (placeableCount < 3) {
      board[r][c] = -1;
    } else {
      placedSeeds += 1;
    }
  }

  return { board, pieces, score: 0, linesCleared: 0 };
}
