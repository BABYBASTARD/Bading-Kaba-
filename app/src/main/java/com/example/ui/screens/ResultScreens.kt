package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ResultRevealScreen(
  percentage: Double,
  isHigh: Boolean,
  onNext: () -> Unit,
  onRestart: () -> Unit,
) {
  BackHandler { onRestart() }

  if (isHigh) {
    HighPercentageReveal(percentage = percentage, onNext = onNext)
  } else {
    LowPercentageReveal(percentage = percentage, onNext = onNext)
  }
}

@Composable
fun CelebrationScreen(
  percentage: Double,
  isHigh: Boolean,
  onRestart: () -> Unit,
) {
  BackHandler { onRestart() }

  if (isHigh) {
    HighCelebration(percentage = percentage, onRestart = onRestart)
  } else {
    LowCelebration(percentage = percentage, onRestart = onRestart)
  }
}

@Composable
private fun HighPercentageReveal(percentage: Double, onNext: () -> Unit) {
  val burstProgress = remember { Animatable(0f) }
  val scorePop = remember { Animatable(0.4f) }

  LaunchedEffect(Unit) {
    burstProgress.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
  }
  LaunchedEffect(Unit) {
    scorePop.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 240f))
  }

  val infinite = rememberInfiniteTransition(label = "high_reveal_anim")
  val glowPulse by
    infinite.animateFloat(
      initialValue = 0.96f,
      targetValue = 1.05f,
      animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
      label = "high_score_pulse",
    )

  Box(modifier = Modifier.fillMaxSize()) {
    // Dramatic Rainbow Explosion Canvas
    RainbowExplosionCanvas(progress = burstProgress.value, modifier = Modifier.fillMaxSize())

    Column(
      modifier =
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceEvenly,
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = stringResource(R.string.result_high_title),
          style =
            MaterialTheme.typography.displayMedium.copy(
              fontSize = 27.sp,
              shadow = Shadow(HotPink, Offset.Zero, 26f),
            ),
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.result_high_sub1),
          style = MaterialTheme.typography.headlineMedium.copy(fontSize = 19.sp),
          color = BulbWarmAmber,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.result_high_sub2),
          style = MaterialTheme.typography.bodyLarge,
          color = TextSecondary,
          textAlign = TextAlign.Center,
        )
      }

      // Huge Glowing Percentage
      Box(
        modifier =
          Modifier.scale(scorePop.value * glowPulse)
            .clip(RoundedCornerShape(28.dp))
            .background(
              Brush.radialGradient(
                listOf(HotPink.copy(alpha = 0.42f), VelvetPurpleMid.copy(alpha = 0.85f))
              )
            )
            .border(3.dp, Brush.linearGradient(RainbowPalette), RoundedCornerShape(28.dp))
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = String.format(Locale.US, "%.2f%%", percentage),
          style =
            MaterialTheme.typography.displayLarge.copy(
              fontSize = 54.sp,
              shadow = Shadow(HotPinkGlow, Offset.Zero, 34f),
            ),
          color = TextPrimary,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("result_percentage_text"),
        )
      }

      Button(
        onClick = onNext,
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(58.dp)
            .testTag("result_next_button"),
        shape = RoundedCornerShape(29.dp),
        colors = ButtonDefaults.buttonColors(containerColor = HotPink),
      ) {
        Text(
          text = stringResource(R.string.action_next),
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
          fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          tint = TextPrimary,
        )
      }
    }
  }
}

