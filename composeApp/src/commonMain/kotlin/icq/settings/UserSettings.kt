package icq.settings

import icq.theme.IcStatus

data class UserSettings(
    val displayName: String = "ZombiQ User",
    val status: IcStatus = IcStatus.Available,
    val statusText: String = "",
    val skinId: String = "classic_dark",
) {
    companion object {
        val Default = UserSettings()

        val selectableStatuses: List<IcStatus> = listOf(
            IcStatus.Available,
            IcStatus.Away,
            IcStatus.Busy,
            IcStatus.Na,
            IcStatus.Offline,
        )
    }
}
