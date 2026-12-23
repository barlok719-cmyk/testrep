package icq.settings

/**
 * Sound / vibration preferences.
 * Volume 0..100. Vibe patterns: off / short / double / long.
 */
data class SoundSettings(
    val masterEnabled: Boolean = true,
    val incomingEnabled: Boolean = true,
    val typingEnabled: Boolean = true,
    val sentEnabled: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val incomingSoundId: String = "msg",
    val typingSoundId: String = "type",
    val volume: Int = 80,
    val vibePattern: String = "short",
) {
    companion object {
        val Default = SoundSettings()

        val incomingChoices = listOf(
            "msg" to "Сообщение",
            "icq" to "ICQ classic",
            "soft" to "Тихий",
            "high" to "Громкий",
            "off" to "Выкл",
        )

        val typingChoices = listOf(
            "type" to "Печать",
            "click" to "Клик",
            "off" to "Выкл",
        )

        val vibeChoices = listOf(
            "off" to "Выкл",
            "short" to "Короткая",
            "double" to "Двойная",
            "long" to "Длинная",
        )
    }
}

interface SoundPlayer {
    fun playIncoming()
    fun playTyping()
    fun playSent()
    fun vibratePreview()
    fun applyVolume(volume0to100: Int)
}

object NoOpSoundPlayer : SoundPlayer {
    override fun playIncoming() = Unit
    override fun playTyping() = Unit
    override fun playSent() = Unit
    override fun vibratePreview() = Unit
    override fun applyVolume(volume0to100: Int) = Unit
}

object SoundLocator {
    @Volatile
    var player: SoundPlayer = NoOpSoundPlayer

    @Volatile
    var settings: SoundSettings = SoundSettings.Default

    fun install(player: SoundPlayer, settings: SoundSettings = SoundSettings.Default) {
        this.player = player
        this.settings = settings
        player.applyVolume(settings.volume)
    }

    fun update(settings: SoundSettings) {
        this.settings = settings
        player.applyVolume(settings.volume)
    }
}
