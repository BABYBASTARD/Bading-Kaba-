package com.example.ui.components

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BulbRimMetal
import com.example.ui.theme.BulbWarmAmber
import com.example.ui.theme.BulbWarmCore
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.HotPink
import com.example.ui.theme.ObsidianMirror
import com.example.ui.theme.RainbowPalette
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetPurpleDeep
import com.example.ui.theme.VelvetPurpleMid
import kotlin.math.PI
import kotlin.math.sin

/**
 * Full-screen Hollywood makeup vanity mirror shell with vertical flickering LED bulbs
 * on the left and right edges, dark reflective glass interior, persistent controls, and
 * developer/parody footer.
 */
@Composable
fun VanityMirrorFrame(
  showBackButton: Boolean,
  onBack: () -> Unit,
  isMusicEnabled: Boolean,
  onToggleMusic: () -> Unit,
  rainbowAccentBoost: Boolean = false,
  content: @Composable BoxScope.() -> Unit,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "vanity_mirror_anim")
  val flickerPhase by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
      label = "bulb_flicker_phase",
    )
  val shimmerShift by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "mirror_shimmer",
    )

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF0A0312), VelvetPurpleDeep, Color(0xFF080210), ObsidianMirror)
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    // Dark reflective mirror glass & diagonal specular highlights
    Canvas(modifier = Modifier.fillMaxSize()) {
      // Subtle radial mirror depth
      drawRect(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                VelvetPurpleMid.copy(alpha = if (rainbowAccentBoost) 0.45f else 0.28f),
                ObsidianMirror.copy(alpha = 0.92f),
              ),
            center = Offset(size.width * 0.5f, size.height * 0.42f),
            radius = size.maxDimension * 0.72f,
          )
      )

      // Diagonal mirror glass reflection streaks
      val streakOffset = (shimmerShift - 0.5f) * size.width * 0.12f
      val streakPath1 =
        Path().apply {
          moveTo(size.width * 0.14f + streakOffset, 0f)
          lineTo(size.width * 0.28f + streakOffset, 0f)
          lineTo(size.width * 0.08f + streakOffset, size.height)
          lineTo(-size.width * 0.06f + streakOffset, size.height)
          close()
        }
      drawPath(
        path = streakPath1,
        brush =
          Brush.verticalGradient(
            listOf(
              Color.White.copy(alpha = 0.045f),
              Color.White.copy(alpha = 0.015f),
              Color.Transparent,
            )
          ),
      )

      val streakPath2 =
        Path().apply {
          moveTo(size.width * 0.72f - streakOffset, 0f)
          lineTo(size.width * 0.78f - streakOffset, 0f)
          lineTo(size.width * 0.52f - streakOffset, size.height)
          lineTo(size.width * 0.46f - streakOffset, size.height)
          close()
        }
      drawPath(
        path = streakPath2,
        brush =
          Brush.verticalGradient(
            listOf(
              HotPink.copy(alpha = 0.05f),
              ElectricMagenta.copy(alpha = 0.02f),
              Color.Transparent,
            )
          ),
      )
    }

    // Center mirror panel bounded by vertical Hollywood LED bulb columns
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val bulbStripWidth = if (maxWidth > 520.dp) 44.dp else 32.dp
      val bulbCount = if (maxHeight > 700.dp) 10 else 8

      Row(modifier = Modifier.fillMaxSize()) {
        VanityBulbColumn(
          bulbCount = bulbCount,
          phase = flickerPhase,
          phaseOffsetMultiplier = 0.85f,
          modifier = Modifier.width(bulbStripWidth).fillMaxHeight(),
        )

        // Inner mirror glass framed with subtle rainbow/pink bevel
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .padding(vertical = 8.dp)
              .clip(RoundedCornerShape(24.dp))
              .border(
                width = if (rainbowAccentBoost) 2.5.dp else 1.5.dp,
                brush =
                  Brush.linearGradient(
                    colors =
                      if (rainbowAccentBoost) RainbowPalette
                      else
                        listOf(
                          HotPink.copy(alpha = 0.75f),
                          ElectricMagenta.copy(alpha = 0.45f),
                          BulbWarmAmber.copy(alpha = 0.6f),
                          HotPink.copy(alpha = 0.75f),
                        )
                  ),
                shape = RoundedCornerShape(24.dp),
              )
              .background(
                Brush.verticalGradient(
                  listOf(
                    Color(0x99120520),
                    Color(0xCC090311),
                    Color(0xCC0D0418),
                  )
                )
              )
        ) {
          Column(
            modifier =
              Modifier.fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 12.dp, vertical = 10.dp)
          ) {
            // Top bar inside the mirror
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              if (showBackButton) {
                IconButton(
                  onClick = onBack,
                  modifier =
                    Modifier.size(48.dp)
                      .clip(CircleShape)
                      .background(VelvetPurpleMid.copy(alpha = 0.55f))
                      .testTag("back_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back_cd),
                    tint = TextPrimary,
                  )
                }
              } else {
                Spacer(modifier = Modifier.size(48.dp))
              }

              // Subtle glowing status pill
              Box(
                modifier =
                  Modifier.clip(RoundedCornerShape(50))
                    .background(VelvetPurpleMid.copy(alpha = 0.65f))
                    .border(
                      width = 1.dp,
                      brush = Brush.horizontalGradient(RainbowPalette),
                      shape = RoundedCornerShape(50),
                    )
                    .padding(horizontal = 12.dp, vertical = 5.dp)
              ) {
                Text(
                  text = "GLAM-AI • MIRROR v9.0",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextSecondary,
                  fontWeight = FontWeight.Bold,
                )
              }

              IconButton(
                onClick = onToggleMusic,
                modifier =
                  Modifier.size(48.dp)
                    .clip(CircleShape)
                    .background(VelvetPurpleMid.copy(alpha = 0.55f))
                    .testTag("music_toggle_button"),
              ) {
                Icon(
                  imageVector =
                    if (isMusicEnabled) Icons.AutoMirrored.Rounded.VolumeUp
                    else Icons.AutoMirrored.Rounded.VolumeOff,
                  contentDescription =
                    stringResource(
                      if (isMusicEnabled) R.string.action_mute_cd else R.string.action_unmute_cd
                    ),
                  tint = if (isMusicEnabled) BulbWarmAmber else TextMuted,
                )
              }
            }

            // Main screen content area
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), content = content)

            // Persistent developer credit footer
            Column(
              modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(R.string.footer_credit),
                style = MaterialTheme.typography.labelSmall,
                color = HotPink.copy(alpha = 0.92f),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        VanityBulbColumn(
          bulbCount = bulbCount,
          phase = flickerPhase,
          phaseOffsetMultiplier = 1.35f,
          modifier = Modifier.width(bulbStripWidth).fillMaxHeight(),
        )
      }
    }
  }
}

