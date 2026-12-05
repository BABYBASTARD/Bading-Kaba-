package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameScreen
import com.example.game.GameViewModel
import com.example.ui.components.VanityMirrorFrame
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.CelebrationScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ResultRevealScreen
import com.example.ui.screens.ScanningScreen
import com.example.ui.theme.BadingKabaTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      BadingKabaTheme {
        val viewModel: GameViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        val rainbowBoost =
          when (val s = uiState.screen) {
            is GameScreen.ResultReveal -> s.isHigh
            is GameScreen.Celebration -> true
            else -> false
          }

        VanityMirrorFrame(
          showBackButton = uiState.screen != GameScreen.Home,
          onBack = { viewModel.navigateBack() },
          isMusicEnabled = uiState.isMusicEnabled,
          onToggleMusic = { viewModel.toggleMusic() },
          rainbowAccentBoost = rainbowBoost,
        ) {
          AnimatedContent(
            targetState = uiState.screen,
            transitionSpec = {
              (fadeIn(tween(320)) + scaleIn(initialScale = 0.96f, animationSpec = tween(320)))
                .togetherWith(fadeOut(tween(220)))
            },
            label = "screen_transition",
          ) { screen ->
            when (screen) {
              GameScreen.Home -> {
                HomeScreen(onStartAnalyzing = { viewModel.startGame() })
              }

              GameScreen.Camera -> {
                CameraScreen(
                  capturedBitmap = uiState.capturedBitmap,
                  usingFallbackAvatar = uiState.usingFallbackAvatar,
                  selectedPose = uiState.selectedPose,
                  onPhotoCaptured = { bmp -> viewModel.onPhotoCaptured(bmp) },
                  onUseFallbackAvatar = { viewModel.useFallbackAvatar() },
                  onRetake = { viewModel.retakePhoto() },
                  onSelectPose = { pose -> viewModel.selectPose(pose) },
                  onContinue = { forceBroCode -> viewModel.startAnalysis(forceBroCode) },
                  onBack = { viewModel.navigateBack() },
                )
              }

              is GameScreen.Scanning -> {
                ScanningScreen(
                  capturedBitmap = uiState.capturedBitmap,
                  scanProgress = uiState.scanProgress,
                  scanMessageIndex = uiState.scanMessageIndex,
                  liveTelemetryPct = uiState.liveTelemetryPct,
                  onBack = { viewModel.navigateBack() },
                )
              }

              is GameScreen.ResultReveal -> {
                ResultRevealScreen(
                  percentage = screen.percentage,
                  isHigh = screen.isHigh,
                  onNext = { viewModel.goToCelebration() },
                  onRestart = { viewModel.restartGame() },
                )
              }

              is GameScreen.Celebration -> {
                CelebrationScreen(
                  percentage = screen.percentage,
                  isHigh = screen.isHigh,
                  onRestart = { viewModel.restartGame() },
                )
              }
            }
          }
        }
      }
    }
  }
}
