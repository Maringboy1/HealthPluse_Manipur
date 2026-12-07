package com.example.hackathon.data.voice

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.media.MediaRecorder
import android.os.Build
import java.io.File

object AudioNoteRecorder {
  private var mediaRecorder: MediaRecorder? = null
  private var mediaPlayer: MediaPlayer? = null
  private var recordStartTime: Long = 0L
  private var currentRecordingFile: File? = null

  fun startRecording(context: Context, targetFile: File): Boolean {
    stopPlaying()
    stopRecording()

    var recorder: MediaRecorder? = null
    return try {
      targetFile.parentFile?.mkdirs()
      currentRecordingFile = targetFile

      val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
      } else {
        @Suppress("DEPRECATION")
        MediaRecorder()
      }
      recorder = newRecorder

      newRecorder.apply {
        setAudioSource(MediaRecorder.AudioSource.MIC)
        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        setAudioEncodingBitRate(64000)
        setAudioSamplingRate(44100)
        setOutputFile(targetFile.absolutePath)
        setMaxDuration(60000) // max 60 seconds
        prepare()
        start()
      }

      mediaRecorder = recorder
      recordStartTime = System.currentTimeMillis()
      true
    } catch (e: Exception) {
      try {
        recorder?.release()
      } catch (_: Exception) {
        // Keep the original recorder initialization failure for the caller.
      }
      mediaRecorder = null
      currentRecordingFile = null
      false
    }
  }

  fun stopRecording(): Int {
    val durationSec = if (recordStartTime > 0L) {
      ((System.currentTimeMillis() - recordStartTime) / 1000L).toInt()
    } else 0

    try {
      mediaRecorder?.apply {
        stop()
        release()
      }
    } catch (_: Exception) {}
    mediaRecorder = null
    recordStartTime = 0L
    currentRecordingFile = null

    return durationSec.coerceIn(0, 60)
  }

  fun play(audioFile: File, onCompletion: () -> Unit = {}): Boolean = startPlaying(audioFile, onCompletion)

  fun playUrl(
    context: Context,
    url: String,
    onCompletion: () -> Unit = {},
    onError: (String) -> Unit = {}
  ): Boolean {
    stopPlaying()
    if (url.isBlank()) {
      onError("No voice note URL is available.")
      return false
    }
    return try {
      mediaPlayer = MediaPlayer().apply {
        setDataSource(context, Uri.parse(url))
        prepareAsync()
        setOnPreparedListener { start() }
        setOnCompletionListener {
          stopPlaying()
          onCompletion()
        }
        setOnErrorListener { _, what, extra ->
          stopPlaying()
          val reason = when (what) {
            MediaPlayer.MEDIA_ERROR_IO -> "network or file error"
            MediaPlayer.MEDIA_ERROR_SERVER_DIED -> "media server error"
            MediaPlayer.MEDIA_ERROR_NOT_VALID_FOR_PROGRESSIVE_PLAYBACK -> "unsupported stream"
            MediaPlayer.MEDIA_ERROR_UNKNOWN -> "unknown media error"
            else -> "error $what"
          }
          onError("Voice note playback failed: $reason (code $what, extra $extra).")
          onCompletion()
          true
        }
      }
      true
    } catch (e: Exception) {
      mediaPlayer?.release()
      mediaPlayer = null
      onError("Voice note playback could not start: ${e.message ?: "Unknown error"}")
      false
    }
  }

  fun startPlaying(audioFile: File, onCompletion: () -> Unit = {}): Boolean {
    stopPlaying()
    if (!audioFile.exists()) return false

    return try {
      mediaPlayer = MediaPlayer().apply {
        setDataSource(audioFile.absolutePath)
        prepare()
        setOnCompletionListener {
          stopPlaying()
          onCompletion()
        }
        start()
      }
      true
    } catch (e: Exception) {
      mediaPlayer?.release()
      mediaPlayer = null
      false
    }
  }

  fun stopPlaying() {
    try {
      mediaPlayer?.apply {
        if (isPlaying) stop()
        release()
      }
    } catch (_: Exception) {}
    mediaPlayer = null
  }

  fun isRecording(): Boolean = mediaRecorder != null
}
