package com.example.hackathon.ui.welcome

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import android.graphics.PathMeasure as AndroidPathMeasure
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hackathon.R
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

@Composable
fun AppIconSplashScreen(
  onSplashComplete: () -> Unit,
  modifier: Modifier = Modifier
) {
  var hasNavigated by remember { mutableStateOf(false) }
  val context = LocalContext.current
  val animationsEnabled = remember(context) {
    Settings.Global.getFloat(
      context.contentResolver,
      Settings.Global.TRANSITION_ANIMATION_SCALE,
      1f
    ) > 0f && Settings.Global.getFloat(
      context.contentResolver,
      Settings.Global.ANIMATOR_DURATION_SCALE,
      1f
    ) > 0f
  }
  val outlineProgress = remember(animationsEnabled) {
    Animatable(if (animationsEnabled) 0f else 1f)
  }
  val iconAlpha = remember(animationsEnabled) {
    Animatable(if (animationsEnabled) 0f else 1f)
  }
  val iconScale = remember(animationsEnabled) {
    Animatable(if (animationsEnabled) 0.94f else 1f)
  }
  val contentAlpha = remember(animationsEnabled) {
    Animatable(if (animationsEnabled) 0f else 1f)
  }
  val contentOffsetY = remember(animationsEnabled) {
    Animatable(if (animationsEnabled) 12f else 0f)
  }
  val backgroundBrush = Brush.verticalGradient(
    colors = listOf(
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
      MaterialTheme.colorScheme.background,
      MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.24f)
    )
  )

  fun proceed() {
    if (!hasNavigated) {
      hasNavigated = true
      onSplashComplete()
    }
  }

  LaunchedEffect(animationsEnabled) {
    if (animationsEnabled) {
      launch {
        outlineProgress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 1500, easing = androidx.compose.animation.core.CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
        )
      }
      launch {
        delay(1050)
        iconAlpha.animateTo(targetValue = 1f, animationSpec = tween(360, easing = FastOutSlowInEasing))
      }
      launch {
        delay(1050)
        iconScale.animateTo(targetValue = 1f, animationSpec = tween(360, easing = FastOutSlowInEasing))
      }
      launch {
        delay(1320)
        contentAlpha.animateTo(targetValue = 1f, animationSpec = tween(360, easing = FastOutSlowInEasing))
      }
      launch {
        delay(1320)
        contentOffsetY.animateTo(targetValue = 0f, animationSpec = tween(360, easing = FastOutSlowInEasing))
      }
      delay(2450)
    } else {
      delay(850)
    }
    proceed()
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(backgroundBrush)
      .statusBarsPadding()
      .navigationBarsPadding()
      .padding(horizontal = 16.dp, vertical = 14.dp)
  ) {
    val baseFrameSize = (maxHeight - 300.dp).coerceIn(210.dp, 330.dp)
    val mapFrameSize = baseFrameSize + 72.dp
    val mapSize = mapFrameSize - 44.dp
    val mapOffsetY = baseFrameSize / 2 + 11.dp - mapFrameSize / 2
    val textTopY = maxHeight / 2 + baseFrameSize / 2 + 3.dp

    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
      ) {
        Box(
          modifier = Modifier
            .align(Alignment.Center)
            .offset(y = mapOffsetY)
            .size(mapFrameSize),
          contentAlignment = Alignment.Center
        ) {
          ManipurOutline(
            progress = { outlineProgress.value },
            modifier = Modifier.size(mapSize)
          )

          Box(
            modifier = Modifier
              .size(112.dp)
              .graphicsLayer {
                alpha = iconAlpha.value
                scaleX = iconScale.value
                scaleY = iconScale.value
              },
            contentAlignment = Alignment.Center
          ) {
            Image(
              painter = painterResource(R.drawable.middle_logo),
              contentDescription = "HealthPulse logo",
              modifier = Modifier.size(120.dp),
              contentScale = ContentScale.Fit
            )
          }
        }

        Column(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .offset(y = textTopY)
            .graphicsLayer {
              alpha = contentAlpha.value
              translationY = contentOffsetY.value
            },
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "HealthPulse",
            style = MaterialTheme.typography.headlineLarge.copy(
              fontFamily = ModernDisplayFontFamily
            ),
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Manipur",
            style = MaterialTheme.typography.titleLarge.copy(
              fontFamily = ModernDisplayFontFamily
            ),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(12.dp))
          Box(
            modifier = Modifier
              .size(width = 36.dp, height = 2.dp)
              .background(MaterialTheme.colorScheme.primary)
          )
          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = "Care, closer to home.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
          )
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 12.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "Health & Family Welfare Department • Government of Manipur",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center
        )
      }
    }
  }
}

