package com.relicgrid.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.relicgrid.game.ui.icons.SwapHoriz
import com.relicgrid.game.ui.icons.Undo
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.ClearPreview
import com.relicgrid.engine.model.GameState
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.SpecialTileType
import com.relicgrid.engine.model.TrayPiece
import com.relicgrid.game.ui.theme.AtlasDisplayFont
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive 8x8 architectural board coordinated with the sculpted 3-piece tray & 2 brass buttons.
 */
@Composable
fun PlayableBoardAndTray(
    state: GameState,
    preview: ClearPreview?,
    lastPopupText: String?,
    lastPopupId: Long,
    onRotateTrayPiece: (Int) -> Unit,
    onHoverPreview: (Int, Int, Int) -> Unit,
    onClearPreview: () -> Unit,
    onPlacePiece: (Int, Int, Int) -> Unit,
    onPickupHaptic: () -> Unit,
    onUndo: () -> Unit,
    onSwap: () -> Unit,
    modifier: Modifier = Modifier,
    boardFrameSize: Dp? = null,
    isCelebratingWin: Boolean = false,
    secondaryCalloutText: String? = null,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    val density = LocalDensity.current
    val baseThumbLiftPx = with(density) { 76.dp.toPx() }
    val extraClearancePx = with(density) { 28.dp.toPx() }

    fun liftPxFor(piece: TrayPiece, cellSize: Float): Float =
        maxOf(baseThumbLiftPx, (piece.shape.height * cellSize) / 2f + extraClearancePx)

    val shimmerPhaseState = rememberLoopingPhaseState(1400, "goldenClearBeam")

    val shakeOffsetX = remember { Animatable(0f) }
    val shakeOffsetY = remember { Animatable(0f) }
    val popupProgress = remember { Animatable(0f) }
    val clearAnimProgress = remember { Animatable(1f) }
    var clearingRows by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var clearingCols by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var clearingCellColors by remember { mutableStateOf<Map<GridPos, BlockColor>>(emptyMap()) }
    var lastPopupWasClear by remember { mutableStateOf(false) }
    var lastPopupLinesCleared by remember { mutableIntStateOf(0) }

    LaunchedEffect(lastPopupId) {
        if (lastPopupId > 0L) {
            popupProgress.snapTo(0f)
            val event = state.lastMoveEvent
            val hasLineClear = event != null && event.linesCleared >= 1
            val hasExtraBlast = event != null && event.extraBlastedCells.isNotEmpty()
            val isClearPopup = hasLineClear || hasExtraBlast || lastPopupText == "4×4 BLAST!"
            lastPopupWasClear = isClearPopup
            lastPopupLinesCleared = event?.linesCleared ?: 0
            if (hasLineClear || hasExtraBlast) {
                clearingRows = event.clearingRows
                clearingCols = event.clearingCols
                clearingCellColors = event.clearedCellColors
                val punch = when {
                    event.linesCleared >= 2 -> 11f
                    event.linesCleared == 1 -> 6f
                    else -> 4f
                }
                launch {
                    clearAnimProgress.snapTo(0f)
                    clearAnimProgress.animateTo(1f, tween(640, easing = LinearEasing))
                }
                launch {
                    shakeOffsetX.snapTo(punch)
                    shakeOffsetX.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                }
                launch {
                    shakeOffsetY.snapTo(punch * 0.55f)
                    shakeOffsetY.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                }
            }
            popupProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (isClearPopup) 1850 else 1050,
                    easing = LinearEasing
                )
            )
        }
    }

    var containerOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var boardBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var draggingTrayIndex by remember { mutableStateOf<Int?>(null) }
    var dragFingerInRoot by remember { mutableStateOf(Offset.Zero) }
    var lastSnappedAnchor by remember { mutableStateOf<GridPos?>(null) }

    val currentOnRotateTrayPiece by rememberUpdatedState(onRotateTrayPiece)
    val currentOnHoverPreview by rememberUpdatedState(onHoverPreview)
    val currentOnClearPreview by rememberUpdatedState(onClearPreview)
    val currentOnPlacePiece by rememberUpdatedState(onPlacePiece)
    val currentOnPickupHaptic by rememberUpdatedState(onPickupHaptic)
    val currentBoardBounds by rememberUpdatedState(boardBoundsInRoot)
    val currentTray by rememberUpdatedState(state.tray)

    fun computeAnchorForFinger(piece: TrayPiece, fingerInRoot: Offset): GridPos? {
        val bounds = currentBoardBounds
        if (bounds.width <= 0f) return null
        val cellSize = bounds.width / BoardState.BOARD_SIZE.toFloat()
        val liftPx = liftPxFor(piece, cellSize)
        val localX = fingerInRoot.x - bounds.left
        val localY = (fingerInRoot.y - liftPx) - bounds.top

        if (localX < -cellSize * 0.55f || localX > bounds.width + cellSize * 0.55f) return null
        if (localY < -cellSize * 0.55f || localY > bounds.height + cellSize * 0.35f) return null

        val maxRow = BoardState.BOARD_SIZE - piece.shape.height
        val maxCol = BoardState.BOARD_SIZE - piece.shape.width
        val rawCol = ((localX / cellSize) - (piece.shape.width / 2f)).roundToInt()
        val rawRow = ((localY / cellSize) - (piece.shape.height / 2f)).roundToInt()

        return GridPos(
            row = rawRow.coerceIn(0, maxRow),
            col = rawCol.coerceIn(0, maxCol)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val b = coords.boundsInRoot()
                containerOriginInRoot = Offset(b.left, b.top)
            }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val boardSizeModifier = if (boardFrameSize != null) {
                Modifier.size(boardFrameSize)
            } else {
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            }

            val boardOuterCorner = theme.frameCornerDp.dp
            val boardInnerCorner = (theme.frameCornerDp - 3f).coerceAtLeast(4f).dp
            val outerBrassColors = remember(theme) {
                listOf(
                    theme.brassLight,
                    Color.White.copy(alpha = 0.88f),
                    theme.brassMid,
                    theme.brassDark
                )
            }
            Box(
                modifier = boardSizeModifier
                    .graphicsLayer {
                        translationX = shakeOffsetX.value
                        translationY = shakeOffsetY.value
                    }
                    .shadow(18.dp, RoundedCornerShape(boardOuterCorner))
                    .clip(RoundedCornerShape(boardOuterCorner))
                    .drawBehind {
                        val phase = shimmerPhaseState.value
                        drawRect(
                            Brush.linearGradient(
                                colors = outerBrassColors,
                                start = Offset(phase * 1200f - 400f, 0f),
                                end = Offset(phase * 1200f + 220f, 460f)
                            )
                        )
                    }
                    .padding(3.dp)
                    .clip(RoundedCornerShape(boardInnerCorner))
                    .background(
                        Brush.verticalGradient(
                            listOf(theme.frameOuter, theme.frameMid, theme.frameInner)
                        )
                    )
                    .drawWithContent {
                        drawContent()
                        drawOrnateFrameDecor(
                            band = 13.dp.toPx(),
                            theme = theme,
                            glintPhase = shimmerPhaseState.value * 0.5f + 0.25f
                        )
                    }
                    .padding(13.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(theme.frameInner)
                        .onGloballyPositioned { coords ->
                            boardBoundsInRoot = coords.boundsInRoot()
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val shimmerPhase = shimmerPhaseState.value
                        val cellSize = size.width / BoardState.BOARD_SIZE.toFloat()

                        // Layer A: Recessed empty slots with city-tinted filigree
                        for (r in 0 until BoardState.BOARD_SIZE) {
                            for (c in 0 until BoardState.BOARD_SIZE) {
                                drawEmptyBoardCell(
                                    topLeft = Offset(c * cellSize, r * cellSize),
                                    size = cellSize,
                                    theme = theme
                                )
                            }
                        }

                        // Layer A2: Unoccupied special tiles + active golden bonus row (zero text overlays)
                        val activeGoldenRow = state.activeGoldenRow()
                        if (activeGoldenRow != null) {
                            drawGoldenBonusRow(
                                row = activeGoldenRow,
                                boardWidth = size.width,
                                cellSize = cellSize,
                                shimmerPhase = shimmerPhase,
                                theme = theme
                            )
                        }
                        for ((pos, type) in state.specialTiles) {
                            if (state.board.cellAt(pos.row, pos.col) != null) continue
                            val tl = Offset(pos.col * cellSize, pos.row * cellSize)
                            when (type) {
                                SpecialTileType.STARLIGHT -> drawStarlightTile(tl, cellSize, shimmerPhase, theme)
                                SpecialTileType.EMBER -> drawEmberTile(tl, cellSize, shimmerPhase, theme)
                                SpecialTileType.DIYA_LAMP -> drawDiyaLampTile(tl, cellSize, shimmerPhase, theme)
                                SpecialTileType.SPOTLIGHT -> drawSpotlightTile(tl, cellSize, shimmerPhase, theme)
                                SpecialTileType.OBSTACLE -> Unit
                            }
                        }

                        // Layer B: Placed 3D beveled gem blocks
                        for (r in 0 until BoardState.BOARD_SIZE) {
                            for (c in 0 until BoardState.BOARD_SIZE) {
                                val blockColor = state.board.cellAt(r, c) ?: continue
                                if (state.specialTiles[GridPos(r, c)] == SpecialTileType.OBSTACLE) {
                                    drawObstacleStone(
                                        topLeft = Offset(c * cellSize, r * cellSize),
                                        size = cellSize,
                                        seed = r * 8 + c,
                                        theme = theme
                                    )
                                    continue
                                }
                                drawGemBlock(
                                    topLeft = Offset(c * cellSize, r * cellSize),
                                    size = cellSize,
                                    style = theme.styleFor(blockColor),
                                    blockStyle = theme.blockRenderStyle
                                )
                            }
                        }

                        // Layer B2: Dazzling line-clear & secondary blast burst VFX
                        val burstProgress = clearAnimProgress.value
                        if (burstProgress < 0.995f) {
                            drawLineClearBurst(
                                cellSize = cellSize,
                                boardSize = BoardState.BOARD_SIZE,
                                clearingRows = clearingRows,
                                clearingCols = clearingCols,
                                clearedCellColors = clearingCellColors,
                                progress = burstProgress,
                                shimmerPhase = shimmerPhase,
                                theme = theme
                            )
                        }

                        // Layer C: Translucent ghost placement preview
                        val activePreview = preview
                        val previewIdx = draggingTrayIndex
                        val previewPiece = previewIdx?.let { state.tray.getOrNull(it) }
                        if (activePreview != null && activePreview.isValid && previewPiece != null) {
                            val ghostStyle = theme.styleFor(previewPiece.color)
                            for (pos in activePreview.placedCells) {
                                drawGemBlock(
                                    topLeft = Offset(pos.col * cellSize, pos.row * cellSize),
                                    size = cellSize,
                                    style = ghostStyle,
                                    alpha = 0.56f,
                                    withShadow = false,
                                    blockStyle = theme.blockRenderStyle
                                )
                            }

                            // Layer D: Additive golden clear-preview beams (zero text over cells)
                            for (row in activePreview.clearingRows) {
                                drawGoldenClearBeam(
                                    rect = Rect(0f, row * cellSize, size.width, (row + 1) * cellSize),
                                    shimmerPhase = shimmerPhase,
                                    theme = theme
                                )
                            }
                            for (col in activePreview.clearingCols) {
                                drawGoldenClearBeam(
                                    rect = Rect(col * cellSize, 0f, (col + 1) * cellSize, size.height),
                                    shimmerPhase = shimmerPhase,
                                    theme = theme
                                )
                            }
                        }

                        // Layer E: Radiant golden celebration rim shimmer & rising sparkles (zero text)
                        if (isCelebratingWin) {
                            val pulse = 0.72f + 0.28f * sin(shimmerPhase * 2f * PI).toFloat()
                            drawRoundRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        theme.previewCore.copy(alpha = 0.92f * pulse),
                                        theme.previewGlow.copy(alpha = 0.85f),
                                        theme.previewCore.copy(alpha = 0.92f * pulse)
                                    ),
                                    start = Offset.Zero,
                                    end = Offset(size.width, size.height)
                                ),
                                cornerRadius = CornerRadius(12f, 12f),
                                style = Stroke(width = 8f),
                                blendMode = BlendMode.Plus
                            )
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        theme.previewCore.copy(alpha = 0.22f * pulse),
                                        theme.previewGlow.copy(alpha = 0.08f * pulse),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.maxDimension * 0.7f
                                ),
                                blendMode = BlendMode.Plus
                            )
                            val moteCount = 18
                            for (i in 0 until moteCount) {
                                val t = (shimmerPhase * 1.4f + i / moteCount.toFloat()) % 1f
                                val sx = size.width * (((i * 43 + 17) % 94 + 3) / 100f)
                                val sy = size.height * (1f - t)
                                val r = 2.6f + 3.4f * sin(t * PI).toFloat()
                                drawCircle(
                                    color = theme.previewCore.copy(alpha = 0.9f * sin(t * PI).toFloat()),
                                    radius = r,
                                    center = Offset(sx, sy),
                                    blendMode = BlendMode.Plus
                                )
                            }
                        }
                    }

                    CornerBracketsOverlay(modifier = Modifier.fillMaxSize(), theme = theme)
                }

                // Floating score popup + Relic/Twist secondary callout (non-interactive)
                if (lastPopupText != null && popupProgress.value < 0.99f) {
                    val p = popupProgress.value
                    val alpha = if (p <= 0.68f) {
                        1f
                    } else {
                        (1f - (p - 0.68f) / 0.32f).coerceIn(0f, 1f)
                    }
                    val liftY = -(p * 42f).roundToInt()
                    val popScale = when {
                        p < 0.09f -> 0.55f + (p / 0.09f) * 0.61f
                        p < 0.17f -> 1.16f - ((p - 0.09f) / 0.08f) * 0.16f
                        else -> 1f
                    }
                    val clearSubtitle = when {
                        lastPopupLinesCleared >= 4 -> "MEGA CLEAR!"
                        lastPopupLinesCleared == 3 -> "TRIPLE CLEAR!"
                        lastPopupLinesCleared == 2 -> "DOUBLE CLEAR!"
                        lastPopupLinesCleared == 1 -> "LINE CLEAR!"
                        else -> null
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset { IntOffset(0, liftY) }
                            .graphicsLayer {
                                this.alpha = alpha
                                scaleX = popScale
                                scaleY = popScale
                            }
                    ) {
                        if (lastPopupWasClear) {
                            val badgeShape = RoundedCornerShape(18.dp)
                            Column(
                                modifier = Modifier
                                    .shadow(16.dp, badgeShape, ambientColor = Color.Black, spotColor = Color.Black)
                                    .clip(badgeShape)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xF215203D), Color(0xF50B1124))
                                        )
                                    )
                                    .border(
                                        width = 2.dp,
                                        brush = Brush.verticalGradient(
                                            listOf(Color(0xFFFFF4C2), theme.brassLight, theme.brassMid)
                                        ),
                                        shape = badgeShape
                                    )
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = lastPopupText,
                                    color = Color(0xFFFFF4BD),
                                    fontFamily = AtlasDisplayFont,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp,
                                    style = TextStyle(
                                        shadow = Shadow(
                                            color = Color(0xEE050812),
                                            offset = Offset(0f, 3f),
                                            blurRadius = 10f
                                        )
                                    )
                                )
                                if (clearSubtitle != null) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = clearSubtitle,
                                        color = theme.brassLight,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.6.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                if (!secondaryCalloutText.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = secondaryCalloutText,
                                        color = theme.warmCream,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.1.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            val pillShape = RoundedCornerShape(12.dp)
                            Box(
                                modifier = Modifier
                                    .clip(pillShape)
                                    .background(Color(0xC4131D36))
                                    .border(1.dp, theme.brassLight.copy(alpha = 0.55f), pillShape)
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lastPopupText,
                                    color = theme.previewCore,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    style = TextStyle(
                                        shadow = Shadow(
                                            color = Color(0xDD0A0D16),
                                            offset = Offset(0f, 2f),
                                            blurRadius = 6f
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sculpted 3-Piece Tray with UNDO / SWAP positioned cleanly underneath
            val trayOuterCorner = (theme.frameCornerDp + 2f).coerceAtLeast(6f).dp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(14.dp, RoundedCornerShape(trayOuterCorner))
                        .clip(RoundedCornerShape(trayOuterCorner))
                        .background(
                            Brush.verticalGradient(
                                listOf(theme.trayTop.copy(alpha = 0.88f), theme.trayBottom.copy(alpha = 0.92f))
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.verticalGradient(
                                listOf(theme.brassLight.copy(alpha = 0.88f), theme.brassDark)
                            ),
                            shape = RoundedCornerShape(trayOuterCorner)
                        )
                        .drawWithContent {
                            drawContent()
                            drawTrayTrimDecor(theme)
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
                            .height(74.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.tray.forEachIndexed { index, piece ->
                            val isDragging = draggingTrayIndex == index
                            var slotOriginInRoot by remember { mutableStateOf(Offset.Zero) }

                            TrayPedestalSlot(
                                piece = piece,
                                isDragging = isDragging,
                                theme = theme,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .onGloballyPositioned { coords ->
                                        val b = coords.boundsInRoot()
                                        slotOriginInRoot = Offset(b.left, b.top)
                                    }
                                    .pointerInput(piece.instanceId, piece.isPlaced, state.status) {
                                        if (piece.isPlaced || state.status != GameStatus.PLAYING) return@pointerInput
                                        detectTapGestures {
                                            currentOnRotateTrayPiece(index)
                                        }
                                    }
                                    .pointerInput(index, piece.instanceId, piece.isPlaced) {
                                        if (piece.isPlaced) return@pointerInput
                                        detectDragGestures(
                                            onDragStart = { startOffset ->
                                                val activePiece = currentTray.getOrNull(index) ?: piece
                                                draggingTrayIndex = index
                                                currentOnPickupHaptic()
                                                val fingerRoot = slotOriginInRoot + startOffset
                                                dragFingerInRoot = fingerRoot
                                                val anchor = computeAnchorForFinger(activePiece, fingerRoot)
                                                lastSnappedAnchor = anchor
                                                if (anchor != null) {
                                                    currentOnHoverPreview(index, anchor.row, anchor.col)
                                                } else {
                                                    currentOnClearPreview()
                                                }
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val activePiece = currentTray.getOrNull(index) ?: piece
                                                val fingerRoot = slotOriginInRoot + change.position
                                                dragFingerInRoot = fingerRoot
                                                val anchor = computeAnchorForFinger(activePiece, fingerRoot)
                                                if (anchor != lastSnappedAnchor) {
                                                    lastSnappedAnchor = anchor
                                                    if (anchor != null) {
                                                        currentOnHoverPreview(index, anchor.row, anchor.col)
                                                    } else {
                                                        currentOnClearPreview()
                                                    }
                                                }
                                            },
                                            onDragEnd = {
                                                val anchor = lastSnappedAnchor
                                                draggingTrayIndex = null
                                                lastSnappedAnchor = null
                                                if (anchor != null) {
                                                    currentOnPlacePiece(index, anchor.row, anchor.col)
                                                } else {
                                                    currentOnClearPreview()
                                                }
                                            },
                                            onDragCancel = {
                                                draggingTrayIndex = null
                                                lastSnappedAnchor = null
                                                currentOnClearPreview()
                                            }
                                        )
                                    }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(42.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EmbossedBrassActionButton(
                        icon = Icons.Rounded.Undo,
                        label = "UNDO",
                        chargesRemaining = state.freeUndosRemaining,
                        enabled = state.canUndo,
                        onClick = onUndo,
                        buttonSize = 48.dp,
                        theme = theme
                    )
                    EmbossedBrassActionButton(
                        icon = Icons.Rounded.SwapHoriz,
                        label = "SWAP",
                        chargesRemaining = state.freeSwapsRemaining,
                        enabled = state.canSwap,
                        onClick = onSwap,
                        buttonSize = 48.dp,
                        theme = theme
                    )
                }
            }
        }

        val dragIdx = draggingTrayIndex
        val draggedPiece = dragIdx?.let { state.tray.getOrNull(it) }
        if (draggedPiece != null && !draggedPiece.isPlaced && boardBoundsInRoot.width > 0f) {
            val cellSize = boardBoundsInRoot.width / BoardState.BOARD_SIZE.toFloat()
            val liftPx = liftPxFor(draggedPiece, cellSize)
            Canvas(modifier = Modifier.matchParentSize()) {
                val pieceW = draggedPiece.shape.width * cellSize
                val pieceH = draggedPiece.shape.height * cellSize
                val topLeftX = dragFingerInRoot.x - containerOriginInRoot.x - pieceW / 2f
                val topLeftY = dragFingerInRoot.y - containerOriginInRoot.y - liftPx - pieceH / 2f
                val style = theme.styleFor(draggedPiece.color)

                for (cell in draggedPiece.shape.cells) {
                    drawGemBlock(
                        topLeft = Offset(topLeftX + cell.col * cellSize, topLeftY + cell.row * cellSize),
                        size = cellSize,
                        style = style,
                        alpha = 0.96f,
                        blockStyle = theme.blockRenderStyle
                    )
                }
            }
        }
    }
}

@Composable
private fun TrayPedestalSlot(
    piece: TrayPiece,
    isDragging: Boolean,
    theme: CityVisualTheme,
    modifier: Modifier = Modifier
) {
    val spawnScale = remember { Animatable(1f) }
    val spawnAlpha = remember { Animatable(1f) }
    val rotateKick = remember { Animatable(0f) }
    val mirrorFlipY = remember { Animatable(0f) }
    var prevInstanceId by remember { mutableLongStateOf(piece.instanceId) }
    var prevShape by remember { mutableStateOf(piece.shape) }
    var prevRotationsSinceMirror by remember { mutableIntStateOf(piece.rotationsSinceMirror) }

    LaunchedEffect(piece.instanceId, piece.shape, piece.rotationsSinceMirror) {
        val isNewPiece = piece.instanceId != prevInstanceId
        val isMirrored = !isNewPiece && prevRotationsSinceMirror > 0 && piece.rotationsSinceMirror == 0 && piece.shape != prevShape
        val isRotated = !isNewPiece && !isMirrored && (piece.shape != prevShape || piece.rotationsSinceMirror != prevRotationsSinceMirror)
        prevInstanceId = piece.instanceId
        prevShape = piece.shape
        prevRotationsSinceMirror = piece.rotationsSinceMirror

        if (!isNewPiece && !isMirrored && !isRotated) return@LaunchedEffect

        try {
            coroutineScope {
                when {
                    isNewPiece -> {
                        rotateKick.snapTo(0f)
                        mirrorFlipY.snapTo(0f)
                        spawnAlpha.snapTo(0.35f)
                        spawnScale.snapTo(0.55f)
                        launch { spawnAlpha.animateTo(1f, tween(160, easing = FastOutSlowInEasing)) }
                        spawnScale.animateTo(1.06f, tween(140, easing = FastOutSlowInEasing))
                        spawnScale.animateTo(1f, tween(90, easing = FastOutSlowInEasing))
                    }
                    isMirrored -> {
                        spawnAlpha.snapTo(1f)
                        rotateKick.snapTo(0f)
                        mirrorFlipY.snapTo(-82f)
                        spawnScale.snapTo(1.16f)
                        launch { mirrorFlipY.animateTo(0f, tween(210, easing = FastOutSlowInEasing)) }
                        spawnScale.animateTo(1f, tween(200, easing = FastOutSlowInEasing))
                    }
                    else -> {
                        spawnAlpha.snapTo(1f)
                        mirrorFlipY.snapTo(0f)
                        rotateKick.snapTo(-32f)
                        spawnScale.snapTo(1.12f)
                        launch { rotateKick.animateTo(0f, tween(160, easing = FastOutSlowInEasing)) }
                        spawnScale.animateTo(1f, tween(150, easing = FastOutSlowInEasing))
                    }
                }
            }
        } finally {
            withContext(NonCancellable) {
                spawnAlpha.snapTo(1f)
                spawnScale.snapTo(1f)
                rotateKick.snapTo(0f)
                mirrorFlipY.snapTo(0f)
            }
        }
    }

    val pedestalShape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier.clip(pedestalShape),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(10.dp)
                .padding(bottom = 2.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(
                    Brush.verticalGradient(listOf(theme.pedestalTop, theme.pedestalBottom))
                )
                .border(0.8.dp, theme.brassLight.copy(alpha = 0.65f), RoundedCornerShape(5.dp))
        )

        if (!piece.isPlaced && !isDragging) {
            // Soft radiant spotlight pooling on the pedestal beneath each piece
            Canvas(
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .size(width = 84.dp, height = 40.dp)
            ) {
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(theme.previewGlow.copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.72f),
                        radius = size.width * 0.5f
                    ),
                    blendMode = BlendMode.Plus
                )
            }
            Canvas(
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .size(60.dp)
                    .graphicsLayer {
                        scaleX = spawnScale.value
                        scaleY = spawnScale.value
                        alpha = spawnAlpha.value
                        rotationZ = rotateKick.value
                        rotationY = mirrorFlipY.value
                        cameraDistance = 12f * density
                    }
            ) {
                val maxDim = maxOf(piece.shape.width, piece.shape.height).coerceAtLeast(3)
                val cellSize = (size.minDimension / maxDim.toFloat()).coerceAtMost(size.minDimension / 3f)
                val offsetX = (size.width - piece.shape.width * cellSize) / 2f
                val offsetY = (size.height - piece.shape.height * cellSize) * 0.65f
                val style = theme.styleFor(piece.color)

                for (cell in piece.shape.cells) {
                    drawGemBlock(
                        topLeft = Offset(offsetX + cell.col * cellSize, offsetY + cell.row * cellSize),
                        size = cellSize,
                        style = style,
                        blockStyle = theme.blockRenderStyle
                    )
                }
            }
        }
    }
}

@Composable
private fun CornerBracketsOverlay(
    modifier: Modifier = Modifier,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    Canvas(modifier = modifier) {
        val len = 18f
        val stroke = 3f
        val c = theme.brassLight.copy(alpha = 0.85f)
        drawLine(c, Offset(0f, 0f), Offset(len, 0f), stroke)
        drawLine(c, Offset(0f, 0f), Offset(0f, len), stroke)
        drawLine(c, Offset(size.width, 0f), Offset(size.width - len, 0f), stroke)
        drawLine(c, Offset(size.width, 0f), Offset(size.width, len), stroke)
        drawLine(c, Offset(0f, size.height), Offset(len, size.height), stroke)
        drawLine(c, Offset(0f, size.height), Offset(0f, size.height - len), stroke)
        drawLine(c, Offset(size.width, size.height), Offset(size.width - len, size.height), stroke)
        drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - len), stroke)
    }
}
