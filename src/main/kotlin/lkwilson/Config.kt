package lkwilson

import java.io.File

object Config {
  var modEnabled: Boolean = true
  var messageWithChat: Boolean = true
  var notifyRadius: Double = 16.0

  fun load() {
    val configFile = File("config/trader.txt")
    if (!configFile.exists()) {
      save()
      return
    }

    configFile.forEachLine { line ->
      val parts = line.split("=", limit = 2)
      val value = parts.getOrNull(1)?.trim() ?: return@forEachLine
      when (parts[0].trim()) {
        "modEnabled" -> modEnabled = value.toBoolean()
        "messageWithChat" -> messageWithChat = value.toBoolean()
        "notifyRadius" -> notifyRadius = value.toDoubleOrNull() ?: notifyRadius
      }
    }
  }

  fun save() {
    File("config").mkdirs()
    File("config/trader.txt")
            .writeText(
                    """
                    modEnabled=$modEnabled
                    messageWithChat=$messageWithChat
                    notifyRadius=$notifyRadius
                    """.trimIndent()
            )
  }
}
