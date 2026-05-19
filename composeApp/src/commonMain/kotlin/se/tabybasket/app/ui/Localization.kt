package se.tabybasket.app.ui

import androidx.compose.runtime.staticCompositionLocalOf
import se.tabybasket.app.domain.AppLanguage
import se.tabybasket.app.domain.AttendanceStatus
import se.tabybasket.app.domain.EventType
import se.tabybasket.app.domain.UserRole

internal val LocalStrings = staticCompositionLocalOf { AppStrings(AppLanguage.EN) }

internal class AppStrings(val language: AppLanguage) {
    private val sv: Boolean get() = language == AppLanguage.SV

    val home get() = if (sv) "Hem" else "Home"
    val calendar get() = if (sv) "Kalender" else "Calendar"
    val teams get() = if (sv) "Lag" else "Teams"
    val more get() = if (sv) "Mer" else "More"

    val localMvpPlatform get() = if (sv) "Lokal MVP · Android + iOS" else "Local MVP · Android + iOS"
    val continueAsRole get() = if (sv) "Fortsätt som roll" else "Continue as a role"
    val firstMvpSavesLocally get() = if (sv)
        "Den första MVP-versionen sparar data på enheten. Synkning med backend kommer i fas 2."
    else
        "This first MVP saves data on the device. Backend sync comes in phase 2."
    val open get() = if (sv) "Öppna" else "Open"

    val welcomeBack get() = if (sv) "Välkommen tillbaka" else "Welcome back"
    val noTeamsAssignedYet get() = if (sv) "Inga lag tilldelade ännu" else "No teams assigned yet"
    val attendance get() = if (sv) "Närvaro" else "Attendance"
    val noEvent get() = if (sv) "Ingen aktivitet" else "No event"
    val teamChat get() = if (sv) "Lagchatt" else "Team Chat"
    val whatsapp get() = "WhatsApp"
    val upcoming get() = if (sv) "Kommande" else "Upcoming"
    val latestNews get() = if (sv) "Senaste nyheter" else "Latest news"
    val calendarSubtitle get() = if (sv) "Träningar, matcher och gemensamma klubbaktiviteter" else "Trainings, matches, and shared club events"
    val teamsSubtitle get() = if (sv) "Dina Täby Basket-grupper" else "Your Täby Basket groups"
    val moreSubtitle get() = if (sv) "Profil, lokal data och appinställningar" else "Profile, local data, and app settings"

    val linkedChildren get() = if (sv) "Kopplade barn" else "Linked children"
    val languageLabel get() = if (sv) "Språk" else "Language"
    val currentLanguage get() = if (sv) "Nuvarande språk" else "Current language"
    val english get() = if (sv) "Engelska" else "English"
    val swedish get() = if (sv) "Svenska" else "Swedish"
    val localMvpMode get() = if (sv) "Lokalt MVP-läge" else "Local MVP mode"
    val localMvpModeBody get() = if (sv)
        "Alla lag, aktiviteter och närvarosvar sparas på den här enheten. I fas 2 kan repository-lagret synkas med en Spring Boot-backend."
    else
        "All teams, events, and attendance are stored on this device. In phase 2, this repository layer can sync with a Spring Boot backend."
    val offline get() = if (sv) "Offline" else "Offline"
    val resetDemoData get() = if (sv) "Återställ demodata" else "Reset demo data"
    val switchRole get() = if (sv) "Byt roll" else "Switch role"

    val back get() = if (sv) "← Tillbaka" else "← Back"
    val time get() = if (sv) "Tid" else "Time"
    val meetUp get() = if (sv) "Samling" else "Meet-up"
    val location get() = if (sv) "Plats" else "Location"
    val note get() = if (sv) "Information" else "Note"
    val openMap get() = if (sv) "Öppna karta" else "Open map"
    val shareWhatsapp get() = if (sv) "Dela i WhatsApp" else "Share WhatsApp"
    val myAttendance get() = if (sv) "Min närvaro" else "My attendance"
    val attendanceList get() = if (sv) "Närvarolista" else "Attendance list"
    val current get() = if (sv) "Nuvarande" else "Current"

    val coming get() = if (sv) "Kommer" else "Coming"
    val cannotComeShort get() = if (sv) "Kan inte" else "Can’t"
    val maybe get() = if (sv) "Kanske" else "Maybe"
    val no get() = if (sv) "Nej" else "No"
    val pending get() = if (sv) "Väntar" else "Pending"
    val players get() = if (sv) "spelare" else "players"
    val openWhatsapp get() = if (sv) "Öppna WhatsApp" else "Open WhatsApp"
    val share get() = if (sv) "Dela" else "Share"
    val noTeams get() = if (sv) "Inga lag" else "No teams"

    fun roleName(role: UserRole): String = when (role) {
        UserRole.PARENT -> if (sv) "Förälder" else "Parent"
        UserRole.TRAINER -> if (sv) "Tränare" else "Trainer"
        UserRole.ADMIN -> if (sv) "Admin" else "Admin"
    }

    fun roleDescription(role: UserRole): String = when (role) {
        UserRole.PARENT -> if (sv) "Se barn och markera närvaro" else "View children and mark attendance"
        UserRole.TRAINER -> if (sv) "Hantera lagaktiviteter och närvaro" else "Manage team events and attendance"
        UserRole.ADMIN -> if (sv) "Hantera klubbdata och alla lag" else "Manage club data and all teams"
    }

    fun eventType(type: EventType): String = when (type) {
        EventType.TRAINING -> if (sv) "Träning" else "Training"
        EventType.MATCH -> if (sv) "Match" else "Match"
        EventType.TOURNAMENT -> if (sv) "Turnering" else "Tournament"
        EventType.CLUB_EVENT -> if (sv) "Klubbaktivitet" else "Club event"
        EventType.MEETING -> if (sv) "Möte" else "Meeting"
    }

    fun attendanceStatus(status: AttendanceStatus): String = when (status) {
        AttendanceStatus.COMING -> if (sv) "Kommer" else "Coming"
        AttendanceStatus.NOT_COMING -> if (sv) "Kan inte komma" else "Can’t come"
        AttendanceStatus.MAYBE -> if (sv) "Kanske" else "Maybe"
        AttendanceStatus.NOT_ANSWERED -> if (sv) "Ej svarat" else "Not answered"
    }

    fun comingCount(value: Int): String = if (sv) "$value kommer" else "$value coming"
    fun pendingCount(value: Int): String = if (sv) "$value väntar" else "$value pending"
}

internal fun stringsFor(language: AppLanguage): AppStrings = AppStrings(language)
