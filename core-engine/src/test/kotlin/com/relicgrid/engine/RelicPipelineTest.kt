package com.relicgrid.engine

import com.relicgrid.engine.engine.GameEngine
import com.relicgrid.engine.engine.RelicDraftEngine
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.PieceCatalog
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.SpecialTileType
import com.relicgrid.engine.model.TrayPiece
import com.relicgrid.engine.seed.SeededRandom
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RelicPipelineTest {

    private val engine = GameEngine()
    private val draftEngine = RelicDraftEngine()

    @Test
    fun `destination catalog defines all 20 cities in ascending route order without stage numbers`() {
        val all = DestinationCatalog.ALL
        assertEquals(20, all.size)
        assertEquals((1..20).toList(), all.map { it.routeOrder })
        assertEquals("london", all.first().id)
        assertEquals("new_york", all.last().id)
        assertEquals(5000, all.first().targetScore)
        assertEquals(78000, all.last().targetScore)

        for (i in 0 until all.lastIndex) {
            assertTrue(all[i].targetScore < all[i + 1].targetScore)
        }
        val forbidden = Regex("""stage\s+\d+""", RegexOption.IGNORE_CASE)
        all.forEach { city ->
            assertFalse(forbidden.containsMatchIn(city.displayName))
            assertFalse(forbidden.containsMatchIn(city.tierCapsule))
        }
    }

    @Test
    fun `big ben chime fires only on every 4th move and clears 1 extra occupied block`() {
        val board = BoardState.fromRows(
            listOf(
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "RRR....."
            )
        )
        val initial = engine.newGame(
            DestinationCatalog.LONDON,
            seed = 42L,
            initialBoard = board,
            initialRelics = listOf(RelicCatalog.BIG_BEN_CHIME.id)
        ).copy(
            movesCount = 3,
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.EMERALD),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )

        val move4 = engine.placePiece(initial, trayIndex = 0, anchorRow = 0, anchorCol = 0)
        assertTrue(move4.accepted)
        assertEquals(90, move4.state.score) // 10 base + 80 Big Ben Chime
        assertEquals(1, move4.event?.extraBlastedCells?.size)
        assertEquals(1, move4.event?.relicTriggers?.size)
        assertEquals("big_ben_chime", move4.event?.relicTriggers?.first()?.relicId)
        assertEquals(3, move4.state.board.occupiedCount()) // 3 existing + 1 placed - 1 blasted
    }

    @Test
    fun `additive bonuses apply before multiplicative relic multipliers`() {
        // Row 0 nearly full -> placing DOT_1 at (0,7) clears outer row 0
        val board = BoardState.fromRows(
            listOf(
                "RRRRRRR.",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val state = engine.newGame(
            DestinationCatalog.LONDON,
            seed = 10L,
            initialBoard = board,
            initialRelics = listOf(
                RelicCatalog.BRANDENBURG_KEYSTONE.id,
                RelicCatalog.SCARAB_SEAL.id
            )
        ).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )

        val res = engine.placePiece(state, trayIndex = 0, anchorRow = 0, anchorCol = 7)
        // base 10 + (raw 100 + keystone 150) * scarab 2.5 = 10 + 625 = 635
        assertEquals(635, res.state.score)
        assertEquals(2, res.event?.relicTriggers?.size)
    }

    @Test
    fun `eiffel spire doubles vertical column clears`() {
        val board = BoardState.fromRows(
            listOf(
                "R.......",
                "B.......",
                "G.......",
                "Y.......",
                "R.......",
                "B.......",
                "G.......",
                "........"
            )
        )
        val state = engine.newGame(
            DestinationCatalog.LONDON,
            seed = 5L,
            initialBoard = board,
            initialRelics = listOf(RelicCatalog.EIFFEL_SPIRE.id)
        ).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val res = engine.placePiece(state, 0, anchorRow = 7, anchorCol = 0)
        // 10 + 100 * 2 = 210
        assertEquals(210, res.state.score)
    }

    @Test
    fun `warsaw amber, flame tower beacon, tidal totem, and bosphorus compass trigger properly`() {
        val crossBoard = BoardState.fromRows(
            listOf(
                "RRRRRRR.",
                ".......B",
                ".......G",
                ".......Y",
                ".......R",
                ".......B",
                ".......G",
                "Y......Y"
            )
        )
        val state = engine.newGame(
            DestinationCatalog.LONDON,
            seed = 19L,
            initialBoard = crossBoard,
            initialRelics = listOf(
                RelicCatalog.WARSAW_AMBER.id,
                RelicCatalog.BOSPHORUS_COMPASS.id,
                RelicCatalog.FLAME_TOWER_BEACON.id
            )
        ).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val res = engine.placePiece(state, 0, anchorRow = 0, anchorCol = 7)
        // 2 lines (row 0 + col 7): raw = 200 + 60 = 260; warsaw_amber = +200 -> 460
        // multiplier = 2.5 (bosphorus) * 2.0 (flame beacon) = 5.0 -> 460 * 5 = 2300; + 10 base = 2310
        assertEquals(2310, res.state.score)
        // Only 1 remaining occupied block (7, 0) after cross-clear so flame blasts it safely
        assertEquals(1, res.event?.extraBlastedCells?.size)
        assertEquals(0, res.state.board.occupiedCount())

        // Tidal Totem: +15/tile + +300 on 3+ lines
        val tripleBoard = BoardState.fromRows(
            listOf(
                "RRRRRRR.",
                "BBBBBBB.",
                "GGGGGGG.",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val tidalState = engine.newGame(
            DestinationCatalog.LONDON,
            seed = 3L,
            initialBoard = tripleBoard,
            initialRelics = listOf(RelicCatalog.TIDAL_TOTEM.id)
        ).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.LINE_3_V, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val tidalRes = engine.placePiece(tidalState, 0, anchorRow = 0, anchorCol = 7)
        // base 30 + totem placement 45 + raw 420 + totem 3-line 300 = 795
        assertEquals(795, tidalRes.state.score)
    }

    @Test
    fun `europe easy twists work for paris, berlin, warsaw, and istanbul`() {
        // Paris: STARLIGHT_CELLS spawns 2 stars, x1.5 on clearing through star, then respawns
        val parisBoard = BoardState.fromRows(
            listOf(
                "........",
                "RRRRRRR.",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val parisInit = engine.newGame(
            DestinationCatalog.PARIS,
            seed = 99L,
            initialBoard = parisBoard,
            initialRelics = emptyList()
        ).copy(
            specialTiles = mapOf(
                GridPos(1, 3) to SpecialTileType.STARLIGHT,
                GridPos(5, 5) to SpecialTileType.STARLIGHT
            ),
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val parisRes = engine.placePiece(parisInit, 0, anchorRow = 1, anchorCol = 7)
        assertEquals(160, parisRes.state.score) // 10 + 100 * 1.5
        assertEquals("×1.5 STARLIGHT!", parisRes.event?.twistCallout)
        assertEquals(2, parisRes.state.specialTiles.size)

        // Berlin: ARCHWAY_BONUS grants +120 on outer row clear
        val berlinBoard = BoardState.fromRows(
            listOf(
                "RRRRRRR.",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val berlinInit = engine.newGame(
            DestinationCatalog.BERLIN,
            seed = 1L,
            initialBoard = berlinBoard,
            initialRelics = emptyList()
        ).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val berlinRes = engine.placePiece(berlinInit, 0, anchorRow = 0, anchorCol = 7)
        assertEquals(230, berlinRes.state.score) // 10 + 100 + 120
        assertEquals("+120 ARCHWAY!", berlinRes.event?.twistCallout)

        // Warsaw: MERMAID_SHIELD grants +1 extra free Undo (2 total) and x1.25 multi-line
        val warsawBoard = BoardState.fromRows(
            listOf(
                "RRRRRRR.",
                "BBBBBBB.",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val warsawInit = engine.newGame(
            DestinationCatalog.WARSAW,
            seed = 1L,
            initialBoard = warsawBoard,
            initialRelics = emptyList()
        ).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOMINO_V, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        assertEquals(2, warsawInit.freeUndosRemaining)
        val warsawRes = engine.placePiece(warsawInit, 0, anchorRow = 0, anchorCol = 7)
        assertEquals(345, warsawRes.state.score) // 20 + (260 * 1.25 = 325)
        assertEquals("×1.25 MERMAID!", warsawRes.event?.twistCallout)

        // Istanbul: CROSS_BRIDGE grants x2 on row + col cross clear
        val istanbulBoard = BoardState.fromRows(
            listOf(
                "RRRRRRR.",
                ".......B",
                ".......G",
                ".......Y",
                ".......R",
                ".......B",
                ".......G",
                ".......Y"
            )
        )
        val istanbulInit = engine.newGame(
            DestinationCatalog.ISTANBUL,
            seed = 1L,
            initialBoard = istanbulBoard,
            initialRelics = emptyList()
        ).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val istanbulRes = engine.placePiece(istanbulInit, 0, anchorRow = 0, anchorCol = 7)
        assertEquals(530, istanbulRes.state.score) // 10 + 260 * 2.0
        assertEquals("×2 BRIDGE!", istanbulRes.event?.twistCallout)
    }

    @Test
    fun `relic draft engine offers 3 unique unowned relics, rerolls once, and caps at 4 slots`() {
        val rng = SeededRandom(777L)
        val offer = draftEngine.createOffer(
            clearedCity = DestinationCatalog.LONDON,
            equippedRelicIds = listOf(RelicCatalog.BIG_BEN_CHIME.id),
            rng = rng
        )
        assertEquals(3, offer.options.size)
        assertEquals(3, offer.options.map { it.id }.distinct().size)
        assertEquals("paris", offer.nextCity?.id)
        assertTrue(offer.options.none { it.id == RelicCatalog.BIG_BEN_CHIME.id })
        assertTrue(offer.options.any { it.id == RelicCatalog.EIFFEL_SPIRE.id })

        val rerolled = draftEngine.rerollOffer(offer, listOf(RelicCatalog.BIG_BEN_CHIME.id), rng)
        assertEquals(0, rerolled.rerollsRemaining)
        assertEquals(3, rerolled.options.size)
        assertEquals(rerolled, draftEngine.rerollOffer(rerolled, listOf(RelicCatalog.BIG_BEN_CHIME.id), rng))

        var equipped = listOf("big_ben_chime", "eiffel_spire", "brandenburg_keystone", "warsaw_amber")
        // Without replaceSlotIndex, 4-slot cap holds
        assertEquals(4, draftEngine.equipRelic(equipped, "scarab_seal").size)
        // With replaceSlotIndex, swaps cleanly
        equipped = draftEngine.equipRelic(equipped, "scarab_seal", replaceSlotIndex = 1)
        assertEquals("scarab_seal", equipped[1])
        assertNotNull(RelicCatalog.byId(equipped[1]))
    }

    @Test
    fun `baku ember scorch, new delhi diya diwali burst, and la spotlight multiplier fire cleanly`() {
        val row0Almost = BoardState.fromRows(
            listOf(
                "RRR.RRR.",
                ".B......",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )

        // Baku: clearing row 0 through Ember(0,3) grants +75 and scorches adjacent occupied neighbor
        val bakuInit = engine.newGame(
            DestinationCatalog.BAKU,
            seed = 1L,
            initialBoard = row0Almost,
            initialRelics = emptyList()
        ).copy(
            specialTiles = mapOf(GridPos(0, 3) to SpecialTileType.EMBER),
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOMINO_H, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        // Wait: dot at (0,3) and dot at (0,7) -> use 1-row board with only (0,7) missing
        val singleGapRow = BoardState.fromRows(
            listOf(
                "RRRBRRR.",
                "...G....",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val bakuState = bakuInit.copy(
            board = singleGapRow,
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val bakuRes = engine.placePiece(bakuState, 0, anchorRow = 0, anchorCol = 7)
        assertEquals(185, bakuRes.state.score) // 10 + (100 + 75)
        assertEquals("+75 EMBER!", bakuRes.event?.twistCallout)
        assertTrue(bakuRes.event!!.extraBlastedCells.contains(GridPos(1, 3)))
        assertEquals(2, bakuRes.state.specialTiles.count { it.value == SpecialTileType.EMBER })

        // New Delhi: lighting final Diya lamp triggers +80 + 350 Diwali burst and respawns 3 fresh lamps
        val delhiState = engine.newGame(
            DestinationCatalog.NEW_DELHI,
            seed = 2L,
            initialBoard = singleGapRow,
            initialRelics = emptyList()
        ).copy(
            specialTiles = mapOf(GridPos(0, 2) to SpecialTileType.DIYA_LAMP),
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val delhiRes = engine.placePiece(delhiState, 0, anchorRow = 0, anchorCol = 7)
        assertEquals(540, delhiRes.state.score) // 10 + (100 + 80 + 350)
        assertEquals("+350 DIWALI!", delhiRes.event?.twistCallout)
        assertEquals(3, delhiRes.state.specialTiles.count { it.value == SpecialTileType.DIYA_LAMP })

        // Los Angeles: clearing through Spotlight gives ×2.5
        val laState = engine.newGame(
            DestinationCatalog.LOS_ANGELES,
            seed = 3L,
            initialBoard = singleGapRow,
            initialRelics = emptyList()
        ).copy(
            specialTiles = mapOf(GridPos(0, 4) to SpecialTileType.SPOTLIGHT),
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val laRes = engine.placePiece(laState, 0, anchorRow = 0, anchorCol = 7)
        assertEquals(260, laRes.state.score) // 10 + (100 * 2.5)
        assertEquals("×2.5 SPOTLIGHT!", laRes.event?.twistCallout)
    }

    @Test
    fun `beijing dragon line, cairo pharaoh stones, tokyo overdrive, hanoi chain, and ny finale row fire accurately`() {
        // Beijing golden row activates on move 5 (movesCount = 4 -> row ((4/5)*3 + 2) % 8 = 2)
        val row2Board = BoardState.fromRows(
            listOf(
                "........",
                "........",
                "RRRBRRR.",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val beijingInit = engine.newGame(
            DestinationCatalog.BEIJING,
            seed = 4L,
            initialBoard = row2Board,
            initialRelics = emptyList()
        ).copy(
            specialTiles = emptyMap(),
            movesCount = 4,
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        assertEquals(2, beijingInit.activeGoldenRow())
        val beijingRes = engine.placePiece(beijingInit, 0, anchorRow = 2, anchorCol = 7)
        assertEquals(210, beijingRes.state.score) // 10 + 100 * 2.0
        assertEquals("×2 DRAGON!", beijingRes.event?.twistCallout)

        // Cairo pharaoh stone yields +150 instead of +60
        val row0Board = BoardState.fromRows(
            listOf(
                "RRRBRRR.",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val cairoInit = engine.newGame(
            DestinationCatalog.EGYPT,
            seed = 5L,
            initialBoard = row0Board,
            initialRelics = emptyList()
        ).copy(
            specialTiles = mapOf(GridPos(0, 3) to SpecialTileType.OBSTACLE),
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val cairoRes = engine.placePiece(cairoInit, 0, anchorRow = 0, anchorCol = 7)
        assertEquals(260, cairoRes.state.score) // 10 + 100 + 150
        assertEquals("+150 PHARAOH!", cairoRes.event?.twistCallout)

        // Hanoi Lantern Chain adds +0.20× streak ramp when streakAfter = 2 (1.25 + 0.20 = 1.45)
        val hanoiInit = engine.newGame(
            DestinationCatalog.HANOI,
            seed = 6L,
            initialBoard = row0Board,
            initialRelics = emptyList()
        ).copy(
            specialTiles = emptyMap(),
            streak = 1,
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val hanoiRes = engine.placePiece(hanoiInit, 0, anchorRow = 0, anchorCol = 7)
        assertEquals(155, hanoiRes.state.score) // 10 + round(100 * 1.45)
        assertEquals("LANTERN CHAIN!", hanoiRes.event?.twistCallout)

        // Tokyo Neon Overdrive multiplies by ×2 at streak 3 (10 + 100 * 2.0 * 1.5 = 310)
        val tokyoInit = engine.newGame(
            DestinationCatalog.TOKYO,
            seed = 7L,
            initialBoard = row0Board,
            initialRelics = emptyList()
        ).copy(
            specialTiles = emptyMap(),
            streak = 2,
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val tokyoRes = engine.placePiece(tokyoInit, 0, anchorRow = 0, anchorCol = 7)
        assertEquals(310, tokyoRes.state.score)
        assertEquals("×2 OVERDRIVE!", tokyoRes.event?.twistCallout)

        // New York rotating golden row at movesCount = 0 is row 3
        val row3Board = BoardState.fromRows(
            listOf(
                "........",
                "........",
                "........",
                "RRRBRRR.",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val nyInit = engine.newGame(
            DestinationCatalog.NEW_YORK,
            seed = 8L,
            initialBoard = row3Board,
            initialRelics = emptyList()
        ).copy(
            specialTiles = emptyMap(),
            movesCount = 0,
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        assertEquals(3, nyInit.activeGoldenRow())
        val nyRes = engine.placePiece(nyInit, 0, anchorRow = 3, anchorCol = 7)
        assertEquals(210, nyRes.state.score)
        assertEquals("×2 FINALE!", nyRes.event?.twistCallout)
    }

    @Test
    fun `all 6 new relics trigger cleanly and golden reel counts other triggered relics`() {
        assertEquals(20, RelicCatalog.ALL.size)

        val row0AndCrowded = BoardState.fromRows(
            listOf(
                "RRRR....",
                "GGGGY...",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val init = engine.newGame(
            DestinationCatalog.LONDON,
            seed = 99L,
            initialBoard = row0AndCrowded,
            initialRelics = listOf(
                RelicCatalog.LOTUS_MEDALLION.id,
                RelicCatalog.JADE_DRAGON_SEAL.id,
                RelicCatalog.LIBERTY_CROWN.id,
                RelicCatalog.GOLDEN_REEL.id
            )
        ).copy(
            clearTurnsCount = 2, // next clear = 3rd clear -> Lotus blooms!
            tray = listOf(
                TrayPiece(1L, PieceCatalog.LINE_4_H, BlockColor.SAPPHIRE),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.EMERALD)
            )
        )
        val res = engine.placePiece(init, 0, anchorRow = 0, anchorCol = 4)
        // Base = 40; Jade Dragon = +40 placement & +40 line; Lotus = +200; Liberty = +0.5x; Golden Reel = +1.5x (3 other relics)
        // Line mult = 1.0 + 0.5 + 1.5 = 3.0; line subtotal = (100 + 200 + 40) * 3.0 = 1020; total = 80 + 1020 = 1100
        assertEquals(1100, res.state.score)
        assertEquals(3, res.state.clearTurnsCount)
        assertEquals(4, res.event?.relicTriggers?.size)
        assertTrue(res.event!!.relicTriggers.any { it.relicId == RelicCatalog.GOLDEN_REEL.id && it.callout == "+1.5× REEL!" })

        // Sakura Katana slices fullest row/col (>= 4 blocks) & +120 pts at streak 3
        val katanaInit = engine.newGame(
            DestinationCatalog.LONDON,
            seed = 100L,
            initialBoard = BoardState.fromRows(
                listOf(
                    "RRRBRRR.",
                    "YYYYG...",
                    "........",
                    "........",
                    "........",
                    "........",
                    "........",
                    "........"
                )
            ),
            initialRelics = listOf(
                RelicCatalog.SAKURA_KATANA.id,
                RelicCatalog.HOAN_KIEM_LANTERN.id
            )
        ).copy(
            streak = 2, // next streak = 3
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE)
            )
        )
        val katanaRes = engine.placePiece(katanaInit, 0, anchorRow = 0, anchorCol = 7)
        // Base = 10; line = 100 + 120 = 220; streak = 1.5 + 0.5 = 2.0 -> total = 10 + 440 = 450
        assertEquals(450, katanaRes.state.score)
        assertEquals(0, katanaRes.state.board.occupiedCount())
    }

    @Test
    fun `six new world destinations and signature relics score deterministically`() {
        // Benin Bronze Mask (x1.8 row clear) + Aurora Penguin Charm (+150 & +0.4x)
        val board = BoardState.fromRows(
            listOf(
                "RRRRRRR.",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val init = engine.newGame(
            destination = DestinationCatalog.ANTARCTICA,
            seed = 777L,
            initialBoard = board,
            initialRelics = listOf(
                RelicCatalog.BENIN_BRONZE_MASK.id,
                RelicCatalog.AURORA_PENGUIN_CHARM.id
            )
        ).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.SAPPHIRE),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.GOLD)
            )
        )
        val res = engine.placePiece(init, 0, anchorRow = 0, anchorCol = 7)
        assertTrue(res.accepted)
        // Base = 10; line = (100 + 150) * (1.8 + 0.4) = 250 * 2.2 = 550; total = 560
        assertEquals(560, res.state.score)
        assertEquals(2, res.event?.relicTriggers?.size)

        // All 20 cities and 20 signature relics resolve cleanly
        assertEquals(20, DestinationCatalog.ALL.size)
        assertEquals(20, RelicCatalog.ALL.size)
        for (city in DestinationCatalog.ALL) {
            assertTrue(RelicCatalog.byId(city.signatureRelicId) != null, "Missing relic for ${city.id}")
        }
    }
}
