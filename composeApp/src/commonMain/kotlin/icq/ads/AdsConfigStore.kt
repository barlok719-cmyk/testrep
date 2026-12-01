package icq.ads

/** Last successfully validated config. DataStore / NSUserDefaults later. */
interface AdsConfigStore {
    fun read(): AdsConfig?
    fun write(config: AdsConfig)
}

class InMemoryAdsConfigStore : AdsConfigStore {
    private var value: AdsConfig? = null
    override fun read(): AdsConfig? = value
    override fun write(config: AdsConfig) {
        value = config
    }
}
