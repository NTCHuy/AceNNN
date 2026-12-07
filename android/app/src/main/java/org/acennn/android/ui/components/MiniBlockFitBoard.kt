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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.acennn.android.data.BLOCK_FIT_BOARD_SIZE
import org.acennn.android.data.BlockCell
import org.acennn.android.data.BlockFitPiece
import org.acennn.android.data.canPlacePiece
import org.acennn.android.data.createBlockFitRound
import org.acennn.android.data.findNearestValidPlacement
import org.acennn.android.data.getPaletteOrDefault
import org.acennn.android.data.hasAnyValidPlacement
import org.acennn.android.data.placePiece
import org.acennn.android.data.rotateCells
import org.acennn.android.panic.RescueAudioCue
import org.acennn.android.ui.i18n.AceStrings

private const val BLOCK_FIT_TOTAL_SECONDS = 60

@Composable
fun MiniBlockFitBoard(
    strings: AceStrings,
    paletteId: String,
    soundEnabled: Boolean,
    hapticEnabled: Boolean,
    tutorialOpen: Boolean,
    paused: Boolean,
    onContinueStep: () -> Unit,
    onCompleted: (score: Int, linesCleared: Int, completedShapes: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val palette = getPaletteOrDefault(paletteId)
    var round by remember { mutableStateOf(createBlockFitRound()) }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(BLOCK_FIT_TOTAL_SECONDS) }
    var finished by remember { mutableStateOf(false) }
    var invalidHintShown by remember { mutableStateOf(false) }
    var hintCells by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var timeExpired by remember { mutableStateOf(false) }

    LaunchedEffect(tutorialOpen, paused, timeExpired, finished) {
        while (secondsLeft > 0 && !finished && !tutorialOpen && !paused && !timeExpired) {
            delay(1000L)
            secondsLeft -= 1
        }
        if (secondsLeft <= 0 && !finished && !timeExpired) {
            timeExpired = true
        }
    }

    val remaining = round.pieces.count { !it.placed }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LinearProgressIndicator(
            progress = { (secondsLeft / BLOCK_FIT_TOTAL_SECONDS.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(999.dp)),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (paused || tutorialOpen) {
                    "${remaining} · ${strings.pausedBannerText}"
                } else {
                    strings.blockFitRemainingTemplate
                        .replace("{count}", remaining.toString())
                        .replace("{sec}", secondsLeft.toString())
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = strings.blockFitScoreTemplate
                    .replace("{lines}", round.linesCleared.toString())
                    .replace("{score}", round.score.toString()),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // 5x5 Board (keeps cells >= 48dp while fitting Step 2 cleanly above the fold on 390x844 phones)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (r in 0 until BLOCK_FIT_BOARD_SIZE) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            for (c in 0 until BLOCK_FIT_BOARD_SIZE) {
                                val cellVal = round.board[r][c]
                                val isHint = (r to c) in hintCells
                                val cellColor = when {
                                    cellVal != -1 -> palette.tiles[cellVal % palette.tiles.size]
                                    isHint -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val borderColor = when {
                                    isHint -> MaterialTheme.colorScheme.secondary
                                    cellVal != -1 -> Color.White.copy(alpha = 0.35f)
                                    else -> MaterialTheme.colorScheme.outline
                                }
                                val desc = "Row ${r + 1}, Column ${c + 1}, ${if (cellVal != -1) "filled" else "empty"}"

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cellColor)
                                        .border(
                                            width = if (isHint) 2.5.dp else 1.5.dp,
                                            color = borderColor,
                                            shape = RoundedCornerShape(10.dp),
                                        )
                                        .semantics {
                                            contentDescription = desc
                                            role = Role.Button
                                        }
                                        .clickable(enabled = cellVal == -1 && !finished && !tutorialOpen) {
                                            val piece = round.pieces.getOrNull(selectedIdx)
                                            if (piece != null && !piece.placed) {
                                                val snap = findNearestValidPlacement(round.board, piece.cells, r, c)
                                                if (snap != null) {
                                                    val result = placePiece(
                                                        round.board,
                                                        piece.cells,
                                                        snap.originRow,
                                                        snap.originCol,
                                                        piece.colorIdx,
                                                    )
                                                    if (result != null) {
                                                        invalidHintShown = false
                                                        hintCells = emptySet()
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
                                                } else {
                                                    invalidHintShown = true
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (cellVal == -1) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.outline),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Friendly Hint / Invalid Tap Guidance
        if (invalidHintShown || hintCells.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (hintCells.isNotEmpty()) strings.blockFitHintActive else strings.blockFitInvalidHint,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (hintCells.isEmpty()) {
                        OutlinedButton(
                            onClick = {
                                val activePiece = round.pieces.getOrNull(selectedIdx)
                                if (activePiece != null && !activePiece.placed) {
                                    val spot = findFirstValidSpot(round.board, activePiece.cells)
                                    if (spot != null) {
                                        hintCells = activePiece.cells.map { (spot.first + it.row) to (spot.second + it.col) }.toSet()
                                    }
                                }
                            },
                            modifier = Modifier.heightIn(min = 44.dp),
                        ) {
                            Text(strings.blockFitHintBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Calm Time's Up Choice Banner (never yanks player out)
        if (timeExpired && !finished) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = strings.blockFitTimesUpText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                secondsLeft = 30
                                timeExpired = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(strings.blockFitMoreTimeBtn, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                finished = true
                                onContinueStep()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(strings.blockFitContinueBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Piece Tray (3 shapes) cleanly separated from action row to avoid horizontal crowding on phones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            round.pieces.forEachIndexed { idx, piece ->
                PiecePreviewTile(
                    piece = piece,
                    index = idx,
                    selected = idx == selectedIdx && !piece.placed,
                    tileColor = palette.tiles[piece.colorIdx % palette.tiles.size],
                    onClick = {
                        if (!piece.placed && !tutorialOpen) {
                            selectedIdx = idx
                            invalidHintShown = false
                            hintCells = emptySet()
                        }
                    },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalButton(
                onClick = {
                    val piece = round.pieces.getOrNull(selectedIdx)
                    if (piece != null && !piece.placed && !tutorialOpen) {
                        val rotated = round.pieces.mapIndexed { idx, p ->
                            if (idx == selectedIdx) p.copy(cells = rotateCells(p.cells)) else p
                        }
                        round = round.copy(pieces = rotated)
                        invalidHintShown = false
                        hintCells = emptySet()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Text(strings.rotateBtn, fontWeight = FontWeight.Bold, maxLines = 1)
            }

            OutlinedButton(
                onClick = {
                    val activePiece = round.pieces.getOrNull(selectedIdx)
                    if (activePiece != null && !activePiece.placed && !tutorialOpen) {
                        val spot = findFirstValidSpot(round.board, activePiece.cells)
                        if (spot != null) {
                            hintCells = activePiece.cells.map { (spot.first + it.row) to (spot.second + it.col) }.toSet()
                            invalidHintShown = false
                        } else {
                            invalidHintShown = true
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Text(strings.blockFitHintBtn, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
fun BlockFitTutorialOverlayCard(
    strings: AceStrings,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.Black.copy(alpha = 0.78f))
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = strings.blockFitTutorialTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(strings.blockFitTutStep1, style = MaterialTheme.typography.bodyMedium)
                Text(strings.blockFitTutStep2, style = MaterialTheme.typography.bodyMedium)
                Text(strings.blockFitTutStep3, style = MaterialTheme.typography.bodyMedium)

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LegendChip(
                            color = MaterialTheme.colorScheme.surface,
                            border = MaterialTheme.colorScheme.outline,
                            label = strings.blockFitLegendEmpty,
                        )
                        LegendChip(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = MaterialTheme.colorScheme.primary,
                            label = strings.blockFitLegendFit,
                        )
                        LegendChip(
                            color = MaterialTheme.colorScheme.primary,
                            border = MaterialTheme.colorScheme.primary,
                            label = strings.blockFitLegendFilled,
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(strings.blockFitGotItBtn, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

private fun findFirstValidSpot(board: List<IntArray>, cells: List<BlockCell>): Pair<Int, Int>? {
    for (r in 0 until BLOCK_FIT_BOARD_SIZE) {
        for (c in 0 until BLOCK_FIT_BOARD_SIZE) {
            if (canPlacePiece(board, cells, r, c)) return r to c
        }
    }
    return null
}

@Composable
private fun LegendChip(color: Color, border: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
                .border(1.5.dp, border, RoundedCornerShape(4.dp)),
        )
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PiecePreviewTile(
    piece: BlockFitPiece,
    index: Int,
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
            width = if (selected) 2.5.dp else 1.5.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .defaultMinSize(minWidth = 64.dp, minHeight = 64.dp)
            .alpha(if (piece.placed) 0.25f else 1f)
            .semantics {
                contentDescription = "Shape ${index + 1}${if (selected) ", selected" else ""}${if (piece.placed) ", placed" else ""}"
                role = Role.Button
            }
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
                                .size(13.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (filled) tileColor else Color.Transparent),
                        )
                    }
                }
            }
        }
    }
}
