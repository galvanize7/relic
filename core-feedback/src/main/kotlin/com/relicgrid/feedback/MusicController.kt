package com.relicgrid.feedback

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

interface MusicController {
    var enabled: Boolean
    fun setAppForeground(inForeground: Boolean)
    fun setLocation(locationId: String, inGameplay: Boolean)
    fun release()
}

private enum class MelodicTimbre {
    HARP,
    CELESTA,
    CAFE_PIANO,
    RHODES,
    NOCTURNE_PIANO,
    OUD
}

private enum class PadTimbre {
    WARM_STRING,
    CELLO_VELVET,
    ACCORDION_SOFT,
    ANALOG_WARM,
    TANBUR_DRONE
}

private enum class GrooveStyle {
    LIGHT_ADVENTURE,
    CHAMBER_BOUNCE,
    CAFE_SWING,
    ELECTRO_PULSE,
    FOLK_DANCE,
    DARBUKA
}

private data class CityMusicProfile(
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

private class ActiveVoice {
    var active: Boolean = false
    var freq: Double = 440.0
    var phase: Double = 0.0
    var phase2: Double = 0.0
    var phase3: Double = 0.0
    var subPhase: Double = 0.0
    var ageSec: Double = 0.0
    var durSec: Double = 1.0
    var gain: Double = 0.0
    var isPad: Boolean = false
    var melodicTimbre: MelodicTimbre = MelodicTimbre.HARP
    var padTimbre: PadTimbre = PadTimbre.WARM_STRING

    fun triggerMelodic(
        freqHz: Double,
        durationSec: Double,
        amplitude: Double,
        timbre: MelodicTimbre
    ) {
        active = true
        freq = freqHz
        phase = 0.0
        phase2 = 0.0
        phase3 = 0.0
        subPhase = 0.0
        ageSec = 0.0
        durSec = durationSec
        gain = amplitude
        isPad = false
        melodicTimbre = timbre
    }

    fun triggerPad(
        freqHz: Double,
        durationSec: Double,
        amplitude: Double,
        timbre: PadTimbre
    ) {
        active = true
        freq = freqHz
        phase = 0.0
        phase2 = 0.0
        phase3 = 0.0
        subPhase = 0.0
        ageSec = 0.0
        durSec = durationSec
        gain = amplitude
        isPad = true
        padTimbre = timbre
    }
}

/**
 * Lightweight zero-allocation pure-math percussion engine (kick/dum, rim/tek, brushed shaker)
 * running separately from the melodic voice pool so grooves never steal sustained voices.
 */
private class PercussionEngine {
    private var kickAge = 10.0
    private var kickPhase = 0.0
    private var kickGain = 0.0

    private var tekAge = 10.0
    private var tekPhase1 = 0.0
    private var tekPhase2 = 0.0
    private var tekGain = 0.0

    private var hatAge = 10.0
    private var hatGain = 0.0
    private var hatHp = 0.0
    private var hatPrevNoise = 0.0

    fun reset() {
        kickAge = 10.0
        tekAge = 10.0
        hatAge = 10.0
        kickPhase = 0.0
        tekPhase1 = 0.0
        tekPhase2 = 0.0
        hatHp = 0.0
        hatPrevNoise = 0.0
    }

    fun triggerKick(gain: Double) {
        kickAge = 0.0
        kickPhase = 0.0
        kickGain = gain
    }

    fun triggerTek(gain: Double) {
        tekAge = 0.0
        tekPhase1 = 0.0
        tekPhase2 = 0.0
        tekGain = gain
    }

    fun triggerHat(gain: Double) {
        hatAge = 0.0
        hatGain = gain
    }

    fun nextSample(dt: Double, noise: Double): Double {
        var sum = 0.0
        if (kickAge < 0.12) {
            val freq = 48.0 + 90.0 * exp(-kickAge * 36.0)
            kickPhase += TWO_PI * freq * dt
            if (kickPhase >= TWO_PI) kickPhase -= TWO_PI
            val attack = (kickAge / 0.0025).coerceIn(0.0, 1.0)
            val env = attack * exp(-kickAge * 26.0)
            sum += sin(kickPhase) * env * kickGain
            kickAge += dt
        }
        if (tekAge < 0.06) {
            tekPhase1 += TWO_PI * 920.0 * dt
            if (tekPhase1 >= TWO_PI) tekPhase1 -= TWO_PI
            tekPhase2 += TWO_PI * 1580.0 * dt
            if (tekPhase2 >= TWO_PI) tekPhase2 -= TWO_PI
            val attack = (tekAge / 0.0012).coerceIn(0.0, 1.0)
            val env = attack * exp(-tekAge * 68.0)
            sum += (sin(tekPhase1) * 0.58 + sin(tekPhase2) * 0.42) * env * tekGain
            tekAge += dt
        }
        if (hatAge < 0.045) {
            // Simple high-pass noise burst for crisp airy brushed shaker / hi-hat
            val hp = noise - hatPrevNoise + 0.80 * hatHp
            hatPrevNoise = noise
            hatHp = hp
            val attack = (hatAge / 0.0015).coerceIn(0.0, 1.0)
            val env = attack * exp(-hatAge * 92.0)
            sum += hp * 0.25 * env * hatGain
            hatAge += dt
        }
        return sum
    }

    companion object {
        private const val TWO_PI = 2.0 * PI
    }
}

/**
 * Dynamic, upbeat, continuous, non-repeating location-themed generative music engine
 * backed by a 1-second buffered streaming AudioTrack.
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

    private fun runAudioLoop() {
        runCatching { Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO) }

        val minBufBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(CHUNK_SAMPLES * 2)
        // Full 1-second hardware ring buffer prevents underruns/blinking during GC or Compose frames
        val bufferBytes = maxOf(minBufBytes * 4, SAMPLE_RATE * 2)

        val track = runCatching {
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
                .build()
        }.getOrNull() ?: return

        val voices = Array(MAX_VOICES) { ActiveVoice() }
        val percussion = PercussionEngine()
        val pcmChunk = ShortArray(CHUNK_SAMPLES)
        val delayBuf = DoubleArray(DELAY_BUFFER_SIZE)
        var delayWriteIdx = 0
        var lpState = 0.0
        var dcPrevIn = 0.0
        var dcOut = 0.0

        var rng = System.nanoTime() xor 0x9E3779B97F4A7C15UL.toLong()
        if (rng == 0L) rng = 0x51A7C3D9E2F104B7L
        fun nextRandDouble(): Double {
            rng = rng xor (rng shl 13)
            rng = rng xor (rng ushr 7)
            rng = rng xor (rng shl 17)
            return ((rng ushr 11) and ((1L shl 53) - 1)).toDouble() / (1L shl 53).toDouble()
        }
        fun nextInt(bound: Int): Int = (nextRandDouble() * bound).toInt().coerceIn(0, bound - 1)

        var activeProfile = profileFor(requestedLocationId)
        var currentChordIdx = 0
        var melodyDegree = 2
        var samplesUntilNextStep = 0.0
        var stepInBar = 0
        var barCounter = 0
        var phraseBarsLeft = 4
        var isTrackPlaying = false
        var currentGain = 0.0
        var isFadingOutForSwitch = false
        var pendingLocationId = requestedLocationId

        fun resetPhrase(profile: CityMusicProfile) {
            currentChordIdx = 0
            melodyDegree = profile.scaleSemitones.size / 2
            samplesUntilNextStep = 0.0
            stepInBar = 0
            barCounter = 0
            phraseBarsLeft = 3 + nextInt(3)
        }

        try {
            while (true) {
                var shouldPlay: Boolean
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
                            voices.forEach { it.active = false }
                            percussion.reset()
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
                    shouldPlay = _enabled && isForeground
                    targetLocation = requestedLocationId
                    inGameplay = requestedInGameplay
                }

                if (!shouldPlay) continue
                if (!isTrackPlaying) {
                    activeProfile = profileFor(targetLocation)
                    pendingLocationId = targetLocation
                    isFadingOutForSwitch = false
                    resetPhrase(activeProfile)
                    runCatching { track.play() }
                    isTrackPlaying = true
                }

                val targetVolume = if (inGameplay) GAMEPLAY_VOLUME else MENU_VOLUME
                if (targetLocation != activeProfile.id && !isFadingOutForSwitch) {
                    isFadingOutForSwitch = true
                    pendingLocationId = targetLocation
                } else if (targetLocation == activeProfile.id && isFadingOutForSwitch) {
                    isFadingOutForSwitch = false
                }
                val fadeTargetGain = if (isFadingOutForSwitch) 0.0 else targetVolume

                val dt = 1.0 / SAMPLE_RATE
                val fadeStepUp = dt / FADE_IN_SECONDS
                val fadeStepDown = dt / FADE_OUT_SECONDS
                // 16th-note subdivisions drive lively adventure rhythm
                val samplesPerStep = SAMPLE_RATE * (60.0 / activeProfile.tempoBpm) / 4.0

                for (i in 0 until CHUNK_SAMPLES) {
                    if (currentGain < fadeTargetGain) {
                        currentGain = (currentGain + fadeStepUp).coerceAtMost(fadeTargetGain)
                    } else if (currentGain > fadeTargetGain) {
                        currentGain = (currentGain - fadeStepDown).coerceAtLeast(fadeTargetGain)
                    }

                    if (isFadingOutForSwitch && currentGain <= 0.0005) {
                        activeProfile = profileFor(pendingLocationId)
                        isFadingOutForSwitch = false
                        resetPhrase(activeProfile)
                        voices.forEach { it.active = false }
                        percussion.reset()
                    }

                    if (samplesUntilNextStep <= 0.0) {
                        val stepsPerBar = activeProfile.beatsPerBar * 4
                        // Dynamic 8-bar evolving sections: Groove (0..3) -> Chorus Lift (4..5) -> Bridge (6..7)
                        val sectionStep = barCounter % 8
                        val isLiftSection = sectionStep in 4..5
                        val isBridgeSection = sectionStep >= 6
                        val chordSemis = activeProfile.chords[currentChordIdx]

                        if (stepInBar == 0) {
                            if (barCounter > 0) {
                                val nextOptions = activeProfile.chordTransitions[currentChordIdx]
                                currentChordIdx = nextOptions[nextInt(nextOptions.size)]
                            }
                            val barChord = activeProfile.chords[currentChordIdx]
                            val barDurSec = (60.0 / activeProfile.tempoBpm) * activeProfile.beatsPerBar
                            val padAmpBase = if (isLiftSection) 0.105 else 0.082

                            for (vIdx in 0 until minOf(3, barChord.size)) {
                                val midi = activeProfile.rootMidi - 12 + barChord[vIdx]
                                val amp = if (vIdx == 0) padAmpBase * 1.25 else padAmpBase * 0.85
                                allocateVoice(voices, preferPad = true)?.triggerPad(
                                    freqHz = midiToFreq(midi),
                                    durationSec = barDurSec * 1.22,
                                    amplitude = amp,
                                    timbre = activeProfile.padTimbre
                                )
                            }

                            phraseBarsLeft -= 1
                            if (phraseBarsLeft <= 0) {
                                phraseBarsLeft = 3 + nextInt(3)
                                melodyDegree = nextInt(activeProfile.scaleSemitones.size)
                            }
                            barCounter += 1
                        }

                        // Syncopated lively percussion pattern tailored per city groove
                        schedulePercussion(activeProfile.grooveStyle, stepInBar, isLiftSection, isBridgeSection, percussion)

                        // Active rhythmic bassline (root, fifth, octave walk)
                        val playBass = when (activeProfile.beatsPerBar) {
                            3 -> stepInBar == 0 || stepInBar == 6 || (isLiftSection && stepInBar == 8)
                            else -> stepInBar == 0 || stepInBar == 6 || stepInBar == 8 || (isLiftSection && stepInBar == 14)
                        }
                        if (playBass) {
                            val bassOffset = when (stepInBar) {
                                0 -> chordSemis[0]
                                6 -> chordSemis[minOf(1, chordSemis.lastIndex)]
                                8 -> chordSemis[0] + 12
                                else -> chordSemis[minOf(2, chordSemis.lastIndex)]
                            }
                            val bassMidi = activeProfile.rootMidi - 24 + bassOffset
                            allocateVoice(voices, preferPad = false)?.triggerMelodic(
                                freqHz = midiToFreq(bassMidi),
                                durationSec = 0.42 + (if (stepInBar == 0) 0.16 else 0.0),
                                amplitude = if (stepInBar == 0) 0.175 else 0.125,
                                timbre = MelodicTimbre.NOCTURNE_PIANO
                            )
                        }

                        // Crisp energetic arpeggio ostinato on 8th/16th steps
                        val arpChance = when {
                            isBridgeSection -> 0.85
                            isLiftSection -> 0.72
                            else -> 0.56
                        }
                        if (stepInBar % 2 == 0 && nextRandDouble() < arpChance) {
                            val arpSemi = chordSemis[(stepInBar / 2 + barCounter) % chordSemis.size]
                            val octShift = if (isBridgeSection && (stepInBar / 2) % 2 == 1) 12 else 0
                            val arpMidi = activeProfile.rootMidi + arpSemi + octShift
                            allocateVoice(voices, preferPad = false)?.triggerMelodic(
                                freqHz = midiToFreq(arpMidi),
                                durationSec = 0.58 + nextRandDouble() * 0.28,
                                amplitude = 0.088 + (if (isLiftSection) 0.022 else 0.0),
                                timbre = activeProfile.melodicTimbre
                            )
                        }

                        // Lively melodic motif (stronger density & bright lift register in chorus bars)
                        val isQuarterBeat = stepInBar % 4 == 0
                        val isEighthBeat = stepInBar % 2 == 0
                        val baseRest = activeProfile.melodyRestChance
                        val restChance = when {
                            isQuarterBeat -> baseRest * (if (isLiftSection) 0.65 else 0.85)
                            isEighthBeat -> baseRest + (if (isLiftSection) 0.12 else 0.22)
                            else -> baseRest + 0.48
                        }
                        if (nextRandDouble() >= restChance) {
                            val stepRoll = nextRandDouble()
                            val delta = when {
                                stepRoll < 0.30 -> -1
                                stepRoll < 0.60 -> 1
                                stepRoll < 0.75 -> 2
                                stepRoll < 0.88 -> -2
                                else -> 0
                            }
                            val scaleLen = activeProfile.scaleSemitones.size
                            melodyDegree = (melodyDegree + delta).coerceIn(0, scaleLen - 1)
                            val liftOctave = if (isLiftSection || (isQuarterBeat && nextRandDouble() < 0.22)) 12 else 0
                            val melodyMidi = activeProfile.rootMidi + 12 + activeProfile.scaleSemitones[melodyDegree] + liftOctave
                            val noteDur = if (isQuarterBeat) 0.95 + nextRandDouble() * 0.45 else 0.52 + nextRandDouble() * 0.28
                            val noteAmp = (if (isQuarterBeat) 0.155 else 0.115) * (0.88 + 0.26 * nextRandDouble())
                            allocateVoice(voices, preferPad = false)?.triggerMelodic(
                                freqHz = midiToFreq(melodyMidi),
                                durationSec = noteDur,
                                amplitude = noteAmp,
                                timbre = activeProfile.melodicTimbre
                            )
                        }

                        stepInBar = (stepInBar + 1) % stepsPerBar
                        // Gentle upbeat groove swing on off-16ths
                        val swing = if (stepInBar % 2 == 1) 1.04 else 0.96
                        samplesUntilNextStep += samplesPerStep * swing
                    }
                    samplesUntilNextStep -= 1.0

                    var melodicMix = 0.0
                    for (v in voices) {
                        if (!v.active) continue
                        val t = v.ageSec
                        val dur = v.durSec
                        if (t >= dur) {
                            v.active = false
                            continue
                        }
                        v.phase += TWO_PI * v.freq * dt
                        if (v.phase >= TWO_PI) v.phase -= TWO_PI
                        v.phase2 += TWO_PI * (v.freq * 2.0) * dt
                        if (v.phase2 >= TWO_PI) v.phase2 -= TWO_PI
                        v.phase3 += TWO_PI * (v.freq * 3.0) * dt
                        if (v.phase3 >= TWO_PI) v.phase3 -= TWO_PI
                        v.subPhase += TWO_PI * (v.freq * 0.5) * dt
                        if (v.subPhase >= TWO_PI) v.subPhase -= TWO_PI

                        val sample = if (v.isPad) {
                            val u = t / dur
                            val env = sin(PI * u) * sin(PI * u)
                            val raw = when (v.padTimbre) {
                                PadTimbre.WARM_STRING ->
                                    sin(v.phase) * 0.78 + sin(v.phase2) * 0.16
                                PadTimbre.CELLO_VELVET ->
                                    sin(v.phase) * 0.72 + sin(v.phase2) * 0.20 + sin(v.subPhase) * 0.08
                                PadTimbre.ACCORDION_SOFT ->
                                    sin(v.phase) * 0.66 + sin(v.phase2) * 0.24 + sin(v.phase3) * 0.09
                                PadTimbre.ANALOG_WARM ->
                                    sin(v.phase) * 0.74 + sin(v.phase2 + 0.3) * 0.18
                                PadTimbre.TANBUR_DRONE ->
                                    sin(v.phase) * 0.64 + sin(v.phase2) * 0.25 + sin(v.phase3) * 0.08
                            }
                            raw * env * v.gain
                        } else {
                            val attack = (t / 0.008).coerceIn(0.0, 1.0)
                            val tailFade = ((dur - t) / 0.12).coerceIn(0.0, 1.0)
                            val raw = when (v.melodicTimbre) {
                                MelodicTimbre.HARP ->
                                    sin(v.phase) * 0.76 * exp(-t * 2.5) + sin(v.phase2) * 0.24 * exp(-t * 5.2)
                                MelodicTimbre.CELESTA ->
                                    sin(v.phase) * 0.70 * exp(-t * 2.7) + sin(v.phase2) * 0.22 * exp(-t * 4.5) +
                                        sin(v.phase3) * 0.08 * exp(-t * 7.8)
                                MelodicTimbre.CAFE_PIANO ->
                                    sin(v.phase) * 0.72 * exp(-t * 2.2) + sin(v.phase2) * 0.21 * exp(-t * 4.8) +
                                        sin(v.phase3) * 0.07 * exp(-t * 6.5)
                                MelodicTimbre.RHODES -> {
                                    val tremolo = 0.88 + 0.12 * sin(TWO_PI * 4.2 * t)
                                    (sin(v.phase) * 0.78 + sin(v.phase2) * 0.22 * exp(-t * 3.8)) * exp(-t * 1.9) * tremolo
                                }
                                MelodicTimbre.NOCTURNE_PIANO ->
                                    sin(v.phase) * 0.78 * exp(-t * 1.9) + sin(v.phase2) * 0.22 * exp(-t * 4.0)
                                MelodicTimbre.OUD ->
                                    sin(v.phase) * 0.58 * exp(-t * 3.2) + sin(v.phase2) * 0.30 * exp(-t * 6.4) +
                                        sin(v.phase3) * 0.12 * exp(-t * 9.5)
                            }
                            raw * attack * tailFade * v.gain
                        }
                        melodicMix += sample
                        v.ageSec += dt
                    }

                    // Brighter low-pass filter gives lively, engaging sparkle
                    lpState += activeProfile.lowPassAlpha * (melodicMix - lpState)

                    val noise = nextRandDouble() * 2.0 - 1.0
                    val percSample = percussion.nextSample(dt, noise)
                    val combined = lpState + percSample

                    // DC-blocking high-pass filter prevents sub-audible buildup over long sessions
                    val dcFiltered = combined - dcPrevIn + 0.995 * dcOut
                    dcPrevIn = combined
                    dcOut = dcFiltered

                    // Circular ambient reverb (3 prime-spaced feedback taps: 190ms, 310ms, 460ms)
                    val tap1 = delayBuf[(delayWriteIdx - DELAY_TAP_1 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val tap2 = delayBuf[(delayWriteIdx - DELAY_TAP_2 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val tap3 = delayBuf[(delayWriteIdx - DELAY_TAP_3 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val wet = (tap1 * 0.45 + tap2 * 0.35 + tap3 * 0.20)
                    delayBuf[delayWriteIdx] = (dcFiltered + wet * 0.24).coerceIn(-1.2, 1.2)
                    delayWriteIdx = (delayWriteIdx + 1) % DELAY_BUFFER_SIZE

                    val outSample = (dcFiltered * (1.0 - activeProfile.reverbMix) + wet * activeProfile.reverbMix) * currentGain
                    val limited = tanh(outSample * 1.15)
                    pcmChunk[i] = (limited * Short.MAX_VALUE * 0.90).toInt().toShort()
                }

                if (isReleased) break
                val written = track.write(pcmChunk, 0, CHUNK_SAMPLES)
                if (written < 0) {
                    Thread.sleep(10L)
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
            GrooveStyle.CAFE_SWING -> { // 3/4 (12 steps)
                if (step == 0) perc.triggerKick(0.19 * accent)
                if (step == 4 || step == 8) perc.triggerTek(0.095 * accent)
                if (step == 2 || step == 6 || step == 10) perc.triggerHat(0.13 * accent)
            }
            GrooveStyle.ELECTRO_PULSE -> {
                if (step == 0 || step == 4 || step == 8 || step == 12) perc.triggerKick(0.22 * accent)
                if (step == 4 || step == 12) perc.triggerTek(0.105 * accent)
                if (step % 2 == 0 || (isLift && step % 4 == 3)) perc.triggerHat((if (step % 4 == 2) 0.16 else 0.09) * accent)
            }
            GrooveStyle.FOLK_DANCE -> { // 3/4 mazurka (12 steps)
                if (step == 0 || step == 8) perc.triggerKick(0.19 * accent)
                if (step == 4 || step == 10) perc.triggerTek(0.095 * accent)
                if (step % 2 == 0) perc.triggerHat((if (step == 2 || step == 6) 0.12 else 0.07) * accent)
            }
            GrooveStyle.DARBUKA -> { // classic energetic dum-tek-tek
                if (step == 0 || step == 6 || (isLift && step == 10)) perc.triggerKick(0.23 * accent)
                if (step == 4 || step == 8 || step == 12 || step == 14) perc.triggerTek((if (step == 4 || step == 12) 0.125 else 0.09) * accent)
                if (step % 2 == 0) perc.triggerHat(0.10 * accent)
            }
        }
    }

    private fun allocateVoice(voices: Array<ActiveVoice>, preferPad: Boolean): ActiveVoice? {
        for (v in voices) {
            if (!v.active) return v
        }
        var candidate: ActiveVoice? = null
        for (v in voices) {
            if (v.isPad == preferPad && (candidate == null || v.ageSec > candidate.ageSec)) {
                candidate = v
            }
        }
        return candidate ?: voices.maxByOrNull { it.ageSec }
    }

    private fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun profileFor(locationId: String): CityMusicProfile =
        PROFILES[locationId] ?: MENU_PROFILE

    companion object {
        private const val TWO_PI = 2.0 * PI
        private const val SAMPLE_RATE = 22_050
        private const val CHUNK_SAMPLES = 2048
        private const val MAX_VOICES = 32
        private const val MENU_LOCATION_ID = "menu"
        private const val MENU_VOLUME = 0.25
        private const val GAMEPLAY_VOLUME = 0.20
        private const val FADE_IN_SECONDS = 0.55
        private const val FADE_OUT_SECONDS = 0.35
        private const val DELAY_TAP_1 = (SAMPLE_RATE * 0.190).toInt()
        private const val DELAY_TAP_2 = (SAMPLE_RATE * 0.310).toInt()
        private const val DELAY_TAP_3 = (SAMPLE_RATE * 0.460).toInt()
        private const val DELAY_BUFFER_SIZE = DELAY_TAP_3 + 1024

        // Expedition Overture (bright G Major / C Lydian, 108 BPM, 4/4)
        private val MENU_PROFILE = CityMusicProfile(
            id = "menu",
            rootMidi = 55,
            scaleSemitones = intArrayOf(0, 2, 4, 6, 7, 9, 11),
            chords = arrayOf(
                intArrayOf(0, 4, 7, 11),
                intArrayOf(5, 9, 12, 16),
                intArrayOf(9, 12, 16, 19),
                intArrayOf(7, 11, 14, 19)
            ),
            chordTransitions = arrayOf(
                intArrayOf(1, 2, 3),
                intArrayOf(0, 2, 3),
                intArrayOf(1, 3),
                intArrayOf(0, 1)
            ),
            tempoBpm = 108.0,
            beatsPerBar = 4,
            melodicTimbre = MelodicTimbre.HARP,
            padTimbre = PadTimbre.WARM_STRING,
            grooveStyle = GrooveStyle.LIGHT_ADVENTURE,
            lowPassAlpha = 0.36,
            melodyRestChance = 0.26,
            reverbMix = 0.28
        )

        private val PROFILES: Map<String, CityMusicProfile> = mapOf(
            "menu" to MENU_PROFILE,
            // Thames Express (energetic British chamber bounce, 112 BPM, 4/4)
            "london" to CityMusicProfile(
                id = "london",
                rootMidi = 53,
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 10),
                chords = arrayOf(
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(9, 12, 16, 19),
                    intArrayOf(5, 9, 12, 16),
                    intArrayOf(7, 11, 14, 17)
                ),
                chordTransitions = arrayOf(
                    intArrayOf(1, 2, 3),
                    intArrayOf(2, 3),
                    intArrayOf(0, 3),
                    intArrayOf(0, 1)
                ),
                tempoBpm = 112.0,
                beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.CELESTA,
                padTimbre = PadTimbre.CELLO_VELVET,
                grooveStyle = GrooveStyle.CHAMBER_BOUNCE,
                lowPassAlpha = 0.36,
                melodyRestChance = 0.25,
                reverbMix = 0.30
            ),
            // Montmartre Swing (spirited café swing-waltz, 118 BPM, 3/4)
            "paris" to CityMusicProfile(
                id = "paris",
                rootMidi = 57,
                scaleSemitones = intArrayOf(0, 2, 3, 5, 7, 8, 10),
                chords = arrayOf(
                    intArrayOf(0, 3, 7, 10),
                    intArrayOf(5, 8, 12, 15),
                    intArrayOf(3, 7, 10, 14),
                    intArrayOf(8, 12, 15, 19)
                ),
                chordTransitions = arrayOf(
                    intArrayOf(1, 2, 3),
                    intArrayOf(2, 0),
                    intArrayOf(3, 1),
                    intArrayOf(0, 2)
                ),
                tempoBpm = 118.0,
                beatsPerBar = 3,
                melodicTimbre = MelodicTimbre.CAFE_PIANO,
                padTimbre = PadTimbre.ACCORDION_SOFT,
                grooveStyle = GrooveStyle.CAFE_SWING,
                lowPassAlpha = 0.38,
                melodyRestChance = 0.22,
                reverbMix = 0.26
            ),
            // Bauhaus Pulse (melodic twilight electro-groove, 120 BPM, 4/4)
            "berlin" to CityMusicProfile(
                id = "berlin",
                rootMidi = 50,
                scaleSemitones = intArrayOf(0, 2, 3, 5, 7, 9, 10),
                chords = arrayOf(
                    intArrayOf(0, 3, 7, 14),
                    intArrayOf(8, 12, 15, 19),
                    intArrayOf(3, 7, 10, 14),
                    intArrayOf(5, 9, 12, 17)
                ),
                chordTransitions = arrayOf(
                    intArrayOf(1, 2, 3),
                    intArrayOf(2, 0),
                    intArrayOf(1, 3),
                    intArrayOf(0, 2)
                ),
                tempoBpm = 120.0,
                beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.RHODES,
                padTimbre = PadTimbre.ANALOG_WARM,
                grooveStyle = GrooveStyle.ELECTRO_PULSE,
                lowPassAlpha = 0.42,
                melodyRestChance = 0.26,
                reverbMix = 0.26
            ),
            // Vistula Mazurka (spirited folk-dance piano, 114 BPM, 3/4)
            "warsaw" to CityMusicProfile(
                id = "warsaw",
                rootMidi = 51,
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 11),
                chords = arrayOf(
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(9, 12, 16, 19),
                    intArrayOf(5, 9, 12, 16),
                    intArrayOf(2, 5, 9, 12)
                ),
                chordTransitions = arrayOf(
                    intArrayOf(1, 2),
                    intArrayOf(2, 3),
                    intArrayOf(0, 3),
                    intArrayOf(0, 1)
                ),
                tempoBpm = 114.0,
                beatsPerBar = 3,
                melodicTimbre = MelodicTimbre.NOCTURNE_PIANO,
                padTimbre = PadTimbre.CELLO_VELVET,
                grooveStyle = GrooveStyle.FOLK_DANCE,
                lowPassAlpha = 0.37,
                melodyRestChance = 0.23,
                reverbMix = 0.30
            ),
            // Bosphorus Caravan (lively Anatolian D Hijaz darbuka groove, 116 BPM, 4/4)
            "istanbul" to CityMusicProfile(
                id = "istanbul",
                rootMidi = 50,
                scaleSemitones = intArrayOf(0, 1, 4, 5, 7, 8, 10),
                chords = arrayOf(
                    intArrayOf(0, 7, 12, 16),
                    intArrayOf(1, 5, 8, 12),
                    intArrayOf(5, 8, 12, 17),
                    intArrayOf(10, 14, 17, 22)
                ),
                chordTransitions = arrayOf(
                    intArrayOf(1, 2, 3),
                    intArrayOf(0, 2),
                    intArrayOf(0, 1, 3),
                    intArrayOf(0, 1)
                ),
                tempoBpm = 116.0,
                beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.OUD,
                padTimbre = PadTimbre.TANBUR_DRONE,
                grooveStyle = GrooveStyle.DARBUKA,
                lowPassAlpha = 0.40,
                melodyRestChance = 0.24,
                reverbMix = 0.30
            ),
            // Upcoming M3 regional profiles (dynamic 108-124 BPM)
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
