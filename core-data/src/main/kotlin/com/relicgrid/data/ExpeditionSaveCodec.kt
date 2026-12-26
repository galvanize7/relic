package com.relicgrid.data

import com.relicgrid.engine.engine.RelicDraftOffer
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.GameState
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.PieceCatalog
import com.relicgrid.engine.model.PieceShape
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.SpecialTileType
import com.relicgrid.engine.model.TrayPiece
import com.relicgrid.engine.model.UndoSnapshot
import com.relicgrid.engine.stats.ExpeditionStats
import org.json.JSONArray
import org.json.JSONObject

object ExpeditionSaveCodec {
    const val SCHEMA_VERSION = 1

    private const val KEY_VERSION = "v"
    private const val KEY_GAME_STATE = "game"
    private const val KEY_HAS_STARTED = "started"
    private const val KEY_UNLOCKED_CITIES = "unlocked"
    private const val KEY_BEST_SCORES = "bestScores"
    private const val KEY_EXPEDITION_RELICS = "expRelics"
    private const val KEY_DRAFT_OFFER = "draft"
    private const val KEY_SOUND = "sound"
    private const val KEY_HAPTICS = "haptics"
    private const val KEY_MUSIC = "music"
    private const val KEY_THEME_ID = "themeId"
    private const val KEY_DAILY_STREAK = "dailyStreak"
    private const val KEY_DAILY_LAST_DATE = "dailyLastDate"
    private const val KEY_DAILY_SCORES = "dailyScores"
    private const val KEY_LANGUAGE = "lang"
    private const val KEY_STATS = "stats"
    private const val KEY_WORLD_PASS = "worldPass"

    private const val KEY_STAT_GAMES = "games"
    private const val KEY_STAT_CITIES = "cities"
    private const val KEY_STAT_LINES = "lines"
    private const val KEY_STAT_BLOCKS = "blocks"
    private const val KEY_STAT_BEST_MOVE = "bestMove"
    private const val KEY_STAT_BEST_STREAK = "bestStreak"
    private const val KEY_STAT_DAILY_CLEARS = "dailyClears"
    private const val KEY_STAT_BEST_DAILY = "bestDaily"
    private const val KEY_STAT_RELICS = "relics"
    private const val KEY_STAT_HIGHEST_CITY = "highestCity"

    private const val KEY_DEST_ID = "destId"
    private const val KEY_BOARD = "board"
    private const val KEY_TRAY = "tray"
    private const val KEY_SCORE = "score"
    private const val KEY_STREAK = "streak"
    private const val KEY_BEST_STREAK = "bestStreak"
    private const val KEY_MOVES = "moves"
    private const val KEY_STATUS = "status"
    private const val KEY_UNDOS = "undos"
    private const val KEY_SWAPS = "swaps"
    private const val KEY_REVIVES = "revives"
    private const val KEY_EQUIPPED_RELICS = "relics"
    private const val KEY_RNG = "rng"
    private const val KEY_NEXT_ID = "nextId"
    private const val KEY_UNDO_SNAP = "undoSnap"
    private const val KEY_SPECIAL_TILES = "specials"
    private const val KEY_CLEAR_TURNS = "clearTurns"

    private const val KEY_PIECE_ID = "id"
    private const val KEY_SHAPE_ID = "shapeId"
    private const val KEY_WEIGHT = "weight"
    private const val KEY_CELLS = "cells"
    private const val KEY_COLOR = "color"
    private const val KEY_PLACED = "placed"
    private const val KEY_ROT_STEPS = "rotSteps"

    private const val KEY_ROW = "r"
    private const val KEY_COL = "c"
    private const val KEY_TYPE = "t"

    private const val KEY_ENTRY_ID = "id"
    private const val KEY_ENTRY_SCORE = "score"

    private const val KEY_CLEARED_CITY_ID = "clearedCityId"
    private const val KEY_NEXT_CITY_ID = "nextCityId"
    private const val KEY_OPTION_IDS = "optionIds"
    private const val KEY_REROLLS = "rerolls"

