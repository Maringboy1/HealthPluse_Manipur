package com.example.hackathon.ui.shared

import android.net.Uri

/**
 * Builds a Coil/Android asset URI without changing the supplied file name.
 *
 * The app's user-managed asset folders can contain spaces, for example
 * "SOS_main top icon.gif", so each path segment is encoded rather than renamed.
 */
fun assetFileUri(folder: String, fileName: String): String =
  "file:///android_asset/${Uri.encode(folder)}/${Uri.encode(fileName)}"
