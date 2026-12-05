package com.example.game

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PoseOption {
  NORMAL,
  TONGUE_OUT,
  PEACE_SIGN,
}

sealed interface GameScreen {
  data object Home : GameScreen

  data object Camera : GameScreen

  data class Scanning(val durationMs: Long) : GameScreen

  data class ResultReveal(val percentage: Double, val isHigh: Boolean) : GameScreen

  data class Celebration(val percentage: Double, val isHigh: Boolean) : GameScreen
}

data class GameUiState(
  val screen: GameScreen = GameScreen.Home,
  val capturedBitmap: Bitmap? = null,
  val usingFallbackAvatar: Boolean = false,
  val selectedPose: PoseOption = PoseOption.NORMAL,
  val isMusicEnabled: Boolean = true,
  val scanProgress: Float = 0f,
  val scanMessageIndex: Int = 0,
  val liveTelemetryPct: Double = 0.0,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

  private val soundEngine = SoundEngine(application.applicationContext)

  private val _uiState = MutableStateFlow(GameUiState())
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  private var scanJob: Job? = null

  fun toggleMusic() {
    val next = !_uiState.value.isMusicEnabled
    _uiState.update { it.copy(isMusicEnabled = next) }
    soundEngine.setMusicEnabled(next)
    if (next) {
      soundEngine.ensureMusicStarted()
      soundEngine.playUiTap()
    }
  }

  fun startGame() {
    soundEngine.ensureMusicStarted()
    soundEngine.playUiTap()
    _uiState.update {
      it.copy(
        screen = GameScreen.Camera,
        capturedBitmap = null,
        usingFallbackAvatar = false,
        selectedPose = PoseOption.NORMAL,
      )
    }
  }

  fun onPhotoCaptured(bitmap: Bitmap) {
    soundEngine.playShutterClick()
    _uiState.update {
      it.copy(capturedBitmap = bitmap, usingFallbackAvatar = false)
    }
  }

  fun useFallbackAvatar() {
    soundEngine.playShutterClick()
    _uiState.update {
      it.copy(capturedBitmap = null, usingFallbackAvatar = true)
    }
  }

  fun retakePhoto() {
    soundEngine.playUiTap()
    _uiState.update {
      it.copy(capturedBitmap = null, usingFallbackAvatar = false, selectedPose = PoseOption.NORMAL)
    }
  }

  fun selectPose(pose: PoseOption) {
    soundEngine.playUiTap()
    _uiState.update { it.copy(selectedPose = pose) }
  }

  fun startAnalysis(forceBroCode: Boolean = false) {
    soundEngine.playUiTap()
    scanJob?.cancel()
    val durationMs = Random.nextLong(10_000L, 16_001L)
    _uiState.update {
      it.copy(
        screen = GameScreen.Scanning(durationMs = durationMs),
        selectedPose = if (forceBroCode) PoseOption.PEACE_SIGN else it.selectedPose,
        scanProgress = 0f,
        scanMessageIndex = 0,
        liveTelemetryPct = 0.0,
      )
    }

    scanJob =
      viewModelScope.launch {
        val tickMs = 50L
        var elapsed = 0L
        var lastPingBucket = -1
        var lastCountdownSecond = -1
        val targetTheaterPeak =
          if (_uiState.value.selectedPose == PoseOption.NORMAL) 94.2 else 47.8

        while (elapsed < durationMs) {
          delay(tickMs)
          elapsed += tickMs
          val progress = (elapsed.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
          val msgIndex = (progress * 6f).toInt().coerceIn(0, 5)
          val jitter = Random.nextDouble(-1.8, 2.4)
          val theaterPct =
            ((progress * targetTheaterPeak) + jitter).coerceIn(0.0, 99.9)

          _uiState.update {
            it.copy(
              scanProgress = progress,
              scanMessageIndex = msgIndex,
              liveTelemetryPct = theaterPct,
            )
          }

          val pingBucket = (elapsed / 950L).toInt()
          if (pingBucket != lastPingBucket && elapsed < durationMs - 3000L) {
            lastPingBucket = pingBucket
            soundEngine.playScanPing(progress)
          }

          val remainingMs = durationMs - elapsed
          if (remainingMs in 1L..3050L) {
            val sec = ((remainingMs + 999L) / 1000L).toInt()
            if (sec != lastCountdownSecond && sec in 1..3) {
              lastCountdownSecond = sec
              soundEngine.playCountdownBeep(isFinal = sec == 1)
            }
          }
        }

        val (finalPercentage, isHigh) = computeSecretBroCodeResult(_uiState.value.selectedPose)
        _uiState.update {
          it.copy(
            screen = GameScreen.ResultReveal(percentage = finalPercentage, isHigh = isHigh),
            scanProgress = 1f,
          )
        }
        if (isHigh) {
          soundEngine.playHighResultClip()
        } else {
          soundEngine.playSuspenseReveal()
        }
      }
  }

  fun goToCelebration() {
    val current = _uiState.value.screen
    if (current !is GameScreen.ResultReveal) return
    soundEngine.stopActiveClip()
    _uiState.update {
      it.copy(
        screen = GameScreen.Celebration(percentage = current.percentage, isHigh = current.isHigh)
      )
    }
    if (current.isHigh) {
      soundEngine.playVictoryFanfare()
    } else {
      soundEngine.playBeefcakeClip()
    }
  }

  fun navigateBack() {
    scanJob?.cancel()
    soundEngine.stopActiveClip()
    soundEngine.playUiTap()
    val current = _uiState.value.screen
    val nextScreen =
      when (current) {
        GameScreen.Home -> GameScreen.Home
        GameScreen.Camera -> GameScreen.Home
        is GameScreen.Scanning -> GameScreen.Camera
        is GameScreen.ResultReveal -> GameScreen.Home
        is GameScreen.Celebration -> GameScreen.Home
      }
    _uiState.update {
      it.copy(
        screen = nextScreen,
        capturedBitmap = if (nextScreen == GameScreen.Home) null else it.capturedBitmap,
        usingFallbackAvatar = if (nextScreen == GameScreen.Home) false else it.usingFallbackAvatar,
      )
    }
  }

  fun restartGame() {
    scanJob?.cancel()
    soundEngine.stopActiveClip()
    soundEngine.playUiTap()
    _uiState.update {
      it.copy(
        screen = GameScreen.Home,
        capturedBitmap = null,
        usingFallbackAvatar = false,
        selectedPose = PoseOption.NORMAL,
        scanProgress = 0f,
        scanMessageIndex = 0,
        liveTelemetryPct = 0.0,
      )
    }
  }

  private fun computeSecretBroCodeResult(pose: PoseOption): Pair<Double, Boolean> {
    return when (pose) {
      PoseOption.TONGUE_OUT,
      PoseOption.PEACE_SIGN -> {
        val raw = Random.nextInt(100, 376) / 100.0
        raw to false
      }
      PoseOption.NORMAL -> {
        val raw = Random.nextInt(8400, 9998) / 100.0
        raw to true
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    scanJob?.cancel()
    soundEngine.release()
  }
}
