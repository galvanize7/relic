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
 * Zero-dependency continuous, non-repeating, location-themed generative music engine
 * backed by a streaming AudioTrack. Each city features its own regional scale, meter,
 * tempo, timbre pairing, and Markov harmonic walk with natural evolving melodies.
 */
class AndroidMusicController : MusicController {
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
        var samplesUntilNextBeat = 0.0
        var beatIndexInBar = 0
        var barCounter = 0
        var phraseBarsLeft = 4

        var currentGain = 0.0
        var fadeTargetGain = 0.0
        var isFadingOutForSwitch = false
        var pendingLocationId = requestedLocationId
        var isTrackPlaying = false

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
                    currentChordIdx = 0
                    melodyDegree = activeProfile.scaleSemitones.size / 2
                    samplesUntilNextBeat = 0.0
                    beatIndexInBar = 0
                    barCounter = 0
                    phraseBarsLeft = 3 + nextInt(3)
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
                fadeTargetGain = if (isFadingOutForSwitch) 0.0 else targetVolume

                val dt = 1.0 / SAMPLE_RATE
                val fadeStepUp = dt / FADE_IN_SECONDS
                val fadeStepDown = dt / FADE_OUT_SECONDS
                val samplesPerSubBeat = SAMPLE_RATE * (60.0 / activeProfile.tempoBpm) / 2.0