    fun encode(data: ExpeditionSaveData): String {
        val root = JSONObject()
        root.put(KEY_VERSION, SCHEMA_VERSION)
        root.put(KEY_GAME_STATE, encodeGameState(data.gameState))
        root.put(KEY_HAS_STARTED, data.hasStartedRun)
        root.put(KEY_UNLOCKED_CITIES, encodeStringArray(data.unlockedCityIds.toList()))
        root.put(KEY_BEST_SCORES, encodeBestScores(data.clearedCityBestScores))
        root.put(KEY_EXPEDITION_RELICS, encodeStringArray(data.expeditionRelicIds))
        data.activeDraftOffer?.let { root.put(KEY_DRAFT_OFFER, encodeDraftOffer(it)) }
        root.put(KEY_SOUND, data.soundEnabled)
        root.put(KEY_HAPTICS, data.hapticsEnabled)
        root.put(KEY_MUSIC, data.musicEnabled)
        root.put(KEY_THEME_ID, data.selectedThemeId)
        root.put(KEY_DAILY_STREAK, data.dailyStreak)
        root.put(KEY_DAILY_LAST_DATE, data.lastDailyClearedDateKey)
        root.put(KEY_DAILY_SCORES, encodeDailyScores(data.dailyBestScores))
        root.put(KEY_LANGUAGE, data.languageCode)
        root.put(KEY_STATS, encodeStats(data.stats))
        root.put(KEY_WORLD_PASS, data.hasWorldPass)
        return root.toString()
    }

    fun decode(raw: String): ExpeditionSaveData? = runCatching {
        val root = JSONObject(raw)
        if (root.optInt(KEY_VERSION, -1) != SCHEMA_VERSION) return null

        val gameObj = root.optJSONObject(KEY_GAME_STATE) ?: return null
        val gameState = decodeGameState(gameObj) ?: return null

        val validCityIds = DestinationCatalog.ALL.mapTo(mutableSetOf()) { it.id }
        val unlocked = decodeStringList(root.optJSONArray(KEY_UNLOCKED_CITIES))
            .filterTo(mutableSetOf()) { it in validCityIds }
        unlocked.add(DestinationCatalog.LONDON.id)

        val bestScores = decodeBestScores(root.optJSONArray(KEY_BEST_SCORES), validCityIds)
        val expeditionRelics = decodeStringList(root.optJSONArray(KEY_EXPEDITION_RELICS))
            .filter { RelicCatalog.byId(it) != null }
        val draftOffer = root.optJSONObject(KEY_DRAFT_OFFER)?.let { decodeDraftOffer(it) }

        ExpeditionSaveData(
            gameState = gameState,
            hasStartedRun = root.optBoolean(KEY_HAS_STARTED, false),
            unlockedCityIds = unlocked,
            clearedCityBestScores = bestScores,
            expeditionRelicIds = expeditionRelics,
            activeDraftOffer = draftOffer,
            soundEnabled = root.optBoolean(KEY_SOUND, true),
            hapticsEnabled = root.optBoolean(KEY_HAPTICS, true),
            musicEnabled = root.optBoolean(KEY_MUSIC, true),
            selectedThemeId = root.optString(KEY_THEME_ID, "expedition").ifBlank { "expedition" },
            dailyStreak = root.optInt(KEY_DAILY_STREAK, 0).coerceAtLeast(0),
            lastDailyClearedDateKey = root.optInt(KEY_DAILY_LAST_DATE, 0).coerceAtLeast(0),
            dailyBestScores = decodeDailyScores(root.optJSONArray(KEY_DAILY_SCORES)),
            languageCode = root.optString(KEY_LANGUAGE, ""),
            stats = decodeStats(root.optJSONObject(KEY_STATS)),
            hasWorldPass = root.optBoolean(KEY_WORLD_PASS, false)
        )
    }.getOrNull()

