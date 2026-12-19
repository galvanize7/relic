package com.relicgrid.feedback

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

interface MusicController {
    var enabled: Boolean
    fun setAppForeground(inForeground: Boolean)
    fun setLocation(locationId: String, inGameplay: Boolean)
    fun release()
}

private enum class MelodicTimbre { HARP, CELESTA, CAFE_PIANO, RHODES, NOCTURNE_PIANO, OUD }

private enum class PadTimbre { WARM_STRING, CELLO_VELVET, ACCORDION_SOFT, ANALOG_WARM, TANBUR_DRONE }

private enum class GrooveStyle { LIGHT_ADVENTURE, CHAMBER_BOUNCE, CAFE_SWING, ELECTRO_PULSE, FOLK_DANCE, DARBUKA }

private class CityMusicProfile(
    val id: String,
    val rootMidi: Int,
    val scaleSemitones: IntArray,
    val chords: Array<IntArray>,
    val chordTransitions: Array<IntArray>,
    val tempoBpm: Double,
    val beatsPerBar: Int,
    val melodicTimbre: MelodicTimbre,
    val padTimbre: PadTimbre,
    val grooveStyle: GrooveStyle,
    val lowPassAlpha: Double,
    val melodyRestChance: Double,
    val reverbMix: Double
)

/** 4096-entry sine lookup table indexed by phase in cycles [0, 1). */
private object SineTable {
    private const val SIZE = 4096
    private const val MASK = SIZE - 1
    private val table = FloatArray(SIZE) { sin(2.0 * PI * it / SIZE).toFloat() }

    fun at(phaseCycles: Double): Double = table[(phaseCycles * SIZE).toInt() and MASK].toDouble()
}

/**
 * Allocation-free voice. All envelopes are per-sample multiplicative decays and all oscillators use
 * the sine table, so a voice costs a handful of multiplies per sample (no exp/sin in the hot loop).
 */
private class Voice {
    var active = false
    var isPad = false
    var gain = 0.0
    var age = 0
    var total = 1
    var attack = 1
    var tail = 1

    var p1 = 0.0; var p2 = 0.0; var p3 = 0.0; var pSub = 0.0; var pEnv = 0.0; var pTrem = 0.0
    var i1 = 0.0; var i2 = 0.0; var i3 = 0.0; var iSub = 0.0; var iEnv = 0.0; var iTrem = 0.0
    var w1 = 0.0; var w2 = 0.0; var w3 = 0.0; var wSub = 0.0; var tremDepth = 0.0
    var e1 = 1.0; var e2 = 1.0; var e3 = 1.0
    var d1 = 1.0; var d2 = 1.0; var d3 = 1.0

    fun loudness(): Double = if (isPad) gain * SineTable.at(pEnv).let { it * it } else gain * e1

    private fun reset(freq: Double, durSec: Double, amp: Double, dt: Double) {
        active = true
        gain = amp
        age = 0
        total = (durSec / dt).toInt().coerceAtLeast(64)
        p1 = 0.0; p2 = 0.0; p3 = 0.0; pSub = 0.0; pEnv = 0.0; pTrem = 0.0
        i1 = freq * dt; i2 = freq * 2.0 * dt; i3 = freq * 3.0 * dt; iSub = freq * 0.5 * dt
        e1 = 1.0; e2 = 1.0; e3 = 1.0
        w3 = 0.0; wSub = 0.0; tremDepth = 0.0
    }

    fun triggerMelodic(freq: Double, durSec: Double, amp: Double, timbre: MelodicTimbre, dt: Double) {
        reset(freq, durSec, amp, dt)
        isPad = false
        attack = (0.008 / dt).toInt().coerceAtLeast(1)
        tail = (0.12 / dt).toInt().coerceAtLeast(1)
        fun decay(k: Double) = exp(-k * dt)
        when (timbre) {
            MelodicTimbre.HARP -> { w1 = 0.76; d1 = decay(2.5); w2 = 0.24; d2 = decay(5.2) }
            MelodicTimbre.CELESTA -> { w1 = 0.70; d1 = decay(2.7); w2 = 0.22; d2 = decay(4.5); w3 = 0.08; d3 = decay(7.8) }
            MelodicTimbre.CAFE_PIANO -> { w1 = 0.72; d1 = decay(2.2); w2 = 0.21; d2 = decay(4.8); w3 = 0.07; d3 = decay(6.5) }
            MelodicTimbre.RHODES -> {
                w1 = 0.78; d1 = decay(1.9); w2 = 0.22; d2 = decay(5.7)
                tremDepth = 0.12; iTrem = 4.2 * dt
            }
            MelodicTimbre.NOCTURNE_PIANO -> { w1 = 0.78; d1 = decay(1.9); w2 = 0.22; d2 = decay(4.0) }
            MelodicTimbre.OUD -> { w1 = 0.58; d1 = decay(3.2); w2 = 0.30; d2 = decay(6.4); w3 = 0.12; d3 = decay(9.5) }
        }
    }

