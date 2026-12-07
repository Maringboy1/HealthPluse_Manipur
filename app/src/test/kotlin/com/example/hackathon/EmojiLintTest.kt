package com.example.hackathon

import java.io.File
import java.util.regex.Pattern
import org.junit.Assert.assertEquals
import org.junit.Test

class EmojiLintTest {

  private val allowedEmojiUiFiles = setOf("DailyCheckInScreen.kt")
  private val allowedEmojis = setOf("😄", "🙂", "😐", "😷", "🤒")

  // Unicode emoji blocks: Emoticons, Pictographs, Transport, Misc Symbols, Dingbats
  private val emojiPattern = Pattern.compile(
    "[\uD83C\uDF00-\uD83D\uDDFF]" + // Misc Symbols and Pictographs
    "|[\uD83D\uDE00-\uD83D\uDE4F]" + // Emoticons
    "|[\uD83D\uDE80-\uD83D\uDEFF]" + // Transport and Map
    "|[\uD83E\uDD00-\uD83E\uDDFF]" + // Supplemental Symbols and Pictographs
    "|[\uD83E\uDE70-\uD83E\uDEFF]" + // Symbols and Pictographs Extended-A
    "|[\u2600-\u26FF]" +             // Misc Symbols (warning sign, etc.)
    "|[\u2700-\u27BF]"               // Dingbats (checkmarks, crosses)
  )

  @Test
  fun testNoEmojisInUiCodeOrStringResources() {
    val srcMainDir = File("src/main").let {
      if (it.exists()) it else File("app/src/main")
    }

    val violations = mutableListOf<String>()

    srcMainDir.walkTopDown().forEach { file ->
      val path = file.path
      if (file.isFile && (path.endsWith(".kt") || path.endsWith(".xml"))) {
        // Skip assets, mipmaps, and build dirs
        if (!path.contains("/assets/") && !path.contains("/mipmap") && !path.contains("/build/")) {
          file.useLines { lines ->
            lines.forEachIndexed { index, line ->
              val trimmed = line.trim()
              if (!trimmed.startsWith("//") && !trimmed.startsWith("<!--")) {
                val matcher = emojiPattern.matcher(line)
                if (matcher.find()) {
                  val emoji = matcher.group()
                  if (file.name in allowedEmojiUiFiles && emoji in allowedEmojis) {
                    return@forEachIndexed
                  }
                  violations.add("${file.name}:${index + 1}: '$emoji' in $trimmed")
                }
              }
            }
          }
        }
      }
    }

    assertEquals("Found emoji characters in UI text or string resources:\n" + violations.joinToString("\n"), 0, violations.size)
  }
}

