package icq.settings

/**
 * Sound / vibration preferences.
 * Defaults: classic Incoming IM + composing (typing) from sound pack.
 */
data class SoundSettings(
    val masterEnabled: Boolean = true,
    val incomingEnabled: Boolean = true,
    val typingEnabled: Boolean = true,
    val sentEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val incomingSoundId: String = "incoming_im",
    /** Short tick when message arrives in the already-open chat. */
    val activeChatSoundId: String = "vista_5",
    val typingSoundId: String = "jimm_typing",
    val sentSoundId: String = "icq_msgsent",
    /** Contact came online — default off (spammy). */
    val onlineEnabled: Boolean = false,
    val onlineSoundId: String = "sndonline_3",
    val offlineEnabled: Boolean = false,
    val offlineSoundId: String = "off",
    val volume: Int = 80,
    val vibePattern: String = "short",
) {
    companion object {
        val Default = SoundSettings()

        /** Full pack for dropdowns (labels from file names / ID3). */
        val incomingChoices: List<Pair<String, String>>
            get() = SoundCatalog.all.map { it.id to it.label }

        val typingChoices: List<Pair<String, String>>
            get() = SoundCatalog.all.map { it.id to it.label }

        val sentChoices: List<Pair<String, String>>
            get() = SoundCatalog.all.map { it.id to it.label }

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
    /** Message arrived while this chat is open (short). */
    fun playActiveChat()
    fun playTyping()
    fun playSent()
    fun playOnline()
    fun playOffline()
    fun vibratePreview()
    fun applyVolume(volume0to100: Int)
    fun playPreview(soundId: String) = Unit
}

object NoOpSoundPlayer : SoundPlayer {
    override fun playIncoming() = Unit
    override fun playActiveChat() = Unit
    override fun playTyping() = Unit
    override fun playSent() = Unit
    override fun playOnline() = Unit
    override fun playOffline() = Unit
    override fun vibratePreview() = Unit
    override fun applyVolume(volume0to100: Int) = Unit
    override fun playPreview(soundId: String) = Unit
}

interface SoundPersistence {
    fun load(): SoundSettings?
    fun save(settings: SoundSettings)
}

object NoOpSoundPersistence : SoundPersistence {
    override fun load(): SoundSettings? = null
    override fun save(settings: SoundSettings) = Unit
}

object SoundLocator {
    @Volatile
    var player: SoundPlayer = NoOpSoundPlayer

    @Volatile
    var settings: SoundSettings = SoundSettings.Default

    @Volatile
    var persistence: SoundPersistence = NoOpSoundPersistence

    fun install(
        player: SoundPlayer,
        settings: SoundSettings = SoundSettings.Default,
        persistence: SoundPersistence = NoOpSoundPersistence,
    ) {
        this.player = player
        this.persistence = persistence
        val loaded = runCatching { persistence.load() }.getOrNull()
        this.settings = loaded ?: settings
        player.applyVolume(this.settings.volume)
    }

    fun update(settings: SoundSettings) {
        this.settings = settings
        player.applyVolume(settings.volume)
        runCatching { persistence.save(settings) }
    }
}