    private fun encodeGameState(state: GameState): JSONObject = JSONObject().apply {
        put(KEY_DEST_ID, state.destination.id)
        put(KEY_BOARD, encodeBoard(state.board))
        put(KEY_TRAY, encodeTray(state.tray))
        put(KEY_SCORE, state.score)
        put(KEY_STREAK, state.streak)
        put(KEY_BEST_STREAK, state.bestStreak)
        put(KEY_MOVES, state.movesCount)
        put(KEY_STATUS, state.status.name)
        put(KEY_UNDOS, state.freeUndosRemaining)
        put(KEY_SWAPS, state.freeSwapsRemaining)
        put(KEY_REVIVES, state.freeRevivesRemaining)
        put(KEY_EQUIPPED_RELICS, encodeStringArray(state.equippedRelicIds))
        put(KEY_RNG, state.rngState)
        put(KEY_NEXT_ID, state.nextPieceId)
        state.undoSnapshot?.let { put(KEY_UNDO_SNAP, encodeUndoSnapshot(it)) }
        put(KEY_SPECIAL_TILES, encodeSpecialTiles(state.specialTiles))
        put(KEY_CLEAR_TURNS, state.clearTurnsCount)
    }

    private fun decodeGameState(obj: JSONObject): GameState? {
        val destId = obj.optString(KEY_DEST_ID, "")
        val destination = DestinationCatalog.ALL.firstOrNull { it.id == destId } ?: return null
        val board = decodeBoard(obj.optString(KEY_BOARD, "")) ?: return null
        val tray = decodeTray(obj.optJSONArray(KEY_TRAY)) ?: return null
        val status = runCatching { GameStatus.valueOf(obj.optString(KEY_STATUS, "")) }.getOrNull()
            ?: return null
        val equippedRelics = decodeStringList(obj.optJSONArray(KEY_EQUIPPED_RELICS))
            .filter { RelicCatalog.byId(it) != null }
        val undoSnapshot = obj.optJSONObject(KEY_UNDO_SNAP)?.let { decodeUndoSnapshot(it) }
        val specialTiles = decodeSpecialTiles(obj.optJSONArray(KEY_SPECIAL_TILES))

        return GameState(
            destination = destination,
            board = board,
            tray = tray,
            score = obj.optInt(KEY_SCORE, 0),
            streak = obj.optInt(KEY_STREAK, 0),
            bestStreak = obj.optInt(KEY_BEST_STREAK, 0),
            movesCount = obj.optInt(KEY_MOVES, 0),
            status = status,
            freeUndosRemaining = obj.optInt(KEY_UNDOS, 0),
            freeSwapsRemaining = obj.optInt(KEY_SWAPS, 0),
            freeRevivesRemaining = obj.optInt(KEY_REVIVES, 0),
            equippedRelicIds = equippedRelics,
            rngState = obj.optLong(KEY_RNG, 0L),
            nextPieceId = obj.optLong(KEY_NEXT_ID, 1L),
            undoSnapshot = undoSnapshot,
            lastMoveEvent = null,
            specialTiles = specialTiles,
            clearTurnsCount = obj.optInt(KEY_CLEAR_TURNS, 0)
        )
    }

    private fun encodeUndoSnapshot(snapshot: UndoSnapshot): JSONObject = JSONObject().apply {
        put(KEY_BOARD, encodeBoard(snapshot.board))
        put(KEY_TRAY, encodeTray(snapshot.tray))
        put(KEY_SCORE, snapshot.score)
        put(KEY_STREAK, snapshot.streak)
        put(KEY_BEST_STREAK, snapshot.bestStreak)
        put(KEY_MOVES, snapshot.movesCount)
        put(KEY_RNG, snapshot.rngState)
        put(KEY_NEXT_ID, snapshot.nextPieceId)
        put(KEY_STATUS, snapshot.status.name)
        put(KEY_SPECIAL_TILES, encodeSpecialTiles(snapshot.specialTiles))
        put(KEY_CLEAR_TURNS, snapshot.clearTurnsCount)
    }

