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

private enum class MelodicTimbre { FELT_PIANO, WARM_HARP, SOFT_RHODES, GLASS_CELESTA, VELVET_KALIMBA, SILK_OUD }

private enum class PadTimbre { WARM_STRING, CELLO_VELVET, AIRY_CHOIR, AURORA_PAD, WARM_DRONE }

private enum class AmbientPulse { PURE_AMBIENT, GENTLE_HEARTBEAT, SOFT_WALTZ }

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
    val pulse: AmbientPulse,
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
 * Allocation-free soothing acoustic voice with gentle felt attacks, pure warm overtones,
 * and smooth release tails so notes bloom effortlessly without sharp transient clicks.
 */
private class Voice {
    var active = false
    var isPad = false
    var gain = 0.0
    var age = 0
    var total = 1
    var attack = 1
    var tail = 1

    var p1 = 0.0; var p2 = 0.0; var pSub = 0.0; var pEnv = 0.0; var pTrem = 0.0
    var i1 = 0.0; var i2 = 0.0; var iSub = 0.0; var iEnv = 0.0; var iTrem = 0.0
    var w1 = 0.0; var w2 = 0.0; var wSub = 0.0; var tremDepth = 0.0
    var e1 = 1.0; var e2 = 1.0
    var d1 = 1.0; var d2 = 1.0

    fun loudness(): Double = if (isPad) gain * SineTable.at(pEnv).let { it * it } else gain * e1

    private fun reset(freq: Double, durSec: Double, amp: Double, dt: Double) {
        active = true
        gain = amp
        age = 0
        total = (durSec / dt).toInt().coerceAtLeast(128)
        p1 = 0.0; p2 = 0.0; pSub = 0.0; pEnv = 0.0; pTrem = 0.0
        i1 = freq * dt; i2 = freq * 2.0 * dt; iSub = freq * 0.5 * dt
        e1 = 1.0; e2 = 1.0
        wSub = 0.0; tremDepth = 0.0
    }

    fun triggerMelodic(freq: Double, durSec: Double, amp: Double, timbre: MelodicTimbre, dt: Double) {
        reset(freq, durSec, amp, dt)
        isPad = false
        // Crisp yet warm 16-24ms attack: lively bounce without harsh digital clicks
        attack = (0.016 / dt).toInt().coerceAtLeast(1)
        tail = (0.20 / dt).toInt().coerceAtLeast(1)
        fun decay(k: Double) = exp(-k * dt)
        when (timbre) {
            MelodicTimbre.FELT_PIANO -> { w1 = 0.85; d1 = decay(1.65); w2 = 0.15; d2 = decay(4.2) }
            MelodicTimbre.WARM_HARP -> { w1 = 0.82; d1 = decay(1.90); w2 = 0.18; d2 = decay(4.6) }
            MelodicTimbre.SOFT_RHODES -> {
                w1 = 0.86; d1 = decay(1.50); w2 = 0.14; d2 = decay(4.8)
                tremDepth = 0.08; iTrem = 3.2 * dt
            }
            MelodicTimbre.GLASS_CELESTA -> {
                attack = (0.022 / dt).toInt().coerceAtLeast(1)
                w1 = 0.82; d1 = decay(1.80); w2 = 0.18; d2 = decay(3.8)
            }
            MelodicTimbre.VELVET_KALIMBA -> {
                attack = (0.014 / dt).toInt().coerceAtLeast(1)
                w1 = 0.82; d1 = decay(2.20); w2 = 0.18; d2 = decay(5.4)
            }
            MelodicTimbre.SILK_OUD -> {
                attack = (0.015 / dt).toInt().coerceAtLeast(1)
                w1 = 0.78; d1 = decay(2.35); w2 = 0.22; d2 = decay(5.2)
            }
        }
    }

    fun triggerPad(freq: Double, durSec: Double, amp: Double, timbre: PadTimbre, dt: Double) {
        reset(freq, durSec, amp, dt)
        isPad = true
        iEnv = 0.5 / total
        d1 = 1.0; d2 = 1.0
        when (timbre) {
            PadTimbre.WARM_STRING -> { w1 = 0.88; w2 = 0.10; wSub = 0.04 }
            PadTimbre.CELLO_VELVET -> { w1 = 0.82; w2 = 0.09; wSub = 0.11 }
            PadTimbre.AIRY_CHOIR -> { w1 = 0.92; w2 = 0.08 }
            PadTimbre.AURORA_PAD -> { w1 = 0.86; w2 = 0.12; tremDepth = 0.05; iTrem = 0.45 * dt }
            PadTimbre.WARM_DRONE -> { w1 = 0.80; w2 = 0.10; wSub = 0.12 }
        }
    }

