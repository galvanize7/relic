package com.relicgrid.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

interface MusicController {
    var enabled: Boolean
    fun setAppForeground(inForeground: Boolean)
    fun setGameplayActive(inGameplay: Boolean)
    fun release()
}

/**
 * Zero-dependency relaxed ambient background music engine backed by MediaPlayer.
 * Synthesizes a seamless 24-second warm Dmaj9 -> Bm9 -> Gmaj7 -> Asus4/A6 loop
 * (velvet breathing pads + delicate kalimba/harp plucks with wrapped echoes) into
 * cacheDir on a daemon thread so APK size stays unchanged.
 */
class AndroidMusicController(context: Context) : MusicController {
    private val lock = Any()
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared = false
    private var isReleased = false
    private var isForeground = false
    private var isGameplay = false

    @Volatile
    private var _enabled: Boolean = true

    override var enabled: Boolean
        get() = _enabled
        set(value) {
            synchronized(lock) {
                _enabled = value
                applyPlaybackStateLocked()
            }
        }

    init {
        val cacheDir = File(context.cacheDir, MUSIC_CACHE_DIR)
        Thread({
            initMusicLoop(cacheDir)
        }, "AtlasGrid-MusicInit").apply {
            isDaemon = true
            start()
        }
    }

    override fun setAppForeground(inForeground: Boolean) {
        synchronized(lock) {
            isForeground = inForeground
            applyPlaybackStateLocked()
        }
    }

    override fun setGameplayActive(inGameplay: Boolean) {
        synchronized(lock) {
            isGameplay = inGameplay
            applyVolumeLocked()
        }
    }

    override fun release() {
        synchronized(lock) {
            if (isReleased) return
            isReleased = true
            isPrepared = false
            runCatching { mediaPlayer?.stop() }
            runCatching { mediaPlayer?.release() }
            mediaPlayer = null
        }
    }

    private fun applyPlaybackStateLocked() {
        if (isReleased || !isPrepared) return
        val player = mediaPlayer ?: return
        applyVolumeLocked()
        val shouldPlay = _enabled && isForeground
        runCatching {
            if (shouldPlay && !player.isPlaying) {
                player.start()
            } else if (!shouldPlay && player.isPlaying) {
                player.pause()
            }
        }
    }

    private fun applyVolumeLocked() {
        if (isReleased || !isPrepared) return
        val player = mediaPlayer ?: return
        val vol = if (isGameplay) GAMEPLAY_VOLUME else MENU_VOLUME
        runCatching { player.setVolume(vol, vol) }
    }