    private fun decodeUndoSnapshot(obj: JSONObject): UndoSnapshot? {
        val board = decodeBoard(obj.optString(KEY_BOARD, "")) ?: return null
        val tray = decodeTray(obj.optJSONArray(KEY_TRAY)) ?: return null
        val status = runCatching { GameStatus.valueOf(obj.optString(KEY_STATUS, "")) }.getOrNull()
            ?: return null
        val specialTiles = decodeSpecialTiles(obj.optJSONArray(KEY_SPECIAL_TILES))

        return UndoSnapshot(
            board = board,
            tray = tray,
            score = obj.optInt(KEY_SCORE, 0),
            streak = obj.optInt(KEY_STREAK, 0),
            bestStreak = obj.optInt(KEY_BEST_STREAK, 0),
            movesCount = obj.optInt(KEY_MOVES, 0),
            rngState = obj.optLong(KEY_RNG, 0L),
            nextPieceId = obj.optLong(KEY_NEXT_ID, 1L),
            status = status,
            specialTiles = specialTiles,
            clearTurnsCount = obj.optInt(KEY_CLEAR_TURNS, 0)
        )
    }

    private fun encodeBoard(board: BoardState): String = buildString(BoardState.BOARD_SIZE * BoardState.BOARD_SIZE) {
        for (cell in board.cells) {
            append(
                when (cell) {
                    BlockColor.CRIMSON -> 'R'
                    BlockColor.SAPPHIRE -> 'B'
                    BlockColor.EMERALD -> 'G'
                    BlockColor.GOLD -> 'Y'
                    null -> '.'
                }
            )
        }
    }

    private fun decodeBoard(encoded: String): BoardState? {
        val expectedLength = BoardState.BOARD_SIZE * BoardState.BOARD_SIZE
        if (encoded.length != expectedLength) return null
        val cells = ArrayList<BlockColor?>(expectedLength)
        for (ch in encoded) {
            val color = when (ch) {
                'R' -> BlockColor.CRIMSON
                'B' -> BlockColor.SAPPHIRE
                'G' -> BlockColor.EMERALD
                'Y' -> BlockColor.GOLD
                '.' -> null
                else -> return null
            }
            cells.add(color)
        }
        return BoardState(cells)
    }

    private fun encodeTray(tray: List<TrayPiece>): JSONArray {
        val arr = JSONArray()
        for (piece in tray) {
            val cellsArr = JSONArray()
            for (pos in piece.shape.cells) {
                cellsArr.put(JSONArray().put(pos.row).put(pos.col))
            }
            arr.put(
                JSONObject()
                    .put(KEY_PIECE_ID, piece.instanceId)
                    .put(KEY_SHAPE_ID, piece.shape.id)
                    .put(KEY_WEIGHT, piece.shape.weight)
                    .put(KEY_CELLS, cellsArr)
                    .put(KEY_COLOR, piece.color.name)
                    .put(KEY_PLACED, piece.isPlaced)
                    .put(KEY_ROT_STEPS, piece.rotationsSinceMirror)
            )
        }
        return arr
    }

