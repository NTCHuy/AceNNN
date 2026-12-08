package org.acennn.android.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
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
import org.acennn.android.data.DragShadowPreview
import org.acennn.android.data.canPlacePiece
import org.acennn.android.data.computeDragShadowPreview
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
    onDraggingChange: (Boolean) -> Unit = {},
    onContinueStep: () -> Unit,
    onCompleted: (score: Int, linesCleared: Int, completedShapes: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val palette = getPaletteOrDefault(paletteId)
    var round by remember { mutableStateOf(createBlockFitRound()) }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(BLOCK_FIT_TOTAL_SECONDS) }
    var finished by remember { mutableStateOf(false) }
    var invalidHintShown by remember { mutableStateOf(false) }
    var hintCells by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var timeExpired by remember { mutableStateOf(false) }

    // Drag-and-drop + Shadow + Placement burst state
    var containerPosInRoot by remember { mutableStateOf(Offset.Zero) }
    var gridBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var draggingPieceIdx by remember { mutableStateOf<Int?>(null) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var lastSnapOrigin by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var justPlacedCells by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var scorePopText by remember { mutableStateOf<String?>(null) }

    val animatedProgress by animateFloatAsState(
        targetValue = (secondsLeft / BLOCK_FIT_TOTAL_SECONDS.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320),
        label = "bf_progress",
    )

    LaunchedEffect(tutorialOpen, paused, timeExpired, finished) {
        while (secondsLeft > 0 && !finished && !tutorialOpen && !paused && !timeExpired) {
            delay(1000L)
            secondsLeft -= 1
        }
        if (secondsLeft <= 0 && !finished && !timeExpired) {
            timeExpired = true
        }
    }

    LaunchedEffect(justPlacedCells) {
        if (justPlacedCells.isNotEmpty()) {
            delay(300L)
            justPlacedCells = emptySet()
        }
    }

    LaunchedEffect(scorePopText) {
        if (scorePopText != null) {
            delay(1050L)
            scorePopText = null
        }
    }

    val performPlace: (Int, List<BlockCell>, Int, Int, Int) -> Unit = { pieceIdx, cells, originRow, originCol, colorIdx ->
        val result = placePiece(round.board, cells, originRow, originCol, colorIdx)
        if (result != null) {
            invalidHintShown = false
            hintCells = emptySet()
            justPlacedCells = cells.map { (originRow + it.row) to (originCol + it.col) }.toSet()
            scorePopText = if (result.linesCleared > 0) {
                "+${result.points} ✨"
            } else {
                "+${result.points}"
            }
            RescueAudioCue.vibrateBlockSnap(context, hapticEnabled, result.linesCleared)
            RescueAudioCue.playBlockSnapTone(soundEnabled, result.linesCleared)

            val updatedPieces = round.pieces.mapIndexed { idx, p ->
                if (idx == pieceIdx) p.copy(placed = true) else p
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

    // Compute live board shadow & floating piece coordinates while dragging
    val liftPx = with(density) { 68.dp.toPx() }
    val draggedPiece = draggingPieceIdx?.let { round.pieces.getOrNull(it) }?.takeIf { !it.placed }
    val cellPitchPx = if (gridBoundsInRoot.width > 0f) {
        gridBoundsInRoot.width / BLOCK_FIT_BOARD_SIZE
    } else {
        with(density) { 48.dp.toPx() }
    }
    var activeShadow: DragShadowPreview? = null
    var floatingTopLeftInRoot: Offset? = null
    if (draggedPiece != null) {
        val pieceRows = draggedPiece.cells.maxOf { it.row } + 1
        val pieceCols = draggedPiece.cells.maxOf { it.col } + 1
        val topLeftX = dragPointerInRoot.x - (pieceCols * cellPitchPx) / 2f
        val topLeftY = (dragPointerInRoot.y - liftPx) - (pieceRows * cellPitchPx) / 2f
        floatingTopLeftInRoot = Offset(topLeftX, topLeftY)
        if (gridBoundsInRoot.width > 0f) {
            val topLeftColFloat = (topLeftX - gridBoundsInRoot.left) / cellPitchPx
            val topLeftRowFloat = (topLeftY - gridBoundsInRoot.top) / cellPitchPx
            activeShadow = computeDragShadowPreview(
                board = round.board,
                cells = draggedPiece.cells,
                pieceTopLeftRowFloat = topLeftRowFloat,
                pieceTopLeftColFloat = topLeftColFloat,
            )
        }
    }

    val currentSnapOrigin = activeShadow?.takeIf { it.isValid }?.let { it.originRow to it.originCol }
    LaunchedEffect(currentSnapOrigin) {
        if (currentSnapOrigin != null && currentSnapOrigin != lastSnapOrigin) {
            lastSnapOrigin = currentSnapOrigin
            RescueAudioCue.vibrateHoverTick(context, hapticEnabled)
        } else if (currentSnapOrigin == null) {
            lastSnapOrigin = null
        }
    }

    val remaining = round.pieces.count { !it.placed }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { containerPosInRoot = it.positionInRoot() },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LinearProgressIndicator(
                progress = { animatedProgress },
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
                        "$remaining · ${strings.pausedBannerText}"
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

            // 5x5 Board with live drag shadow & floating score badge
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
                        modifier = Modifier
                            .padding(10.dp)
                            .onGloballyPositioned { gridBoundsInRoot = it.boundsInRoot() },
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val activeColor = draggedPiece?.let { palette.tiles[it.colorIdx % palette.tiles.size] }
                            ?: MaterialTheme.colorScheme.primary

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
                                    val shadow = activeShadow
                                    val isShadowCell = shadow != null && (r to c) in shadow.cells
                                    val isValidShadow = isShadowCell && shadow?.isValid == true
                                    val isInvalidShadow = isShadowCell && shadow?.isValid == false
                                    val isWillClear = shadow?.isValid == true &&
                                        (r in shadow.willClearRows || c in shadow.willClearCols)
                                    val isJustPlaced = (r to c) in justPlacedCells

                                    val cellScale by animateFloatAsState(
                                        targetValue = if (isJustPlaced) 1.09f else if (isValidShadow) 0.96f else 1f,
                                        animationSpec = spring(dampingRatio = 0.48f, stiffness = 420f),
                                        label = "cell_pop_${r}_$c",
                                    )

                                    val cellColor = when {
                                        isValidShadow -> activeColor.copy(alpha = 0.44f)
                                        isInvalidShadow -> MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
                                        cellVal != -1 -> palette.tiles[cellVal % palette.tiles.size]
                                        isWillClear -> MaterialTheme.colorScheme.secondaryContainer
                                        isHint -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                    val borderColor = when {
                                        isWillClear -> MaterialTheme.colorScheme.secondary
                                        isValidShadow -> activeColor
                                        isInvalidShadow -> MaterialTheme.colorScheme.error
                                        isHint -> MaterialTheme.colorScheme.secondary
                                        cellVal != -1 -> Color.White.copy(alpha = 0.35f)
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                    val borderWidth = when {
                                        isWillClear -> 3.dp
                                        isValidShadow || isHint -> 2.5.dp
                                        isInvalidShadow -> 2.dp
                                        else -> 1.5.dp
                                    }
                                    val desc = "Row ${r + 1}, Column ${c + 1}, ${if (cellVal != -1) "filled" else "empty"}"

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .graphicsLayer {
                                                scaleX = cellScale
                                                scaleY = cellScale
                                            }
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(cellColor)
                                            .border(
                                                width = borderWidth,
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
                                                        performPlace(selectedIdx, piece.cells, snap.originRow, snap.originCol, piece.colorIdx)
                                                    } else {
                                                        invalidHintShown = true
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (cellVal == -1 && !isValidShadow && !isInvalidShadow) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.outline),
                                            )
                                        } else if (isValidShadow) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.72f)),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Floating score burst badge
                AnimatedVisibility(
                    visible = scorePopText != null,
                    enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.7f),
                    exit = fadeOut(tween(350)),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary,
                        shadowElevation = 6.dp,
                    ) {
                        Text(
                            text = scorePopText.orEmpty(),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            // Friendly Hint / Invalid Drop Guidance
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

            // Piece Tray (3 draggable & tappable shapes)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                round.pieces.forEachIndexed { idx, piece ->
                    val currentPieceState by rememberUpdatedState(piece)
                    val currentBoardState by rememberUpdatedState(round.board)
                    val currentGridBounds by rememberUpdatedState(gridBoundsInRoot)
                    val currentTutorial by rememberUpdatedState(tutorialOpen)
                    val currentSound by rememberUpdatedState(soundEnabled)
                    val currentHaptic by rememberUpdatedState(hapticEnabled)

                    PiecePreviewTile(
                        piece = piece,
                        index = idx,
                        selected = idx == selectedIdx && !piece.placed,
                        beingDragged = draggingPieceIdx == idx,
                        tileColor = palette.tiles[piece.colorIdx % palette.tiles.size],
                        onTap = {
                            if (!currentPieceState.placed && !currentTutorial) {
                                selectedIdx = idx
                                invalidHintShown = false
                                hintCells = emptySet()
                                RescueAudioCue.vibrateTap(context, currentHaptic)
                                RescueAudioCue.playPickupTick(currentSound)
                            }
                        },
                        onDragStart = { pointerInRoot ->
                            if (!currentPieceState.placed && !currentTutorial) {
                                draggingPieceIdx = idx
                                selectedIdx = idx
                                dragPointerInRoot = pointerInRoot
                                invalidHintShown = false
                                hintCells = emptySet()
                                onDraggingChange(true)
                                RescueAudioCue.vibratePickup(context, currentHaptic)
                                RescueAudioCue.playPickupTick(currentSound)
                            }
                        },
                        onDragMove = { pointerInRoot ->
                            dragPointerInRoot = pointerInRoot
                        },
                        onDragEnd = { finalPointer ->
                            dragPointerInRoot = finalPointer
                            val p = currentPieceState
                            val b = currentBoardState
                            val gb = currentGridBounds
                            if (!p.placed && gb.width > 0f) {
                                val pitch = gb.width / BLOCK_FIT_BOARD_SIZE
                                val pRows = p.cells.maxOf { it.row } + 1
                                val pCols = p.cells.maxOf { it.col } + 1
                                val tlX = finalPointer.x - (pCols * pitch) / 2f
                                val tlY = (finalPointer.y - liftPx) - (pRows * pitch) / 2f
                                val shadow = computeDragShadowPreview(
                                    board = b,
                                    cells = p.cells,
                                    pieceTopLeftRowFloat = (tlY - gb.top) / pitch,
                                    pieceTopLeftColFloat = (tlX - gb.left) / pitch,
                                )
                                if (shadow != null) {
                                    if (shadow.isValid) {
                                        performPlace(idx, p.cells, shadow.originRow, shadow.originCol, p.colorIdx)
                                    } else {
                                        invalidHintShown = true
                                    }
                                }
                            }
                            draggingPieceIdx = null
                            lastSnapOrigin = null
                            onDraggingChange(false)
                        },
                        onDragCancel = {
                            draggingPieceIdx = null
                            lastSnapOrigin = null
                            onDraggingChange(false)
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
                            RescueAudioCue.vibrateTap(context, hapticEnabled)
                            RescueAudioCue.playPickupTick(soundEnabled)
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
                                RescueAudioCue.playTapChime(soundEnabled)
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

        // Floating dragged piece overlay lifted above finger with crisp drop shadow
        if (draggedPiece != null && floatingTopLeftInRoot != null) {
            val offsetInContainer = floatingTopLeftInRoot - containerPosInRoot
            val tileColor = palette.tiles[draggedPiece.colorIdx % palette.tiles.size]
            val gapDp = 6.dp
            val cellDp = with(density) { (cellPitchPx - 6.dp.toPx()).coerceAtLeast(28f).toDp() }
            val maxR = draggedPiece.cells.maxOf { it.row }
            val maxC = draggedPiece.cells.maxOf { it.col }
            val cellSet = draggedPiece.cells.map { it.row to it.col }.toSet()

            Column(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = offsetInContainer.x
                        translationY = offsetInContainer.y
                        scaleX = 1.06f
                        scaleY = 1.06f
                        alpha = 0.94f
                    },
                verticalArrangement = Arrangement.spacedBy(gapDp),
            ) {
                for (r in 0..maxR) {
                    Row(horizontalArrangement = Arrangement.spacedBy(gapDp)) {
                        for (c in 0..maxC) {
                            val filled = (r to c) in cellSet
                            if (filled) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = tileColor,
                                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.55f)),
                                    shadowElevation = 10.dp,
                                    modifier = Modifier.size(cellDp),
                                ) {}
                            } else {
                                Box(modifier = Modifier.size(cellDp))
                            }
                        }
                    }
                }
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
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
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
    beingDragged: Boolean,
    tileColor: Color,
    onTap: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: (Offset) -> Unit,
    onDragCancel: () -> Unit,
) {
    val maxR = piece.cells.maxOf { it.row }
    val maxC = piece.cells.maxOf { it.col }
    val cellSet = piece.cells.map { it.row to it.col }.toSet()
    val viewConfig = LocalViewConfiguration.current
    var tilePosInRoot by remember { mutableStateOf(Offset.Zero) }

    val currentTap by rememberUpdatedState(onTap)
    val currentDragStart by rememberUpdatedState(onDragStart)
    val currentDragMove by rememberUpdatedState(onDragMove)
    val currentDragEnd by rememberUpdatedState(onDragEnd)
    val currentDragCancel by rememberUpdatedState(onDragCancel)

    val tileScale by animateFloatAsState(
        targetValue = if (beingDragged) 0.90f else if (selected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
        label = "tray_scale_$index",
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.5.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .defaultMinSize(minWidth = 68.dp, minHeight = 68.dp)
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
            }
            .alpha(if (piece.placed) 0.25f else if (beingDragged) 0.35f else 1f)
            .onGloballyPositioned { tilePosInRoot = it.positionInRoot() }
            .semantics {
                contentDescription = "Shape ${index + 1}${if (selected) ", selected" else ""}${if (piece.placed) ", placed" else ""}"
                role = Role.Button
            }
            .pointerInput(piece.uid, piece.placed) {
                if (piece.placed) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var dragging = false
                    var totalDrag = Offset.Zero
                    var lastLocal = down.position
                    val slop = viewConfig.touchSlop * 0.65f
                    var completedCleanly = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null) {
                            break
                        }
                        if (!change.pressed) {
                            lastLocal = change.position
                            change.consume()
                            completedCleanly = true
                            break
                        }
                        val delta = change.positionChange()
                        totalDrag += delta
                        lastLocal = change.position
                        if (!dragging && totalDrag.getDistance() > slop) {
                            dragging = true
                            currentDragStart(tilePosInRoot + lastLocal)
                        }
                        if (dragging) {
                            change.consume()
                            currentDragMove(tilePosInRoot + lastLocal)
                        }
                    }

                    if (dragging) {
                        if (completedCleanly) {
                            currentDragEnd(tilePosInRoot + lastLocal)
                        } else {
                            currentDragCancel()
                        }
                    } else if (completedCleanly && totalDrag.getDistance() <= slop) {
                        currentTap()
                    }
                }
            },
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
                                .size(14.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (filled) tileColor else Color.Transparent),
                        )
                    }
                }
            }
        }
    }
}