    fun render(): Double {
        if (age >= total) {
            active = false
            return 0.0
        }
        var raw = SineTable.at(p1) * w1 * e1 + SineTable.at(p2) * w2 * e2
        if (wSub > 0.0) raw += SineTable.at(pSub) * wSub

        val out = if (isPad) {
            if (tremDepth > 0.0) {
                raw *= 1.0 + tremDepth * SineTable.at(pTrem)
                pTrem += iTrem
                if (pTrem >= 1.0) pTrem -= 1.0
            }
            val s = SineTable.at(pEnv)
            pEnv += iEnv
            raw * s * s * gain
        } else {
            if (tremDepth > 0.0) {
                raw *= 1.0 + tremDepth * SineTable.at(pTrem)
                pTrem += iTrem
                if (pTrem >= 1.0) pTrem -= 1.0
            }
            e1 *= d1; e2 *= d2
            val a = if (age < attack) age.toDouble() / attack else 1.0
            val left = total - age
            val t = if (left < tail) left.toDouble() / tail else 1.0
            raw * a * t * gain
        }

        p1 += i1; if (p1 >= 1.0) p1 -= 1.0
        p2 += i2; if (p2 >= 1.0) p2 -= 1.0
        pSub += iSub; if (pSub >= 1.0) pSub -= 1.0
        age++
        if (!isPad && age > attack && e1 < 0.0006 && e2 < 0.0006) active = false
        return out
    }
}

/**
 * Warm, energetic-yet-gentle acoustic groove pulse: pillowy sub-kick + mellow wooden marimba tap
 * (zero harsh high-frequency rimshots or white-noise hiss). Mixed BEFORE the 2-pole low-pass filter.
 */
private class SoftPulseEngine(private val dt: Double) {
    private val envDecay = exp(-18.0 * dt)
    private val sweepDecay = exp(-26.0 * dt)
    private val woodDecay = exp(-32.0 * dt)
    private val attackSamples = (0.008 / dt).toInt().coerceAtLeast(1)

    private var active = false
    private var age = 0
    private var env = 0.0
    private var sweep = 0.0
    private var phase = 0.0
    private var gain = 0.0

    private var woodOn = false
    private var woodAge = 0
    private var woodEnv = 0.0
    private var woodPhase = 0.0
    private var woodFreq = 260.0
    private var woodGain = 0.0

    fun reset() {
        active = false
        woodOn = false
    }

    fun trigger(amp: Double) {
        active = true
        age = 0
        env = 1.0
        sweep = 1.0
        phase = 0.0
        gain = amp
    }

    fun triggerWood(amp: Double, freq: Double = 265.0) {
        woodOn = true
        woodAge = 0
        woodEnv = 1.0
        woodPhase = 0.0
        woodFreq = freq
        woodGain = amp
    }

    fun nextSample(): Double {
        var out = 0.0
        if (active) {
            val freq = 50.0 + 46.0 * sweep
            phase += freq * dt
            if (phase >= 1.0) phase -= 1.0
            val a = if (age < attackSamples) age.toDouble() / attackSamples else 1.0
            out += SineTable.at(phase) * env * a * gain
            sweep *= sweepDecay
            env *= envDecay
            age++
            if (env < 0.001) active = false
        }
        if (woodOn) {
            woodPhase += woodFreq * dt
            if (woodPhase >= 1.0) woodPhase -= 1.0
            val a = if (woodAge < attackSamples) woodAge.toDouble() / attackSamples else 1.0
            out += SineTable.at(woodPhase) * woodEnv * a * woodGain
            woodEnv *= woodDecay
            woodAge++
            if (woodEnv < 0.001) woodOn = false
        }
        return out
    }
}

