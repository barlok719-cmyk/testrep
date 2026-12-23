package icq.theme

/**
 * Classic ICQ-style statuses only (no Facebook / Twitter / AIM extras).
 */
enum class IcStatus(val resourceName: String) {
    Available("StatusAvail"),
    FreeForChat("StatusFreeForChat"),
    Away("StatusAway"),
    Na("StatusNA"),
    Busy("StatusBusy"),
    Occupied("StatusOccupied"),
    Dnd("StatusDND"),
    Invisible("StatusInvisible"),
    Offline("StatusOff"),
    Lunch("StatusLunch"),
    Depression("StatusDepression"),
    Angry("StatusAngry"),
    AtHome("StatusAtHome"),
    AtWork("StatusAtWork"),
    Sick("StatusSick"),
    Meeting("StatusMeeting"),
    ;

    val labelRu: String
        get() = when (this) {
            Available -> "В сети"
            FreeForChat -> "Свободен"
            Away -> "Отошёл"
            Na -> "Недоступен"
            Busy -> "Занят"
            Occupied -> "Занят (занят)"
            Dnd -> "Не беспокоить"
            Invisible -> "Невидимый"
            Offline -> "Не в сети"
            Lunch -> "Обед"
            Depression -> "Скучаю"
            Angry -> "Злюсь"
            AtHome -> "Дома"
            AtWork -> "На работе"
            Sick -> "Болею"
            Meeting -> "Встреча"
        }

    val labelEn: String
        get() = when (this) {
            Available -> "Online"
            FreeForChat -> "Free for chat"
            Away -> "Away"
            Na -> "N/A"
            Busy -> "Busy"
            Occupied -> "Occupied"
            Dnd -> "Do not disturb"
            Invisible -> "Invisible"
            Offline -> "Offline"
            Lunch -> "Lunch"
            Depression -> "Depressed"
            Angry -> "Angry"
            AtHome -> "At home"
            AtWork -> "At work"
            Sick -> "Sick"
            Meeting -> "Meeting"
        }

    companion object {
        fun fromResourceName(name: String): IcStatus? =
            entries.find { it.resourceName == name }
                ?: when (name) {
                    "StatusUndefined", "Status_availoff" -> Available
                    else -> null
                }
    }
}
