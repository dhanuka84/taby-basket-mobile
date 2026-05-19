package se.tabybasket.app.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import se.tabybasket.app.domain.*
import se.tabybasket.app.platform.KeyValueStore
import se.tabybasket.app.platform.platformKeyValueStore

class LocalAppRepository(
    private val store: KeyValueStore = platformKeyValueStore()
) {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun loadState(): AppState {
        val saved = store.getString(APP_STATE_KEY)
        return if (saved.isNullOrBlank()) {
            SeedData.initialState().also(::saveState)
        } else {
            runCatching { json.decodeFromString<AppState>(saved) }
                .getOrElse { SeedData.initialState().also(::saveState) }
        }
    }

    fun saveState(state: AppState) {
        store.putString(APP_STATE_KEY, json.encodeToString(state))
    }

    fun reset(): AppState {
        val state = SeedData.initialState()
        saveState(state)
        return state
    }

    fun selectUser(state: AppState, userId: String): AppState =
        state.copy(selectedUserId = userId).also(::saveState)

    fun setLanguage(state: AppState, language: AppLanguage): AppState =
        state.copy(selectedLanguage = language).also(::saveState)

    fun currentUser(state: AppState): User? =
        state.users.firstOrNull { it.id == state.selectedUserId }

    fun teamsForUser(state: AppState, user: User): List<Team> = when (user.role) {
        UserRole.ADMIN -> state.teams
        UserRole.TRAINER -> state.teams.filter { user.id in it.trainerUserIds }
        UserRole.PARENT -> {
            val childIds = state.players
                .filter { user.id in it.guardianUserIds }
                .map { it.id }
                .toSet()
            state.teams.filter { team -> team.playerIds.any { it in childIds } }
        }
    }

    fun childrenForParent(state: AppState, user: User): List<Player> =
        state.players.filter { user.id in it.guardianUserIds }

    fun eventsForUser(state: AppState, user: User): List<Event> {
        val teamIds = teamsForUser(state, user).map { it.id }.toSet()
        val eventIds = state.participants
            .filter { it.teamId != null && it.teamId in teamIds }
            .map { it.eventId }
            .toSet()
        return state.events.filter { it.id in eventIds }
    }

    fun participantsForEvent(state: AppState, eventId: String): List<EventParticipant> =
        state.participants.filter { it.eventId == eventId }

    fun teamNamesForEvent(state: AppState, eventId: String): String {
        val participants = participantsForEvent(state, eventId)
        return participants.joinToString(" · ") { participant ->
            when (participant.participantType) {
                ParticipantType.INTERNAL_TEAM -> state.teams.firstOrNull { it.id == participant.teamId }?.name.orEmpty()
                ParticipantType.EXTERNAL_TEAM -> participant.externalTeamName.orEmpty()
            }
        }.ifBlank { "No teams" }
    }

    fun attendanceForEvent(state: AppState, eventId: String): List<Attendance> =
        state.attendance.filter { it.eventId == eventId }

    fun updateAttendance(
        state: AppState,
        eventId: String,
        playerId: String,
        teamId: String,
        status: AttendanceStatus,
        updatedByUserId: String
    ): AppState {
        val existing = state.attendance.firstOrNull {
            it.eventId == eventId && it.playerId == playerId && it.teamId == teamId
        }

        val updatedRecord = existing?.copy(
            status = status,
            updatedByUserId = updatedByUserId
        ) ?: Attendance(
            id = "attendance-$eventId-$playerId-$teamId",
            eventId = eventId,
            playerId = playerId,
            teamId = teamId,
            status = status,
            updatedByUserId = updatedByUserId
        )

        val updatedAttendance = if (existing == null) {
            state.attendance + updatedRecord
        } else {
            state.attendance.map { record ->
                if (record.id == existing.id) updatedRecord else record
            }
        }

        return state.copy(attendance = updatedAttendance).also(::saveState)
    }

    fun summaryForEvent(state: AppState, eventId: String): AttendanceSummary {
        val attendance = attendanceForEvent(state, eventId)
        return AttendanceSummary(
            coming = attendance.count { it.status == AttendanceStatus.COMING },
            notComing = attendance.count { it.status == AttendanceStatus.NOT_COMING },
            maybe = attendance.count { it.status == AttendanceStatus.MAYBE },
            notAnswered = attendance.count { it.status == AttendanceStatus.NOT_ANSWERED }
        )
    }

    private companion object {
        const val APP_STATE_KEY = "taby_basket_app_state"
    }
}

data class AttendanceSummary(
    val coming: Int,
    val notComing: Int,
    val maybe: Int,
    val notAnswered: Int
)