/**
 * Relaxing, warm, continuous, non-repeating location-themed ambient music engine.
 *
 * Designed specifically for calm puzzle focus:
 *  - Slow, breathing tempos (62–76 BPM) with overlapping warm chord pads and lyrical sparse melodies.
 *  - Soft felt-piano / harp / Rhodes attacks with zero harsh metallic percussion or hi-hat hiss.
 *  - Allocation-free sine lookup table + deep POWER_SAVING AudioTrack buffer prevents stutter/blinking.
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
        val pulseEngine = SoftPulseEngine(dt)
        val pcmChunk = ShortArray(CHUNK_SAMPLES)
        val delayBuf = DoubleArray(DELAY_BUFFER_SIZE)
        var delayWriteIdx = 0
        var lpState1 = 0.0
        var lpState2 = 0.0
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
            phraseBarsLeft = 4 + nextInt(3)
        }

        fun silenceAll() {
            voices.forEach { it.active = false }
            pulseEngine.reset()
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
                            lpState1 = 0.0
                            lpState2 = 0.0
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
                        val isCalmBreather = section == 7
                        val chord = profile.chords[chordIdx]

                        if (stepInBar == 0) {
                            if (barCounter > 0) {
                                val options = profile.chordTransitions[chordIdx]
                                chordIdx = options[nextInt(options.size)]
                            }
                            val barChord = profile.chords[chordIdx]
                            val barDur = (60.0 / profile.tempoBpm) * profile.beatsPerBar
                            val padBase = if (isLift) 0.098 else 0.084
                            for (vIdx in 0 until minOf(3, barChord.size)) {
                                val amp = if (vIdx == 0) padBase * 1.15 else padBase * 0.80
                                allocate(preferPad = true).triggerPad(
                                    midiToFreq(profile.rootMidi - 12 + barChord[vIdx]),
                                    barDur * 1.38, amp, profile.padTimbre, dt
                                )
                            }
                            phraseBarsLeft -= 1
                            if (phraseBarsLeft <= 0) {
                                phraseBarsLeft = 3 + nextInt(3)
                                melodyDegree = (profile.scaleSemitones.size / 2 + nextInt(3) - 1)
                                    .coerceIn(0, profile.scaleSemitones.lastIndex)
                            }
                            barCounter += 1
                        }

                        // Upbeat yet warm low-passed acoustic groove
                        when (profile.pulse) {
                            AmbientPulse.PURE_AMBIENT -> {
                                if (stepInBar == 0 && !isCalmBreather) pulseEngine.trigger(0.065)
                                if (stepInBar == 8 && isLift) pulseEngine.triggerWood(0.045, 290.0)
                            }
                            AmbientPulse.GENTLE_HEARTBEAT -> {
                                if (stepInBar == 0 || stepInBar == 8) pulseEngine.trigger(if (isLift) 0.115 else 0.095)
                                if (stepInBar == 4 || stepInBar == 12) pulseEngine.triggerWood(0.068, 280.0)
                                if (isLift && (stepInBar == 10 || stepInBar == 14)) pulseEngine.triggerWood(0.042, 340.0)
                            }
                            AmbientPulse.SOFT_WALTZ -> {
                                if (stepInBar == 0) pulseEngine.trigger(0.105)
                                if (stepInBar == 4 || stepInBar == 8) pulseEngine.triggerWood(0.056, 270.0)
                            }
                        }

                        // Bouncy warm bassline
                        val playBass = when (profile.beatsPerBar) {
                            3 -> stepInBar == 0 || stepInBar == 6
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
                                if (stepInBar == 0) 0.95 else 0.62,
                                if (stepInBar == 0) 0.130 else 0.088,
                                MelodicTimbre.FELT_PIANO, dt
                            )
                        }

                        // Lively warm chord arpeggio sparkles on offbeats
                        val arpChance = if (isLift) 0.62 else if (isCalmBreather) 0.30 else 0.48
                        if (stepInBar % 2 == 0 && nextRandDouble() < arpChance) {
                            val semi = chord[(stepInBar / 2 + barCounter) % chord.size]
                            allocate(preferPad = false).triggerMelodic(
                                midiToFreq(profile.rootMidi + semi),
                                0.85 + nextRandDouble() * 0.38,
                                if (isLift) 0.082 else 0.068,
                                profile.melodicTimbre, dt
                            )
                        }

                        // Joyful, lyrical melody with gentle energy on quarter & eighth notes
                        val isQuarter = stepInBar % 4 == 0
                        val isEighth = stepInBar % 2 == 0
                        if (isQuarter || isEighth) {
                            val baseRest = if (isCalmBreather) 0.62 else profile.melodyRestChance
                            val rest = when {
                                isQuarter -> baseRest * (if (isLift) 0.78 else 0.92)
                                else -> (baseRest + 0.18).coerceAtMost(0.84)
                            }
                            if (nextRandDouble() >= rest) {
                                val roll = nextRandDouble()
                                val delta = when {
                                    roll < 0.34 -> -1
                                    roll < 0.68 -> 1
                                    roll < 0.82 -> 2
                                    roll < 0.94 -> -2
                                    else -> 0
                                }
                                melodyDegree = (melodyDegree + delta).coerceIn(0, profile.scaleSemitones.lastIndex)
                                val liftOct = if (isLift && isQuarter && nextRandDouble() < 0.25) 12 else 0
                                allocate(preferPad = false).triggerMelodic(
                                    midiToFreq(profile.rootMidi + 12 + profile.scaleSemitones[melodyDegree] + liftOct),
                                    if (isQuarter) 1.25 + nextRandDouble() * 0.55 else 0.78 + nextRandDouble() * 0.32,
                                    (if (isQuarter) 0.128 else 0.094) * (0.90 + 0.20 * nextRandDouble()),
                                    profile.melodicTimbre, dt
                                )
                            }
                        }

                        stepInBar = (stepInBar + 1) % stepsPerBar
                        val swing = if (stepInBar % 2 == 1) 1.03 else 0.97
                        samplesUntilNextStep += samplesPerStep * swing
                    }
                    samplesUntilNextStep -= 1.0

                    var mix = pulseEngine.nextSample()
                    for (v in voices) {
                        if (v.active) mix += v.render()
                    }

                    // Smooth 2-pole warm low-pass filter removes all brittle/metallic frequencies
                    val alpha = profile.lowPassAlpha
                    lpState1 += alpha * (mix - lpState1)
                    lpState2 += alpha * (lpState1 - lpState2)

                    val dc = lpState2 - dcPrevIn + 0.996 * dcOut
                    dcPrevIn = lpState2
                    dcOut = dc

                    val tap1 = delayBuf[(delayWriteIdx - DELAY_TAP_1 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val tap2 = delayBuf[(delayWriteIdx - DELAY_TAP_2 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val tap3 = delayBuf[(delayWriteIdx - DELAY_TAP_3 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val wet = tap1 * 0.42 + tap2 * 0.34 + tap3 * 0.24
                    delayBuf[delayWriteIdx] = (dc + wet * 0.32).coerceIn(-1.2, 1.2)
                    delayWriteIdx = (delayWriteIdx + 1) % DELAY_BUFFER_SIZE

                    val out = softClip((dc * (1.0 - profile.reverbMix) + wet * profile.reverbMix) * currentGain * 1.15)
                    pcmChunk[i] = (out * Short.MAX_VALUE * 0.85).toInt().toShort()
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

    private fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun profileFor(locationId: String): CityMusicProfile = PROFILES[locationId] ?: MENU_PROFILE

    companion object {
        private const val SAMPLE_RATE = 22_050
        private const val CHUNK_SAMPLES = 2048
        private const val MAX_VOICES = 24
        private const val MENU_LOCATION_ID = "menu"
        private const val MENU_VOLUME = 0.21
        private const val GAMEPLAY_VOLUME = 0.17
        private const val FADE_IN_SECONDS = 0.85
        private const val FADE_OUT_SECONDS = 0.55
        private const val DELAY_TAP_1 = (SAMPLE_RATE * 0.240).toInt()
        private const val DELAY_TAP_2 = (SAMPLE_RATE * 0.410).toInt()
        private const val DELAY_TAP_3 = (SAMPLE_RATE * 0.620).toInt()
        private const val DELAY_BUFFER_SIZE = DELAY_TAP_3 + 1024

        private val MENU_PROFILE = CityMusicProfile(
            id = "menu", rootMidi = 53,
            scaleSemitones = intArrayOf(0, 2, 4, 7, 9, 11),
            chords = arrayOf(
                intArrayOf(0, 4, 7, 11),
                intArrayOf(5, 9, 12, 16),
                intArrayOf(9, 12, 16, 19),
                intArrayOf(7, 11, 14, 19)
            ),
            chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 3), intArrayOf(1, 3), intArrayOf(0, 2)),
            tempoBpm = 88.0, beatsPerBar = 4,
            melodicTimbre = MelodicTimbre.WARM_HARP, padTimbre = PadTimbre.WARM_STRING,
            pulse = AmbientPulse.GENTLE_HEARTBEAT,
            lowPassAlpha = 0.29, melodyRestChance = 0.38, reverbMix = 0.38
        )

        private val PROFILES: Map<String, CityMusicProfile> = mapOf(
            "menu" to MENU_PROFILE,
            "london" to CityMusicProfile(
                id = "london", rootMidi = 53,
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(9, 12, 16), intArrayOf(5, 9, 12), intArrayOf(7, 11, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 3), intArrayOf(0, 3), intArrayOf(0, 1)),
                tempoBpm = 90.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.FELT_PIANO, padTimbre = PadTimbre.CELLO_VELVET,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.28, melodyRestChance = 0.38, reverbMix = 0.38
            ),
            "paris" to CityMusicProfile(
                id = "paris", rootMidi = 55,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(9, 12, 16), intArrayOf(2, 5, 9, 12), intArrayOf(7, 11, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 3), intArrayOf(3, 0), intArrayOf(0, 1)),
                tempoBpm = 94.0, beatsPerBar = 3,
                melodicTimbre = MelodicTimbre.FELT_PIANO, padTimbre = PadTimbre.AIRY_CHOIR,
                pulse = AmbientPulse.SOFT_WALTZ,
                lowPassAlpha = 0.29, melodyRestChance = 0.36, reverbMix = 0.38
            ),
            "berlin" to CityMusicProfile(
                id = "berlin", rootMidi = 50,
                scaleSemitones = intArrayOf(0, 2, 3, 5, 7, 9, 10),
                chords = arrayOf(intArrayOf(0, 3, 7, 10), intArrayOf(5, 8, 12), intArrayOf(7, 10, 14), intArrayOf(3, 7, 10)),
                chordTransitions = arrayOf(intArrayOf(1, 3), intArrayOf(2, 0), intArrayOf(0, 3), intArrayOf(1, 2)),
                tempoBpm = 94.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.SOFT_RHODES, padTimbre = PadTimbre.WARM_STRING,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.28, melodyRestChance = 0.36, reverbMix = 0.36
            ),
            "warsaw" to CityMusicProfile(
                id = "warsaw", rootMidi = 52,
                scaleSemitones = intArrayOf(0, 2, 3, 5, 7, 8, 10),
                chords = arrayOf(intArrayOf(0, 3, 7), intArrayOf(8, 12, 15), intArrayOf(5, 8, 12), intArrayOf(7, 10, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 3), intArrayOf(3, 0), intArrayOf(0, 1)),
                tempoBpm = 90.0, beatsPerBar = 3,
                melodicTimbre = MelodicTimbre.FELT_PIANO, padTimbre = PadTimbre.CELLO_VELVET,
                pulse = AmbientPulse.SOFT_WALTZ,
                lowPassAlpha = 0.28, melodyRestChance = 0.38, reverbMix = 0.40
            ),
            "istanbul" to CityMusicProfile(
                id = "istanbul", rootMidi = 50,
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 8, 10),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(5, 8, 12), intArrayOf(7, 10, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 92.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.SILK_OUD, padTimbre = PadTimbre.WARM_DRONE,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.28, melodyRestChance = 0.36, reverbMix = 0.38
            ),
            "baku" to CityMusicProfile(
                id = "baku", rootMidi = 52,
                scaleSemitones = intArrayOf(0, 2, 3, 5, 7, 8, 10),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(3, 7, 10), intArrayOf(5, 8, 12)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 94.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.SILK_OUD, padTimbre = PadTimbre.WARM_DRONE,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.29, melodyRestChance = 0.36, reverbMix = 0.38
            ),
            "new_delhi" to CityMusicProfile(
                id = "new_delhi", rootMidi = 50,
                scaleSemitones = intArrayOf(0, 2, 4, 6, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(2, 7, 14), intArrayOf(4, 9, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 92.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.WARM_HARP, padTimbre = PadTimbre.WARM_DRONE,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.29, melodyRestChance = 0.36, reverbMix = 0.38
            ),
            "beijing" to CityMusicProfile(
                id = "beijing", rootMidi = 53,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(4, 9, 14), intArrayOf(7, 12, 16)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 88.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.WARM_HARP, padTimbre = PadTimbre.WARM_STRING,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.28, melodyRestChance = 0.38, reverbMix = 0.40
            ),
            "hanoi" to CityMusicProfile(
                id = "hanoi", rootMidi = 52,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(2, 7, 14), intArrayOf(9, 14, 19)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 86.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.GLASS_CELESTA, padTimbre = PadTimbre.AIRY_CHOIR,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.28, melodyRestChance = 0.38, reverbMix = 0.42
            ),
            "bali" to CityMusicProfile(
                id = "bali", rootMidi = 52,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(4, 9, 14), intArrayOf(2, 7, 12)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 92.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.VELVET_KALIMBA, padTimbre = PadTimbre.WARM_STRING,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.30, melodyRestChance = 0.36, reverbMix = 0.38
            ),
            "egypt" to CityMusicProfile(
                id = "egypt", rootMidi = 48,
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 8, 10),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(5, 8, 12), intArrayOf(7, 10, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 92.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.SILK_OUD, padTimbre = PadTimbre.WARM_DRONE,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.28, melodyRestChance = 0.36, reverbMix = 0.38
            ),
            "nigeria" to CityMusicProfile(
                id = "nigeria", rootMidi = 53,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9),
                chords = arrayOf(intArrayOf(0, 4, 7, 12), intArrayOf(5, 9, 12), intArrayOf(7, 11, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 0), intArrayOf(0, 1)),
                tempoBpm = 96.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.VELVET_KALIMBA, padTimbre = PadTimbre.WARM_STRING,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.30, melodyRestChance = 0.34, reverbMix = 0.36
            ),
            "dr_congo" to CityMusicProfile(
                id = "dr_congo", rootMidi = 51,
                scaleSemitones = intArrayOf(0, 2, 4, 6, 7, 9),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(2, 6, 9, 14), intArrayOf(9, 12, 16)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 0), intArrayOf(0, 1)),
                tempoBpm = 94.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.VELVET_KALIMBA, padTimbre = PadTimbre.AIRY_CHOIR,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.30, melodyRestChance = 0.34, reverbMix = 0.38
            ),
            "south_africa" to CityMusicProfile(
                id = "south_africa", rootMidi = 50,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(5, 9, 12, 16), intArrayOf(7, 11, 14, 19)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 0), intArrayOf(0, 1)),
                tempoBpm = 96.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.SOFT_RHODES, padTimbre = PadTimbre.CELLO_VELVET,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.30, melodyRestChance = 0.34, reverbMix = 0.36
            ),
            "madagascar" to CityMusicProfile(
                id = "madagascar", rootMidi = 55,
                scaleSemitones = intArrayOf(0, 2, 4, 6, 7, 9),
                chords = arrayOf(intArrayOf(0, 4, 7), intArrayOf(7, 11, 14), intArrayOf(4, 7, 11)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 92.0, beatsPerBar = 3,
                melodicTimbre = MelodicTimbre.WARM_HARP, padTimbre = PadTimbre.AIRY_CHOIR,
                pulse = AmbientPulse.SOFT_WALTZ,
                lowPassAlpha = 0.29, melodyRestChance = 0.36, reverbMix = 0.38
            ),
            "antarctica" to CityMusicProfile(
                id = "antarctica", rootMidi = 54,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 7, 11, 16), intArrayOf(4, 11, 16), intArrayOf(9, 14, 18)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 0), intArrayOf(0, 1)),
                tempoBpm = 84.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.GLASS_CELESTA, padTimbre = PadTimbre.AURORA_PAD,
                pulse = AmbientPulse.PURE_AMBIENT,
                lowPassAlpha = 0.29, melodyRestChance = 0.42, reverbMix = 0.44
            ),
            "sydney" to CityMusicProfile(
                id = "sydney", rootMidi = 53,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(9, 12, 16, 19), intArrayOf(5, 9, 12, 16)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 0), intArrayOf(0, 1)),
                tempoBpm = 94.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.SOFT_RHODES, padTimbre = PadTimbre.WARM_STRING,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.30, melodyRestChance = 0.35, reverbMix = 0.38
            ),
            "tokyo" to CityMusicProfile(
                id = "tokyo", rootMidi = 54,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(4, 9, 14), intArrayOf(2, 7, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 96.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.GLASS_CELESTA, padTimbre = PadTimbre.AURORA_PAD,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.30, melodyRestChance = 0.35, reverbMix = 0.38
            ),
            "los_angeles" to CityMusicProfile(
                id = "los_angeles", rootMidi = 51,
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(9, 12, 16, 19), intArrayOf(7, 11, 14, 18)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 96.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.SOFT_RHODES, padTimbre = PadTimbre.WARM_STRING,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.31, melodyRestChance = 0.34, reverbMix = 0.36
            ),
            "new_york" to CityMusicProfile(
                id = "new_york", rootMidi = 50,
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(2, 5, 9, 12), intArrayOf(7, 11, 14, 17)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 0), intArrayOf(0, 1)),
                tempoBpm = 98.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.SOFT_RHODES, padTimbre = PadTimbre.CELLO_VELVET,
                pulse = AmbientPulse.GENTLE_HEARTBEAT,
                lowPassAlpha = 0.31, melodyRestChance = 0.34, reverbMix = 0.36
            )
        )
    }
}
