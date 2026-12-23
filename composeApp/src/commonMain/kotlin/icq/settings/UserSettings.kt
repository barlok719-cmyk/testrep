package icq.settings

import icq.i18n.AppLocale
import icq.theme.IcStatus

data class UserSettings(
    val displayName: String = "ZombiQ User",
    val status: IcStatus = IcStatus.Available,
    val statusText: String = "",
    val skinId: String = "classic_dark",
    val locale: AppLocale = AppLocale.Ru,
) {
    companion object {
        val Default = UserSettings()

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
