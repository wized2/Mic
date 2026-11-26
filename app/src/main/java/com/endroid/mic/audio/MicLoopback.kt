package com.endroid.mic.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Build
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * Captures the microphone and plays it back on the device speaker (or
 * currently selected audio route) with minimal buffering for near-real-time sidetone.
 */
class MicLoopback(private val audioManager: AudioManager) {
    private val running = AtomicBoolean(false)
    private var worker: Thread? = null

    val isRunning: Boolean get() = running.get()

    fun start() {
        if (!running.compareAndSet(false, true)) return

        val sampleRate = 44100
        val channelIn = AudioFormat.CHANNEL_IN_MONO
        val channelOut = AudioFormat.CHANNEL_OUT_MONO
        val encoding = AudioFormat.ENCODING_PCM_16BIT

        val minRec = AudioRecord.getMinBufferSize(sampleRate, channelIn, encoding)
        val minPlay = AudioTrack.getMinBufferSize(sampleRate, channelOut, encoding)
        if (minRec <= 0 || minPlay <= 0) {
            running.set(false)
            return
        }
        // Small multiple of the minimum for lower latency without underruns.
        val bufferSize = maxOf(minRec, minPlay) * 2

        worker = thread(name = "mic-loopback", isDaemon = true) {
            var recorder: AudioRecord? = null
            var track: AudioTrack? = null
            val previousMode = audioManager.mode
            val previousSpeaker = audioManager.isSpeakerphoneOn
            try {
                // Route voice to the loudspeaker while holding the button.
                audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
                audioManager.isSpeakerphoneOn = true

                recorder = AudioRecord(
                    MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                    sampleRate,
                    channelIn,
                    encoding,
                    bufferSize,
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    recorder.release()
                    recorder = AudioRecord(
                        MediaRecorder.AudioSource.MIC,
                        sampleRate,
                        channelIn,
                        encoding,
                        bufferSize,
                    )
                }
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    return@thread
                }

                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                val format = AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(encoding)
                    .setChannelMask(channelOut)
                    .build()

                track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    AudioTrack.Builder()
                        .setAudioAttributes(attrs)
                        .setAudioFormat(format)
                        .setBufferSizeInBytes(bufferSize)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                        .build()
                } else {
                    AudioTrack.Builder()
                        .setAudioAttributes(attrs)
                        .setAudioFormat(format)
                        .setBufferSizeInBytes(bufferSize)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()
                }

                val buf = ByteArray(bufferSize / 2)
                recorder.startRecording()
                track.play()

                while (running.get()) {
                    val n = recorder.read(buf, 0, buf.size)
                    if (n > 0) {
                        track.write(buf, 0, n)
                    } else if (n < 0) {
                        break
                    }
                }
            } catch (_: SecurityException) {
                // Missing RECORD_AUDIO at runtime.
            } catch (_: Exception) {
                // Stop cleanly on any audio error.
            } finally {
                try {
                    track?.stop()
                } catch (_: Exception) {
                }
                try {
                    track?.release()
                } catch (_: Exception) {
                }
                try {
                    recorder?.stop()
                } catch (_: Exception) {
                }
                try {
                    recorder?.release()
                } catch (_: Exception) {
                }
                try {
                    audioManager.isSpeakerphoneOn = previousSpeaker
                    audioManager.mode = previousMode
                } catch (_: Exception) {
                }
                running.set(false)
            }
        }
    }

    fun stop() {
        running.set(false)
        worker?.join(500)
        worker = null
    }
}