@Composable
private fun VanityBulbColumn(
  bulbCount: Int,
  phase: Float,
  phaseOffsetMultiplier: Float,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.padding(vertical = 14.dp)) {
    val slotHeight = size.height / bulbCount
    val centerX = size.width * 0.5f
    val bulbRadius = (size.width * 0.28f).coerceAtMost(12.dp.toPx())

    for (i in 0 until bulbCount) {
      val centerY = slotHeight * (i + 0.5f)
      // Alternating marquee blink + staggered shimmer so bulbs visibly blink ON and OFF
      val blinkWave = sin(phase * 2.5f + i * PI.toFloat() + phaseOffsetMultiplier)
      val isOn = blinkWave > -0.1f
      val intensity =
        if (isOn) (0.82f + 0.18f * sin(phase * 3.5f + i)).coerceIn(0.78f, 1.0f) else 0.14f

      // Outer warm glow halo (visible when bulb blinks ON)
      if (isOn) {
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  BulbWarmAmber.copy(alpha = 0.58f * intensity),
                  HotPink.copy(alpha = 0.16f * intensity),
                  Color.Transparent,
                ),
              center = Offset(centerX, centerY),
              radius = bulbRadius * 2.65f,
            ),
          radius = bulbRadius * 2.65f,
          center = Offset(centerX, centerY),
        )
      }

      // Metallic bulb socket ring
      drawCircle(
        color = BulbRimMetal,
        radius = bulbRadius * 1.15f,
        center = Offset(centerX, centerY),
      )

      // Glowing bulb glass body (bright white-gold when ON, dimmed glass when OFF)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              if (isOn) {
                listOf(
                  Color.White,
                  BulbWarmCore.copy(alpha = intensity),
                  BulbWarmAmber.copy(alpha = 0.94f * intensity),
                )
              } else {
                listOf(
                  BulbWarmAmber.copy(alpha = 0.28f),
                  BulbRimMetal.copy(alpha = 0.85f),
                )
              },
            center = Offset(centerX - bulbRadius * 0.2f, centerY - bulbRadius * 0.2f),
            radius = bulbRadius,
          ),
        radius = bulbRadius,
        center = Offset(centerX, centerY),
      )
    }
  }
}