@Composable
private fun HighCelebration(percentage: Double, onRestart: () -> Unit) {
  val infinite = rememberInfiniteTransition(label = "high_celeb_anim")
  val rainbowSpin by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(7500, easing = LinearEasing), RepeatMode.Restart),
      label = "disco_spin",
    )
  val bounce by
    infinite.animateFloat(
      initialValue = 0.94f,
      targetValue = 1.07f,
      animationSpec = infiniteRepeatable(tween(780), RepeatMode.Reverse),
      label = "badge_bounce",
    )

  Box(modifier = Modifier.fillMaxSize()) {
    ConfettiCanvas(modifier = Modifier.fillMaxSize())

    Column(
      modifier =
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceEvenly,
    ) {
      Text(
        text = stringResource(R.string.result_high_celebration),
        style =
          MaterialTheme.typography.displayMedium.copy(
            fontSize = 26.sp,
            lineHeight = 32.sp,
            shadow = Shadow(ElectricMagenta, Offset.Zero, 26f),
          ),
        color = TextPrimary,
        textAlign = TextAlign.Center,
      )

      // Funny celebratory rainbow disco badge
      Box(
        modifier = Modifier.size(180.dp).scale(bounce),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val radius = size.minDimension * 0.44f
          rotate(rainbowSpin) {
            drawCircle(
              brush = Brush.sweepGradient(RainbowPalette),
              radius = radius,
              style = Stroke(width = 8.dp.toPx()),
            )
            for (i in 0 until 8) {
              val angle = (i * 45.0) * PI / 180.0
              val sx = center.x + (radius * 1.15f * cos(angle)).toFloat()
              val sy = center.y + (radius * 1.15f * sin(angle)).toFloat()
              drawCircle(
                color = RainbowPalette[i % RainbowPalette.size],
                radius = 6.dp.toPx(),
                center = Offset(sx, sy),
              )
            }
          }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(text = "👑🦄✨", fontSize = 36.sp)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = String.format(Locale.US, "%.2f%%", percentage),
            style = MaterialTheme.typography.headlineMedium,
            color = BulbWarmAmber,
          )
          Text(text = "💅💖🌈", fontSize = 24.sp)
        }
      }

      Text(
        text = stringResource(R.string.result_high_celebration_sub),
        style = MaterialTheme.typography.titleMedium,
        color = HotPinkGlow,
        textAlign = TextAlign.Center,
      )

      RestartButton(onClick = onRestart)
    }
  }
}

@Composable
private fun LowPercentageReveal(percentage: Double, onNext: () -> Unit) {
  val suspenseReveal = remember { Animatable(0f) }
  LaunchedEffect(Unit) { suspenseReveal.animateTo(1f, tween(950, easing = FastOutSlowInEasing)) }

  val infinite = rememberInfiniteTransition(label = "low_reveal_anim")
  val radarPulse by
    infinite.animateFloat(
      initialValue = 0.25f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
      label = "radar_pulse",
    )

  Box(modifier = Modifier.fillMaxSize()) {
    // Dramatic suspense radar canvas
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        color = NeonGreen.copy(alpha = (1f - radarPulse) * 0.32f),
        radius = size.maxDimension * 0.45f * radarPulse,
        center = center,
        style = Stroke(width = 3.dp.toPx()),
      )
      drawCircle(
        color = NeonCyan.copy(alpha = (1f - radarPulse) * 0.22f),
        radius = size.maxDimension * 0.30f * radarPulse,
        center = center,
        style = Stroke(width = 2.dp.toPx()),
      )
    }

    Column(
      modifier =
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceEvenly,
    ) {
      Text(
        text = stringResource(R.string.result_low_title),
        style =
          MaterialTheme.typography.headlineMedium.copy(
            letterSpacing = 1.4.sp,
            shadow = Shadow(NeonGreen.copy(alpha = 0.7f), Offset.Zero, 18f),
          ),
        color = TextPrimary,
        textAlign = TextAlign.Center,
      )

      // Huge Green Glowing Numbers
      Box(
        modifier =
          Modifier.scale(0.85f + 0.15f * suspenseReveal.value)
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xCC031C12))
            .border(3.dp, NeonGreen, RoundedCornerShape(28.dp))
            .padding(horizontal = 26.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = String.format(Locale.US, "%.2f%%", percentage),
          style =
            MaterialTheme.typography.displayLarge.copy(
              fontSize = 56.sp,
              shadow = Shadow(NeonGreen, Offset.Zero, 32f),
            ),
          color = NeonGreen,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("result_percentage_text"),
        )
      }

      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(16.dp))
            .background(NeonGreen.copy(alpha = 0.15f))
            .border(1.5.dp, NeonGreen.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
      ) {
        Text(
          text = stringResource(R.string.result_low_sub),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
          color = NeonGreen,
          textAlign = TextAlign.Center,
        )
      }

      Button(
        onClick = onNext,
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(58.dp)
            .testTag("result_next_button"),
        shape = RoundedCornerShape(29.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
      ) {
        Text(
          text = stringResource(R.string.action_next),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.Black,
          fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          tint = Color.Black,
        )
      }
    }
  }
}

