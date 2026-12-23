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

        /** Only main classic statuses in pickers (no social extras). */
        val selectableStatuses: List<IcStatus> = listOf(
            IcStatus.Available,
            IcStatus.FreeForChat,
            IcStatus.Away,
            IcStatus.Na,
            IcStatus.Busy,
            IcStatus.Occupied,
            IcStatus.Dnd,
            IcStatus.Invisible,
            IcStatus.Offline,
            IcStatus.Lunch,
            IcStatus.Depression,
            IcStatus.Angry,
            IcStatus.AtHome,
            IcStatus.AtWork,
            IcStatus.Sick,
            IcStatus.Meeting,
        )
    }
}
