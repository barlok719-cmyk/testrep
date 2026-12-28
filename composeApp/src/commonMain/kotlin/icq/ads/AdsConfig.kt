package icq.ads

/**
 * Remote ads configuration for ZombiQ.
 * Safe default: everything off until a trusted config enables ads.
 */
data class AdsConfig(
    val adsEnabled: Boolean = false,
    val adsProvider: String = "none",
    val adsBannerEnabled: Boolean = false,
    val adsShowInChats: Boolean = false,
) {
    companion object {
        /** Used when remote config is missing, corrupt, or not yet received. */
        val Disabled: AdsConfig = AdsConfig(
            adsEnabled = false,
            adsProvider = "none",
            adsBannerEnabled = false,
            adsShowInChats = false,
        )
    }
}

enum class AdPlacement {
    /**
     * Narrow strip under the system status area / app chrome on main screens.
     * Reserved height only when ads are enabled remotely.
     */
    MainTop,
    /** @deprecated use MainTop — kept for JSON/tests compatibility */
    MainBottom,
    /** Chat screen — requires [AdsConfig.adsShowInChats]. */
    Chat,
}
