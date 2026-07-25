package com.aistudio.carracing.model

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.sin

class SoundEngine {
    private var audioTrack: AudioTrack? = null
    private var isPlaying = false
    private var currentFreq = DEFAULT_FREQ_HZ
    private var isDriftSound = false
    private var isNitroSound = false

    companion object {
        const val SAMPLE_RATE = 22050
        const val DEFAULT_FREQ_HZ = 120f
    }

    fun start() {
        if (isPlaying) return
        isPlaying = true
        val bufferSize = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack?.play()

        thread(name = "SoundSynthThread") {
            val buffer = ShortArray(1024)
            var phase = 0.0

            while (isPlaying) {
                val targetFreq = currentFreq.toDouble()
                val phaseIncrement = (2.0 * Math.PI * targetFreq) / SAMPLE_RATE

                for (i in buffer.indices) {
                    var sample = sin(phase)
                    // Add harmonics for engine rumble growl
                    sample += 0.5 * sin(phase * 2.0)
                    sample += 0.25 * sin(phase * 3.0)

                    if (isDriftSound) {
                        // High frequency tire hiss noise
                        sample += (Math.random() - 0.5) * 0.8
                    }

                    if (isNitroSound) {
                        // Whine pitch
                        sample += 0.4 * sin(phase * 4.5)
                    }

                    val pcmValue = (sample * 3000.0).coerceIn(-32767.0, 32767.0).toInt().toShort()
                    buffer[i] = pcmValue
                    phase += phaseIncrement
                    if (phase > 2.0 * Math.PI) phase -= 2.0 * Math.PI
                }

                audioTrack?.write(buffer, 0, buffer.size)
            }
        }
    }

    fun updateEngineState(rpm: Int, isDrifting: Boolean, isNitro: Boolean) {
        // Map 1000-8000 RPM to 80Hz-450Hz synth frequency
        currentFreq = 80f + (rpm / 8000f) * 370f
        isDriftSound = isDrifting
        isNitroSound = isNitro
    }

    fun stop() {
        isPlaying = false
        audioTrack?.stop()
        audioTrack?.release()
        audioTrack = null
    }
}
