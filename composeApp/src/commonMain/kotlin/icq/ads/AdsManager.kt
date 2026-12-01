package icq.ads

/**
 * Ads state for UI. Never talks to Yandex SDK.
 * Safe default: disabled until a successful remote config enables ads.
 */
class AdsManager(
    private val configProvider: AdsConfigProvider,
    private val store: AdsConfigStore = InMemoryAdsConfigStore(),
    private val provider: AdsProvider = NoOpAdsProvider(),
    private val clockMs: () -> Long = { 0L },
    private val cacheTtlMs: Long = DEFAULT_CACHE_TTL_MS,
) {
    private var config: AdsConfig = AdsConfig.Disabled
    private var lastFetchAttemptMs: Long = 0L
    private var everEnabledRemotely: Boolean = false
    private var initializedProvider: Boolean = false

    val currentConfig: AdsConfig get() = config

    init {
        store.read()?.let { cached ->
            config = cached
            if (cached.adsEnabled) {
                everEnabledRemotely = true
            }
        }
    }

    fun refreshIfNeeded(force: Boolean = false) {
        val now = clockMs()
        if (!force && lastFetchAttemptMs > 0 && now - lastFetchAttemptMs < cacheTtlMs) {
            return
        }
        lastFetchAttemptMs = now
        val remote = runCatching { configProvider.fetch() }.getOrNull()
        if (remote == null) {
            if (!everEnabledRemotely) {
                config = AdsConfig.Disabled
            }
            return
        }
        config = remote
        store.write(remote)
        if (remote.adsEnabled) {
            everEnabledRemotely = true
        }
        ensureProvider()
    }

    fun shouldShowBanner(placement: AdPlacement): Boolean {
        val c = config
        if (!c.adsEnabled) return false
        if (!c.adsBannerEnabled) return false
        if (placement == AdPlacement.Chat && !c.adsShowInChats) return false
        return true
    }

    private fun ensureProvider() {
        if (!config.adsEnabled) return
        if (initializedProvider) return
        provider.initialize()
        initializedProvider = true
    }

    companion object {
        const val DEFAULT_CACHE_TTL_MS: Long = 15 * 60 * 1000L
    }
}