    private fun decodeTray(arr: JSONArray?): List<TrayPiece>? {
        if (arr == null || arr.length() == 0) return null
        val tray = ArrayList<TrayPiece>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: return null
            val instanceId = obj.optLong(KEY_PIECE_ID, -1L)
            if (instanceId < 0L) return null
            val shapeId = obj.optString(KEY_SHAPE_ID, "")
            val weight = obj.optInt(KEY_WEIGHT, 1).coerceAtLeast(1)
            val color = runCatching { BlockColor.valueOf(obj.optString(KEY_COLOR, "")) }.getOrNull()
                ?: return null
            val isPlaced = obj.optBoolean(KEY_PLACED, false)
            val rotSteps = obj.optInt(KEY_ROT_STEPS, 0).coerceAtLeast(0)

            val shape = decodePieceShape(shapeId, weight, obj.optJSONArray(KEY_CELLS)) ?: return null
            tray.add(
                TrayPiece(
                    instanceId = instanceId,
                    shape = shape,
                    color = color,
                    isPlaced = isPlaced,
                    rotationsSinceMirror = rotSteps
                )
            )
        }
        return tray
    }

    private fun decodePieceShape(
        shapeId: String,
        weight: Int,
        cellsArr: JSONArray?
    ): PieceShape? {
        val parsed = if (cellsArr != null && cellsArr.length() > 0) {
            runCatching {
                val cells = ArrayList<GridPos>(cellsArr.length())
                for (i in 0 until cellsArr.length()) {
                    val pair = cellsArr.optJSONArray(i) ?: error("Invalid cell pair")
                    val row = pair.optInt(0, -1)
                    val col = pair.optInt(1, -1)
                    require(row in 0 until BoardState.BOARD_SIZE && col in 0 until BoardState.BOARD_SIZE)
                    cells.add(GridPos(row, col))
                }
                PieceShape(id = shapeId.ifEmpty { "custom" }, cells = cells, weight = weight)
            }.getOrNull()
        } else {
            null
        }
        return parsed ?: PieceCatalog.ALL.firstOrNull { it.id == shapeId }
    }

    private fun encodeSpecialTiles(specialTiles: Map<GridPos, SpecialTileType>): JSONArray {
        val arr = JSONArray()
        for ((pos, type) in specialTiles) {
            arr.put(
                JSONObject()
                    .put(KEY_ROW, pos.row)
                    .put(KEY_COL, pos.col)
                    .put(KEY_TYPE, type.name)
            )
        }
        return arr
    }

    private fun decodeSpecialTiles(arr: JSONArray?): Map<GridPos, SpecialTileType> {
        if (arr == null) return emptyMap()
        val result = linkedMapOf<GridPos, SpecialTileType>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val row = obj.optInt(KEY_ROW, -1)
            val col = obj.optInt(KEY_COL, -1)
            if (row !in 0 until BoardState.BOARD_SIZE || col !in 0 until BoardState.BOARD_SIZE) continue
            val type = runCatching { SpecialTileType.valueOf(obj.optString(KEY_TYPE, "")) }.getOrNull()
                ?: continue
            result[GridPos(row, col)] = type
        }
        return result
    }

    private fun encodeBestScores(scores: Map<String, Int>): JSONArray {
        val arr = JSONArray()
        for ((id, score) in scores) {
            arr.put(
                JSONObject()
                    .put(KEY_ENTRY_ID, id)
                    .put(KEY_ENTRY_SCORE, score)
            )
        }
        return arr
    }

    private fun decodeBestScores(arr: JSONArray?, validCityIds: Set<String>): Map<String, Int> {
        if (arr == null) return emptyMap()
        val result = linkedMapOf<String, Int>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString(KEY_ENTRY_ID, "")
            if (id !in validCityIds) continue
            val score = obj.optInt(KEY_ENTRY_SCORE, 0)
            if (score >= 0) {
                result[id] = score
            }
        }
        return result
    }

    private fun encodeDraftOffer(offer: RelicDraftOffer): JSONObject = JSONObject().apply {
        put(KEY_CLEARED_CITY_ID, offer.clearedCity.id)
        offer.nextCity?.let { put(KEY_NEXT_CITY_ID, it.id) }
        put(KEY_OPTION_IDS, encodeStringArray(offer.options.map { it.id }))
        put(KEY_REROLLS, offer.rerollsRemaining)
    }

    private fun decodeDraftOffer(obj: JSONObject): RelicDraftOffer? {
        val clearedId = obj.optString(KEY_CLEARED_CITY_ID, "")
        val clearedCity = DestinationCatalog.ALL.firstOrNull { it.id == clearedId } ?: return null
        val nextId = if (obj.has(KEY_NEXT_CITY_ID)) obj.optString(KEY_NEXT_CITY_ID, "") else ""
        val nextCity = if (nextId.isNotEmpty()) {
            DestinationCatalog.ALL.firstOrNull { it.id == nextId }
        } else {
            null
        }
        val options = decodeStringList(obj.optJSONArray(KEY_OPTION_IDS))
            .mapNotNull { RelicCatalog.byId(it) }
        if (options.isEmpty()) return null

        return RelicDraftOffer(
            clearedCity = clearedCity,
            nextCity = nextCity,
            options = options,
            rerollsRemaining = obj.optInt(KEY_REROLLS, 0).coerceAtLeast(0)
        )
    }

    private fun encodeStringArray(values: List<String>): JSONArray {
        val arr = JSONArray()
        for (value in values) {
            arr.put(value)
        }
        return arr
    }

    private fun decodeStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val value = arr.optString(i, "")
            if (value.isNotEmpty()) {
                list.add(value)
            }
        }
        return list
    }

    private fun encodeDailyScores(scores: Map<Int, Int>): JSONArray {
        val arr = JSONArray()
        for ((dateKey, score) in scores) {
            arr.put(
                JSONObject()
                    .put(KEY_ENTRY_ID, dateKey)
                    .put(KEY_ENTRY_SCORE, score)
            )
        }
        return arr
    }

    private fun decodeDailyScores(arr: JSONArray?): Map<Int, Int> {
        if (arr == null) return emptyMap()
        val result = linkedMapOf<Int, Int>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val dateKey = obj.optInt(KEY_ENTRY_ID, 0)
            val score = obj.optInt(KEY_ENTRY_SCORE, -1)
            if (dateKey >= 20000101 && score >= 0) {
                result[dateKey] = score
            }
        }
        return result
    }

    private fun encodeStats(stats: ExpeditionStats): JSONObject = JSONObject().apply {
        put(KEY_STAT_GAMES, stats.totalGamesPlayed)
        put(KEY_STAT_CITIES, stats.totalCitiesCleared)
        put(KEY_STAT_LINES, stats.totalLinesCleared)
        put(KEY_STAT_BLOCKS, stats.totalBlocksPlaced)
        put(KEY_STAT_BEST_MOVE, stats.bestSingleMoveScore)
        put(KEY_STAT_BEST_STREAK, stats.bestStreakEver)
        put(KEY_STAT_DAILY_CLEARS, stats.totalDailyChallengesCleared)
        put(KEY_STAT_BEST_DAILY, stats.bestDailyStreak)
        put(KEY_STAT_RELICS, stats.totalRelicTriggers)
        put(KEY_STAT_HIGHEST_CITY, stats.highestCityScore)
    }

    private fun decodeStats(obj: JSONObject?): ExpeditionStats {
        if (obj == null) return ExpeditionStats()
        return ExpeditionStats(
            totalGamesPlayed = obj.optInt(KEY_STAT_GAMES, 0).coerceAtLeast(0),
            totalCitiesCleared = obj.optInt(KEY_STAT_CITIES, 0).coerceAtLeast(0),
            totalLinesCleared = obj.optInt(KEY_STAT_LINES, 0).coerceAtLeast(0),
            totalBlocksPlaced = obj.optInt(KEY_STAT_BLOCKS, 0).coerceAtLeast(0),
            bestSingleMoveScore = obj.optInt(KEY_STAT_BEST_MOVE, 0).coerceAtLeast(0),
            bestStreakEver = obj.optInt(KEY_STAT_BEST_STREAK, 0).coerceAtLeast(0),
            totalDailyChallengesCleared = obj.optInt(KEY_STAT_DAILY_CLEARS, 0).coerceAtLeast(0),
            bestDailyStreak = obj.optInt(KEY_STAT_BEST_DAILY, 0).coerceAtLeast(0),
            totalRelicTriggers = obj.optInt(KEY_STAT_RELICS, 0).coerceAtLeast(0),
            highestCityScore = obj.optInt(KEY_STAT_HIGHEST_CITY, 0).coerceAtLeast(0)
        )
    }
}