    fun triggerPad(freq: Double, durSec: Double, amp: Double, timbre: PadTimbre, dt: Double) {
        reset(freq, durSec, amp, dt)
        isPad = true
        // Half a sine cycle over the full duration -> sin(pi * u) envelope, squared at render time
        iEnv = 0.5 / total
        d1 = 1.0; d2 = 1.0; d3 = 1.0
        when (timbre) {
            PadTimbre.WARM_STRING -> { w1 = 0.78; w2 = 0.16 }
            PadTimbre.CELLO_VELVET -> { w1 = 0.72; w2 = 0.20; wSub = 0.08 }
            PadTimbre.ACCORDION_SOFT -> { w1 = 0.66; w2 = 0.24; w3 = 0.09 }
            PadTimbre.ANALOG_WARM -> { w1 = 0.74; w2 = 0.18 }
            PadTimbre.TANBUR_DRONE -> { w1 = 0.64; w2 = 0.25; w3 = 0.08 }
        }
    }

    fun render(): Double {
        if (age >= total) {
            active = false
            return 0.0
        }
        var raw = SineTable.at(p1) * w1 * e1 + SineTable.at(p2) * w2 * e2
        if (w3 > 0.0) raw += SineTable.at(p3) * w3 * e3
        if (wSub > 0.0) raw += SineTable.at(pSub) * wSub

        val out = if (isPad) {
            val s = SineTable.at(pEnv)
            pEnv += iEnv
            raw * s * s * gain
        } else {
            if (tremDepth > 0.0) {
                raw *= 1.0 + tremDepth * SineTable.at(pTrem)
                pTrem += iTrem
                if (pTrem >= 1.0) pTrem -= 1.0
            }
            e1 *= d1; e2 *= d2; e3 *= d3
            val a = if (age < attack) age.toDouble() / attack else 1.0
            val left = total - age
            val t = if (left < tail) left.toDouble() / tail else 1.0
            raw * a * t * gain
        }

        p1 += i1; if (p1 >= 1.0) p1 -= 1.0
        p2 += i2; if (p2 >= 1.0) p2 -= 1.0
        p3 += i3; if (p3 >= 1.0) p3 -= 1.0
        pSub += iSub; if (pSub >= 1.0) pSub -= 1.0
        age++
        // Early retire once a plucked note has decayed to silence (saves most CPU)
        if (!isPad && age > attack && e1 < 0.0008 && e2 < 0.0008) active = false
        return out
    }
}

/** Allocation-free percussion (kick/dum, rim/tek, brushed shaker) using multiplicative decays. */
private class PercussionEngine(dt: Double) {
    private val kickSweepDecay = exp(-36.0 * dt)
    private val kickEnvDecay = exp(-26.0 * dt)
    private val tekEnvDecay = exp(-68.0 * dt)
    private val hatEnvDecay = exp(-92.0 * dt)
    private val kickAttack = (0.0025 / dt).toInt().coerceAtLeast(1)
    private val tekAttack = (0.0012 / dt).toInt().coerceAtLeast(1)
    private val dtLocal = dt

    private var kickOn = false; private var kickAge = 0; private var kickEnv = 0.0
    private var kickSweep = 0.0; private var kickPhase = 0.0; private var kickGain = 0.0
    private var tekOn = false; private var tekAge = 0; private var tekEnv = 0.0
    private var tekP1 = 0.0; private var tekP2 = 0.0; private var tekGain = 0.0
    private var hatOn = false; private var hatEnv = 0.0; private var hatGain = 0.0
    private var hatHp = 0.0; private var hatPrev = 0.0

    fun reset() {
        kickOn = false; tekOn = false; hatOn = false
        hatHp = 0.0; hatPrev = 0.0
    }

    fun triggerKick(gain: Double) {
        kickOn = true; kickAge = 0; kickEnv = 1.0; kickSweep = 1.0; kickPhase = 0.0; kickGain = gain
    }

    fun triggerTek(gain: Double) {
        tekOn = true; tekAge = 0; tekEnv = 1.0; tekP1 = 0.0; tekP2 = 0.0; tekGain = gain
    }

    fun triggerHat(gain: Double) {
        hatOn = true; hatEnv = 1.0; hatGain = gain
    }