                for (i in 0 until CHUNK_SAMPLES) {
                    if (currentGain < fadeTargetGain) {
                        currentGain = (currentGain + fadeStepUp).coerceAtMost(fadeTargetGain)
                    } else if (currentGain > fadeTargetGain) {
                        currentGain = (currentGain - fadeStepDown).coerceAtLeast(fadeTargetGain)
                    }

                    if (isFadingOutForSwitch && currentGain <= 0.0005) {
                        activeProfile = profileFor(pendingLocationId)
                        isFadingOutForSwitch = false
                        currentChordIdx = 0
                        melodyDegree = activeProfile.scaleSemitones.size / 2
                        samplesUntilNextBeat = 0.0
                        beatIndexInBar = 0
                        barCounter = 0
                        phraseBarsLeft = 3 + nextInt(3)
                        voices.forEach { it.active = false }
                    }

                    if (samplesUntilNextBeat <= 0.0) {
                        val subBeatsPerBar = activeProfile.beatsPerBar * 2
                        val chordSemis = activeProfile.chords[currentChordIdx]

                        if (beatIndexInBar == 0) {
                            // Evolve chord via Markov transition walk so progression never repeats verbatim
                            if (barCounter > 0) {
                                val nextOptions = activeProfile.chordTransitions[currentChordIdx]
                                currentChordIdx = nextOptions[nextInt(nextOptions.size)]
                            }
                            val barChord = activeProfile.chords[currentChordIdx]
                            val barDurSec = (60.0 / activeProfile.tempoBpm) * activeProfile.beatsPerBar
                            val padDur = barDurSec * 1.42

                            // Warm sustained pad voices across current chord voicing
                            for (vIdx in 0 until minOf(3, barChord.size)) {
                                val midi = activeProfile.rootMidi - 12 + barChord[vIdx]
                                val padAmp = if (vIdx == 0) 0.145 else 0.088
                                allocateVoice(voices, preferPad = true)?.triggerPad(
                                    freqHz = midiToFreq(midi),
                                    durationSec = padDur,
                                    amplitude = padAmp,
                                    timbre = activeProfile.padTimbre
                                )
                            }

                            // Gentle bass anchor on downbeat
                            val bassMidi = activeProfile.rootMidi - 24 + barChord[0]
                            allocateVoice(voices, preferPad = false)?.triggerMelodic(
                                freqHz = midiToFreq(bassMidi),
                                durationSec = barDurSec * 0.92,
                                amplitude = 0.135,
                                timbre = MelodicTimbre.NOCTURNE_PIANO
                            )

                            phraseBarsLeft -= 1
                            if (phraseBarsLeft <= 0) {
                                phraseBarsLeft = 3 + nextInt(3)
                                melodyDegree = nextInt(activeProfile.scaleSemitones.size)
                            }
                            barCounter += 1
                        }

                        // Gentle arpeggio accompaniment on selected off-beats for breathing motion
                        val playArp = when (beatIndexInBar) {
                            2 -> nextRandDouble() < 0.72
                            4 -> activeProfile.beatsPerBar >= 3 && nextRandDouble() < 0.58
                            6 -> activeProfile.beatsPerBar >= 4 && nextRandDouble() < 0.45
                            else -> false
                        }
                        if (playArp) {
                            val arpSemi = chordSemis[1 + nextInt(maxOf(1, chordSemis.size - 1))]
                            val arpOct = if (nextRandDouble() < 0.35) 12 else 0
                            val arpMidi = activeProfile.rootMidi + arpSemi + arpOct
                            allocateVoice(voices, preferPad = false)?.triggerMelodic(
                                freqHz = midiToFreq(arpMidi),
                                durationSec = 2.0 + nextRandDouble() * 0.9,
                                amplitude = 0.075 + nextRandDouble() * 0.035,
                                timbre = activeProfile.melodicTimbre
                            )
                        }

                        // Evolving stepwise melody with natural phrase rests & subtle dynamic variation
                        val isStrongSubBeat = beatIndexInBar % 2 == 0
                        val restChance = if (isStrongSubBeat) activeProfile.melodyRestChance else activeProfile.melodyRestChance + 0.34
                        if (nextRandDouble() >= restChance) {
                            val stepRoll = nextRandDouble()
                            val delta = when {
                                stepRoll < 0.34 -> -1
                                stepRoll < 0.68 -> 1
                                stepRoll < 0.80 -> -2
                                stepRoll < 0.92 -> 2
                                else -> 0
                            }
                            val scaleLen = activeProfile.scaleSemitones.size
                            melodyDegree = (melodyDegree + delta).coerceIn(0, scaleLen - 1)
                            val octShift = if (nextRandDouble() < 0.24) 12 else 0
                            val melodyMidi = activeProfile.rootMidi + 12 + activeProfile.scaleSemitones[melodyDegree] + octShift
                            val noteDur = if (isStrongSubBeat) 2.2 + nextRandDouble() * 1.1 else 1.5 + nextRandDouble() * 0.8
                            val noteAmp = (if (isStrongSubBeat) 0.145 else 0.105) * (0.85 + 0.30 * nextRandDouble())
                            allocateVoice(voices, preferPad = false)?.triggerMelodic(
                                freqHz = midiToFreq(melodyMidi),
                                durationSec = noteDur,
                                amplitude = noteAmp,
                                timbre = activeProfile.melodicTimbre
                            )
                        }

                        beatIndexInBar = (beatIndexInBar + 1) % subBeatsPerBar
                        // Slight human rubato swing (±4%) so phrasing breathes organically
                        val rubato = 0.96 + nextRandDouble() * 0.08
                        samplesUntilNextBeat += samplesPerSubBeat * rubato
                    }
                    samplesUntilNextBeat -= 1.0

                    var mix = 0.0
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
                                    sin(v.phase) * 0.80 + sin(v.phase2) * 0.14
                                PadTimbre.CELLO_VELVET ->
                                    sin(v.phase) * 0.72 + sin(v.phase2) * 0.20 + sin(v.subPhase) * 0.08
                                PadTimbre.ACCORDION_SOFT ->
                                    sin(v.phase) * 0.68 + sin(v.phase2) * 0.22 + sin(v.phase3) * 0.07
                                PadTimbre.ANALOG_WARM ->
                                    sin(v.phase) * 0.76 + sin(v.phase2 + 0.3) * 0.16
                                PadTimbre.TANBUR_DRONE ->
                                    sin(v.phase) * 0.65 + sin(v.phase2) * 0.24 + sin(v.phase3) * 0.07
                            }
                            raw * env * v.gain
                        } else {
                            val attack = (t / 0.012).coerceIn(0.0, 1.0)
                            val tailFade = ((dur - t) / 0.18).coerceIn(0.0, 1.0)
                            val raw = when (v.melodicTimbre) {
                                MelodicTimbre.HARP -> {
                                    val e1 = exp(-t * 2.0)
                                    val e2 = exp(-t * 4.8)
                                    sin(v.phase) * 0.78 * e1 + sin(v.phase2) * 0.22 * e2
                                }
                                MelodicTimbre.CELESTA -> {
                                    val e1 = exp(-t * 2.3)
                                    val e2 = exp(-t * 3.9)
                                    sin(v.phase) * 0.72 * e1 + sin(v.phase2) * 0.22 * e2 +
                                        sin(v.phase3) * 0.06 * exp(-t * 7.5)
                                }
                                MelodicTimbre.CAFE_PIANO -> {
                                    val e1 = exp(-t * 1.7)
                                    val e2 = exp(-t * 4.2)
                                    sin(v.phase) * 0.74 * e1 + sin(v.phase2) * 0.20 * e2 +
                                        sin(v.phase3) * 0.06 * exp(-t * 6.0)
                                }
                                MelodicTimbre.RHODES -> {
                                    val tremolo = 0.88 + 0.12 * sin(TWO_PI * 3.2 * t)
                                    val e1 = exp(-t * 1.5)
                                    (sin(v.phase) * 0.82 + sin(v.phase2) * 0.18 * exp(-t * 3.4)) * e1 * tremolo
                                }
                                MelodicTimbre.NOCTURNE_PIANO -> {
                                    val e1 = exp(-t * 1.35)
                                    val e2 = exp(-t * 3.6)
                                    sin(v.phase) * 0.80 * e1 + sin(v.phase2) * 0.20 * e2
                                }
                                MelodicTimbre.OUD -> {
                                    val e1 = exp(-t * 2.8)
                                    val e2 = exp(-t * 6.0)
                                    sin(v.phase) * 0.62 * e1 + sin(v.phase2) * 0.28 * e2 +
                                        sin(v.phase3) * 0.10 * exp(-t * 9.0)
                                }
                            }
                            raw * attack * tailFade * v.gain
                        }
                        mix += sample
                        v.ageSec += dt
                    }

                    // One-pole warm low-pass filter softens all high partials
                    lpState += activeProfile.lowPassAlpha * (mix - lpState)

                    // DC-blocking high-pass filter prevents sub-audible buildup over long sessions
                    val dcFiltered = lpState - dcPrevIn + 0.995 * dcOut
                    dcPrevIn = lpState
                    dcOut = dcFiltered

                    // Circular ambient reverb (3 prime-spaced feedback taps: 210ms, 340ms, 510ms)
                    val tap1 = delayBuf[(delayWriteIdx - DELAY_TAP_1 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val tap2 = delayBuf[(delayWriteIdx - DELAY_TAP_2 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val tap3 = delayBuf[(delayWriteIdx - DELAY_TAP_3 + DELAY_BUFFER_SIZE) % DELAY_BUFFER_SIZE]
                    val wet = (tap1 * 0.45 + tap2 * 0.35 + tap3 * 0.20)
                    delayBuf[delayWriteIdx] = (dcFiltered + wet * 0.26).coerceIn(-1.2, 1.2)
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

    private fun allocateVoice(voices: Array<ActiveVoice>, preferPad: Boolean): ActiveVoice? {
        for (v in voices) {
            if (!v.active) return v
        }
        // Replace oldest voice matching category first so pads don't starve melodies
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
        private const val MENU_VOLUME = 0.26
        private const val GAMEPLAY_VOLUME = 0.20
        private const val FADE_IN_SECONDS = 0.65
        private const val FADE_OUT_SECONDS = 0.45
        private const val DELAY_TAP_1 = (SAMPLE_RATE * 0.210).toInt()
        private const val DELAY_TAP_2 = (SAMPLE_RATE * 0.340).toInt()
        private const val DELAY_TAP_3 = (SAMPLE_RATE * 0.510).toInt()
        private const val DELAY_BUFFER_SIZE = DELAY_TAP_3 + 1024

        // Distinct non-repeating profile for Home/Map/Relics
        private val MENU_PROFILE = CityMusicProfile(
            id = "menu",
            rootMidi = 55, // G3 (G Major / C Lydian wanderlust)
            scaleSemitones = intArrayOf(0, 2, 4, 6, 7, 9, 11),
            chords = arrayOf(
                intArrayOf(0, 4, 7, 11),  // Gmaj7
                intArrayOf(5, 9, 12, 16), // Cmaj7
                intArrayOf(9, 12, 16, 19),// Em7
                intArrayOf(7, 11, 14, 19) // D6/G feel
            ),
            chordTransitions = arrayOf(
                intArrayOf(1, 2, 3),
                intArrayOf(0, 2, 3),
                intArrayOf(1, 3),
                intArrayOf(0, 1)
            ),
            tempoBpm = 74.0,
            beatsPerBar = 4,
            melodicTimbre = MelodicTimbre.HARP,
            padTimbre = PadTimbre.WARM_STRING,
            lowPassAlpha = 0.20,
            melodyRestChance = 0.40,
            reverbMix = 0.36
        )

        private val PROFILES: Map<String, CityMusicProfile> = mapOf(
            "menu" to MENU_PROFILE,
            // Cozy British chamber waltz (F Major / D Dorian, 3/4)
            "london" to CityMusicProfile(
                id = "london",
                rootMidi = 53, // F3
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 10),
                chords = arrayOf(
                    intArrayOf(0, 4, 7, 11),  // Fmaj7
                    intArrayOf(9, 12, 16, 19),// Dm7
                    intArrayOf(5, 9, 12, 16), // Bbmaj7
                    intArrayOf(7, 11, 14, 17) // C7sus/soft
                ),
                chordTransitions = arrayOf(
                    intArrayOf(1, 2),
                    intArrayOf(2, 3),
                    intArrayOf(0, 3),
                    intArrayOf(0, 1)
                ),
                tempoBpm = 68.0,
                beatsPerBar = 3,
                melodicTimbre = MelodicTimbre.CELESTA,
                padTimbre = PadTimbre.CELLO_VELVET,
                lowPassAlpha = 0.17,
                melodyRestChance = 0.42,
                reverbMix = 0.40
            ),
            // Romantic Montmartre café waltz (A minor / C Major, 3/4)
            "paris" to CityMusicProfile(
                id = "paris",
                rootMidi = 57, // A3
                scaleSemitones = intArrayOf(0, 2, 3, 5, 7, 8, 10),
                chords = arrayOf(
                    intArrayOf(0, 3, 7, 10),  // Am7
                    intArrayOf(5, 8, 12, 15), // Dm7
                    intArrayOf(3, 7, 10, 14), // Cmaj7
                    intArrayOf(8, 12, 15, 19) // Fmaj7
                ),
                chordTransitions = arrayOf(
                    intArrayOf(1, 2, 3),
                    intArrayOf(2, 0),
                    intArrayOf(3, 1),
                    intArrayOf(0, 2)
                ),
                tempoBpm = 76.0,
                beatsPerBar = 3,
                melodicTimbre = MelodicTimbre.CAFE_PIANO,
                padTimbre = PadTimbre.ACCORDION_SOFT,
                lowPassAlpha = 0.21,
                melodyRestChance = 0.36,
                reverbMix = 0.34
            ),
            // Sleek Bauhaus twilight electric piano (D minor9 / Bbmaj7, 4/4)
            "berlin" to CityMusicProfile(
                id = "berlin",
                rootMidi = 50, // D3
                scaleSemitones = intArrayOf(0, 2, 3, 5, 7, 9, 10),
                chords = arrayOf(
                    intArrayOf(0, 3, 7, 14),  // Dm9
                    intArrayOf(8, 12, 15, 19),// Bbmaj7
                    intArrayOf(3, 7, 10, 14), // Fmaj7
                    intArrayOf(5, 9, 12, 17)  // Gm7
                ),
                chordTransitions = arrayOf(
                    intArrayOf(1, 2, 3),
                    intArrayOf(2, 0),
                    intArrayOf(1, 3),
                    intArrayOf(0, 2)
                ),
                tempoBpm = 82.0,
                beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.RHODES,
                padTimbre = PadTimbre.ANALOG_WARM,
                lowPassAlpha = 0.22,
                melodyRestChance = 0.44,
                reverbMix = 0.36
            ),
            // Expressive Vistula piano nocturne (Eb Major / C minor, 3/4)
            "warsaw" to CityMusicProfile(
                id = "warsaw",
                rootMidi = 51, // Eb3
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 11),
                chords = arrayOf(
                    intArrayOf(0, 4, 7, 11),  // Ebmaj7
                    intArrayOf(9, 12, 16, 19),// Cm7
                    intArrayOf(5, 9, 12, 16), // Abmaj7
                    intArrayOf(2, 5, 9, 12)   // Fm7
                ),
                chordTransitions = arrayOf(
                    intArrayOf(1, 2),
                    intArrayOf(2, 3),
                    intArrayOf(0, 3),
                    intArrayOf(0, 1)
                ),
                tempoBpm = 66.0,
                beatsPerBar = 3,
                melodicTimbre = MelodicTimbre.NOCTURNE_PIANO,
                padTimbre = PadTimbre.CELLO_VELVET,
                lowPassAlpha = 0.19,
                melodyRestChance = 0.35,
                reverbMix = 0.42
            ),
            // Atmospheric Bosphorus sunset (D Hijaz, 4/4)
            "istanbul" to CityMusicProfile(
                id = "istanbul",
                rootMidi = 50, // D3
                scaleSemitones = intArrayOf(0, 1, 4, 5, 7, 8, 10),
                chords = arrayOf(
                    intArrayOf(0, 7, 12, 16), // D5/major Hijaz drone
                    intArrayOf(1, 5, 8, 12),  // Eb tension
                    intArrayOf(5, 8, 12, 17), // Gm color
                    intArrayOf(10, 14, 17, 22)// C/Bb modal resolve
                ),
                chordTransitions = arrayOf(
                    intArrayOf(1, 2, 3),
                    intArrayOf(0, 2),
                    intArrayOf(0, 1, 3),
                    intArrayOf(0, 1)
                ),
                tempoBpm = 72.0,
                beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.OUD,
                padTimbre = PadTimbre.TANBUR_DRONE,
                lowPassAlpha = 0.23,
                melodyRestChance = 0.38,
                reverbMix = 0.44
            ),
            // Ready regional profiles for Milestone 3 cities
            "baku" to CityMusicProfile(
                id = "baku", rootMidi = 52, // E Hijaz / Mugham mood
                scaleSemitones = intArrayOf(0, 1, 4, 5, 7, 8, 11),
                chords = arrayOf(intArrayOf(0, 7, 12, 16), intArrayOf(1, 5, 8, 12), intArrayOf(5, 8, 12, 15)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 74.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.OUD, padTimbre = PadTimbre.TANBUR_DRONE,
                lowPassAlpha = 0.22, melodyRestChance = 0.38, reverbMix = 0.42
            ),
            "new_delhi" to CityMusicProfile(
                id = "new_delhi", rootMidi = 50, // D Bhairav-inspired peaceful morning raga
                scaleSemitones = intArrayOf(0, 1, 4, 5, 7, 8, 11),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(0, 5, 12), intArrayOf(0, 4, 7, 12)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 64.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.HARP, padTimbre = PadTimbre.TANBUR_DRONE,
                lowPassAlpha = 0.20, melodyRestChance = 0.40, reverbMix = 0.46
            ),
            "beijing" to CityMusicProfile(
                id = "beijing", rootMidi = 55, // G Pentatonic
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(4, 9, 14), intArrayOf(7, 12, 16)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 68.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.HARP, padTimbre = PadTimbre.WARM_STRING,
                lowPassAlpha = 0.19, melodyRestChance = 0.42, reverbMix = 0.45
            ),
            "hanoi" to CityMusicProfile(
                id = "hanoi", rootMidi = 53, // F Pentatonic mist
                scaleSemitones = intArrayOf(0, 2, 4, 7, 9),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(2, 7, 14), intArrayOf(9, 14, 19)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 62.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.CELESTA, padTimbre = PadTimbre.WARM_STRING,
                lowPassAlpha = 0.18, melodyRestChance = 0.44, reverbMix = 0.48
            ),
            "bali" to CityMusicProfile(
                id = "bali", rootMidi = 52, // E Pelog-inspired tropical
                scaleSemitones = intArrayOf(0, 1, 3, 7, 8),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(3, 8, 15), intArrayOf(1, 7, 13)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 70.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.CELESTA, padTimbre = PadTimbre.WARM_STRING,
                lowPassAlpha = 0.21, melodyRestChance = 0.40, reverbMix = 0.44
            ),
            "egypt" to CityMusicProfile(
                id = "egypt", rootMidi = 48, // C Phrygian Dominant desert twilight
                scaleSemitones = intArrayOf(0, 1, 4, 5, 7, 8, 10),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(1, 5, 8), intArrayOf(7, 10, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 66.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.OUD, padTimbre = PadTimbre.TANBUR_DRONE,
                lowPassAlpha = 0.19, melodyRestChance = 0.45, reverbMix = 0.48
            ),
            "tokyo" to CityMusicProfile(
                id = "tokyo", rootMidi = 57, // A Hirajoshi twilight neon-sakura
                scaleSemitones = intArrayOf(0, 2, 3, 7, 8),
                chords = arrayOf(intArrayOf(0, 7, 12), intArrayOf(3, 8, 15), intArrayOf(2, 7, 14)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 76.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.CELESTA, padTimbre = PadTimbre.ANALOG_WARM,
                lowPassAlpha = 0.22, melodyRestChance = 0.39, reverbMix = 0.46
            ),
            "los_angeles" to CityMusicProfile(
                id = "los_angeles", rootMidi = 53, // F Lydian synth sunset
                scaleSemitones = intArrayOf(0, 2, 4, 6, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(9, 12, 16, 19), intArrayOf(7, 11, 14, 18)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(0, 2), intArrayOf(0, 1)),
                tempoBpm = 80.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.RHODES, padTimbre = PadTimbre.ANALOG_WARM,
                lowPassAlpha = 0.23, melodyRestChance = 0.37, reverbMix = 0.38
            ),
            "new_york" to CityMusicProfile(
                id = "new_york", rootMidi = 51, // Eb Major / Jazz midnight
                scaleSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 11),
                chords = arrayOf(intArrayOf(0, 4, 7, 11), intArrayOf(2, 5, 9, 12), intArrayOf(7, 11, 14, 17)),
                chordTransitions = arrayOf(intArrayOf(1, 2), intArrayOf(2, 0), intArrayOf(0, 1)),
                tempoBpm = 84.0, beatsPerBar = 4,
                melodicTimbre = MelodicTimbre.RHODES, padTimbre = PadTimbre.CELLO_VELVET,
                lowPassAlpha = 0.24, melodyRestChance = 0.36, reverbMix = 0.36
            )
        )
    }
}
