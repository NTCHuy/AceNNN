package org.acennn.android.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.acennn.android.data.BLOCK_FIT_BOARD_SIZE
import org.acennn.android.data.BlockFitPiece
import org.acennn.android.data.createBlockFitRound
import org.acennn.android.data.getPaletteOrDefault
import org.acennn.android.data.hasAnyValidPlacement
import org.acennn.android.data.placePiece
import org.acennn.android.data.rotateCells
import org.acennn.android.panic.RescueAudioCue
import org.acennn.android.ui.i18n.AceStrings

@Composable
fun MiniBlockFitBoard(
    strings: AceStrings,
    paletteId: String,
    soundEnabled: Boolean,
    hapticEnabled: Boolean,
    onCompleted: (score: Int, linesCleared: Int, completedShapes: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val palette = getPaletteOrDefault(paletteId)
    var round by remember { mutableStateOf(createBlockFitRound()) }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(20) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0 && !finished) {
            delay(1000L)
            secondsLeft -= 1
        }
        if (!finished) {
            finished = true
            onCompleted(round.score, round.linesCleared, false)
        }
    }

    val remaining = round.pieces.count { !it.placed }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LinearProgressIndicator(
            progress = { (secondsLeft / 20f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = strings.blockFitRemainingTemplate
                    .replace("{count}", remaining.toString())
                    .replace("{sec}", secondsLeft.toString()),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = strings.blockFitScoreTemplate
                    .replace("{lines}", round.linesCleared.toString())
                    .replace("{score}", round.score.toString()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // 5x5 Board
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(1f),
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                for (r in 0 until BLOCK_FIT_BOARD_SIZE) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        for (c in 0 until BLOCK_FIT_BOARD_SIZE) {
                            val cellVal = round.board[r][c]
                            val cellColor = if (cellVal != -1) {
                                palette.tiles[cellVal % palette.tiles.size]
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cellColor)
                                    .border(
                                        1.dp,
                                        if (cellVal != -1) Color.White.copy(alpha = 0.28f) else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .clickable(enabled = cellVal == -1 && !finished) {
                                        val piece = round.pieces.getOrNull(selectedIdx)
                                        if (piece != null && !piece.placed) {
                                            val result = placePiece(round.board, piece.cells, r, c, piece.colorIdx)
                                            if (result != null) {
                                                RescueAudioCue.vibrateBlockSnap(context, hapticEnabled, result.linesCleared)
                                                RescueAudioCue.playBlockSnapTone(soundEnabled, result.linesCleared)
                                                val updatedPieces = round.pieces.mapIndexed { idx, p ->
                                                    if (idx == selectedIdx) p.copy(placed = true) else p
                                                }
                                                val updatedRound = round.copy(
                                                    board = result.board,
                                                    pieces = updatedPieces,
                                                    score = round.score + result.points,
                                                    linesCleared = round.linesCleared + result.linesCleared,
                                                )
                                                round = updatedRound
                                                val nextIdx = updatedPieces.indexOfFirst { !it.placed }
                                                if (nextIdx == -1) {
                                                    finished = true
                                                    onCompleted(updatedRound.score, updatedRound.linesCleared, true)
                                                } else {
                                                    selectedIdx = nextIdx
                                                    val anyFit = updatedPieces.any { !it.placed && hasAnyValidPlacement(updatedRound.board, it.cells) }
                                                    if (!anyFit) {
                                                        finished = true
                                                        onCompleted(updatedRound.score, updatedRound.linesCleared, true)
                                                    }
                                                }
                                            }
                                        }
                                    },
                            )
                        }
                    }
                }
            }
        }

        // Piece Tray + Rotate Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            round.pieces.forEachIndexed { idx, piece ->
                PiecePreviewTile(
                    piece = piece,
                    selected = idx == selectedIdx && !piece.placed,
                    tileColor = palette.tiles[piece.colorIdx % palette.tiles.size],
                    onClick = { if (!piece.placed) selectedIdx = idx },
                )
            }

            FilledTonalButton(
                onClick = {
                    val piece = round.pieces.getOrNull(selectedIdx)
                    if (piece != null && !piece.placed) {
                        val rotated = round.pieces.mapIndexed { idx, p ->
                            if (idx == selectedIdx) p.copy(cells = rotateCells(p.cells)) else p
                        }
                        round = round.copy(pieces = rotated)
                    }
                },
            ) {
                Text(strings.rotateBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PiecePreviewTile(
    piece: BlockFitPiece,
    selected: Boolean,
    tileColor: Color,
    onClick: () -> Unit,
) {
    val maxR = piece.cells.maxOf { it.row }
    val maxC = piece.cells.maxOf { it.col }
    val cellSet = piece.cells.map { it.row to it.col }.toSet()

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .alpha(if (piece.placed) 0.25f else 1f)
            .clickable(enabled = !piece.placed, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            for (r in 0..maxR) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (c in 0..maxC) {
                        val filled = (r to c) in cellSet
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (filled) tileColor else Color.Transparent),
                        )
                    }
                }
            }
        }
    }
}
