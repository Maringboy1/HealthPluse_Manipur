package com.example.hackathon.ui.patient

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.R
import java.io.File
import java.io.FileOutputStream

@Composable
fun PatientAvatarView(
  photoUri: String?,
  name: String,
  modifier: Modifier = Modifier,
  gender: String? = null,
  @DrawableRes defaultIconRes: Int? = null,
  size: Dp = 48.dp,
  border: BorderStroke? = null,
  onClick: (() -> Unit)? = null
) {
  val context = LocalContext.current
  val bitmap = remember(photoUri) {
    if (!photoUri.isNullOrBlank()) {
      try {
        if (photoUri.startsWith("content://")) {
          val uri = Uri.parse(photoUri)
          context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)?.asImageBitmap()
          }
        } else if (photoUri.startsWith("file://")) {
          val path = Uri.parse(photoUri).path ?: photoUri.removePrefix("file://")
          val file = File(path)
          if (file.exists()) {
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
          } else null
        } else {
          val file = File(photoUri)
          if (file.exists()) {
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
          } else null
        }
      } catch (e: Exception) {
        null
      }
    } else null
  }

  val baseModifier = modifier
    .size(size)
    .clip(CircleShape)
    .then(if (border != null) Modifier.border(border, CircleShape) else Modifier)
    .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)

  if (bitmap != null) {
    Image(
      bitmap = bitmap,
      contentDescription = "Profile Photo for $name",
      contentScale = ContentScale.Crop,
      modifier = baseModifier
    )
  } else {
    // When no profile picture is uploaded, use the gender-specific avatar icon!
    val fallbackDrawableRes = defaultIconRes ?: run {
      val isMale = if (!gender.isNullOrBlank()) {
        gender.equals("Male", ignoreCase = true) || (gender.startsWith("M", ignoreCase = true) && !gender.startsWith("F", ignoreCase = true))
      } else {
        if (name.contains("Devi", ignoreCase = true) || name.contains("Ibema", ignoreCase = true) || name.contains("Sanatombi", ignoreCase = true) || name.contains("Shanti", ignoreCase = true) || name.contains("Memi", ignoreCase = true)) {
          false
        } else if (name.contains("Singh", ignoreCase = true) || name.contains("Tomba", ignoreCase = true) || name.contains("Ibohal", ignoreCase = true)) {
          true
        } else {
          false
        }
      }
      if (isMale) R.drawable.male_patient else R.drawable.female_patient
    }

    Image(
      painter = painterResource(fallbackDrawableRes),
      contentDescription = "Avatar for $name",
      contentScale = ContentScale.Crop,
      modifier = baseModifier
    )
  }
}

object PhotoPersistenceHelper {
  private const val MAX_DIMENSION = 512

  fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String {
    val dir = File(context.filesDir, "profiles").apply { mkdirs() }
    val file = File(dir, "profile_${System.currentTimeMillis()}.jpg")
    val scale = minOf(1f, MAX_DIMENSION.toFloat() / maxOf(bitmap.width, bitmap.height))
    val resized = if (scale < 1f) {
      Bitmap.createScaledBitmap(
        bitmap,
        (bitmap.width * scale).toInt().coerceAtLeast(1),
        (bitmap.height * scale).toInt().coerceAtLeast(1),
        true
      )
    } else bitmap

    try {
      FileOutputStream(file).use { output ->
        check(resized.compress(Bitmap.CompressFormat.JPEG, 82, output)) {
          "The selected photo could not be compressed."
        }
      }
    } finally {
      if (resized !== bitmap) resized.recycle()
    }
    return file.absolutePath
  }

  fun copyUriToInternalStorage(context: Context, uri: Uri): String {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    require(bounds.outWidth > 0 && bounds.outHeight > 0) { "The selected file is not a supported image." }

    var sampleSize = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > MAX_DIMENSION * 2) {
      sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val bitmap = context.contentResolver.openInputStream(uri)?.use {
      BitmapFactory.decodeStream(it, null, options)
    } ?: error("The selected photo could not be opened.")

    return try {
      saveBitmapToInternalStorage(context, bitmap)
    } finally {
      bitmap.recycle()
    }
  }
}
