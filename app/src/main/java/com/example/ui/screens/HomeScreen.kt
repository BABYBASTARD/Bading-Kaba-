package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.theme.RainbowPalette
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetPurpleMid

@Composable
fun HomeScreen(onStartAnalyzing: () -> Unit) {
  val infinite = rememberInfiniteTransition(label = "home_anim")
  val pulseScale by
    infinite.animateFloat(
      initialValue = 0.97f,
      targetValue = 1.04f,
      animationSpec =
        infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "cta_pulse",
    )
  val ringRotation by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
      label = "reticle_spin",
    )

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceEvenly,
  ) {
    // Glowing Hollywood Marquee Title
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = stringResource(R.string.home_title),
        style =
          MaterialTheme.typography.displayLarge.copy(
            fontSize = 42.sp,
            shadow =
              Shadow(
                color = HotPink.copy(alpha = 0.85f),
                offset = Offset(0f, 0f),
                blurRadius = 28f,
              ),
          ),
        color = TextPrimary,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(50))
            .background(
              Brush.horizontalGradient(
                listOf(
                  HotPink.copy(alpha = 0.25f),
                  ElectricMagenta.copy(alpha = 0.35f),
                  NeonCyan.copy(alpha = 0.2f),
                )
              )
            )
            .border(
              width = 1.dp,
              brush = Brush.horizontalGradient(RainbowPalette),
              shape = RoundedCornerShape(50),
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
      ) {
        Text(
          text = stringResource(R.string.home_subtitle),
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
          color = BulbWarmAmber,
          textAlign = TextAlign.Center,
        )
      }
    }

    // Centerpiece AI Mirror Medallion
    Box(
      modifier = Modifier.size(168.dp),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = size.minDimension / 2f - 8.dp.toPx()
        drawCircle(
          brush =
            Brush.sweepGradient(
              colors = RainbowPalette,
              center = center,
            ),
          radius = radius,
          style = Stroke(width = 3.dp.toPx()),
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  HotPink.copy(alpha = 0.34f),
                  VelvetPurpleMid.copy(alpha = 0.65f),
                  Color.Transparent,
                )
            ),
          radius = radius * 0.94f,
        )
        // Rotating orbital dots
        val angleRad = Math.toRadians(ringRotation.toDouble())
        val dotX = center.x + (radius * kotlin.math.cos(angleRad)).toFloat()
        val dotY = center.y + (radius * kotlin.math.sin(angleRad)).toFloat()
        drawCircle(color = BulbWarmAmber, radius = 5.dp.toPx(), center = Offset(dotX, dotY))
        val oppX = center.x - (radius * kotlin.math.cos(angleRad)).toFloat()
        val oppY = center.y - (radius * kotlin.math.sin(angleRad)).toFloat()
        drawCircle(color = NeonCyan, radius = 4.dp.toPx(), center = Offset(oppX, oppY))
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
          imageVector = Icons.Rounded.FaceRetouchingNatural,
          contentDescription = null,
          tint = HotPinkGlow,
          modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(6.dp))
        RowSparkleBadge()
      }
    }

    // Primary CTA Button + Subtext
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      val interactionSource = remember { MutableInteractionSource() }
      Box(
        modifier =
          Modifier.scale(pulseScale)
            .fillMaxWidth()
            .height(64.dp)
            .shadow(
              elevation = 18.dp,
              shape = RoundedCornerShape(32.dp),
              ambientColor = HotPink,
              spotColor = HotPink,
            )
            .clip(RoundedCornerShape(32.dp))
            .background(
              Brush.horizontalGradient(
                listOf(HotPink, ElectricMagenta, Color(0xFFFF5E84))
              )
            )
            .border(
              width = 2.dp,
              brush = Brush.horizontalGradient(RainbowPalette),
              shape = RoundedCornerShape(32.dp),
            )
            .clickable(
              interactionSource = interactionSource,
              indication = ripple(color = Color.White),
              onClick = onStartAnalyzing,
            )
            .testTag("start_analyzing_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.home_cta),
          style =
            MaterialTheme.typography.headlineMedium.copy(
              fontSize = 20.sp,
              letterSpacing = 1.6.sp,
              shadow = Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 2f), 6f),
            ),
          color = TextPrimary,
          fontWeight = FontWeight.ExtraBold,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = stringResource(R.string.home_sub_cta),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun RowSparkleBadge() {
  Box(
    modifier =
      Modifier.clip(CircleShape)
        .background(Color.Black.copy(alpha = 0.45f))
        .padding(horizontal = 10.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    androidx.compose.foundation.layout.Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.AutoAwesome,
        contentDescription = null,
        tint = BulbWarmAmber,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = "AI SCANNER",
        style = MaterialTheme.typography.labelSmall,
        color = BulbWarmAmber,
      )
    }
  }
}
