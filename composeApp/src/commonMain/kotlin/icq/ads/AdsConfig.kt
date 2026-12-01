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
    /** Bottom of main screens (contacts, settings, pack gallery, …). */
    MainBottom,
    /** Chat screen — requires [AdsConfig.adsShowInChats]. */
    Chat,
}
