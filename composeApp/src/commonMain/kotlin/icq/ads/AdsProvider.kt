package icq.ads

/** Platform ad network. UI must not depend on Yandex SDK types. */
interface AdsProvider {
    val id: String
    val isAvailable: Boolean
    fun initialize()
    fun destroy()
}

class NoOpAdsProvider : AdsProvider {
    override val id: String = "none"
    override val isAvailable: Boolean = false
    override fun initialize() = Unit
    override fun destroy() = Unit
}

/**
 * Placeholder for future Yandex Mobile Ads.
 * No SDK classes; isAvailable stays false until real wiring.
 */
class YandexAdsProvider(
    private val enabledByBuild: Boolean = false,
) : AdsProvider {
    override val id: String = "yandex"
    override val isAvailable: Boolean get() = enabledByBuild
    override fun initialize() {
        // Future: MobileAds.initialize(context)
    }
    override fun destroy() = Unit
}
