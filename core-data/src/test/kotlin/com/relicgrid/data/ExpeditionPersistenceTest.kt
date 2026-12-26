package com.relicgrid.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.relicgrid.engine.engine.GameEngine
import com.relicgrid.engine.engine.RelicDraftOffer
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.PieceCatalog
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.SpecialTileType
import com.relicgrid.engine.model.TrayPiece
import com.relicgrid.engine.model.UndoSnapshot
import com.relicgrid.engine.stats.ExpeditionStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path

@OptIn(ExperimentalCoroutinesApi::class)
class ExpeditionPersistenceTest {

    private val engine = GameEngine()

    private fun buildRichSampleData(): ExpeditionSaveData {
        val board = BoardState.fromRows(
            listOf(
                "RBGY....",
                "........",
                "..R.....",
                "........",
                "....G...",
                "........",
                "......Y.",
                "B......."
            )
        )
        val rotatedPiece = PieceCatalog.L_4_RIGHT.rotated90Cw()
        val initialTray = listOf(
            TrayPiece(10L, rotatedPiece, BlockColor.GOLD, isPlaced = false),
            TrayPiece(11L, PieceCatalog.DOMINO_H, BlockColor.CRIMSON, isPlaced = false),
            TrayPiece(12L, PieceCatalog.DOT_1, BlockColor.EMERALD, isPlaced = false)
        )
        val baseState = engine.newGame(
            destination = DestinationCatalog.PARIS,
            seed = 42L,
            initialBoard = board,
            initialRelics = listOf(RelicCatalog.BIG_BEN_CHIME.id, RelicCatalog.EIFFEL_SPIRE.id)
        ).copy(
            tray = initialTray,
            score = 1230,
            streak = 2,
            bestStreak = 3,
            movesCount = 5,
            status = GameStatus.PLAYING,
            freeUndosRemaining = 1,
            freeSwapsRemaining = 0,
            freeRevivesRemaining = 1,
            specialTiles = mapOf(
                GridPos(1, 3) to SpecialTileType.STARLIGHT,
                GridPos(5, 5) to SpecialTileType.STARLIGHT
            )
        )
        val undoSnapshot = UndoSnapshot(
            board = BoardState(),
            tray = listOf(
                TrayPiece(7L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE, isPlaced = false),
                TrayPiece(8L, PieceCatalog.SQUARE_2X2, BlockColor.GOLD, isPlaced = false),
                TrayPiece(9L, PieceCatalog.LINE_3_H, BlockColor.CRIMSON, isPlaced = false)
            ),
            score = 980,
            streak = 1,
            bestStreak = 3,
            movesCount = 4,
            rngState = 777L,
            nextPieceId = 10L,
            status = GameStatus.PLAYING,
            specialTiles = mapOf(GridPos(2, 2) to SpecialTileType.STARLIGHT)
        )
        val draftOffer = RelicDraftOffer(
            clearedCity = DestinationCatalog.LONDON,
            nextCity = DestinationCatalog.PARIS,
            options = listOf(
                RelicCatalog.EIFFEL_SPIRE,
                RelicCatalog.WARSAW_AMBER,
                RelicCatalog.SCARAB_SEAL
            ),
            rerollsRemaining = 1
        )
        return ExpeditionSaveData(
            gameState = baseState.copy(undoSnapshot = undoSnapshot),
            hasStartedRun = true,
            unlockedCityIds = setOf(DestinationCatalog.LONDON.id, DestinationCatalog.PARIS.id),
            clearedCityBestScores = mapOf(DestinationCatalog.LONDON.id to 5240),
            expeditionRelicIds = listOf(RelicCatalog.BIG_BEN_CHIME.id, RelicCatalog.EIFFEL_SPIRE.id),
            activeDraftOffer = draftOffer,
            soundEnabled = false,
            hapticsEnabled = false,
            musicEnabled = false,
            languageCode = "tr"
        )
    }

    @Test
    fun `codec round-trips full expedition state including rotated tray, specials, undo, and draft`() {
        val original = buildRichSampleData()
        val encoded = ExpeditionSaveCodec.encode(original)
        val decoded = ExpeditionSaveCodec.decode(encoded)

        assertNotNull(decoded)
        assertEquals(original, decoded)
    }

    @Test
    fun `codec returns null safely on corrupt JSON, wrong version, or unknown destination`() {
        assertNull(ExpeditionSaveCodec.decode("not valid json {{{"))
        assertNull(ExpeditionSaveCodec.decode("""{"v":999,"game":{}}"""))
        assertNull(
            ExpeditionSaveCodec.decode(
                """{"v":1,"game":{"destId":"atlantis","board":"${".".repeat(64)}","tray":[],"status":"PLAYING"}}"""
            )
        )
    }

