package org.acennn.android.data

import kotlin.random.Random

const val BLOCK_FIT_BOARD_SIZE = 5

data class BlockCell(
    val row: Int,
    val col: Int,
)

data class PolyominoShape(
    val id: String,
    val cells: List<BlockCell>,
    val colorIdx: Int,
)

data class BlockFitPiece(
    val uid: String,
    val shapeId: String,
    val cells: List<BlockCell>,
    val colorIdx: Int,
    val placed: Boolean = false,
)

data class BlockFitPlacementResult(
    val board: List<IntArray>,
    val clearedRows: List<Int>,
    val clearedCols: List<Int>,
    val linesCleared: Int,
    val points: Int,
)

data class BlockFitRound(
    val board: List<IntArray>,
    val pieces: List<BlockFitPiece>,
    val score: Int = 0,
    val linesCleared: Int = 0,
)

val PIECE_SHAPES: List<PolyominoShape> = listOf(
    PolyominoShape("bar2", listOf(BlockCell(0, 0), BlockCell(0, 1)), 0),
    PolyominoShape("i3", listOf(BlockCell(0, 0), BlockCell(0, 1), BlockCell(0, 2)), 1),
    PolyominoShape("corner3", listOf(BlockCell(0, 0), BlockCell(1, 0), BlockCell(1, 1)), 2),
    PolyominoShape("square4", listOf(BlockCell(0, 0), BlockCell(0, 1), BlockCell(1, 0), BlockCell(1, 1)), 3),
    PolyominoShape("l4", listOf(BlockCell(0, 0), BlockCell(1, 0), BlockCell(2, 0), BlockCell(2, 1)), 1),
    PolyominoShape("t4", listOf(BlockCell(0, 0), BlockCell(0, 1), BlockCell(0, 2), BlockCell(1, 1)), 2),
    PolyominoShape("s4", listOf(BlockCell(0, 1), BlockCell(0, 2), BlockCell(1, 0), BlockCell(1, 1)), 0),
)

fun normalizeCells(cells: List<BlockCell>): List<BlockCell> {
    val minR = cells.minOf { it.row }
    val minC = cells.minOf { it.col }
    return cells
        .map { BlockCell(it.row - minR, it.col - minC) }
        .sortedWith(compareBy<BlockCell> { it.row }.thenBy { it.col })
}

fun rotateCells(cells: List<BlockCell>): List<BlockCell> {
    val rotated = cells.map { BlockCell(it.col, -it.row) }
    return normalizeCells(rotated)
}

fun createEmptyBoard(): List<IntArray> {
    return List(BLOCK_FIT_BOARD_SIZE) { IntArray(BLOCK_FIT_BOARD_SIZE) { -1 } }
}

fun cloneBoard(board: List<IntArray>): List<IntArray> {
    return board.map { it.copyOf() }
}

data class SmartSnapPlacement(
    val originRow: Int,
    val originCol: Int,
    val snapped: Boolean,
)

data class DragShadowPreview(
    val originRow: Int,
    val originCol: Int,
    val cells: Set<Pair<Int, Int>>,
    val isValid: Boolean,
    val willClearRows: Set<Int> = emptySet(),
    val willClearCols: Set<Int> = emptySet(),
)

fun canPlacePiece(
    board: List<IntArray>,
    cells: List<BlockCell>,
    originRow: Int,
    originCol: Int,
): Boolean {
    if (cells.isEmpty()) return false
    for (cell in cells) {
        val r = originRow + cell.row
        val c = originCol + cell.col
        if (r !in 0 until BLOCK_FIT_BOARD_SIZE || c !in 0 until BLOCK_FIT_BOARD_SIZE) {
            return false
        }
        if (board[r][c] != -1) return false
    }
    return true
}

/**
 * Forgiving "Smart Snap" placement helper: tries (tapRow, tapCol) directly first,
 * then checks nearby anchor offsets so tapping any cell of the intended shape near an edge snaps in.
 */
