# MVP data model

## Roles

```text
PARENT
TRAINER
ADMIN
```

## Important rule

Events are not owned by a single team. They have participants.

```text
Event → EventParticipant → Team / External opponent
```

This supports:

- One-team training
- Shared training across several teams
- Internal club match between two Täby teams
- Match against an external club
- Tournament or club-wide event

## Core entities

```text
Club
User
Player
Team
Event
EventParticipant
Attendance
Announcement
```

## Attendance

Attendance is per event + player + team.

```text
Attendance
- eventId
- playerId
- teamId
- status
- updatedByUserId
```

This matters because the same player can belong to multiple teams.
