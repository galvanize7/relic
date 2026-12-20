package com.relicgrid.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

interface SoundController {
    var enabled: Boolean
    fun onPiecePickup()
    fun onPieceRotate()
    fun onPiecePlaced(tileCount: Int = 1)
    fun onLineCleared(lines: Int, streak: Int)
    fun onCityCleared()
    fun onError()
    fun release()
}

/**
 * Zero-dependency polyphonic procedural SFX synthesizer backed by Android SoundPool.
 * Generates soft warm mahogany-and-crystal WAV cues on a background daemon thread
 * so startup is instant and zero raw audio files bloat the APK.
 */
class AndroidSoundController(context: Context) : SoundController {
    @Volatile
    override var enabled: Boolean = true

    private val released = AtomicBoolean(false)
    private val loadedIds = ConcurrentHashMap.newKeySet<Int>()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    @Volatile private var pickupSoundId: Int = 0
    @Volatile private var rotateSoundId: Int = 0
    @Volatile private var placeSoundId: Int = 0
    @Volatile private var clearSoundId: Int = 0
    @Volatile private var cityClearSoundId: Int = 0
    @Volatile private var errorSoundId: Int = 0

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }
        val cacheDir = File(context.cacheDir, SFX_CACHE_DIR)
        Thread({
            initSamples(cacheDir)
        }, "AtlasGrid-SfxInit").apply {
            isDaemon = true
            start()
        }
    }

    override fun onPiecePickup() {
        play(pickupSoundId, volume = 0.22f, rate = 1.0f)
    }

    override fun onPieceRotate() {
        play(rotateSoundId, volume = 0.26f, rate = 1.0f)
    }

    override fun onPiecePlaced(tileCount: Int) {
        val rate = (0.96f + tileCount.coerceIn(1, 6) * 0.02f).coerceIn(0.9f, 1.15f)
        play(placeSoundId, volume = 0.42f, rate = rate)
    }

    override fun onLineCleared(lines: Int, streak: Int) {
        val rate = (1.0f + (streak - 1).coerceIn(0, 4) * 0.08f + (lines - 1).coerceIn(0, 3) * 0.05f)
            .coerceAtMost(1.5f)
        play(clearSoundId, volume = 0.52f, rate = rate)
    }

    override fun onCityCleared() {
        play(cityClearSoundId, volume = 0.56f, rate = 1.0f)
    }

    override fun onError() {
        play(errorSoundId, volume = 0.26f, rate = 1.0f)
    }

    override fun release() {
        if (released.compareAndSet(false, true)) {
            loadedIds.clear()
            runCatching { soundPool.release() }
        }
    }

    private fun play(soundId: Int, volume: Float, rate: Float) {
        if (!enabled || released.get() || soundId == 0 || soundId !in loadedIds) return
        runCatching {
            soundPool.play(soundId, volume, volume, 1, 0, rate)
        }
    }

    private fun initSamples(dir: File) {
        runCatching {
            if (!dir.exists()) dir.mkdirs()

            placeSoundId = loadOrSynthesize(File(dir, "place.wav")) { synthesizePlace() }
            pickupSoundId = loadOrSynthesize(File(dir, "pickup.wav")) { synthesizePickup() }
            rotateSoundId = loadOrSynthesize(File(dir, "rotate.wav")) { synthesizeRotate() }
            clearSoundId = loadOrSynthesize(File(dir, "clear.wav")) { synthesizeClear() }
            cityClearSoundId = loadOrSynthesize(File(dir, "city_clear.wav")) { synthesizeCityClear() }
            errorSoundId = loadOrSynthesize(File(dir, "error.wav")) { synthesizeError() }
        }
    }

    private fun loadOrSynthesize(file: File, generator: () -> ShortArray): Int {
        if (released.get()) return 0
        if (!file.exists() || file.length() <= WAV_HEADER_BYTES) {
            val samples = generator()
            val tmp = File(file.parentFile, "${file.name}.tmp")
            tmp.writeBytes(encodeWavMono16(samples))
            if (!tmp.renameTo(file)) {
                file.writeBytes(tmp.readBytes())
                tmp.delete()
            }
        }
        if (released.get()) return 0
        return runCatching { soundPool.load(file.absolutePath, 1) }.getOrDefault(0)
    }

    /** Warm mahogany "tok" pitch-drop layered with a delicate crystal overtone (~80ms). */
    private fun synthesizePlace(): ShortArray {
        val count = (SAMPLE_RATE * 0.080).toInt()
        val out = ShortArray(count)
        var phaseBody = 0.0
        var phaseOvertone = 0.0
        var phaseSpark = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val bodyFreq = 290.0 + (155.0 - 290.0) * (progress * progress)
            phaseBody += 2.0 * PI * bodyFreq / SAMPLE_RATE
            phaseOvertone += 2.0 * PI * 880.0 / SAMPLE_RATE
            phaseSpark += 2.0 * PI * 1320.0 / SAMPLE_RATE

            val attack = (t / 0.002).coerceIn(0.0, 1.0)
            val tailFade = ((1.0 - progress) / 0.12).coerceIn(0.0, 1.0)
            val bodyEnv = attack * exp(-t * 42.0) * tailFade
            val overtoneEnv = attack * exp(-t * 68.0) * tailFade

            val sample = sin(phaseBody) * 0.72 * bodyEnv +
                sin(phaseOvertone) * 0.22 * overtoneEnv +
                sin(phaseSpark) * 0.10 * overtoneEnv
            out[i] = toPcm16(sample * 0.85)
        }
        return out
    }

    /** Light airy upward pop when lifting a piece from the tray (~38ms). */
    private fun synthesizePickup(): ShortArray {
        val count = (SAMPLE_RATE * 0.038).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 420.0 + (620.0 - 420.0) * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = (t / 0.002).coerceIn(0.0, 1.0) * exp(-t * 65.0) * ((1.0 - progress) / 0.2).coerceIn(0.0, 1.0)
            out[i] = toPcm16(sin(phase) * env * 0.65)
        }
        return out
    }

    /** Crisp delicate brass bezel click for rotate/mirror (~45ms). */
    private fun synthesizeRotate(): ShortArray {
        val count = (SAMPLE_RATE * 0.045).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        var phaseHigh = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 740.0 + (980.0 - 740.0) * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            phaseHigh += 2.0 * PI * 1480.0 / SAMPLE_RATE
            val env = (t / 0.0018).coerceIn(0.0, 1.0) * exp(-t * 78.0) * ((1.0 - progress) / 0.15).coerceIn(0.0, 1.0)
            out[i] = toPcm16((sin(phase) * 0.72 + sin(phaseHigh) * 0.28) * env * 0.72)
        }
        return out
    }

    /** Shimmering ascending crystal major triad (C5-E5-G5 + C6 overtone, ~340ms). */
    private fun synthesizeClear(): ShortArray {
        val count = (SAMPLE_RATE * 0.340).toInt()
        val out = ShortArray(count)
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        val offsets = doubleArrayOf(0.0, 0.035, 0.070, 0.105)
        val gains = doubleArrayOf(0.32, 0.30, 0.28, 0.22)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            var sum = 0.0
            for (n in notes.indices) {
                val nt = t - offsets[n]
                if (nt >= 0.0) {
                    val env = (nt / 0.004).coerceIn(0.0, 1.0) * exp(-nt * 9.5)
                    sum += sin(2.0 * PI * notes[n] * nt) * env * gains[n]
                    sum += sin(2.0 * PI * notes[n] * 2.0 * nt) * env * gains[n] * 0.18
                }
            }
            val tail = ((1.0 - progress) / 0.10).coerceIn(0.0, 1.0)
            out[i] = toPcm16(sum * tail * 0.90)
        }
        return out
    }

    /** Celebratory warm ascending harp/bell arpeggio on CITY CLEARED (~650ms). */
    private fun synthesizeCityClear(): ShortArray {
        val count = (SAMPLE_RATE * 0.650).toInt()
        val out = ShortArray(count)
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        val offsets = doubleArrayOf(0.0, 0.095, 0.190, 0.285)
        val gains = doubleArrayOf(0.30, 0.30, 0.32, 0.38)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            var sum = 0.0
            for (n in notes.indices) {
                val nt = t - offsets[n]
                if (nt >= 0.0) {
                    val env = (nt / 0.005).coerceIn(0.0, 1.0) * exp(-nt * 5.2)
                    sum += sin(2.0 * PI * notes[n] * nt) * env * gains[n]
                    sum += sin(2.0 * PI * notes[n] * 2.0 * nt) * env * gains[n] * 0.20
                }
            }
            val tail = ((1.0 - progress) / 0.12).coerceIn(0.0, 1.0)
            out[i] = toPcm16(sum * tail * 0.88)
        }
        return out
    }

    /** Gentle muted low wooden thud when placement is rejected (~65ms). */
    private fun synthesizeError(): ShortArray {
        val count = (SAMPLE_RATE * 0.065).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 180.0 + (125.0 - 180.0) * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = (t / 0.002).coerceIn(0.0, 1.0) * exp(-t * 44.0) * ((1.0 - progress) / 0.18).coerceIn(0.0, 1.0)
            out[i] = toPcm16(sin(phase) * env * 0.70)
        }
        return out
    }

    private fun toPcm16(value: Double): Short =
        (value.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()

    private fun encodeWavMono16(samples: ShortArray): ByteArray {
        val dataBytes = samples.size * 2
        val byteBuffer = ByteBuffer.allocate(WAV_HEADER_BYTES + dataBytes).order(ByteOrder.LITTLE_ENDIAN)
        byteBuffer.put("RIFF".toByteArray(Charsets.US_ASCII))
        byteBuffer.putInt(36 + dataBytes)
        byteBuffer.put("WAVE".toByteArray(Charsets.US_ASCII))
        byteBuffer.put("fmt ".toByteArray(Charsets.US_ASCII))
        byteBuffer.putInt(16) // PCM chunk size
        byteBuffer.putShort(1) // PCM format
        byteBuffer.putShort(1) // Mono
        byteBuffer.putInt(SAMPLE_RATE)
        byteBuffer.putInt(SAMPLE_RATE * 2) // Byte rate
        byteBuffer.putShort(2) // Block align
        byteBuffer.putShort(16) // Bits per sample
        byteBuffer.put("data".toByteArray(Charsets.US_ASCII))
        byteBuffer.putInt(dataBytes)
        for (sample in samples) {
            byteBuffer.putShort(sample)
        }
        return ByteArrayOutputStream(byteBuffer.capacity()).apply {
            write(byteBuffer.array())
        }.toByteArray()
    }

    companion object {
        private const val SAMPLE_RATE = 44_100
        private const val WAV_HEADER_BYTES = 44
        private const val MAX_STREAMS = 6
        private const val SFX_CACHE_DIR = "atlas_sfx_v1"
    }
}