    fun nextSample(noise: Double): Double {
        var sum = 0.0
        if (kickOn) {
            val freq = 48.0 + 90.0 * kickSweep
            kickPhase += freq * dtLocal
            if (kickPhase >= 1.0) kickPhase -= 1.0
            val a = if (kickAge < kickAttack) kickAge.toDouble() / kickAttack else 1.0
            sum += SineTable.at(kickPhase) * kickEnv * a * kickGain
            kickSweep *= kickSweepDecay
            kickEnv *= kickEnvDecay
            kickAge++
            if (kickEnv < 0.001) kickOn = false
        }
        if (tekOn) {
            tekP1 += 920.0 * dtLocal; if (tekP1 >= 1.0) tekP1 -= 1.0
            tekP2 += 1580.0 * dtLocal; if (tekP2 >= 1.0) tekP2 -= 1.0
            val a = if (tekAge < tekAttack) tekAge.toDouble() / tekAttack else 1.0
            sum += (SineTable.at(tekP1) * 0.58 + SineTable.at(tekP2) * 0.42) * tekEnv * a * tekGain
            tekEnv *= tekEnvDecay
            tekAge++
            if (tekEnv < 0.001) tekOn = false
        }
        if (hatOn) {
            val hp = noise - hatPrev + 0.80 * hatHp
            hatPrev = noise
            hatHp = hp
            sum += hp * 0.25 * hatEnv * hatGain
            hatEnv *= hatEnvDecay
            if (hatEnv < 0.001) hatOn = false
        }
        return sum
    }
}

/**
 * Dynamic, upbeat, continuous, non-repeating location-themed generative music engine.
 *
 * Stability guarantees (fixes stutter/"blinking"):
 *  - Hot loop is allocation-free and uses a sine lookup table + multiplicative envelopes,
 *    keeping synthesis ~10x faster than real time even on efficiency cores.
 *  - Silent plucks retire early; voice stealing only takes the quietest voice (no clicks).
 *  - Deep-buffer POWER_SAVING AudioTrack path with a 1-second ring buffer absorbs scheduling jitter.
 */
class AndroidMusicController : MusicController {
    @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
    private val lock = Object()

    @Volatile private var _enabled: Boolean = true
    @Volatile private var isForeground: Boolean = false
    @Volatile private var isReleased: Boolean = false
    @Volatile private var requestedLocationId: String = MENU_LOCATION_ID
    @Volatile private var requestedInGameplay: Boolean = false

    private var workerThread: Thread? = null

    override var enabled: Boolean
        get() = _enabled
        set(value) {
            synchronized(lock) {
                _enabled = value
                lock.notifyAll()
            }
        }

    init {
        workerThread = Thread(::runAudioLoop, "AtlasGrid-GenMusic").apply {
            isDaemon = true
            start()
        }
    }

    override fun setAppForeground(inForeground: Boolean) {
        synchronized(lock) {
            isForeground = inForeground
            lock.notifyAll()
        }
    }

    override fun setLocation(locationId: String, inGameplay: Boolean) {
        synchronized(lock) {
            requestedLocationId = locationId
            requestedInGameplay = inGameplay
            lock.notifyAll()
        }
    }

    override fun release() {
        synchronized(lock) {
            if (isReleased) return
            isReleased = true
            lock.notifyAll()
        }
        workerThread?.interrupt()
    }

