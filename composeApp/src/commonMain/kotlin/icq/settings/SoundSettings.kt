package icq.settings

/**
 * Sound / vibration preferences.
 * Defaults use original ICQ "Incoming IM" (classic message chime).
 */
data class SoundSettings(
    val masterEnabled: Boolean = true,
    val incomingEnabled: Boolean = true,
    val typingEnabled: Boolean = true,
    val sentEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    /** Default: original ICQ Incoming IM ("oo-oo"). */
    val incomingSoundId: String = "incoming_im",
    val typingSoundId: String = "type_tick",
    val sentSoundId: String = "outgoing_im",
    val volume: Int = 80,
    val vibePattern: String = "short",
) {
    companion object {
        val Default = SoundSettings()

        /**
         * All original clips from ICQTheme.res + short system tick.
         * Labels match ID3 titles from the JAR where possible.
         */
        val incomingChoices = listOf(
            "incoming_im" to "ICQ Incoming IM (ооу)",
            "contact_signin" to "ICQ Contact Sign In",
            "outgoing_im" to "ICQ Outgoing IM",
            "i_signin" to "ICQ I Sign In",
            "type_tick" to "Тик (система)",
            "off" to "Выкл",
        )

        val typingChoices = listOf(
            "type_tick" to "Тик (система)",
            "contact_signin" to "ICQ Contact Sign In",
            "incoming_im" to "ICQ Incoming IM",
            "off" to "Выкл",
        )

        val sentChoices = listOf(
            "outgoing_im" to "ICQ Outgoing IM",
            "incoming_im" to "ICQ Incoming IM (ооу)",
            "i_signin" to "ICQ I Sign In",
            "contact_signin" to "ICQ Contact Sign In",
            "type_tick" to "Тик (система)",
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
    /** Preview any catalog id (settings UI). */
    fun playPreview(soundId: String) = Unit
}

object NoOpSoundPlayer : SoundPlayer {
    override fun playIncoming() = Unit
    override fun playTyping() = Unit
    override fun playSent() = Unit
    override fun vibratePreview() = Unit
    override fun applyVolume(volume0to100: Int) = Unit
    override fun playPreview(soundId: String) = Unit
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
