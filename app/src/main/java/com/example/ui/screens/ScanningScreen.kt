package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BulbWarmAmber
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.HotPink
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RainbowPalette
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetPurpleMid
import java.util.Locale

@Composable
fun ScanningScreen(
  capturedBitmap: Bitmap?,
  scanProgress: Float,
  scanMessageIndex: Int,
  liveTelemetryPct: Double,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  val scanMessages =
    listOf(
      stringResource(R.string.scan_msg_1),
      stringResource(R.string.scan_msg_2),
      stringResource(R.string.scan_msg_3),
      stringResource(R.string.scan_msg_4),
      stringResource(R.string.scan_msg_5),
      stringResource(R.string.scan_msg_6),
    )

  val infinite = rememberInfiniteTransition(label = "ai_scan_anim")
  val beamSweep by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "beam_y",
    )
  val pulseAlpha by
    infinite.animateFloat(
      initialValue = 0.35f,
      targetValue = 0.95f,
      animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse),
      label = "reticle_pulse",
    )

  Column(
    modifier = Modifier.fillMaxSize().padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Top AI telemetry status badges
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      TelemetryBadge(
        label = "SYMMETRY",
        value = "${(78 + (scanProgress * 21)).toInt()}%",
        accent = NeonCyan,
      )
      TelemetryBadge(
        label = "FAB-INDEX",
        value = String.format(Locale.US, "%.1f%%", liveTelemetryPct),
        accent = HotPinkGlow,
      )
      TelemetryBadge(
        label = "PROFILES",
        value = "${(scanProgress * 720).toInt()}M",
        accent = NeonGreen,
      )
    }

    // Center Selfie + Neon Laser Facial Grid Overlay
    Box(
      modifier =
        Modifier.fillMaxWidth(0.84f)
          .aspectRatio(3f / 4f)
          .clip(RoundedCornerShape(22.dp))
          .border(
            width = 2.dp,
            brush = Brush.linearGradient(listOf(NeonCyan, HotPink, ElectricMagenta, NeonGreen)),
            shape = RoundedCornerShape(22.dp),
          )
          .background(Color.Black),
      contentAlignment = Alignment.Center,
    ) {
      if (capturedBitmap != null) {
        Image(
          bitmap = capturedBitmap.asImageBitmap(),
          contentDescription = "Selfie being scanned",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        GlamMirrorAvatarPlaceholder()
      }

      // Dramatic sci-fi scanning graphics Canvas
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Dark cyberpunk tint
        drawRect(Color(0x33080214))

        // Digital grid lines
        val cols = 8
        val rows = 10
        for (c in 1 until cols) {
          val x = w * (c.toFloat() / cols)
          drawLine(
            color = NeonCyan.copy(alpha = 0.16f),
            start = Offset(x, 0f),
            end = Offset(x, h),
            strokeWidth = 1.dp.toPx(),
          )
        }
        for (r in 1 until rows) {
          val y = h * (r.toFloat() / rows)
          drawLine(
            color = NeonCyan.copy(alpha = 0.16f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.dp.toPx(),
          )
        }

        // Facial structure & symmetry outline oval
        val ovalLeft = w * 0.2f
        val ovalTop = h * 0.16f
        val ovalW = w * 0.6f
        val ovalH = h * 0.66f
        drawOval(
          color = HotPink.copy(alpha = pulseAlpha),
          topLeft = Offset(ovalLeft, ovalTop),
          size = Size(ovalW, ovalH),
          style =
            Stroke(
              width = 2.2.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), beamSweep * 60f),
            ),
        )

        // Vertical symmetry axis
        drawLine(
          color = NeonGreen.copy(alpha = 0.6f * pulseAlpha),
          start = Offset(w * 0.5f, ovalTop - 16.dp.toPx()),
          end = Offset(w * 0.5f, ovalTop + ovalH + 16.dp.toPx()),
          strokeWidth = 1.3.dp.toPx(),
        )

        // Eye positioning target rings
        val eyeY = h * 0.42f
        drawCircle(
          color = NeonCyan.copy(alpha = pulseAlpha),
          radius = 16.dp.toPx(),
          center = Offset(w * 0.37f, eyeY),
          style = Stroke(width = 1.8.dp.toPx()),
        )
        drawCircle(
          color = NeonCyan.copy(alpha = pulseAlpha),
          radius = 16.dp.toPx(),
          center = Offset(w * 0.63f, eyeY),
          style = Stroke(width = 1.8.dp.toPx()),
        )
        drawLine(
          color = NeonCyan.copy(alpha = 0.55f),
          start = Offset(w * 0.37f, eyeY),
          end = Offset(w * 0.63f, eyeY),
          strokeWidth = 1.2.dp.toPx(),
        )

        // Lip contour & jawline neon spline
        val lipY = h * 0.63f
        val lipPath =
          Path().apply {
            moveTo(w * 0.40f, lipY)
            quadraticTo(w * 0.50f, lipY - 10.dp.toPx(), w * 0.60f, lipY)
            quadraticTo(w * 0.50f, lipY + 14.dp.toPx(), w * 0.40f, lipY)
          }
        drawPath(
          path = lipPath,
          color = HotPinkGlow.copy(alpha = pulseAlpha),
          style = Stroke(width = 1.8.dp.toPx()),
        )

        val jawPath =
          Path().apply {
            moveTo(w * 0.24f, h * 0.54f)
            lineTo(w * 0.32f, h * 0.72f)
            lineTo(w * 0.50f, h * 0.81f)
            lineTo(w * 0.68f, h * 0.72f)
            lineTo(w * 0.76f, h * 0.54f)
          }
        drawPath(
          path = jawPath,
          color = BulbWarmAmber.copy(alpha = 0.75f * pulseAlpha),
          style = Stroke(width = 2.dp.toPx()),
        )

        // Moving horizontal neon laser scanning beam
        val beamY = h * beamSweep
        drawRect(
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.Transparent,
                  NeonCyan.copy(alpha = 0.35f),
                  HotPink.copy(alpha = 0.7f),
                  Color.White,
                  HotPink.copy(alpha = 0.7f),
                  NeonCyan.copy(alpha = 0.35f),
                  Color.Transparent,
                ),
              startY = beamY - 24.dp.toPx(),
              endY = beamY + 24.dp.toPx(),
            ),
          topLeft = Offset(0f, beamY - 24.dp.toPx()),
          size = Size(w, 48.dp.toPx()),
        )
      }
    }

    // Rotating message + Progress Bar + Percentage Counter
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      AnimatedContent(
        targetState = scanMessages[scanMessageIndex.coerceIn(scanMessages.indices)],
        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
        label = "scan_msg_transition",
      ) { message ->
        Text(
          text = message,
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
          color = BulbWarmAmber,
          textAlign = TextAlign.Center,
          maxLines = 2,
          modifier = Modifier.height(42.dp),
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "NEURAL SCAN PROGRESS",
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
        Text(
          text = "${(scanProgress * 100).toInt()}%",
          style = MaterialTheme.typography.labelLarge,
          color = NeonCyan,
          fontWeight = FontWeight.ExtraBold,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Glowing Rainbow Progress Bar
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(50))
            .background(VelvetPurpleMid)
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth(scanProgress.coerceIn(0.02f, 1f))
              .height(14.dp)
              .clip(RoundedCornerShape(50))
              .background(Brush.horizontalGradient(RainbowPalette))
        )
      }
    }
  }
}

@Composable
private fun TelemetryBadge(label: String, value: String, accent: Color) {
  Column(
    modifier =
      Modifier.clip(RoundedCornerShape(10.dp))
        .background(VelvetPurpleMid.copy(alpha = 0.65f))
        .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
        .padding(horizontal = 8.dp, vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
      color = TextSecondary,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
      color = accent,
    )
  }
}
