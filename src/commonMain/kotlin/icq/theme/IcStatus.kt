package icq.theme

/**
 * Presence / status icons from the classic ICQ theme.
 * [resourceName] matches the key inside [IcAtlas.statuses].
 */
enum class IcStatus(val resourceName: String) {
    Available("StatusAvail"),
    Away("StatusAway"),
    Busy("StatusBusy"),
    Na("StatusNA"),
    Offline("StatusOff"),
    Undefined("StatusUndefined"),
    AvailOff("Status_availoff"),
    AimAvailable("aimStatus_avail"),
    AimAway("aimStatus_away"),
    AimOffline("aimStatus_off"),
    AimUnknown("aimStatus_unk"),
    PhoneAvailable("phoneStatusavail"),
    FacebookAvailable("Facebook_available"),
    FacebookIdle("Facebook_idle"),
    FacebookMedium("Facebook_medium"),
    FacebookOffline("Facebook_offline"),
    TwitterMedium("Twitter_medium"),
    IcqMedium("ICQ_medium")
    ;

    val frame: AtlasFrame
        get() = IcAtlas.statuses.require(resourceName)

    companion object {
        fun fromResourceName(name: String): IcStatus? =
            entries.find { it.resourceName == name }
    }
}
