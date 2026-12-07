package com.example.hackathon.ui.shared

import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder

private const val SPEAKER_GIF_URI = "file:///android_asset/speaker_icon.gif"

@Composable
fun SpeakerGifButton(
  onClick: () -> Unit,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  iconSize: Dp = 28.dp
) {
  val context = LocalContext.current
  val imageLoader = remember(context) {
    ImageLoader.Builder(context)
      .components { add(GifDecoder.Factory()) }
      .build()
  }

  IconButton(onClick = onClick, modifier = modifier) {
    AsyncImage(
      model = SPEAKER_GIF_URI,
      contentDescription = contentDescription,
      imageLoader = imageLoader,
      modifier = Modifier.size(iconSize)
    )
  }
}