@Composable
private fun LowCelebration(percentage: Double, onRestart: () -> Unit) {
  val infinite = rememberInfiniteTransition(label = "low_celeb_anim")
  val flexPhase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "bicep_flex",
    )

  Box(modifier = Modifier.fillMaxSize()) {
    ConfettiCanvas(modifier = Modifier.fillMaxSize())

    Column(
      modifier =
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceEvenly,
    ) {
      // Rainbow accent banner
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(RainbowPalette))
      )

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = stringResource(R.string.result_low_celebration),
          style =
            MaterialTheme.typography.displayMedium.copy(
              fontSize = 25.sp,
              lineHeight = 30.sp,
              shadow = Shadow(NeonGreen, Offset.Zero, 22f),
            ),
          color = NeonGreen,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.result_low_celebration_sub),
          style = MaterialTheme.typography.titleMedium,
          color = BulbWarmAmber,
          textAlign = TextAlign.Center,
        )
      }

      // Animated Muscular Cartoon Arms + Sunglasses Emoji + Rainbow Arc
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        MuscularArmCanvas(
          mirrored = false,
          flex = flexPhase,
          modifier = Modifier.size(86.dp),
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "😎",
            fontSize = 54.sp,
            modifier = Modifier.scale(0.95f + 0.12f * flexPhase),
          )
          Text(
            text = String.format(Locale.US, "%.2f%%", percentage),
            style = MaterialTheme.typography.labelLarge,
            color = NeonGreen,
          )
        }

        MuscularArmCanvas(
          mirrored = true,
          flex = flexPhase,
          modifier = Modifier.size(86.dp),
        )
      }

      // Bottom rainbow flourish
      Box(
        modifier =
          Modifier.fillMaxWidth(0.75f)
            .height(4.dp)
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(RainbowPalette))
      )

      RestartButton(onClick = onRestart)
    }
  }
}

