package icq.ads

/** Process-wide ads access (replace with DI later). Default: ads off. */
object AdsLocator {
    val manager: AdsManager = AdsManager(
        configProvider = StaticAdsConfigProvider(AdsConfig.Disabled),
        store = InMemoryAdsConfigStore(),
        provider = NoOpAdsProvider(),
    )

    fun createManager(
        configProvider: AdsConfigProvider,
        store: AdsConfigStore = InMemoryAdsConfigStore(),
        provider: AdsProvider = NoOpAdsProvider(),
        cacheTtlMs: Long = AdsManager.DEFAULT_CACHE_TTL_MS,
        clockMs: () -> Long = { 0L },
    ): AdsManager = AdsManager(
        configProvider = configProvider,
        store = store,
        provider = provider,
        clockMs = clockMs,
        cacheTtlMs = cacheTtlMs,
    )
}