    @Test
    fun `dataStore repository persists across instances, supports undo after reload, and clears`(@TempDir tempDir: Path) =
        runTest {
            val storeFile = File(tempDir.toFile(), "atlas_grid_test.preferences_pb")
            val sample = buildRichSampleData()
            val preMoveBoard = sample.gameState.undoSnapshot?.board

            val scope1 = CoroutineScope(StandardTestDispatcher(testScheduler) + SupervisorJob())
            val dataStore1 = PreferenceDataStoreFactory.create(
                scope = scope1,
                produceFile = { storeFile }
            )
            val repo1 = DataStoreExpeditionRepository(dataStore1, scope1)
            repo1.save(sample)
            repo1.awaitSaved()
            scope1.coroutineContext.job.cancelAndJoin()

            val scope2 = CoroutineScope(StandardTestDispatcher(testScheduler) + SupervisorJob())
            val dataStore2 = PreferenceDataStoreFactory.create(
                scope = scope2,
                produceFile = { storeFile }
            )
            val repo2 = DataStoreExpeditionRepository(dataStore2, scope2)
            val loaded = repo2.load()

            assertNotNull(loaded)
            assertEquals(sample, loaded)

            val undone = engine.undo(loaded!!.gameState)
            assertEquals(preMoveBoard, undone.board)
            assertEquals(980, undone.score)
            assertEquals(0, undone.freeUndosRemaining)

            repo2.clear()
            repo2.awaitSaved()
            assertNull(repo2.load())
            scope2.coroutineContext.job.cancelAndJoin()
        }

    @Test
    fun `codec round-trips clearTurnsCount and M3 special tile types`() {
        val sample = buildRichSampleData()
        val withM3 = sample.copy(
            gameState = sample.gameState.copy(
                clearTurnsCount = 7,
                specialTiles = mapOf(
                    GridPos(0, 1) to SpecialTileType.EMBER,
                    GridPos(2, 3) to SpecialTileType.DIYA_LAMP,
                    GridPos(4, 5) to SpecialTileType.SPOTLIGHT,
                    GridPos(6, 7) to SpecialTileType.OBSTACLE
                )
            )
        )
        val encoded = ExpeditionSaveCodec.encode(withM3)
        val decoded = ExpeditionSaveCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(7, decoded!!.gameState.clearTurnsCount)
        assertEquals(withM3.gameState.specialTiles, decoded.gameState.specialTiles)
    }

    @Test
    fun `codec round-trips selectedThemeId, dailyStreak, lastDailyClearedDateKey, and dailyBestScores`() {
        val sample = buildRichSampleData().copy(
            selectedThemeId = "oled_obsidian",
            dailyStreak = 6,
            lastDailyClearedDateKey = 20261220,
            dailyBestScores = mapOf(20261219 to 14250, 20261220 to 19800)
        )
        val encoded = ExpeditionSaveCodec.encode(sample)
        val decoded = ExpeditionSaveCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals("oled_obsidian", decoded!!.selectedThemeId)
        assertEquals(6, decoded.dailyStreak)
        assertEquals(20261220, decoded.lastDailyClearedDateKey)
        assertEquals(sample.dailyBestScores, decoded.dailyBestScores)
    }

    @Test
    fun `codec round-trips ExpeditionStats and hasWorldPass entitlement`() {
        val richStats = ExpeditionStats(
            totalGamesPlayed = 24,
            totalCitiesCleared = 11,
            totalLinesCleared = 185,
            totalBlocksPlaced = 1640,
            bestSingleMoveScore = 4120,
            bestStreakEver = 6,
            totalDailyChallengesCleared = 5,
            bestDailyStreak = 4,
            totalRelicTriggers = 92,
            highestCityScore = 31500
        )
        val sample = buildRichSampleData().copy(
            stats = richStats,
            hasWorldPass = true
        )
        val encoded = ExpeditionSaveCodec.encode(sample)
        val decoded = ExpeditionSaveCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(richStats, decoded!!.stats)
        assertEquals(true, decoded.hasWorldPass)
    }

    @Test
    fun `codec decodes legacy v1 saves missing stats and worldPass cleanly`() {
        val sample = buildRichSampleData()
        val raw = org.json.JSONObject(ExpeditionSaveCodec.encode(sample)).apply {
            remove("stats")
            remove("worldPass")
        }.toString()
        val decoded = ExpeditionSaveCodec.decode(raw)
        assertNotNull(decoded)
        assertEquals(ExpeditionStats(), decoded!!.stats)
        assertEquals(false, decoded.hasWorldPass)
    }

    @Test
    fun `codec round-trips TrayPiece rotationsSinceMirror and defaults missing field to zero`() {
        val sample = buildRichSampleData()
        val tappedPiece = TrayPiece(
            instanceId = 55L,
            shape = PieceCatalog.L_4_RIGHT,
            color = BlockColor.SAPPHIRE
        ).nextTapTransform().nextTapTransform().nextTapTransform()
        assertEquals(3, tappedPiece.rotationsSinceMirror)

        val withRotatedTray = sample.copy(
            gameState = sample.gameState.copy(
                tray = listOf(tappedPiece, sample.gameState.tray[1], sample.gameState.tray[2])
            )
        )
        val encoded = ExpeditionSaveCodec.encode(withRotatedTray)
        val decoded = ExpeditionSaveCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(3, decoded!!.gameState.tray[0].rotationsSinceMirror)
        assertEquals(tappedPiece.shape, decoded.gameState.tray[0].shape)

        // Legacy JSON without rotSteps decodes safely to 0
        val legacyJson = org.json.JSONObject(encoded).apply {
            val trayArr = getJSONObject("game").getJSONArray("tray")
            trayArr.getJSONObject(0).remove("rotSteps")
        }.toString()
        val decodedLegacy = ExpeditionSaveCodec.decode(legacyJson)
        assertNotNull(decodedLegacy)
        assertEquals(0, decodedLegacy!!.gameState.tray[0].rotationsSinceMirror)
    }
}
