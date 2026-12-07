import { describe, it } from "node:test";
import assert from "node:assert/strict";
import {
  BOARD_SIZE,
  PIECE_SHAPES,
  createEmptyBoard,
  rotateCells,
  canPlacePiece,
  findNearestValidPlacement,
  placePiece,
  hasAnyValidPlacement,
  createBlockFitRound,
} from "../extension/lib/block-fit.js";

describe("Mini Block-Fit visuospatial engine", () => {
  it("rotates shapes 90 degrees clockwise normalized to (0,0)", () => {
    const bar = PIECE_SHAPES.find((s) => s.id === "i3").cells; // 1x3 horizontal
    const vertical = rotateCells(bar);
    assert.deepEqual(vertical, [[0, 0], [1, 0], [2, 0]]);
  });

  it("clears full rows and columns and awards points", () => {
    const board = createEmptyBoard();
    for (let c = 0; c < BOARD_SIZE - 2; c += 1) {
      board[0][c] = 1;
    }
    const bar2 = PIECE_SHAPES.find((s) => s.id === "bar2").cells;
    assert.equal(canPlacePiece(board, bar2, 0, 3), true);
    const res = placePiece(board, bar2, 0, 3, 2);
    assert.ok(res);
    assert.deepEqual(res.clearedRows, [0]);
    assert.equal(res.linesCleared, 1);
    assert.equal(res.board[0].every((v) => v === -1), true);
  });

  it("creates solvable 5x5 rounds where every starter piece has a valid placement", () => {
    for (let i = 0; i < 10; i += 1) {
      const round = createBlockFitRound();
      assert.equal(round.board.length, BOARD_SIZE);
      assert.equal(round.pieces.length, 3);
      for (const piece of round.pieces) {
        assert.equal(hasAnyValidPlacement(round.board, piece.cells), true);
      }
    }
  });

  it("supports forgiving smart-snap placement when user taps right edge or inner cell", () => {
    const board = createEmptyBoard();
    const bar2 = PIECE_SHAPES.find((s) => s.id === "bar2").cells; // [0,0], [0,1]
    assert.equal(canPlacePiece(board, bar2, 0, 4), false);
    const snap = findNearestValidPlacement(board, bar2, 0, 4);
    assert.ok(snap);
    assert.equal(snap.snapped, true);
    assert.equal(snap.originRow, 0);
    assert.equal(snap.originCol, 3);
  });
});
