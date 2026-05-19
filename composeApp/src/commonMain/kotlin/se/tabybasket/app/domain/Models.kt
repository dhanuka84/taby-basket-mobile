package se.tabybasket.app.domain

import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    PARENT,
    TRAINER,
    ADMIN
}

@Serializable
enum class EventType {
    TRAINING,
    MATCH,
    TOURNAMENT,
    CLUB_EVENT,
    MEETING
}

@Serializable
enum class ParticipantType {
    INTERNAL_TEAM,
    EXTERNAL_TEAM
}

@Serializable
enum class ParticipantRole {
    HOME,
    AWAY,
    PARTICIPANT,
    ORGANIZER
}

@Serializable
enum class AttendanceStatus {
    COMING,
    NOT_COMING,
    MAYBE,
    NOT_ANSWERED
}

@Serializable
enum class AppLanguage {
    EN,
    SV
}

@Serializable
data class Club(
    val id: String,
    val name: String,
    val address: String,
    val websiteUrl: String
)

@Serializable
data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole
)

@Serializable
data class Player(
    val id: String,
    val fullName: String,
    val birthYear: Int,
    val guardianUserIds: List<String>
)

@Serializable
data class Team(
    val id: String,
    val name: String,
    val ageGroup: String,
    val season: String,
    val trainerUserIds: List<String>,
    val playerIds: List<String>,
    val whatsappGroupUrl: String
)

@Serializable
data class Event(
    val id: String,
    val title: String,
    val type: EventType,
    val startText: String,
    val endText: String,
    val location: String,
    val meetingTimeText: String? = null,
    val description: String,
    val createdByUserId: String
)

@Serializable
data class EventParticipant(
    val id: String,
    val eventId: String,
    val participantType: ParticipantType,
    val teamId: String? = null,
    val externalTeamName: String? = null,
    val role: ParticipantRole
)

@Serializable
data class Attendance(
    val id: String,
    val eventId: String,
    val playerId: String,
    val teamId: String,
    val status: AttendanceStatus,
    val comment: String = "",
    val updatedByUserId: String
)

@Serializable
data class Announcement(
    val id: String,
    val teamId: String?,
    val title: String,
    val body: String,
    val createdByUserId: String,
    val createdAtText: String
)

@Serializable
data class AppState(
    val selectedUserId: String? = null,
    val selectedLanguage: AppLanguage = AppLanguage.EN,
    val club: Club,
    val users: List<User>,
    val players: List<Player>,
    val teams: List<Team>,
    val events: List<Event>,
    val participants: List<EventParticipant>,
    val attendance: List<Attendance>,
    val announcements: List<Announcement>
)
