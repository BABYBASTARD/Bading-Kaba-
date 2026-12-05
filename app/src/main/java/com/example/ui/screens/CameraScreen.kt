package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.NoPhotography
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.game.PoseOption
import com.example.ui.theme.BulbWarmAmber
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.HotPink
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianMirror
import com.example.ui.theme.RainbowPalette
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetPurpleMid
import com.example.ui.theme.VelvetPurpleSurface
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CameraScreen(
  capturedBitmap: Bitmap?,
  usingFallbackAvatar: Boolean,
  selectedPose: PoseOption,
  onPhotoCaptured: (Bitmap) -> Unit,
  onUseFallbackAvatar: () -> Unit,
  onRetake: () -> Unit,
  onSelectPose: (PoseOption) -> Unit,
  onContinue: (Boolean) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  var showSecretPoseDialog by remember { mutableStateOf(false) }

  var hasPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  var permissionRequestedOnce by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasPermission = granted
      permissionRequestedOnce = true
    }

  LaunchedEffect(Unit) {
    if (!hasPermission && !permissionRequestedOnce) {
      permissionLauncher.launch(Manifest.permission.CAMERA)
    }
  }

  val hasCapturedPreview = capturedBitmap != null || usingFallbackAvatar

  if (showSecretPoseDialog) {
    SecretBroCodeDialog(
      selectedPose = selectedPose,
      onSelectPose = { pose ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onSelectPose(pose)
        showSecretPoseDialog = false
      },
      onDismiss = { showSecretPoseDialog = false },
    )
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Instructions header (long-pressing or double-tapping the warning pill secretly opens Bro Code)
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(horizontal = 8.dp),
    ) {
      Text(
        text = stringResource(R.string.camera_headline),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        color = BulbWarmAmber,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = stringResource(R.string.camera_subtext),
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
        color = TextSecondary,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      val warningInteraction = remember { MutableInteractionSource() }
      Row(
        modifier =
          Modifier.clip(RoundedCornerShape(50))
            .background(WarningAmber.copy(alpha = 0.14f))
            .border(1.dp, WarningAmber.copy(alpha = 0.55f), RoundedCornerShape(50))
            .combinedClickable(
              interactionSource = warningInteraction,
              indication = null,
              onClick = {},
              onDoubleClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                showSecretPoseDialog = true
              },
              onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                showSecretPoseDialog = true
              },
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.WarningAmber,
          contentDescription = null,
          tint = WarningAmber,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = stringResource(R.string.camera_warning),
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
          color = WarningAmber,
          textAlign = TextAlign.Center,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    if (hasCapturedPreview) {
      CapturedPreviewStage(
        capturedBitmap = capturedBitmap,
        isSecretArmed = selectedPose != PoseOption.NORMAL,
        onTriggerSecret = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          showSecretPoseDialog = true
        },
        onRetake = onRetake,
        onContinue = onContinue,
      )
    } else if (!hasPermission) {
      CameraPermissionFallback(
        onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
        onOpenSettings = { openAppSettings(context) },
        onUseFallbackAvatar = onUseFallbackAvatar,
      )
    } else {
      LiveFrontCameraStage(
        isSecretArmed = selectedPose != PoseOption.NORMAL,
        onTriggerSecret = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          showSecretPoseDialog = true
        },
        onPhotoCaptured = onPhotoCaptured,
        onFallback = onUseFallbackAvatar,
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LiveFrontCameraStage(
  isSecretArmed: Boolean,
  onTriggerSecret: () -> Unit,
  onPhotoCaptured: (Bitmap) -> Unit,
  onFallback: () -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val previewView = remember {
    PreviewView(context).apply {
      scaleType = PreviewView.ScaleType.FILL_CENTER
      implementationMode = PreviewView.ImplementationMode.COMPATIBLE
    }
  }
  val imageCapture = remember {
    ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
  }
  var cameraError by remember { mutableStateOf<String?>(null) }
  var isCapturing by remember { mutableStateOf(false) }

  // Bind front camera cleanly and unbind immediately upon leaving CameraScreen
  DisposableEffect(lifecycleOwner) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    val executor = ContextCompat.getMainExecutor(context)
    var boundProvider: ProcessCameraProvider? = null

    cameraProviderFuture.addListener(
      {
        try {
          val provider = cameraProviderFuture.get()
          boundProvider = provider
          val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
          val frontSelector =
            if (provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
              CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
              CameraSelector.DEFAULT_BACK_CAMERA
            }
          provider.unbindAll()
          provider.bindToLifecycle(lifecycleOwner, frontSelector, preview, imageCapture)
          cameraError = null
        } catch (e: Exception) {
          cameraError = e.localizedMessage ?: "Front camera unavailable on this device."
        }
      },
      executor,
    )

    onDispose {
      try {
        boundProvider?.unbindAll()
      } catch (_: Throwable) {}
    }
  }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth(0.86f)
          .aspectRatio(3f / 4f)
          .clip(RoundedCornerShape(22.dp))
          .border(
            width = 2.dp,
            brush = Brush.linearGradient(listOf(HotPink, NeonCyan, ElectricMagenta)),
            shape = RoundedCornerShape(22.dp),
          )
          .background(Color.Black),
      contentAlignment = Alignment.Center,
    ) {
      if (cameraError == null) {
        val liveStealthInteraction = remember { MutableInteractionSource() }
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        // Transparent stealth gesture layer above PreviewView
        Box(
          modifier =
            Modifier.fillMaxSize()
              .combinedClickable(
                interactionSource = liveStealthInteraction,
                indication = null,
                onClick = {},
                onDoubleClick = onTriggerSecret,
                onLongClick = onTriggerSecret,
              )
        )
        // Subtle face alignment guide oval
        Box(
          modifier =
            Modifier.fillMaxWidth(0.62f)
              .aspectRatio(0.75f)
              .border(
                width = 1.5.dp,
                color = HotPinkGlow.copy(alpha = 0.55f),
                shape = CircleShape,
              )
        )
        if (isSecretArmed) {
          Box(
            modifier =
              Modifier.align(Alignment.TopEnd)
                .padding(10.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(NeonGreen.copy(alpha = 0.85f))
          )
        }
      } else {
        Column(
          modifier = Modifier.padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.NoPhotography,
            contentDescription = null,
            tint = HotPinkGlow,
            modifier = Modifier.size(42.dp),
          )
          Text(
            text = "Camera preview unavailable: ${cameraError ?: ""}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
          )
          Button(
            onClick = onFallback,
            colors = ButtonDefaults.buttonColors(containerColor = HotPink),
            modifier = Modifier.testTag("camera_fallback_button"),
          ) {
            Text(stringResource(R.string.camera_fallback_demo), color = TextPrimary)
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Glowing Circular Capture Button
    Box(
      modifier =
        Modifier.size(76.dp)
          .shadow(16.dp, CircleShape, ambientColor = HotPink, spotColor = HotPink)
          .clip(CircleShape)
          .background(Brush.radialGradient(listOf(Color.White, HotPink, ElectricMagenta)))
          .border(3.dp, Color.White, CircleShape)
          .clickable(enabled = !isCapturing && cameraError == null) {
            isCapturing = true
            captureBitmap(
              context = context,
              imageCapture = imageCapture,
              onCaptured = { bmp ->
                isCapturing = false
                onPhotoCaptured(bmp)
              },
              onError = {
                isCapturing = false
                onFallback()
              },
            )
          }
          .testTag("capture_selfie_button"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.CameraAlt,
        contentDescription = stringResource(R.string.camera_capture_cd),
        tint = TextPrimary,
        modifier = Modifier.size(32.dp),
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CapturedPreviewStage(
  capturedBitmap: Bitmap?,
  isSecretArmed: Boolean,
  onTriggerSecret: () -> Unit,
  onRetake: () -> Unit,
  onContinue: (Boolean) -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxWidth(),
  ) {
    val previewInteraction = remember { MutableInteractionSource() }
    Box(
      modifier =
        Modifier.fillMaxWidth(0.80f)
          .aspectRatio(3f / 4f)
          .clip(RoundedCornerShape(22.dp))
          .border(
            width = 2.dp,
            brush = Brush.linearGradient(RainbowPalette),
            shape = RoundedCornerShape(22.dp),
          )
          .background(VelvetPurpleSurface)
          .combinedClickable(
            interactionSource = previewInteraction,
            indication = null,
            onClick = {},
            onDoubleClick = onTriggerSecret,
            onLongClick = onTriggerSecret,
          )
          .testTag("captured_preview_box"),
      contentAlignment = Alignment.Center,
    ) {
      if (capturedBitmap != null) {
        Image(
          bitmap = capturedBitmap.asImageBitmap(),
          contentDescription = "Captured selfie preview",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        GlamMirrorAvatarPlaceholder()
      }

      if (isSecretArmed) {
        Box(
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(10.dp)
              .size(5.dp)
              .clip(CircleShape)
              .background(NeonGreen.copy(alpha = 0.85f))
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = onRetake,
        modifier = Modifier.weight(1f).height(52.dp).testTag("retake_button"),
        shape = RoundedCornerShape(26.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, HotPinkGlow),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = null,
          tint = HotPinkGlow,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(stringResource(R.string.camera_retake), color = TextPrimary, fontSize = 13.sp)
      }

      val continueInteraction = remember { MutableInteractionSource() }
      val continueHaptic = LocalHapticFeedback.current
      Box(
        modifier =
          Modifier.weight(1f)
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(HotPink)
            .combinedClickable(
              interactionSource = continueInteraction,
              indication = ripple(color = Color.White),
              onClick = { onContinue(false) },
              onDoubleClick = {
                continueHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onContinue(true)
              },
              onLongClick = {
                continueHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onContinue(true)
              },
            )
            .testTag("continue_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          stringResource(R.string.camera_continue),
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
      }
    }
  }
}

@Composable
private fun SecretBroCodeDialog(
  selectedPose: PoseOption,
  onSelectPose: (PoseOption) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(ObsidianMirror)
          .border(2.dp, Brush.linearGradient(listOf(NeonGreen, NeonCyan, HotPink)), RoundedCornerShape(24.dp))
          .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "🔒 BRO CODE CALIBRATION",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        color = NeonGreen,
        textAlign = TextAlign.Center,
      )
      Text(
        text = "Hidden Pose Override",
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(2.dp))
      SecretPoseButton(
        label = stringResource(R.string.pose_normal),
        selected = selectedPose == PoseOption.NORMAL,
        accent = HotPinkGlow,
        onClick = { onSelectPose(PoseOption.NORMAL) },
        testTag = "pose_normal",
      )
      SecretPoseButton(
        label = stringResource(R.string.pose_tongue),
        selected = selectedPose == PoseOption.TONGUE_OUT,
        accent = NeonGreen,
        onClick = { onSelectPose(PoseOption.TONGUE_OUT) },
        testTag = "pose_tongue",
      )
      SecretPoseButton(
        label = stringResource(R.string.pose_peace),
        selected = selectedPose == PoseOption.PEACE_SIGN,
        accent = NeonGreen,
        onClick = { onSelectPose(PoseOption.PEACE_SIGN) },
        testTag = "pose_peace",
      )
    }
  }
}

@Composable
private fun SecretPoseButton(
  label: String,
  selected: Boolean,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(if (selected) accent.copy(alpha = 0.24f) else VelvetPurpleMid.copy(alpha = 0.55f))
        .border(
          width = 1.5.dp,
          color = if (selected) accent else Color.White.copy(alpha = 0.16f),
          shape = RoundedCornerShape(24.dp),
        )
        .clickable(onClick = onClick)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
      color = if (selected) TextPrimary else TextSecondary,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
    )
  }
}

@Composable
private fun CameraPermissionFallback(
  onRequestPermission: () -> Unit,
  onOpenSettings: () -> Unit,
  onUseFallbackAvatar: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(VelvetPurpleMid.copy(alpha = 0.6f))
        .border(1.5.dp, HotPinkGlow.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
        .padding(18.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.NoPhotography,
      contentDescription = null,
      tint = HotPinkGlow,
      modifier = Modifier.size(48.dp),
    )
    Text(
      text = stringResource(R.string.camera_permission_title),
      style = MaterialTheme.typography.titleMedium,
      color = BulbWarmAmber,
      textAlign = TextAlign.Center,
    )
    Text(
      text = stringResource(R.string.camera_permission_desc),
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
      textAlign = TextAlign.Center,
    )
    Button(
      onClick = onRequestPermission,
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("grant_camera_button"),
      colors = ButtonDefaults.buttonColors(containerColor = HotPink),
    ) {
      Text(stringResource(R.string.camera_permission_grant), color = TextPrimary)
    }
    OutlinedButton(
      onClick = onOpenSettings,
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_settings_button"),
      border = androidx.compose.foundation.BorderStroke(1.dp, TextSecondary.copy(alpha = 0.5f)),
    ) {
      Text(stringResource(R.string.camera_permission_settings), color = TextSecondary)
    }
    OutlinedButton(
      onClick = onUseFallbackAvatar,
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("fallback_avatar_button"),
      border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)),
    ) {
      Text(stringResource(R.string.camera_fallback_demo), color = NeonCyan)
    }
  }
}

@Composable
fun GlamMirrorAvatarPlaceholder(modifier: Modifier = Modifier) {
  Box(
    modifier =
      modifier.fillMaxSize()
        .background(
          Brush.radialGradient(
            listOf(ElectricMagenta.copy(alpha = 0.45f), VelvetPurpleMid, Color(0xFF0A0312))
          )
        ),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(
        imageVector = Icons.Rounded.Face,
        contentDescription = "Glam mirror avatar",
        tint = BulbWarmAmber,
        modifier = Modifier.size(88.dp),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "MIRROR AVATAR READY",
        style = MaterialTheme.typography.labelSmall,
        color = HotPinkGlow,
      )
    }
  }
}

private fun captureBitmap(
  context: Context,
  imageCapture: ImageCapture,
  onCaptured: (Bitmap) -> Unit,
  onError: () -> Unit,
) {
  imageCapture.takePicture(
    ContextCompat.getMainExecutor(context),
    object : ImageCapture.OnImageCapturedCallback() {
      override fun onCaptureSuccess(image: ImageProxy) {
        try {
          val buffer = image.planes[0].buffer
          val bytes = ByteArray(buffer.remaining())
          buffer.get(bytes)
          val rawBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
          if (rawBitmap != null) {
            val matrix =
              Matrix().apply {
                postRotate(image.imageInfo.rotationDegrees.toFloat())
                // Mirror horizontally for natural selfie vanity mirror reflection
                postScale(-1f, 1f)
              }
            val rotated =
              Bitmap.createBitmap(
                rawBitmap,
                0,
                0,
                rawBitmap.width,
                rawBitmap.height,
                matrix,
                true,
              )
            if (rotated !== rawBitmap) rawBitmap.recycle()
            onCaptured(rotated)
          } else {
            onError()
          }
        } catch (_: Throwable) {
          onError()
        } finally {
          image.close()
        }
      }

      override fun onError(exception: ImageCaptureException) {
        onError()
      }
    },
  )
}

private fun openAppSettings(context: Context) {
  val intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
      data = Uri.fromParts("package", context.packageName, null)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
  context.startActivity(intent)
}
