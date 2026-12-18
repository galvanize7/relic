package com.relicgrid.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.ClearPreview
import com.relicgrid.engine.model.GameState
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.TrayPiece
import com.relicgrid.game.ui.theme.LondonPalette
import kotlin.math.roundToInt

/**
 * Interactive 8x8 mahogany-and-brass board coordinated with the sculpted 3-piece tray.
 * Supports BOTH:
 * - Thumb-lift drag-and-drop (~68dp vertical lift + magnetic snap + live Golden Clear Preview)
 * - Tap-piece → tap-cell accessibility fallback
 */
@Composable
fun PlayableBoardAndTray(
    state: GameState,
    selectedTrayIndex: Int?,
    preview: ClearPreview?,
    lastPopupText: String?,
    lastPopupId: Long,
    onSelectTrayPiece: (Int?) -> Unit,
    onHoverPreview: (Int, Int, Int) -> Unit,
    onClearPreview: () -> Unit,
    onPlacePiece: (Int, Int, Int) -> Unit,
    onPickupHaptic: () -> Unit,
    onUndo: () -> Unit,
    onSwap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val thumbLiftPx = with(density) { 68.dp.toPx() }

    val shimmerTransition = rememberInfiniteTransition(label = "goldenClearBeam")
    val shimmerPhase by shimmerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    // Subtle hit-shake on line clears
    val shakeOffset = remember { Animatable(0f) }
    val popupProgress = remember { Animatable(0f) }
    LaunchedEffect(lastPopupId) {
        if (lastPopupId > 0L) {
            popupProgress.snapTo(0f)
            if ((state.lastMoveEvent?.linesCleared ?: 0) >= 1) {
                shakeOffset.snapTo(8f)
                shakeOffset.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
            }
            popupProgress.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
        }
    }

    var boardBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var draggingTrayIndex by remember { mutableStateOf<Int?>(null) }
    var dragFingerInRoot by remember { mutableStateOf(Offset.Zero) }
    var lastSnappedAnchor by remember { mutableStateOf<GridPos?>(null) }

    fun computeAnchorForFinger(piece: TrayPiece, fingerInRoot: Offset): GridPos? {
        if (boardBoundsInRoot.width <= 0f) return null
        val cellSize = boardBoundsInRoot.width / BoardState.BOARD_SIZE.toFloat()
        val liftedCenter = Offset(fingerInRoot.x, fingerInRoot.y - thumbLiftPx)
        val localX = liftedCenter.x - boardBoundsInRoot.left
        val localY = liftedCenter.y - boardBoundsInRoot.top

        val rawCol = ((localX / cellSize) - (piece.shape.width / 2f)).roundToInt()
        val rawRow = ((localY / cellSize) - (piece.shape.height / 2f)).roundToInt()

        val maxRow = BoardState.BOARD_SIZE - piece.shape.height
        val maxCol = BoardState.BOARD_SIZE - piece.shape.width
        val clampedRow = rawRow.coerceIn(-1, maxRow + 1)
        val clampedCol = rawCol.coerceIn(-1, maxCol + 1)

        if (clampedRow !in 0..maxRow || clampedCol !in 0..maxCol) return null
        // Magnetic tolerance: ensure lifted center isn't wildly off-board
        if (localX < -cellSize * 0.6f || localX > boardBoundsInRoot.width + cellSize * 0.6f) return null
        if (localY < -cellSize * 0.6f || localY > boardBoundsInRoot.height + cellSize * 0.6f) return null

        return GridPos(clampedRow, clampedCol)
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Carved mahogany & antique-brass 8x8 Board Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .graphicsLayer { translationX = shakeOffset.value }
                    .shadow(18.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(LondonPalette.BrassLight, LondonPalette.BrassMid, LondonPalette.BrassDark)
                        )
                    )
                    .padding(3.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(LondonPalette.MahoganyOuter, LondonPalette.MahoganyMid, LondonPalette.MahoganyInner)
                        )
                    )
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(LondonPalette.MahoganyInner)
                        .onGloballyPositioned { coords ->
                            boardBoundsInRoot = coords.boundsInRoot()
                        }
                        .pointerInput(selectedTrayIndex, state.tray, state.board) {
                            detectTapGestures { tapOffset ->
                                val idx = selectedTrayIndex ?: return@detectTapGestures
                                val piece = state.tray.getOrNull(idx) ?: return@detectTapGestures
                                if (piece.isPlaced) return@detectTapGestures
                                val cellSize = size.width / BoardState.BOARD_SIZE.toFloat()
                                val targetRow = ((tapOffset.y / cellSize) - (piece.shape.height - 1) / 2f)
                                    .roundToInt()
                                    .coerceIn(0, BoardState.BOARD_SIZE - piece.shape.height)
                                val targetCol = ((tapOffset.x / cellSize) - (piece.shape.width - 1) / 2f)
                                    .roundToInt()
                                    .coerceIn(0, BoardState.BOARD_SIZE - piece.shape.width)
                                onPlacePiece(idx, targetRow, targetCol)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cellSize = size.width / BoardState.BOARD_SIZE.toFloat()

                        // Layer A: Recessed empty slots with subtle geometric etching
                        for (r in 0 until BoardState.BOARD_SIZE) {
                            for (c in 0 until BoardState.BOARD_SIZE) {
                                drawEmptyBoardCell(
                                    topLeft = Offset(c * cellSize, r * cellSize),
                                    size = cellSize
                                )
                            }
                        }

                        // Layer B: Placed 3D beveled gem blocks
                        for (r in 0 until BoardState.BOARD_SIZE) {
                            for (c in 0 until BoardState.BOARD_SIZE) {
                                val blockColor = state.board.cellAt(r, c) ?: continue
                                drawGemBlock(
                                    topLeft = Offset(c * cellSize, r * cellSize),
                                    size = cellSize,
                                    style = LondonPalette.styleFor(blockColor)
                                )
                            }
                        }

                        // Layer C: Translucent ghost placement preview
                        val activePreview = preview
                        val previewIdx = draggingTrayIndex ?: selectedTrayIndex
                        val previewPiece = previewIdx?.let { state.tray.getOrNull(it) }
                        if (activePreview != null && activePreview.isValid && previewPiece != null) {
                            val ghostStyle = LondonPalette.styleFor(previewPiece.color)
                            for (pos in activePreview.placedCells) {
                                drawGemBlock(
                                    topLeft = Offset(pos.col * cellSize, pos.row * cellSize),
                                    size = cellSize,
                                    style = ghostStyle,
                                    alpha = 0.56f,
                                    withShadow = false
                                )
                            }

                            // Layer D: Additive golden clear-preview beams (zero text over cells)
                            for (row in activePreview.clearingRows) {
                                drawGoldenClearBeam(
                                    rect = Rect(0f, row * cellSize, size.width, (row + 1) * cellSize),
                                    shimmerPhase = shimmerPhase
                                )
                            }
                            for (col in activePreview.clearingCols) {
                                drawGoldenClearBeam(
                                    rect = Rect(col * cellSize, 0f, (col + 1) * cellSize, size.height),
                                    shimmerPhase = shimmerPhase
                                )
                            }
                        }
                    }

                    // Corner brass brackets for authentic ornate frame detail
                    CornerBracketsOverlay(modifier = Modifier.fillMaxSize())
                }

                // Floating score popup on move
                if (lastPopupText != null && popupProgress.value < 0.99f) {
                    val alpha = (1f - popupProgress.value).coerceIn(0f, 1f)
                    val liftY = -(popupProgress.value * 58f).roundToInt()
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset { IntOffset(0, liftY) }
                            .graphicsLayer { this.alpha = alpha }
                    ) {
                        Text(
                            text = lastPopupText,
                            color = LondonPalette.GoldPreviewCore,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sculpted 3-Piece Brass-Pedestal Tray + Embossed UNDO / SWAP Buttons
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(14.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF4B3724).copy(alpha = 0.92f), Color(0xFF281C14).copy(alpha = 0.95f))
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.verticalGradient(
                            listOf(LondonPalette.BrassLight.copy(alpha = 0.72f), LondonPalette.BrassDark)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.tray.forEachIndexed { index, piece ->
                            val isSelected = selectedTrayIndex == index
                            val isDragging = draggingTrayIndex == index
                            var slotOriginInRoot by remember { mutableStateOf(Offset.Zero) }

                            TrayPedestalSlot(
                                piece = piece,
                                isSelected = isSelected,
                                isDragging = isDragging,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .onGloballyPositioned { coords ->
                                        val b = coords.boundsInRoot()
                                        slotOriginInRoot = Offset(b.left, b.top)
                                    }
                                    .pointerInput(piece.instanceId, piece.isPlaced, state.status) {
                                        if (piece.isPlaced) return@pointerInput
                                        detectTapGestures {
                                            onPickupHaptic()
                                            onSelectTrayPiece(if (selectedTrayIndex == index) null else index)
                                        }
                                    }
                                    .pointerInput(piece.instanceId, piece.isPlaced, state.board) {
                                        if (piece.isPlaced) return@pointerInput
                                        detectDragGestures(
                                            onDragStart = { startOffset ->
                                                draggingTrayIndex = index
                                                onSelectTrayPiece(index)
                                                onPickupHaptic()
                                                val fingerRoot = slotOriginInRoot + startOffset
                                                dragFingerInRoot = fingerRoot
                                                val anchor = computeAnchorForFinger(piece, fingerRoot)
                                                lastSnappedAnchor = anchor
                                                if (anchor != null) {
                                                    onHoverPreview(index, anchor.row, anchor.col)
                                                } else {
                                                    onClearPreview()
                                                }
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val fingerRoot = slotOriginInRoot + change.position
                                                dragFingerInRoot = fingerRoot
                                                val anchor = computeAnchorForFinger(piece, fingerRoot)
                                                if (anchor != lastSnappedAnchor) {
                                                    lastSnappedAnchor = anchor
                                                    if (anchor != null) {
                                                        onHoverPreview(index, anchor.row, anchor.col)
                                                    } else {
                                                        onClearPreview()
                                                    }
                                                }
                                            },
                                            onDragEnd = {
                                                val anchor = lastSnappedAnchor
                                                draggingTrayIndex = null
                                                lastSnappedAnchor = null
                                                if (anchor != null) {
                                                    onPlacePiece(index, anchor.row, anchor.col)
                                                } else {
                                                    onClearPreview()
                                                }
                                            },
                                            onDragCancel = {
                                                draggingTrayIndex = null
                                                lastSnappedAnchor = null
                                                onClearPreview()
                                            }
                                        )
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EmbossedBrassActionButton(
                            icon = Icons.Rounded.Undo,
                            label = "UNDO",
                            chargesRemaining = state.freeUndosRemaining,
                            enabled = state.canUndo,
                            onClick = onUndo
                        )
                        EmbossedBrassActionButton(
                            icon = Icons.Rounded.SwapHoriz,
                            label = "SWAP",
                            chargesRemaining = state.freeSwapsRemaining,
                            enabled = state.canSwap,
                            onClick = onSwap
                        )
                    }
                }
            }
        }

        // Floating dragged piece rendered cleanly above thumb lift offset
        val dragIdx = draggingTrayIndex
        val draggedPiece = dragIdx?.let { state.tray.getOrNull(it) }
        if (draggedPiece != null && !draggedPiece.isPlaced && boardBoundsInRoot.width > 0f) {
            val cellSize = boardBoundsInRoot.width / BoardState.BOARD_SIZE.toFloat()
            val containerOrigin = remember { mutableStateOf(Offset.Zero) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        val b = coords.boundsInRoot()
                        containerOrigin.value = Offset(b.left, b.top)
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pieceW = draggedPiece.shape.width * cellSize
                    val pieceH = draggedPiece.shape.height * cellSize
                    val topLeftX = dragFingerInRoot.x - containerOrigin.value.x - pieceW / 2f
                    val topLeftY = dragFingerInRoot.y - containerOrigin.value.y - thumbLiftPx - pieceH / 2f
                    val style = LondonPalette.styleFor(draggedPiece.color)

                    for (cell in draggedPiece.shape.cells) {
                        drawGemBlock(
                            topLeft = Offset(topLeftX + cell.col * cellSize, topLeftY + cell.row * cellSize),
                            size = cellSize,
                            style = style,
                            alpha = 0.96f
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrayPedestalSlot(
    piece: TrayPiece,
    isSelected: Boolean,
    isDragging: Boolean,
    modifier: Modifier = Modifier
) {
    val pedestalShape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .clip(pedestalShape)
            .background(
                if (isSelected) {
                    Brush.verticalGradient(listOf(Color(0xFF5A4223), Color(0xFF332212)))
                } else {
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .then(
                if (isSelected) Modifier.border(1.5.dp, LondonPalette.BrassLight, pedestalShape)
                else Modifier
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Sculpted antique-brass pedestal shelf
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(10.dp)
                .padding(bottom = 2.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF9C7B48), Color(0xFF4D3821))
                    )
                )
                .border(0.8.dp, LondonPalette.BrassLight.copy(alpha = 0.4f), RoundedCornerShape(5.dp))
        )

        if (!piece.isPlaced && !isDragging) {
            Canvas(
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .size(60.dp)
            ) {
                val maxDim = maxOf(piece.shape.width, piece.shape.height).coerceAtLeast(3)
                val cellSize = (size.minDimension / maxDim.toFloat()).coerceAtMost(size.minDimension / 3f)
                val offsetX = (size.width - piece.shape.width * cellSize) / 2f
                val offsetY = size.height - piece.shape.height * cellSize
                val style = LondonPalette.styleFor(piece.color)

                for (cell in piece.shape.cells) {
                    drawGemBlock(
                        topLeft = Offset(offsetX + cell.col * cellSize, offsetY + cell.row * cellSize),
                        size = cellSize,
                        style = style
                    )
                }
            }
        }
    }
}

@Composable
private fun CornerBracketsOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val len = 18f
        val stroke = 3f
        val c = LondonPalette.BrassLight.copy(alpha = 0.6f)
        // Top-left
        drawLine(c, Offset(0f, 0f), Offset(len, 0f), stroke)
        drawLine(c, Offset(0f, 0f), Offset(0f, len), stroke)
        // Top-right
        drawLine(c, Offset(size.width, 0f), Offset(size.width - len, 0f), stroke)
        drawLine(c, Offset(size.width, 0f), Offset(size.width, len), stroke)
        // Bottom-left
        drawLine(c, Offset(0f, size.height), Offset(len, size.height), stroke)
        drawLine(c, Offset(0f, size.height), Offset(0f, size.height - len), stroke)
        // Bottom-right
        drawLine(c, Offset(size.width, size.height), Offset(size.width - len, size.height), stroke)
        drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - len), stroke)
    }
}
