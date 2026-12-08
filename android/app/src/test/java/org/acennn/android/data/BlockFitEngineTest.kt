package org.acennn.android.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BlockFitEngineTest {

    @Test
    fun `rotates i3 horizontally to vertical normalized cells`() {
        val bar = PIECE_SHAPES.first { it.id == "i3" }.cells
        val vertical = rotateCells(bar)
        assertEquals(listOf(BlockCell(0, 0), BlockCell(1, 0), BlockCell(2, 0)), vertical)
    }

    @Test
    fun `clears completed row and awards line clear points`() {
        val board = createEmptyBoard()
        for (c in 0 until BLOCK_FIT_BOARD_SIZE - 2) {
            board[0][c] = 1
        }
        val bar2 = PIECE_SHAPES.first { it.id == "bar2" }.cells
        assertTrue(canPlacePiece(board, bar2, 0, 3))
        val res = placePiece(board, bar2, 0, 3, colorIdx = 2)
        assertNotNull(res)
        assertEquals(listOf(0), res!!.clearedRows)
        assertEquals(1, res.linesCleared)
        assertTrue(res.board[0].all { it == -1 })
    }

    @Test
    fun `generated rounds always contain 3 placeable pieces`() {
        val rng = Random(99)
        repeat(10) {
            val round = createBlockFitRound(rng)
            assertEquals(BLOCK_FIT_BOARD_SIZE, round.board.size)
            assertEquals(3, round.pieces.size)
            round.pieces.forEach { piece ->
                assertTrue(hasAnyValidPlacement(round.board, piece.cells))
            }
        }
    }

    @Test
    fun `smart snap shifts piece origin when tapping right edge`() {
        val board = createEmptyBoard()
        val bar2 = PIECE_SHAPES.first { it.id == "bar2" }.cells
        val snap = findNearestValidPlacement(board, bar2, 0, 4)
        assertNotNull(snap)
        assertTrue(snap!!.snapped)
        assertEquals(0, snap.originRow)
        assertEquals(3, snap.originCol)
    }

    @Test
    fun `drag shadow preview snaps cleanly and flags line clears`() {
        val board = createEmptyBoard()
        board[0][0] = 0
        board[0][1] = 0
        board[0][2] = 0
        val bar2 = PIECE_SHAPES.first { it.id == "bar2" }.cells
        val shadow = computeDragShadowPreview(board, bar2, 0.1f, 3.2f)
        assertNotNull(shadow)
        assertTrue(shadow!!.isValid)
        assertEquals(0, shadow.originRow)
        assertEquals(3, shadow.originCol)
        assertTrue(shadow.willClearRows.contains(0))

        val outside = computeDragShadowPreview(board, bar2, 8.0f, 1.0f)
        assertEquals(null, outside)
    }
}