    private fun initMusicLoop(dir: File) {
        val targetFile = runCatching {
            if (!dir.exists()) dir.mkdirs()
            val wavFile = File(dir, "ambient_expedition.wav")
            if (!wavFile.exists() || wavFile.length() <= WAV_HEADER_BYTES) {
                val tmpFile = File(dir, "ambient_expedition.tmp")
                val samples = synthesizeAmbientLoop()
                tmpFile.writeBytes(encodeWavMono16(samples))
                if (wavFile.exists()) wavFile.delete()
                if (!tmpFile.renameTo(wavFile)) {
                    wavFile.writeBytes(tmpFile.readBytes())
                    tmpFile.delete()
                }
            }
            wavFile
        }.getOrNull() ?: return

        synchronized(lock) {
            if (isReleased) return
            runCatching {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(targetFile.absolutePath)
                    isLooping = true
                    prepare()
                }
                mediaPlayer = player
                isPrepared = true
                applyPlaybackStateLocked()
            }
        }
    }

    /**
     * Generates a seamless 24-second ambient loop at 22,050 Hz:
     * Four 6-second bars: Dmaj9 -> Bm9 -> Gmaj7 -> Asus4/A6.
     */
    private fun synthesizeAmbientLoop(): ShortArray {
        val totalSamples = SAMPLE_RATE * LOOP_SECONDS
        val padMix = DoubleArray(totalSamples)
        val pluckMix = DoubleArray(totalSamples)
        val echoMix = DoubleArray(totalSamples)

        // Four warm chord voicings (Hz) for 6-second bars
        val chords = arrayOf(
            doubleArrayOf(146.83, 220.00, 277.18, 329.63, 369.99), // Dmaj9
            doubleArrayOf(123.47, 185.00, 220.00, 277.18, 293.66), // Bm9
            doubleArrayOf(98.00, 146.83, 185.00, 220.00, 246.94),  // Gmaj7
            doubleArrayOf(110.00, 164.81, 220.00, 246.94, 293.66)  // Asus4/A6
        )

        // Sparse relaxing kalimba/harp melody notes: (timeSec, freqHz, gain)
        val plucks = arrayOf(
            Triple(0.30, 587.33, 0.24), Triple(1.50, 739.99, 0.20),
            Triple(2.85, 659.25, 0.18), Triple(4.20, 554.37, 0.19),
            Triple(6.40, 493.88, 0.22), Triple(7.90, 587.33, 0.20),
            Triple(9.40, 659.25, 0.19), Triple(10.80, 554.37, 0.17),
            Triple(12.35, 587.33, 0.22), Triple(13.85, 739.99, 0.21),
            Triple(15.20, 493.88, 0.18), Triple(16.70, 440.00, 0.20),
            Triple(18.30, 554.37, 0.21), Triple(19.75, 587.33, 0.22),
            Triple(21.15, 659.25, 0.19), Triple(22.45, 440.00, 0.17)
        )

        val barSamples = SAMPLE_RATE * BAR_SECONDS
        // Layer 1: breathing velvet pad with smooth cosine cross-fading per bar
        for (barIdx in chords.indices) {
            val freqs = chords[barIdx]
            val barStart = barIdx * barSamples
            // Slight overlap (1.2s) wrapped circularly so bar transitions and loop seam are seamless
            val padLen = (barSamples + (SAMPLE_RATE * 1.2)).toInt()
            for (k in 0 until padLen) {
                val idx = (barStart + k) % totalSamples
                val u = k.toDouble() / padLen
                val env = sin(PI * u) * sin(PI * u)
                val t = idx.toDouble() / SAMPLE_RATE
                val breathe = 0.88 + 0.12 * sin(2.0 * PI * (1.0 / 6.0) * t)
                var sum = 0.0
                for (n in freqs.indices) {
                    val f = freqs[n]
                    val voiceGain = if (n == 0) 0.24 else 0.14
                    sum += (sin(2.0 * PI * f * t) + 0.14 * sin(2.0 * PI * f * 2.0 * t)) * voiceGain
                }
                padMix[idx] += sum * env * breathe * 0.42
            }
        }

        // Layer 2: delicate kalimba/harp plucks
        val pluckDur = (SAMPLE_RATE * 2.4).toInt()
        for ((startSec, freq, gain) in plucks) {
            val startIdx = (startSec * SAMPLE_RATE).toInt()
            for (k in 0 until pluckDur) {
                val idx = (startIdx + k) % totalSamples
                val nt = k.toDouble() / SAMPLE_RATE
                val attack = (nt / 0.008).coerceIn(0.0, 1.0)
                val env = attack * exp(-nt * 2.15)
                val overtoneEnv = attack * exp(-nt * 5.2)
                val tone = sin(2.0 * PI * freq * nt) * 0.80 * env +
                    sin(2.0 * PI * freq * 2.0 * nt) * 0.20 * overtoneEnv
                pluckMix[idx] += tone * gain
            }
        }

        // Layer 3: soft circularly wrapped echo taps (+0.375s and +0.75s) for seamless loop seam
        val tap1 = (SAMPLE_RATE * 0.375).toInt()
        val tap2 = (SAMPLE_RATE * 0.750).toInt()
        for (i in 0 until totalSamples) {
            val sample = pluckMix[i]
            echoMix[(i + tap1) % totalSamples] += sample * 0.26
            echoMix[(i + tap2) % totalSamples] += sample * 0.13
        }

        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val mixed = padMix[i] + pluckMix[i] + echoMix[i]
            out[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.90).toInt().toShort()
        }
        return out
    }

    private fun encodeWavMono16(samples: ShortArray): ByteArray {
        val dataBytes = samples.size * 2
        val byteBuffer = ByteBuffer.allocate(WAV_HEADER_BYTES + dataBytes).order(ByteOrder.LITTLE_ENDIAN)
        byteBuffer.put("RIFF".toByteArray(Charsets.US_ASCII))
        byteBuffer.putInt(36 + dataBytes)
        byteBuffer.put("WAVE".toByteArray(Charsets.US_ASCII))
        byteBuffer.put("fmt ".toByteArray(Charsets.US_ASCII))
        byteBuffer.putInt(16)
        byteBuffer.putShort(1)
        byteBuffer.putShort(1)
        byteBuffer.putInt(SAMPLE_RATE)
        byteBuffer.putInt(SAMPLE_RATE * 2)
        byteBuffer.putShort(2)
        byteBuffer.putShort(16)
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
        private const val SAMPLE_RATE = 22_050
        private const val BAR_SECONDS = 6
        private const val LOOP_SECONDS = 24
        private const val WAV_HEADER_BYTES = 44
        private const val MENU_VOLUME = 0.24f
        private const val GAMEPLAY_VOLUME = 0.18f
        private const val MUSIC_CACHE_DIR = "atlas_music_v1"
    }
}