@Composable
private fun ManipurOutline(
  progress: () -> Float,
  modifier: Modifier = Modifier
) {
  val mapPath = remember { createManipurMapPath() }
  val revealedPath = remember { Path() }
  val segmentPath = remember { android.graphics.Path() }
  val pathMeasure = remember(mapPath) { AndroidPathMeasure(mapPath.asAndroidPath(), true) }
  val mapColor = MaterialTheme.colorScheme.secondary
  val glowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)

  Canvas(modifier = modifier) {
    val drawProgress = progress().coerceIn(0f, 1f)
    val length = pathMeasure.length
    segmentPath.reset()
    pathMeasure.getSegment(0f, length * drawProgress, segmentPath, true)
    revealedPath.reset()
    revealedPath.addPath(segmentPath.asComposePath())

    val scale = min(size.width / MAP_ARTWORK_SIZE, size.height / MAP_ARTWORK_SIZE)
    val left = (size.width - MAP_ARTWORK_SIZE * scale) / 2f
    val top = (size.height - MAP_ARTWORK_SIZE * scale) / 2f

    withTransform({
      translate(left = left, top = top)
      scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
      drawPath(
        path = mapPath,
        color = mapColor.copy(alpha = 0.08f),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
      )
      val completedFillAlpha = ((drawProgress - 0.9f) / 0.1f).coerceIn(0f, 1f) * 0.05f
      if (completedFillAlpha > 0f) {
        drawPath(path = mapPath, color = mapColor.copy(alpha = completedFillAlpha))
      }
      if (drawProgress > 0f) {
        drawPath(
          path = revealedPath,
          color = mapColor,
          style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
      }
    }
  }
}

private const val MAP_ARTWORK_SIZE = 200f

private val MANIPUR_OUTLINE_POINTS = floatArrayOf(
  176f, 2f, 173f, 2f, 172f, 5f, 170f, 6f, 166f, 10f, 163f, 10f,
  159f, 12f, 158f, 14f, 158f, 17f, 157f, 18f, 155f, 18f, 149f, 21f,
  147f, 23f, 146f, 23f, 144f, 21f, 143f, 22f, 137f, 22f, 134f, 19f,
  134f, 17f, 130f, 17f, 130f, 18f, 128f, 20f, 125f, 19f, 123f, 16f,
  121f, 16f, 116f, 12f, 115f, 12f, 115f, 14f, 114f, 15f, 112f, 15f,
  111f, 16f, 108f, 16f, 107f, 15f, 102f, 15f, 101f, 16f, 96f, 16f,
  94f, 18f, 90f, 18f, 89f, 22f, 90f, 23f, 91f, 22f, 93f, 22f,
  94f, 23f, 94f, 25f, 93f, 27f, 88f, 32f, 87f, 32f, 87f, 33f,
  83f, 37f, 81f, 38f, 78f, 45f, 76f, 47f, 73f, 53f, 72f, 53f,
  67f, 48f, 66f, 49f, 63f, 49f, 62f, 48f, 62f, 46f, 60f, 46f,
  59f, 45f, 59f, 43f, 55f, 44f, 52f, 47f, 51f, 47f, 50f, 50f,
  46f, 55f, 46f, 57f, 45f, 58f, 46f, 59f, 45f, 63f, 42f, 66f,
  41f, 69f, 40f, 70f, 38f, 69f, 35f, 73f, 36f, 75f, 36f, 79f,
  34f, 81f, 35f, 83f, 33f, 87f, 30f, 90f, 29f, 94f, 26f, 96f,
  21f, 94f, 20f, 100f, 19f, 101f, 20f, 102f, 19f, 104f, 17f, 105f,
  20f, 109f, 18f, 111f, 18f, 113f, 17f, 114f, 18f, 115f, 17f, 116f,
  18f, 118f, 16f, 119f, 16f, 121f, 14f, 123f, 14f, 125f, 13f, 126f,
  13f, 128f, 14f, 129f, 13f, 131f, 13f, 136f, 12f, 137f, 9f, 137f,
  11f, 139f, 11f, 143f, 13f, 144f, 13f, 146f, 10f, 149f, 10f, 154f,
  11f, 155f, 11f, 158f, 9f, 159f, 10f, 161f, 8f, 165f, 6f, 167f,
  9f, 167f, 11f, 169f, 13f, 169f, 14f, 170f, 17f, 169f, 20f, 172f,
  20f, 174f, 21f, 174f, 24f, 170f, 25f, 170f, 27f, 172f, 27f, 174f,
  32f, 174f, 32f, 173f, 34f, 171f, 36f, 171f, 37f, 172f, 36f, 174f,
  36f, 177f, 40f, 174f, 44f, 174f, 45f, 172f, 44f, 171f, 46f, 169f,
  47f, 169f, 48f, 170f, 52f, 171f, 55f, 174f, 55f, 176f, 57f, 178f,
  58f, 182f, 62f, 185f, 63f, 185f, 65f, 183f, 67f, 183f, 68f, 181f,
  69f, 181f, 70f, 183f, 72f, 183f, 74f, 181f, 74f, 179f, 75f, 178f,
  77f, 178f, 78f, 179f, 80f, 178f, 82f, 179f, 88f, 179f, 93f, 184f,
  93f, 186f, 94f, 187f, 100f, 186f, 103f, 184f, 108f, 184f, 110f, 186f,
  112f, 186f, 113f, 187f, 115f, 186f, 117f, 187f, 119f, 189f, 119f, 190f,
  124f, 191f, 127f, 196f, 131f, 195f, 131f, 189f, 132f, 187f, 134f, 186f,
  134f, 183f, 138f, 178f, 139f, 174f, 141f, 171f, 141f, 162f, 144f, 160f,
  144f, 156f, 148f, 150f, 148f, 145f, 150f, 144f, 154f, 140f, 153f, 138f,
  155f, 136f, 156f, 136f, 157f, 134f, 157f, 132f, 156f, 131f, 157f, 130f,
  156f, 129f, 157f, 128f, 159f, 128f, 159f, 126f, 162f, 120f, 166f, 117f,
  167f, 117f, 167f, 116f, 170f, 113f, 171f, 109f, 172f, 108f, 171f, 105f,
  172f, 104f, 173f, 105f, 176f, 105f, 178f, 104f, 178f, 102f, 180f, 100f,
  180f, 98f, 179f, 97f, 180f, 95f, 180f, 92f, 183f, 89f, 183f, 88f,
  186f, 86f, 187f, 83f, 189f, 81f, 189f, 80f, 187f, 78f, 188f, 76f,
  192f, 72f, 192f, 60f, 188f, 58f, 185f, 58f, 180f, 55f, 178f, 55f,
  175f, 52f, 176f, 48f, 177f, 47f, 177f, 43f, 180f, 37f, 180f, 34f,
  185f, 30f, 185f, 27f, 180f, 26f, 172f, 20f, 173f, 19f, 173f, 14f,
  172f, 13f, 174f, 11f, 176f, 7f, 175f, 6f
)

private fun createManipurMapPath() = Path().apply {
  moveTo(MANIPUR_OUTLINE_POINTS[0], MANIPUR_OUTLINE_POINTS[1])
  for (index in 2 until MANIPUR_OUTLINE_POINTS.size step 2) {
    lineTo(MANIPUR_OUTLINE_POINTS[index], MANIPUR_OUTLINE_POINTS[index + 1])
  }
  close()
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AppIconSplashScreenPreview() {
  AppIconSplashScreen(onSplashComplete = {})
}