    private fun buildTrack(): AudioTrack? {
        val minBufBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(CHUNK_SAMPLES * 2)
        val bufferBytes = maxOf(minBufBytes * 4, SAMPLE_RATE * 2)
        return runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_POWER_SAVING)
                .build()
        }.getOrNull()
    }

    private fun runAudioLoop() {
        runCatching { Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO) }
        val track = buildTrack() ?: return

        val dt = 1.0 / SAMPLE_RATE
        val voices = Array(MAX_VOICES) { Voice() }
        val percussion = PercussionEngine(dt)
        val pcmChunk = ShortArray(CHUNK_SAMPLES)
        val delayBuf = DoubleArray(DELAY_BUFFER_SIZE)
        var delayWriteIdx = 0
        var lpState = 0.0
        var dcPrevIn = 0.0
        var dcOut = 0.0

        var rng = System.nanoTime() xor 0x5DEECE66DL
        if (rng == 0L) rng = 0x51A7C3D9E2F104B7L
        fun nextRandDouble(): Double {
            rng = rng xor (rng shl 13)
            rng = rng xor (rng ushr 7)
            rng = rng xor (rng shl 17)
            return ((rng ushr 11) and ((1L shl 53) - 1)).toDouble() / (1L shl 53).toDouble()
        }
        fun nextInt(bound: Int): Int = (nextRandDouble() * bound).toInt().coerceIn(0, bound - 1)

        fun allocate(preferPad: Boolean): Voice {
            for (v in voices) if (!v.active) return v
            var quietest = voices[0]
            var quietestLevel = Double.MAX_VALUE
            for (v in voices) {
                val level = v.loudness() * (if (v.isPad == preferPad) 1.0 else 1.6)
                if (level < quietestLevel) {
                    quietestLevel = level
                    quietest = v
                }
            }
            return quietest
        }

        var profile = profileFor(requestedLocationId)
        var chordIdx = 0
        var melodyDegree = 2
        var samplesUntilNextStep = 0.0
        var stepInBar = 0
        var barCounter = 0
        var phraseBarsLeft = 4
        var isTrackPlaying = false
        var currentGain = 0.0
        var fadingOutForSwitch = false
        var pendingLocationId = requestedLocationId

        fun resetPhrase(p: CityMusicProfile) {
            chordIdx = 0
            melodyDegree = p.scaleSemitones.size / 2
            samplesUntilNextStep = 0.0
            stepInBar = 0
            barCounter = 0
            phraseBarsLeft = 3 + nextInt(3)
        }

        fun silenceAll() {
            voices.forEach { it.active = false }
            percussion.reset()
        }

        try {
            while (true) {
                var targetLocation: String
                var inGameplay: Boolean

                synchronized(lock) {
                    while (!isReleased && (!_enabled || !isForeground)) {
                        if (isTrackPlaying) {
                            runCatching {
                                track.pause()
                                track.flush()
                            }
                            isTrackPlaying = false
                            currentGain = 0.0
                            silenceAll()
                            delayBuf.fill(0.0)
                            lpState = 0.0
                            dcPrevIn = 0.0
                            dcOut = 0.0
                        }
                        try {
                            lock.wait()
                        } catch (_: InterruptedException) {
                            if (isReleased) return
                        }
                    }
                    if (isReleased) return
                    targetLocation = requestedLocationId
                    inGameplay = requestedInGameplay
                }

                if (!isTrackPlaying) {
                    profile = profileFor(targetLocation)
                    pendingLocationId = targetLocation
                    fadingOutForSwitch = false
                    resetPhrase(profile)
                    runCatching { track.play() }
                    isTrackPlaying = true
                }

                val targetVolume = if (inGameplay) GAMEPLAY_VOLUME else MENU_VOLUME
                if (targetLocation != profile.id && !fadingOutForSwitch) {
                    fadingOutForSwitch = true
                    pendingLocationId = targetLocation
                } else if (targetLocation == profile.id && fadingOutForSwitch) {
                    fadingOutForSwitch = false
                }
                val fadeTarget = if (fadingOutForSwitch) 0.0 else targetVolume
                val fadeUp = dt / FADE_IN_SECONDS
                val fadeDown = dt / FADE_OUT_SECONDS
                val samplesPerStep = SAMPLE_RATE * (60.0 / profile.tempoBpm) / 4.0

                for (i in 0 until CHUNK_SAMPLES) {
                    if (currentGain < fadeTarget) {
                        currentGain = (currentGain + fadeUp).coerceAtMost(fadeTarget)
                    } else if (currentGain > fadeTarget) {
                        currentGain = (currentGain - fadeDown).coerceAtLeast(fadeTarget)
                    }
                    if (fadingOutForSwitch && currentGain <= 0.0005) {
                        profile = profileFor(pendingLocationId)
                        fadingOutForSwitch = false
                        resetPhrase(profile)
                        silenceAll()
                    }

                    if (samplesUntilNextStep <= 0.0) {
                        val stepsPerBar = profile.beatsPerBar * 4
                        val section = barCounter % 8
                        val isLift = section in 4..5
                        val isBridge = section >= 6
                        val chord = profile.chords[chordIdx]

                        if (stepInBar == 0) {
                            if (barCounter > 0) {
                                val options = profile.chordTransitions[chordIdx]
                                chordIdx = options[nextInt(options.size)]
                            }
                            val barChord = profile.chords[chordIdx]
                            val barDur = (60.0 / profile.tempoBpm) * profile.beatsPerBar
                            val padBase = if (isLift) 0.105 else 0.082
                            for (vIdx in 0 until minOf(3, barChord.size)) {
                                val amp = if (vIdx == 0) padBase * 1.25 else padBase * 0.85
                                allocate(preferPad = true).triggerPad(
                                    midiToFreq(profile.rootMidi - 12 + barChord[vIdx]),
                                    barDur * 1.22, amp, profile.padTimbre, dt
                                )
                            }
                            phraseBarsLeft -= 1
                            if (phraseBarsLeft <= 0) {
                                phraseBarsLeft = 3 + nextInt(3)
                                melodyDegree = nextInt(profile.scaleSemitones.size)
                            }
                            barCounter += 1
                        }

                        schedulePercussion(profile.grooveStyle, stepInBar, isLift, isBridge, percussion)

                        val playBass = when (profile.beatsPerBar) {
                            3 -> stepInBar == 0 || stepInBar == 6 || (isLift && stepInBar == 8)
                            else -> stepInBar == 0 || stepInBar == 6 || stepInBar == 8 || (isLift && stepInBar == 14)
                        }
                        if (playBass) {
                            val offset = when (stepInBar) {
                                0 -> chord[0]
                                6 -> chord[minOf(1, chord.lastIndex)]
                                8 -> chord[0] + 12
                                else -> chord[minOf(2, chord.lastIndex)]
                            }
                            allocate(preferPad = false).triggerMelodic(
                                midiToFreq(profile.rootMidi - 24 + offset),
                                0.42 + (if (stepInBar == 0) 0.16 else 0.0),
                                if (stepInBar == 0) 0.175 else 0.125,
                                MelodicTimbre.NOCTURNE_PIANO, dt
                            )
                        }

                        val arpChance = if (isBridge) 0.85 else if (isLift) 0.72 else 0.56
                        if (stepInBar % 2 == 0 && nextRandDouble() < arpChance) {
                            val semi = chord[(stepInBar / 2 + barCounter) % chord.size]
                            val oct = if (isBridge && (stepInBar / 2) % 2 == 1) 12 else 0
                            allocate(preferPad = false).triggerMelodic(
                                midiToFreq(profile.rootMidi + semi + oct),
                                0.58 + nextRandDouble() * 0.28,
                                0.088 + (if (isLift) 0.022 else 0.0),
                                profile.melodicTimbre, dt
                            )
                        }

                        val isQuarter = stepInBar % 4 == 0
                        val isEighth = stepInBar % 2 == 0
                        val base = profile.melodyRestChance
                        val rest = when {
                            isQuarter -> base * (if (isLift) 0.65 else 0.85)
                            isEighth -> base + (if (isLift) 0.12 else 0.22)
                            else -> base + 0.48
                        }
                        if (nextRandDouble() >= rest) {
                            val roll = nextRandDouble()
                            val delta = when {
                                roll < 0.30 -> -1
                                roll < 0.60 -> 1
                                roll < 0.75 -> 2
                                roll < 0.88 -> -2
                                else -> 0
                            }
                            melodyDegree = (melodyDegree + delta).coerceIn(0, profile.scaleSemitones.size - 1)
                            val lift = if (isLift || (isQuarter && nextRandDouble() < 0.22)) 12 else 0
                            allocate(preferPad = false).triggerMelodic(
                                midiToFreq(profile.rootMidi + 12 + profile.scaleSemitones[melodyDegree] + lift),
                                if (isQuarter) 0.95 + nextRandDouble() * 0.45 else 0.52 + nextRandDouble() * 0.28,
                                (if (isQuarter) 0.155 else 0.115) * (0.88 + 0.26 * nextRandDouble()),
                                profile.melodicTimbre, dt
                            )
                        }

                        stepInBar = (stepInBar + 1) % stepsPerBar
                        val swing = if (stepInBar % 2 == 1) 1.04 else 0.96
                        samplesUntilNextStep += samplesPerStep * swing
                    }
                    samplesUntilNextStep -= 1.0

                    var mix = 0.0
                    for (v in voices) {
                        if (v.active) mix += v.render()
                    }

                    lpState += profile.lowPassAlpha * (mix - lpState)
                    val combined = lpState + percussion.nextSample(nextRandDouble() * 2.0 - 1.0)

                    val dc = combined - dcPrevIn + 0.995 * dcOut
                    dcPrevIn = combined
                    dcOut = dc

                    val tap1 = delayBuf[(delayWriteIdx - DELAY_TAP_1 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val tap2 = delayBuf[(delayWriteIdx - DELAY_TAP_2 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val tap3 = delayBuf[(delayWriteIdx - DELAY_TAP_3 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val wet = tap1 * 0.45 + tap2 * 0.35 + tap3 * 0.20
                    delayBuf[delayWriteIdx] = (dc + wet * 0.24).coerceIn(-1.2, 1.2)
                    delayWriteIdx = (delayWriteIdx + 1) % DELAY_BUFFER_SIZE

                    val out = softClip((dc * (1.0 - profile.reverbMix) + wet * profile.reverbMix) * currentGain * 1.15)
                    pcmChunk[i] = (out * Short.MAX_VALUE * 0.90).toInt().toShort()
                }

                if (isReleased) break
                var offset = 0
                while (offset < CHUNK_SAMPLES && !isReleased) {
                    val written = track.write(pcmChunk, offset, CHUNK_SAMPLES - offset)
                    if (written <= 0) {
                        Thread.sleep(5L)
                        if (written < 0) break
                    } else {
                        offset += written
                    }
                }
            }
        } finally {
            runCatching {
                if (isTrackPlaying) {
                    track.pause()
                    track.flush()
                }
                track.stop()
            }
            runCatching { track.release() }
        }
    }

    /** Cheap rational tanh approximation (smooth soft limiter, no transcendental calls). */
    private fun softClip(x: Double): Double {
        val c = x.coerceIn(-3.0, 3.0)
        val x2 = c * c
        return c * (27.0 + x2) / (27.0 + 9.0 * x2)
    }

    private fun schedulePercussion(
        style: GrooveStyle,
        step: Int,
        isLift: Boolean,
        isBridge: Boolean,
        perc: PercussionEngine
    ) {
        val accent = if (isLift) 1.15 else if (isBridge) 0.92 else 1.0
        when (style) {
            GrooveStyle.LIGHT_ADVENTURE -> {
                if (step == 0 || step == 8 || (isLift && step == 10)) perc.triggerKick(0.18 * accent)
                if (step == 4 || step == 12) perc.triggerTek(0.08 * accent)
                if (step % 2 == 0) perc.triggerHat((if (step % 4 == 2) 0.14 else 0.08) * accent)
            }
            GrooveStyle.CHAMBER_BOUNCE -> {
                if (step == 0 || step == 6 || step == 8) perc.triggerKick(0.19 * accent)
                if (step == 4 || step == 12 || (isLift && step == 14)) perc.triggerTek(0.095 * accent)
                if (step % 2 == 1 || isLift) perc.triggerHat((if (step % 4 == 2) 0.13 else 0.07) * accent)
            }
            GrooveStyle.CAFE_SWING -> {
                if (step == 0) perc.triggerKick(0.19 * accent)
                if (step == 4 || step == 8) perc.triggerTek(0.095 * accent)
                if (step == 2 || step == 6 || step == 10) perc.triggerHat(0.13 * accent)
            }
            GrooveStyle.ELECTRO_PULSE -> {
                if (step % 4 == 0) perc.triggerKick(0.22 * accent)
                if (step == 4 || step == 12) perc.triggerTek(0.105 * accent)
                if (step % 2 == 0 || (isLift && step % 4 == 3)) perc.triggerHat((if (step % 4 == 2) 0.16 else 0.09) * accent)
            }
            GrooveStyle.FOLK_DANCE -> {
                if (step == 0 || step == 8) perc.triggerKick(0.19 * accent)
                if (step == 4 || step == 10) perc.triggerTek(0.095 * accent)
                if (step % 2 == 0) perc.triggerHat((if (step == 2 || step == 6) 0.12 else 0.07) * accent)
            }
            GrooveStyle.DARBUKA -> {
                if (step == 0 || step == 6 || (isLift && step == 10)) perc.triggerKick(0.23 * accent)
                if (step == 4 || step == 8 || step == 12 || step == 14) {
                    perc.triggerTek((if (step == 4 || step == 12) 0.125 else 0.09) * accent)
                }
                if (step % 2 == 0) perc.triggerHat(0.10 * accent)
            }
        }
    }

    private fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun profileFor(locationId: String): CityMusicProfile = PROFILES[locationId] ?: MENU_PROFILE

    companion object {
        private const val SAMPLE_RATE = 22_050
        private const val CHUNK_SAMPLES = 2048
        private const val MAX_VOICES = 24
        private const val MENU_LOCATION_ID = "menu"
        private const val MENU_VOLUME = 0.25
        private const val GAMEPLAY_VOLUME = 0.20
        private const val FADE_IN_SECONDS = 0.55
        private const val FADE_OUT_SECONDS = 0.35
        private const val DELAY_TAP_1 = (SAMPLE_RATE * 0.190).toInt()
        private const val DELAY_TAP_2 = (SAMPLE_RATE * 0.310).toInt()
        private const val DELAY_TAP_3 = (SAMPLE_RATE * 0.460).toInt()
        private const val DELAY_BUFFER_SIZE = DELAY_TAP_3 + 1024

        private val MENU_PROFILE = CityMusicProfile(
            id = "menu", rootMidi = 55,
            scaleSemitones = intArrayOf(0, 2, 4, 6, 7, 9, 11),
            chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(5, 9, 12, 16), intArrayOf(9, 12, 16, 19), intArrayOf(7, 11, 14, 19)),
            chordTransitions = arrayOf(intArrayOf(1, 2, 3), intArrayOf(0, 2, 3), intArrayOf(1, 3), intArrayOf(0, 1)),
            tempoBpm = 108.0, beatsPerBar = 4,
            melodicTimbre = MelodicTimbre.HARP, padTimbre = PadTimbre.WARM_STRING,
            grooveStyle = GrooveStyle.LIGHT_ADVENTURE,
            lowPassAlpha = 0.36, melodyRestChance = 0.26, reverbMix = 0.28
        )

        private val PROFILES: Map<String, CityMusicProfile> = mapOf(
            "menu" to MENU_PROFILE,
            "london" to CityMusicProfile(
                id = "london", rootMidi = 53,
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 10),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(9, 12, 16, 19), intArrayOf(5, 9, 12, 16), intArrayOf(7, 11, 14, 17)),
                chordTransitions = arrayOf(intArrayOf(1, 2, 3), intArrayOf(2, 3), intArrayOf(0, 3), intArrayOf(0, 1)),
                tempoBpm = 112.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.CELESTA, padTimbre = PadTimbre.CELLO_VELVET,
                grooveStyle = GrooveStyle.CHAMBER_BOUNCE,
                lowPassAlpha = 0.36, melodyRestChance = 0.25, reverbMix = 0.30
            ),
            "paris" to CityMusicProfile(
                id = "paris", rootMidi = 57,
                scaleSemitones = intArrayOf(0, 2, 3, 5, 7, 8, 10),
                chords = arrayOf(intArrayOf(0, 3, 7, 10), intArrayOf(5, 8, 12, 15), intArrayOf(3, 7, 10, 14), intArrayOf(8, 12, 15, 19)),
                chordTransitions = arrayOf(intArrayOf(1, 2, 3), intArrayOf(2, 0), intArrayOf(3, 1), intArrayOf(0, 2)),
                tempoBpm = 118.0, beatsPerBar = 3,
                melodicTimbre = MelodicTimbre.CAFE_PIANO, padTimbre = PadTimbre.ACCORDION_SOFT,
                grooveStyle = GrooveStyle.CAFE_SWING,
                lowPassAlpha = 0.38, melodyRestChance = 0.22, reverbMix = 0.26
            ),
            "berlin" to CityMusicProfile(
                id = "berlin", rootMidi = 50,
                scaleSemitones = intArrayOf(0, 2, 3, 5, 7, 9, 10),
                chords = arrayOf(intArrayOf(0, 3, 7, 14), intArrayOf(8, 12, 15, 19), intArrayOf(3, 7, 10, 14), intArrayOf(5, 9, 12, 17)),
                chordTransitions = arrayOf(intArrayOf(1, 2, 3), intArrayOf(2, 0), intArrayOf(1, 3), intArrayOf(0, 2)),
                tempoBpm = 120.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.RHODES, padTimbre = PadTimbre.ANALOG_WARM,
                grooveStyle = GrooveStyle.ELECTRO_PULSE,
                lowPassAlpha = 0.42, melodyRestChance = 0.26, reverbMix = 0.26
            ),
            "warsaw" to CityMusicProfile(
                id = "warsaw", rootMidi = 51,
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(9, 12, 16, 19), intArrayOf(5, 9, 12, 16), intArrayOf(2, 5, 9, 12)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 3), intArrayOf(0, 3), intArrayOf(0, 1)),
                tempoBpm = 114.0, beatsPerBar = 3,
                melodicTimbre = MelodicTimbre.NOCTURNE_PIANO, padTimbre = PadTimbre.CELLO_VELVET,
                grooveStyle = GrooveStyle.FOLK_DANCE,
                lowPassAlpha = 0.37, melodyRestChance = 0.23, reverbMix = 0.30
            ),
            "istanbul" to CityMusicProfile(
                id = "istanbul", rootMidi = 50,
                scaleSemitones = intArrayOf(0, 1, 4, 5, 7, 8, 10),
                chords = arrayOf(intArrayOf(0, 7, 12, 16), intArrayOf(1, 5, 8, 12), intArrayOf(5, 8, 12, 17), intArrayOf(10, 14, 17, 22)),
                chordTransitions = arrayOf(intArrayOf(1, 2, 3), intArrayOf(0, 2), intArrayOf(0, 1, 3), intArrayOf(0, 1)),
                tempoBpm = 116.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.OUD, padTimbre = PadTimbre.TANBUR_DRONE,
                grooveStyle = GrooveStyle.DARBUKA,
                lowPassAlpha = 0.40, melodyRestChance = 0.24, reverbMix = 0.30
            ),
            "baku" to CityMusicProfile(
                id = "baku", rootMidi = 52,
                scaleSemitones = intArrayOf(0, 1, 4, 5, 7, 8, 11),
                chords = arrayOf(intArrayOf(0, 7, 12, 16), intArrayOf(1, 5, 8, 12), intArrayOf(5, 8, 12, 15)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 118.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.OUD, padTimbre = PadTimbre.TANBUR_DRONE,
                grooveStyle = GrooveStyle.DARBUKA,
                lowPassAlpha = 0.40, melodyRestChance = 0.24, reverbMix = 0.28
            ),
            "new_delhi" to CityMusicProfile(
                id = "new_delhi", rootMidi = 50,
                scaleSemitones = intArrayOf(0, 1, 4, 5, 7, 8, 11),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(0, 5, 12), intArrayOf(0, 4, 7, 12)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 112.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.HARP, padTimbre = PadTimbre.TANBUR_DRONE,
                grooveStyle = GrooveStyle.DARBUKA,
                lowPassAlpha = 0.36, melodyRestChance = 0.26, reverbMix = 0.32
            ),
            "beijing" to CityMusicProfile(
                id = "beijing", rootMidi = 55,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(4, 9, 14), intArrayOf(7, 12, 16)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 110.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.HARP, padTimbre = PadTimbre.WARM_STRING,
                grooveStyle = GrooveStyle.LIGHT_ADVENTURE,
                lowPassAlpha = 0.35, melodyRestChance = 0.27, reverbMix = 0.32
            ),
            "hanoi" to CityMusicProfile(
                id = "hanoi", rootMidi = 53,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(2, 7, 14), intArrayOf(9, 14, 19)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 108.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.CELESTA, padTimbre = PadTimbre.WARM_STRING,
                grooveStyle = GrooveStyle.CHAMBER_BOUNCE,
                lowPassAlpha = 0.34, melodyRestChance = 0.28, reverbMix = 0.34
            ),
            "bali" to CityMusicProfile(
                id = "bali", rootMidi = 52,
                scaleSemitones = intArrayOf(0, 1, 3, 7, 8),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(3, 8, 15), intArrayOf(1, 7, 13)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 114.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.CELESTA, padTimbre = PadTimbre.WARM_STRING,
                grooveStyle = GrooveStyle.CHAMBER_BOUNCE,
                lowPassAlpha = 0.38, melodyRestChance = 0.24, reverbMix = 0.30
            ),
            "egypt" to CityMusicProfile(
                id = "egypt", rootMidi = 48,
                scaleSemitones = intArrayOf(0, 1, 4, 5, 7, 8, 10),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(1, 5, 8), intArrayOf(7, 10, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 114.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.OUD, padTimbre = PadTimbre.TANBUR_DRONE,
                grooveStyle = GrooveStyle.DARBUKA,
                lowPassAlpha = 0.36, melodyRestChance = 0.27, reverbMix = 0.32
            ),
            "tokyo" to CityMusicProfile(
                id = "tokyo", rootMidi = 57,
                scaleSemitones = intArrayOf(0, 2, 3, 7, 8),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(3, 8, 15), intArrayOf(2, 7, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 122.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.CELESTA, padTimbre = PadTimbre.ANALOG_WARM,
                grooveStyle = GrooveStyle.ELECTRO_PULSE,
                lowPassAlpha = 0.42, melodyRestChance = 0.24, reverbMix = 0.30
            ),
            "los_angeles" to CityMusicProfile(
                id = "los_angeles", rootMidi = 53,
                scaleSemitones = intArrayOf(0, 2, 4, 6, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(9, 12, 16, 19), intArrayOf(7, 11, 14, 18)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 122.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.RHODES, padTimbre = PadTimbre.ANALOG_WARM,
                grooveStyle = GrooveStyle.ELECTRO_PULSE,
                lowPassAlpha = 0.43, melodyRestChance = 0.23, reverbMix = 0.26
            ),
            "new_york" to CityMusicProfile(
                id = "new_york", rootMidi = 51,
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(2, 5, 9, 12), intArrayOf(7, 11, 14, 17)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 0), intArrayOf(0, 1)),
                tempoBpm = 124.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.RHODES, padTimbre = PadTimbre.CELLO_VELVET,
                grooveStyle = GrooveStyle.ELECTRO_PULSE,
                lowPassAlpha = 0.44, melodyRestChance = 0.22, reverbMix = 0.25
            )
        )
    }
}