@Composable
private fun MuscularArmCanvas(
  mirrored: Boolean,
  flex: Float,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val dir = if (mirrored) -1f else 1f
    val cx = if (mirrored) w * 0.8f else w * 0.2f
    val flexLift = flex * 8.dp.toPx()

    // Upper arm + bulging cartoon bicep
    val armPath =
      Path().apply {
        moveTo(cx, h * 0.72f)
        lineTo(cx + dir * w * 0.34f, h * 0.72f)
        quadraticTo(
          cx + dir * w * 0.42f,
          h * 0.46f - flexLift,
          cx + dir * w * 0.24f,
          h * 0.42f - flexLift,
        )
        lineTo(cx + dir * w * 0.56f, h * 0.28f - flexLift)
        lineTo(cx + dir * w * 0.44f, h * 0.16f - flexLift)
        lineTo(cx + dir * w * 0.12f, h * 0.46f)
        close()
      }

    // Cartoon golden tan fill + bold dark outline
    drawPath(
      path = armPath,
      brush = Brush.verticalGradient(listOf(Color(0xFFFFCA80), Color(0xFFE89B4C))),
    )
    drawPath(
      path = armPath,
      color = Color(0xFF2B1200),
      style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
    )

    // Cartoon flexing fist
    val fistCenter = Offset(cx + dir * w * 0.50f, h * 0.20f - flexLift)
    drawCircle(color = Color(0xFFFFCA80), radius = 12.dp.toPx(), center = fistCenter)
    drawCircle(
      color = Color(0xFF2B1200),
      radius = 12.dp.toPx(),
      center = fistCenter,
      style = Stroke(width = 2.5.dp.toPx()),
    )

    // Popping bicep power sparks
    drawLine(
      color = BulbWarmAmber,
      start = Offset(cx + dir * w * 0.25f, h * 0.32f - flexLift),
      end = Offset(cx + dir * w * 0.25f, h * 0.22f - flexLift),
      strokeWidth = 2.2.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
}

@Composable
private fun RainbowExplosionCanvas(progress: Float, modifier: Modifier = Modifier) {
  val rays = remember {
    List(28) { idx ->
      val angle = (idx / 28f) * 2f * PI.toFloat()
      val speed = 0.55f + (idx % 5) * 0.14f
      val color = RainbowPalette[idx % RainbowPalette.size]
      Triple(angle, speed, color)
    }
  }

  Canvas(modifier = modifier) {
    val maxR = size.maxDimension * 0.65f
    // Expanding shockwave rings
    for (ring in 0..2) {
      val localP = ((progress - ring * 0.12f) / 0.88f).coerceIn(0f, 1f)
      if (localP > 0f) {
        drawCircle(
          color = RainbowPalette[ring * 2].copy(alpha = (1f - localP) * 0.55f),
          radius = maxR * localP,
          center = center,
          style = Stroke(width = (10f * (1f - localP) + 2f).dp.toPx()),
        )
      }
    }

    // Exploding rainbow particles
    for ((angle, speed, color) in rays) {
      val dist = maxR * progress * speed
      val px = center.x + cos(angle) * dist
      val py = center.y + sin(angle) * dist
      val alpha = (1f - progress * 0.75f).coerceIn(0f, 1f)
      drawCircle(
        color = color.copy(alpha = alpha),
        radius = (9f - progress * 4f).coerceAtLeast(3f).dp.toPx(),
        center = Offset(px, py),
      )
    }
  }
}

private data class ConfettiPiece(
  val xFrac: Float,
  val yOffset: Float,
  val speed: Float,
  val sizeDp: Float,
  val color: Color,
  val drift: Float,
)

@Composable
private fun ConfettiCanvas(modifier: Modifier = Modifier) {
  val pieces = remember {
    List(46) {
      ConfettiPiece(
        xFrac = Random.nextFloat(),
        yOffset = Random.nextFloat(),
        speed = 0.45f + Random.nextFloat() * 0.75f,
        sizeDp = 5f + Random.nextFloat() * 6f,
        color = RainbowPalette[Random.nextInt(RainbowPalette.size)],
        drift = (Random.nextFloat() - 0.5f) * 32f,
      )
    }
  }
  val infinite = rememberInfiniteTransition(label = "confetti_fall")
  val time by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
      label = "confetti_t",
    )

  Canvas(modifier = modifier) {
    for (p in pieces) {
      val yFrac = (p.yOffset + time * p.speed) % 1f
      val x = size.width * p.xFrac + sin(time * 2f * PI.toFloat() + p.yOffset * 10f) * p.drift
      val y = size.height * yFrac
      val sz = p.sizeDp.dp.toPx()
      drawRect(
        color = p.color.copy(alpha = 0.88f),
        topLeft = Offset(x, y),
        size = Size(sz, sz * 0.6f),
      )
    }
  }
}

@Composable
private fun RestartButton(onClick: () -> Unit) {
  Button(
    onClick = onClick,
    modifier =
      Modifier.fillMaxWidth()
        .padding(horizontal = 16.dp)
        .height(56.dp)
        .testTag("restart_button"),
    shape = RoundedCornerShape(28.dp),
    colors = ButtonDefaults.buttonColors(containerColor = HotPink),
  ) {
    Icon(
      imageVector = Icons.Rounded.Refresh,
      contentDescription = null,
      tint = TextPrimary,
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = stringResource(R.string.action_restart),
      style = MaterialTheme.typography.headlineMedium.copy(fontSize = 19.sp),
      color = TextPrimary,
      fontWeight = FontWeight.ExtraBold,
    )
  }
}