fun findNearestValidPlacement(
    board: List<IntArray>,
    cells: List<BlockCell>,
    tapRow: Int,
    tapCol: Int,
): SmartSnapPlacement? {
    if (cells.isEmpty()) return null
    if (canPlacePiece(board, cells, tapRow, tapCol)) {
        return SmartSnapPlacement(tapRow, tapCol, snapped = false)
    }
    var best: SmartSnapPlacement? = null
    var bestDist = Int.MAX_VALUE
    for (cell in cells) {
        val candR = tapRow - cell.row
        val candC = tapCol - cell.col
        if (canPlacePiece(board, cells, candR, candC)) {
            val dist = kotlin.math.abs(cell.row) + kotlin.math.abs(cell.col)
            if (dist < bestDist) {
                bestDist = dist
                best = SmartSnapPlacement(candR, candC, snapped = true)
            }
        }
    }
    return best
}

/**
 * Computes a live drag-and-drop shadow preview on the 5x5 grid from floating top-left coordinates.
 * Snaps within 1 cell to the closest valid placement and predicts full rows/columns that will clear.
 */
fun computeDragShadowPreview(
    board: List<IntArray>,
    cells: List<BlockCell>,
    pieceTopLeftRowFloat: Float,
    pieceTopLeftColFloat: Float,
): DragShadowPreview? {
    if (cells.isEmpty()) return null
    val maxR = cells.maxOf { it.row }
    val maxC = cells.maxOf { it.col }
    val rows = maxR + 1
    val cols = maxC + 1

    if (
        pieceTopLeftRowFloat + rows < -0.5f ||
        pieceTopLeftRowFloat > BLOCK_FIT_BOARD_SIZE - 0.5f ||
        pieceTopLeftColFloat + cols < -0.5f ||
        pieceTopLeftColFloat > BLOCK_FIT_BOARD_SIZE - 0.5f
    ) {
        return null
    }

    val baseRow = kotlin.math.round(pieceTopLeftRowFloat).toInt()
    val baseCol = kotlin.math.round(pieceTopLeftColFloat).toInt()

    var chosenRow: Int? = null
    var chosenCol: Int? = null
    if (canPlacePiece(board, cells, baseRow, baseCol)) {
        chosenRow = baseRow
        chosenCol = baseCol
    } else {
        var bestDist = Float.MAX_VALUE
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val candR = baseRow + dr
                val candC = baseCol + dc
                if (canPlacePiece(board, cells, candR, candC)) {
                    val dR = candR - pieceTopLeftRowFloat
                    val dC = candC - pieceTopLeftColFloat
                    val distSq = dR * dR + dC * dC
                    if (distSq < bestDist) {
                        bestDist = distSq
                        chosenRow = candR
                        chosenCol = candC
                    }
                }
            }
        }
    }

    if (chosenRow != null && chosenCol != null) {
        val sim = cloneBoard(board)
        val placed = mutableSetOf<Pair<Int, Int>>()
        for (cell in cells) {
            val r = chosenRow + cell.row
            val c = chosenCol + cell.col
            sim[r][c] = 9
            placed.add(r to c)
        }
        val willClearRows = (0 until BLOCK_FIT_BOARD_SIZE)
            .filter { r -> sim[r].all { it != -1 } }
            .toSet()
        val willClearCols = (0 until BLOCK_FIT_BOARD_SIZE)
            .filter { c -> (0 until BLOCK_FIT_BOARD_SIZE).all { r -> sim[r][c] != -1 } }
            .toSet()
        return DragShadowPreview(
            originRow = chosenRow,
            originCol = chosenCol,
            cells = placed,
            isValid = true,
            willClearRows = willClearRows,
            willClearCols = willClearCols,
        )
    }

    val clampedRow = baseRow.coerceIn(-maxR, BLOCK_FIT_BOARD_SIZE - 1)
    val clampedCol = baseCol.coerceIn(-maxC, BLOCK_FIT_BOARD_SIZE - 1)
    val invalidCells = cells.mapNotNull { cell ->
        val r = clampedRow + cell.row
        val c = clampedCol + cell.col
        if (r in 0 until BLOCK_FIT_BOARD_SIZE && c in 0 until BLOCK_FIT_BOARD_SIZE) r to c else null
    }.toSet()
    return DragShadowPreview(
        originRow = clampedRow,
        originCol = clampedCol,
        cells = invalidCells,
        isValid = false,
    )
}

