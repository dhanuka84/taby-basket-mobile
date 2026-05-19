package se.tabybasket.app.data

import se.tabybasket.app.domain.*

object SeedData {
    fun initialState(): AppState {
        val club = Club(
            id = "club-taby-basket",
            name = "Täby Basket",
            address = "Byängshallen, Marknadsvägen 303, Täby",
            websiteUrl = "https://tabybasket.myclub.se"
        )

        val parent = User(
            id = "user-parent",
            name = "Sample Parent",
            email = "parent@example.com",
            role = UserRole.PARENT
        )
        val trainer = User(
            id = "user-trainer",
            name = "Coach Lina",
            email = "trainer@example.com",
            role = UserRole.TRAINER
        )
        val admin = User(
            id = "user-admin",
            name = "Club Admin",
            email = "admin@example.com",
            role = UserRole.ADMIN
        )

        val playerLeo = Player(
            id = "player-leo",
            fullName = "Leo Andersson",
            birthYear = 2017,
            guardianUserIds = listOf(parent.id)
        )
        val playerMaja = Player(
            id = "player-maja",
            fullName = "Maja Nilsson",
            birthYear = 2016,
            guardianUserIds = listOf(parent.id)
        )
        val playerNoah = Player(
            id = "player-noah",
            fullName = "Noah Berg",
            birthYear = 2017,
            guardianUserIds = emptyList()
        )

        val p2017 = Team(
            id = "team-p2017-green",
            name = "P2017 Grön",
            ageGroup = "Pojkar 2017",
            season = "2025/2026",
            trainerUserIds = listOf(trainer.id),
            playerIds = listOf(playerLeo.id, playerNoah.id),
            whatsappGroupUrl = "https://chat.whatsapp.com/example-p2017-green"
        )
        val p2016 = Team(
            id = "team-p2016-white",
            name = "P2016 Vit",
            ageGroup = "Pojkar 2016",
            season = "2025/2026",
            trainerUserIds = listOf(trainer.id),
            playerIds = listOf(playerMaja.id),
            whatsappGroupUrl = "https://chat.whatsapp.com/example-p2016-white"
        )

        val training = Event(
            id = "event-training-1",
            title = "Sunday Training",
            type = EventType.TRAINING,
            startText = "Sun 24 May · 17:15",
            endText = "18:15",
            location = "Tibblehallen",
            meetingTimeText = "17:00",
            description = "Bring indoor shoes, water bottle, and a basketball.",
            createdByUserId = trainer.id
        )
        val match = Event(
            id = "event-match-1",
            title = "Täby Basket vs Danderyd Basket",
            type = EventType.MATCH,
            startText = "Sat 30 May · 11:00",
            endText = "12:15",
            location = "Byängshallen",
            meetingTimeText = "10:15",
            description = "Home match. Parents helping with score table should arrive 10:00.",
            createdByUserId = trainer.id
        )
        val sharedTraining = Event(
            id = "event-shared-skills",
            title = "Shared Skills Training",
            type = EventType.TRAINING,
            startText = "Wed 3 Jun · 18:00",
            endText = "19:30",
            location = "Byängshallen",
            meetingTimeText = "17:45",
            description = "Joint skills session for two Täby teams. Focus: ball handling and finishing.",
            createdByUserId = admin.id
        )

        val participants = listOf(
            EventParticipant(
                id = "participant-training-p2017",
                eventId = training.id,
                participantType = ParticipantType.INTERNAL_TEAM,
                teamId = p2017.id,
                role = ParticipantRole.PARTICIPANT
            ),
            EventParticipant(
                id = "participant-match-home",
                eventId = match.id,
                participantType = ParticipantType.INTERNAL_TEAM,
                teamId = p2017.id,
                role = ParticipantRole.HOME
            ),
            EventParticipant(
                id = "participant-match-away",
                eventId = match.id,
                participantType = ParticipantType.EXTERNAL_TEAM,
                externalTeamName = "Danderyd Basket",
                role = ParticipantRole.AWAY
            ),
            EventParticipant(
                id = "participant-shared-p2017",
                eventId = sharedTraining.id,
                participantType = ParticipantType.INTERNAL_TEAM,
                teamId = p2017.id,
                role = ParticipantRole.PARTICIPANT
            ),
            EventParticipant(
                id = "participant-shared-p2016",
                eventId = sharedTraining.id,
                participantType = ParticipantType.INTERNAL_TEAM,
                teamId = p2016.id,
                role = ParticipantRole.PARTICIPANT
            )
        )

        val attendance = listOf(
            Attendance(
                id = "attendance-training-leo",
                eventId = training.id,
                playerId = playerLeo.id,
                teamId = p2017.id,
                status = AttendanceStatus.NOT_ANSWERED,
                updatedByUserId = parent.id
            ),
            Attendance(
                id = "attendance-training-noah",
                eventId = training.id,
                playerId = playerNoah.id,
                teamId = p2017.id,
                status = AttendanceStatus.COMING,
                updatedByUserId = trainer.id
            ),
            Attendance(
                id = "attendance-match-leo",
                eventId = match.id,
                playerId = playerLeo.id,
                teamId = p2017.id,
                status = AttendanceStatus.NOT_ANSWERED,
                updatedByUserId = parent.id
            ),
            Attendance(
                id = "attendance-shared-leo",
                eventId = sharedTraining.id,
                playerId = playerLeo.id,
                teamId = p2017.id,
                status = AttendanceStatus.MAYBE,
                updatedByUserId = parent.id
            ),
            Attendance(
                id = "attendance-shared-maja",
                eventId = sharedTraining.id,
                playerId = playerMaja.id,
                teamId = p2016.id,
                status = AttendanceStatus.NOT_ANSWERED,
                updatedByUserId = parent.id
            )
        )

        val announcements = listOf(
            Announcement(
                id = "announcement-1",
                teamId = p2017.id,
                title = "Remember water bottles",
                body = "Please bring a filled water bottle to Sunday training.",
                createdByUserId = trainer.id,
                createdAtText = "Today"
            ),
            Announcement(
                id = "announcement-2",
                teamId = null,
                title = "Club day coming soon",
                body = "More details will be shared about Täby Basket club day.",
                createdByUserId = admin.id,
                createdAtText = "Yesterday"
            )
        )

        return AppState(
            selectedUserId = null,
            club = club,
            users = listOf(parent, trainer, admin),
            players = listOf(playerLeo, playerMaja, playerNoah),
            teams = listOf(p2017, p2016),
            events = listOf(training, match, sharedTraining),
            participants = participants,
            attendance = attendance,
            announcements = announcements
        )
    }
}
