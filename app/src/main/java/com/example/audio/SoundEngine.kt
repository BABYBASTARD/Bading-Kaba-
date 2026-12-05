package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import androidx.annotation.RawRes
import com.example.R
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Handles bundled MP3 playback (boom_bakla_niruu, southpark_cartman_beefcake),
 * synthesized party/sci-fi SFX, and an optional muted-toggleable glam synth music loop.
 */
class SoundEngine(private val context: Context) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private var activeClipPlayer: MediaPlayer? = null
  private var bgmJob: Job? = null
  private var bgmTrack: AudioTrack? = null

  @Volatile private var musicEnabled: Boolean = true
  @Volatile private var hasStartedMusic: Boolean = false

  fun setMusicEnabled(enabled: Boolean) {
    musicEnabled = enabled
    if (!enabled) {
      stopBgm()
    } else if (hasStartedMusic) {
      startBgmIfNeeded()
    }
  }

  fun ensureMusicStarted() {
    hasStartedMusic = true
    if (musicEnabled) {
      startBgmIfNeeded()
    }
  }

  private fun startBgmIfNeeded() {
    if (bgmJob?.isActive == true || !musicEnabled) return
    bgmJob =
      scope.launch {
        val sampleRate = 22050
        // 4-bar upbeat synth arpeggio loop (~3.2 seconds)
        val durationSec = 3.2
        val totalSamples = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(totalSamples)
        // Glam pop chord progression frequencies (C5, G4, A4, F4 arpeggio notes)
        val notes =
          doubleArrayOf(
            261.63,
            329.63,
            392.00,
            523.25,
            196.00,
            246.94,
            293.66,
            392.00,
            220.00,
            261.63,
            329.63,
            440.00,
            174.61,
            220.00,
            261.63,
            349.23,
          )
        val samplesPerStep = totalSamples / notes.size
        for (i in 0 until totalSamples) {
          val stepIndex = (i / samplesPerStep).coerceAtMost(notes.lastIndex)
          val localIdx = i % samplesPerStep
          val localT = localIdx.toDouble() / sampleRate
          val stepDuration = samplesPerStep.toDouble() / sampleRate
          val env = exp(-localT * 6.5) * (1.0 - exp(-localT * 120.0))
          val freq = notes[stepIndex]
          val t = i.toDouble() / sampleRate
          val bassFreq = freq * 0.5
          val lead = sin(2.0 * PI * freq * t) * 0.65 + sin(4.0 * PI * freq * t) * 0.2
          val bass = sin(2.0 * PI * bassFreq * t) * 0.35
          val sample = ((lead * env + bass * 0.45) * 0.14 * Short.MAX_VALUE).toInt()
          buffer[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        val minBuf =
          AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
          )
        val track =
          try {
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
                  .setSampleRate(sampleRate)
                  .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                  .build()
              )
              .setBufferSizeInBytes(maxOf(minBuf, totalSamples * 2))
              .setTransferMode(AudioTrack.MODE_STATIC)
              .build()
          } catch (_: Throwable) {
            null
          } ?: return@launch

        bgmTrack = track
        try {
          track.write(buffer, 0, buffer.size)
          track.setLoopPoints(0, totalSamples, -1)
          track.setVolume(0.32f)
          track.play()
          while (isActive && musicEnabled) {
            kotlinx.coroutines.delay(150L)
          }
        } catch (_: Throwable) {
          // Ignore audio device errors in headless/test environments
        } finally {
          try {
            track.stop()
            track.release()
          } catch (_: Throwable) {}
          if (bgmTrack === track) bgmTrack = null
        }
      }
  }

  private fun stopBgm() {
    bgmJob?.cancel()
    bgmJob = null
    try {
      bgmTrack?.pause()
      bgmTrack?.flush()
      bgmTrack?.release()
    } catch (_: Throwable) {}
    bgmTrack = null
  }

  fun playHighResultClip() {
    playBundledMp3(R.raw.boom_bakla_niruu)
  }

  fun playBeefcakeClip() {
    playBundledMp3(R.raw.southpark_cartman_beefcake)
  }

  fun stopActiveClip() {
    try {
      activeClipPlayer?.stop()
      activeClipPlayer?.release()
    } catch (_: Throwable) {}
    activeClipPlayer = null
    bgmTrack?.let {
      try {
        it.setVolume(0.32f)
      } catch (_: Throwable) {}
    }
  }

  private fun playBundledMp3(@RawRes resId: Int) {
    stopActiveClip()
    try {
      bgmTrack?.setVolume(0.08f)
    } catch (_: Throwable) {}

    try {
      val player = MediaPlayer.create(context.applicationContext, resId) ?: return
      activeClipPlayer = player
      player.setOnCompletionListener { mp ->
        try {
          mp.release()
        } catch (_: Throwable) {}
        if (activeClipPlayer === mp) activeClipPlayer = null
        try {
          bgmTrack?.setVolume(0.32f)
        } catch (_: Throwable) {}
      }
      player.setOnErrorListener { mp, _, _ ->
        try {
          mp.release()
        } catch (_: Throwable) {}
        if (activeClipPlayer === mp) activeClipPlayer = null
        true
      }
      player.start()
    } catch (_: Throwable) {
      // Safe fallback if MediaPlayer cannot initialize on device
    }
  }

  fun playShutterClick() {
    playSynthesizedTone(durationMs = 95, startFreq = 1400.0, endFreq = 320.0, volume = 0.55f)
  }

  fun playUiTap() {
    playSynthesizedTone(durationMs = 55, startFreq = 680.0, endFreq = 980.0, volume = 0.25f)
  }

  fun playScanPing(progress: Float) {
    val freq = 520.0 + (progress * 680.0)
    playSynthesizedTone(durationMs = 110, startFreq = freq, endFreq = freq * 1.18, volume = 0.22f)
  }

  fun playCountdownBeep(isFinal: Boolean) {
    if (isFinal) {
      playSynthesizedTone(durationMs = 240, startFreq = 1046.5, endFreq = 1318.5, volume = 0.48f)
    } else {
      playSynthesizedTone(durationMs = 120, startFreq = 784.0, endFreq = 784.0, volume = 0.35f)
    }
  }

  fun playSuspenseReveal() {
    scope.launch {
      playSynthesizedToneBlocking(durationMs = 280, startFreq = 196.0, endFreq = 130.81, volume = 0.45f)
      playSynthesizedToneBlocking(durationMs = 340, startFreq = 392.0, endFreq = 587.33, volume = 0.42f)
    }
  }

  fun playVictoryFanfare() {
    scope.launch {
      val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
      for ((idx, f) in notes.withIndex()) {
        val dur = if (idx == notes.lastIndex) 360 else 115
        playSynthesizedToneBlocking(durationMs = dur, startFreq = f, endFreq = f * 1.02, volume = 0.42f)
      }
    }
  }

  private fun playSynthesizedTone(
    durationMs: Int,
    startFreq: Double,
    endFreq: Double,
    volume: Float,
  ) {
    scope.launch { playSynthesizedToneBlocking(durationMs, startFreq, endFreq, volume) }
  }

  private fun playSynthesizedToneBlocking(
    durationMs: Int,
    startFreq: Double,
    endFreq: Double,
    volume: Float,
  ) {
    val sampleRate = 22050
    val numSamples = ((sampleRate * durationMs) / 1000).coerceAtLeast(1)
    val pcm = ShortArray(numSamples)
    var phase = 0.0
    for (i in 0 until numSamples) {
      val frac = i.toDouble() / numSamples
      val freq = startFreq + (endFreq - startFreq) * frac
      phase += 2.0 * PI * freq / sampleRate
      val env = (1.0 - frac) * (1.0 - exp(-frac * 25.0))
      val value = (sin(phase) * env * volume * Short.MAX_VALUE).toInt()
      pcm[i] = value.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }

    var track: AudioTrack? = null
    try {
      val minBuf =
        AudioTrack.getMinBufferSize(
          sampleRate,
          AudioFormat.CHANNEL_OUT_MONO,
          AudioFormat.ENCODING_PCM_16BIT,
        )
      track =
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(maxOf(minBuf, numSamples * 2))
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()
      track.write(pcm, 0, pcm.size)
      track.play()
      Thread.sleep(durationMs.toLong() + 25L)
    } catch (_: Throwable) {
      // Safe fallback
    } finally {
      try {
        track?.stop()
        track?.release()
      } catch (_: Throwable) {}
    }
  }

  fun release() {
    stopActiveClip()
    stopBgm()
    scope.cancel()
  }
}