fun placePiece(
    board: List<IntArray>,
    cells: List<BlockCell>,
    originRow: Int,
    originCol: Int,
    colorIdx: Int = 0,
): BlockFitPlacementResult? {
    if (!canPlacePiece(board, cells, originRow, originCol)) return null
    val next = cloneBoard(board)
    for (cell in cells) {
        next[originRow + cell.row][originCol + cell.col] = colorIdx
    }

    val clearedRows = mutableListOf<Int>()
    val clearedCols = mutableListOf<Int>()

    for (r in 0 until BLOCK_FIT_BOARD_SIZE) {
        if (next[r].all { it != -1 }) clearedRows.add(r)
    }
    for (c in 0 until BLOCK_FIT_BOARD_SIZE) {
        if ((0 until BLOCK_FIT_BOARD_SIZE).all { r -> next[r][c] != -1 }) clearedCols.add(c)
    }

    for (r in clearedRows) {
        for (c in 0 until BLOCK_FIT_BOARD_SIZE) next[r][c] = -1
    }
    for (c in clearedCols) {
        for (r in 0 until BLOCK_FIT_BOARD_SIZE) next[r][c] = -1
    }

    val linesCleared = clearedRows.size + clearedCols.size
    val points = cells.size * 10 + linesCleared * 50
    return BlockFitPlacementResult(next, clearedRows, clearedCols, linesCleared, points)
}

fun hasAnyValidPlacement(board: List<IntArray>, cells: List<BlockCell>): Boolean {
    var variant = normalizeCells(cells)
    repeat(4) {
        for (r in 0 until BLOCK_FIT_BOARD_SIZE) {
            for (c in 0 until BLOCK_FIT_BOARD_SIZE) {
                if (canPlacePiece(board, variant, r, c)) return true
            }
        }
        variant = rotateCells(variant)
    }
    return false
}

fun createBlockFitRound(random: Random = Random.Default): BlockFitRound {
    val shuffled = PIECE_SHAPES.shuffled(random)
    val pieces = shuffled.take(3).mapIndexed { idx, shape ->
        BlockFitPiece(
            uid = "piece_${idx}_${shape.id}",
            shapeId = shape.id,
            cells = normalizeCells(shape.cells),
            colorIdx = shape.colorIdx,
            placed = false,
        )
    }

    val board = createEmptyBoard()
    val candidates = mutableListOf<BlockCell>()
    for (r in 0 until BLOCK_FIT_BOARD_SIZE) {
        for (c in 0 until BLOCK_FIT_BOARD_SIZE) {
            if (r == 0 || r == BLOCK_FIT_BOARD_SIZE - 1 || c == 0 || c == BLOCK_FIT_BOARD_SIZE - 1) {
                candidates.add(BlockCell(r, c))
            }
        }
    }
    candidates.shuffle(random)
    val seedTarget = 4 + random.nextInt(3)
    var placedSeeds = 0
    for (cell in candidates) {
        if (placedSeeds >= seedTarget) break
        board[cell.row][cell.col] = placedSeeds % 4
        val placeable = pieces.count { hasAnyValidPlacement(board, it.cells) }
        if (placeable < 3) {
            board[cell.row][cell.col] = -1
        } else {
            placedSeeds += 1
        }
    }
    return BlockFitRound(board = board, pieces = pieces)
}
