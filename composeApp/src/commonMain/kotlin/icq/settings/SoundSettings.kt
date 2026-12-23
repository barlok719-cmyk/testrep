package icq.settings

/**
 * Sound / vibration preferences.
 * Actual playback: Android SoundPlayer (system tones for now; JAR sounds later).
 */
data class SoundSettings(
    val masterEnabled: Boolean = true,
    val incomingEnabled: Boolean = true,
    val typingEnabled: Boolean = true,
    val sentEnabled: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val incomingSoundId: String = "msg",
    val typingSoundId: String = "type",
) {
    companion object {
        val Default = SoundSettings()

        val incomingChoices = listOf(
            "msg" to "Сообщение",
            "icq" to "ICQ classic",
            "soft" to "Тихий",
            "off" to "Выкл",
        )

        val typingChoices = listOf(
            "type" to "Печать",
            "click" to "Клик",
            "off" to "Выкл",
        )
    }
}

interface SoundPlayer {
    fun playIncoming()
    fun playTyping()
    fun playSent()
    fun vibrateShort()
}

object NoOpSoundPlayer : SoundPlayer {
    override fun playIncoming() = Unit
    override fun playTyping() = Unit
    override fun playSent() = Unit
    override fun vibrateShort() = Unit
}

object SoundLocator {
    @Volatile
    var player: SoundPlayer = NoOpSoundPlayer

    @Volatile
    var settings: SoundSettings = SoundSettings.Default

    fun install(player: SoundPlayer, settings: SoundSettings = SoundSettings.Default) {
        this.player = player
        this.settings = settings
    }
}
