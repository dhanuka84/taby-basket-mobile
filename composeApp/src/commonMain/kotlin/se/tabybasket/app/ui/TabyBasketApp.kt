package se.tabybasket.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import se.tabybasket.app.data.LocalAppRepository
import se.tabybasket.app.domain.*
import se.tabybasket.app.platform.encodeUrlComponent
import se.tabybasket.app.platform.openExternalUrl

private val Cream = Color(0xFFFFF7EA)
private val PrimaryRed = Color(0xFFC8102E)
private val ClubNavy = Color(0xFF123B5D)
private val BasketOrange = Color(0xFFE98222)
private val SoftOrange = Color(0xFFFFE2C2)
private val SoftRed = Color(0xFFFFE4E8)
private val CardWhite = Color(0xFFFFFCF7)

private enum class AppTab(val label: String) {
    HOME("Home"),
    CALENDAR("Calendar"),
    TEAMS("Teams"),
    MORE("More")
}

@Composable
fun TabyBasketApp() {
    val repository = remember { LocalAppRepository() }
    var state by remember { mutableStateOf(repository.loadState()) }
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedEventId by remember { mutableStateOf<String?>(null) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PrimaryRed,
            secondary = BasketOrange,
            background = Cream,
            surface = CardWhite,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = ClubNavy,
            onSurface = ClubNavy
        )
    ) {
        CompositionLocalProvider(LocalStrings provides stringsFor(state.selectedLanguage)) {
            val user = repository.currentUser(state)
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Cream
            ) {
                if (user == null) {
                    RoleLoginScreen(
                        state = state,
                        onUserSelected = { userId ->
                            state = repository.selectUser(state, userId)
                        }
                    )
                } else {
                    if (selectedEventId != null) {
                        val event = state.events.firstOrNull { it.id == selectedEventId }
                        if (event == null) {
                            selectedEventId = null
                        } else {
                            EventDetailsScreen(
                                state = state,
                                user = user,
                                event = event,
                                repository = repository,
                                onBack = { selectedEventId = null },
                                onStateChanged = { state = it }
                            )
                        }
                    } else {
                        MainShell(
                            state = state,
                            user = user,
                            selectedTab = selectedTab,
                            onTabSelected = { selectedTab = it },
                            repository = repository,
                            onOpenEvent = { selectedEventId = it },
                            onLogout = {
                                state = repository.selectUser(state, "")
                                selectedTab = AppTab.HOME
                                selectedEventId = null
                            },
                            onResetDemoData = {
                                state = repository.reset()
                                selectedTab = AppTab.HOME
                                selectedEventId = null
                            },
                            onLanguageSelected = { language ->
                                state = repository.setLanguage(state, language)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleLoginScreen(
    state: AppState,
    onUserSelected: (String) -> Unit
) {
    val t = LocalStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ClubHeader(clubName = state.club.name, subtitle = t.localMvpPlatform)
            Text(
                text = t.continueAsRole,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = ClubNavy,
                modifier = Modifier.padding(top = 20.dp)
            )
            Text(
                text = t.firstMvpSavesLocally,
                color = ClubNavy.copy(alpha = 0.72f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(state.users) { user ->
            RoleCard(user = user, onClick = { onUserSelected(user.id) })
        }
    }
}

@Composable
private fun RoleCard(user: User, onClick: () -> Unit) {
    val t = LocalStrings.current
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoleBadge(role = user.role)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(user.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(user.email, color = ClubNavy.copy(alpha = 0.68f))
                Text(t.roleDescription(user.role), color = BasketOrange, fontSize = 13.sp)
            }
            Text(t.open, color = PrimaryRed, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MainShell(
    state: AppState,
    user: User,
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    repository: LocalAppRepository,
    onOpenEvent: (String) -> Unit,
    onLogout: () -> Unit,
    onResetDemoData: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = CardWhite) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { onTabSelected(tab) },
                        icon = { Text(tabIcon(tab), fontSize = 20.sp) },
                        label = { Text(tabLabel(tab)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryRed,
                            selectedTextColor = PrimaryRed,
                            indicatorColor = SoftRed,
                            unselectedIconColor = ClubNavy.copy(alpha = 0.55f),
                            unselectedTextColor = ClubNavy.copy(alpha = 0.55f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                AppTab.HOME -> HomeScreen(state, user, repository, onOpenEvent)
                AppTab.CALENDAR -> CalendarScreen(state, user, repository, onOpenEvent)
                AppTab.TEAMS -> TeamsScreen(state, user, repository)
                AppTab.MORE -> MoreScreen(state, user, repository, onLogout, onResetDemoData, onLanguageSelected)
            }
        }
    }
}

@Composable
private fun HomeScreen(
    state: AppState,
    user: User,
    repository: LocalAppRepository,
    onOpenEvent: (String) -> Unit
) {
    val t = LocalStrings.current
    val events = repository.eventsForUser(state, user)
    val teams = repository.teamsForUser(state, user)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ClubHeader(
                clubName = state.club.name,
                subtitle = "${user.name} · ${t.roleName(user.role)}"
            )
        }

        item {
            HeroCard(user = user, teams = teams)
        }

        item {
            QuickActions(
                teams = teams,
                nextEvent = events.firstOrNull(),
                onOpenEvent = onOpenEvent
            )
        }

        item {
            SectionTitle(t.upcoming)
        }
        items(events.take(3)) { event ->
            EventCard(
                state = state,
                event = event,
                repository = repository,
                onOpenEvent = onOpenEvent
            )
        }

        item {
            SectionTitle(t.latestNews)
        }
        items(state.announcements.take(3)) { announcement ->
            SimpleInfoCard(
                title = announcement.title,
                body = announcement.body,
                badge = announcement.createdAtText
            )
        }
    }
}

@Composable
private fun CalendarScreen(
    state: AppState,
    user: User,
    repository: LocalAppRepository,
    onOpenEvent: (String) -> Unit
) {
    val t = LocalStrings.current
    val events = repository.eventsForUser(state, user)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTitle(t.calendar, t.calendarSubtitle)
        }
        items(events) { event ->
            EventCard(
                state = state,
                event = event,
                repository = repository,
                onOpenEvent = onOpenEvent
            )
        }
    }
}

@Composable
private fun TeamsScreen(
    state: AppState,
    user: User,
    repository: LocalAppRepository
) {
    val t = LocalStrings.current
    val teams = repository.teamsForUser(state, user)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTitle(t.teams, t.teamsSubtitle)
        }
        items(teams) { team ->
            TeamCard(team = team, state = state)
        }
    }
}

@Composable
private fun MoreScreen(
    state: AppState,
    user: User,
    repository: LocalAppRepository,
    onLogout: () -> Unit,
    onResetDemoData: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit
) {
    val t = LocalStrings.current
    val children = if (user.role == UserRole.PARENT) repository.childrenForParent(state, user) else emptyList()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTitle(t.more, t.moreSubtitle)
        }
        item {
            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(user.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(user.email, color = ClubNavy.copy(alpha = 0.68f))
                    AssistChip(onClick = {}, label = { Text(t.roleName(user.role)) })
                    if (children.isNotEmpty()) {
                        Text(t.linkedChildren, fontWeight = FontWeight.SemiBold)
                        children.forEach { Text("• ${it.fullName} (${it.birthYear})") }
                    }
                }
            }
        }

        item {
            LanguageSelector(
                selectedLanguage = state.selectedLanguage,
                onLanguageSelected = onLanguageSelected
            )
        }
        item {
            SimpleInfoCard(
                title = t.localMvpMode,
                body = t.localMvpModeBody,
                badge = t.offline
            )
        }
        item {
            Button(
                onClick = onResetDemoData,
                colors = ButtonDefaults.buttonColors(containerColor = BasketOrange),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(t.resetDemoData)
            }
        }
        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(t.switchRole)
            }
        }
    }
}

@Composable
private fun EventDetailsScreen(
    state: AppState,
    user: User,
    event: Event,
    repository: LocalAppRepository,
    onBack: () -> Unit,
    onStateChanged: (AppState) -> Unit
) {
    val t = LocalStrings.current
    val participants = repository.participantsForEvent(state, event.id)
    val summary = repository.summaryForEvent(state, event.id)
    val eventTeams = participants.mapNotNull { it.teamId }.toSet()
    val userChildren = repository.childrenForParent(state, user)
        .filter { child -> state.teams.any { it.id in eventTeams && child.id in it.playerIds } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            TextButton(onClick = onBack) { Text(t.back) }
            TypeChip(event.type)
            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = ClubNavy)
            Text(repository.teamNamesForEvent(state, event.id), color = BasketOrange, fontWeight = FontWeight.SemiBold)
        }
        item {
            ElevatedCard(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailRow(t.time, "${event.startText} - ${event.endText}")
                    event.meetingTimeText?.let { DetailRow(t.meetUp, it) }
                    DetailRow(t.location, event.location)
                    DetailRow(t.note, event.description)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { openExternalUrl("https://maps.google.com/?q=${encodeUrlComponent(event.location)}") },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(t.openMap)
                }
                OutlinedButton(
                    onClick = {
                        val message = "${event.title}\n${event.startText} - ${event.endText}\n${event.location}\n${event.description}"
                        openExternalUrl("https://wa.me/?text=${encodeUrlComponent(message)}")
                    },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(t.shareWhatsapp)
                }
            }
        }
        item {
            AttendanceSummaryCard(summary)
        }

        if (user.role == UserRole.PARENT) {
            item { SectionTitle(t.myAttendance) }
            items(userChildren) { child ->
                val teamId = state.teams.firstOrNull { it.id in eventTeams && child.id in it.playerIds }?.id
                if (teamId != null) {
                    ParentAttendanceCard(
                        state = state,
                        child = child,
                        event = event,
                        teamId = teamId,
                        onStatusSelected = { status ->
                            onStateChanged(
                                repository.updateAttendance(
                                    state = state,
                                    eventId = event.id,
                                    playerId = child.id,
                                    teamId = teamId,
                                    status = status,
                                    updatedByUserId = user.id
                                )
                            )
                        }
                    )
                }
            }
        } else {
            item { SectionTitle(t.attendanceList) }
            val attendance = repository.attendanceForEvent(state, event.id)
            items(attendance) { record ->
                val player = state.players.firstOrNull { it.id == record.playerId }
                val team = state.teams.firstOrNull { it.id == record.teamId }
                if (player != null && team != null) {
                    AttendanceRow(player = player, team = team, status = record.status)
                }
            }
        }
    }
}

@Composable
private fun ClubHeader(clubName: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(PrimaryRed),
            contentAlignment = Alignment.Center
        ) {
            Text("TB", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(clubName, fontWeight = FontWeight.Black, fontSize = 26.sp, color = ClubNavy)
            Text(subtitle, color = ClubNavy.copy(alpha = 0.64f))
        }
    }
}

@Composable
private fun HeroCard(user: User, teams: List<Team>) {
    val t = LocalStrings.current
    ElevatedCard(
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = PrimaryRed),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(t.welcomeBack, color = Color.White.copy(alpha = 0.78f))
            Text(user.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Text(
                text = teams.joinToString { it.name }.ifBlank { t.noTeamsAssignedYet },
                color = SoftOrange,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActions(
    teams: List<Team>,
    nextEvent: Event?,
    onOpenEvent: (String) -> Unit
) {
    val t = LocalStrings.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ActionCard(
            title = t.attendance,
            subtitle = nextEvent?.startText ?: t.noEvent,
            modifier = Modifier.weight(1f),
            onClick = { nextEvent?.let { onOpenEvent(it.id) } }
        )
        ActionCard(
            title = t.teamChat,
            subtitle = t.whatsapp,
            modifier = Modifier.weight(1f),
            onClick = { teams.firstOrNull()?.let { openExternalUrl(it.whatsappGroupUrl) } }
        )
    }
}

@Composable
private fun ActionCard(title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
        modifier = modifier.height(112.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontWeight = FontWeight.Bold, color = ClubNavy)
            Text(subtitle, color = BasketOrange, fontSize = 13.sp)
        }
    }
}

@Composable
private fun EventCard(
    state: AppState,
    event: Event,
    repository: LocalAppRepository,
    onOpenEvent: (String) -> Unit
) {
    val t = LocalStrings.current
    val summary = repository.summaryForEvent(state, event.id)
    ElevatedCard(
        onClick = { onOpenEvent(event.id) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TypeChip(event.type)
                Spacer(Modifier.weight(1f))
                Text(event.startText, color = ClubNavy.copy(alpha = 0.72f), fontSize = 13.sp)
            }
            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = ClubNavy)
            Text(repository.teamNamesForEvent(state, event.id), color = BasketOrange, fontSize = 14.sp)
            Text(event.location, color = ClubNavy.copy(alpha = 0.68f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniPill(t.comingCount(summary.coming), SoftRed)
                MiniPill(t.pendingCount(summary.notAnswered), SoftOrange)
            }
        }
    }
}

@Composable
private fun TeamCard(team: Team, state: AppState) {
    val t = LocalStrings.current
    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(team.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("${team.ageGroup} · ${team.season}", color = ClubNavy.copy(alpha = 0.68f))
            Text("${team.playerIds.size} ${t.players}", color = BasketOrange)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { openExternalUrl(team.whatsappGroupUrl) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(t.openWhatsapp)
                }
                OutlinedButton(
                    onClick = {
                        val players = team.playerIds.mapNotNull { id -> state.players.firstOrNull { it.id == id }?.fullName }
                        openExternalUrl("https://wa.me/?text=${encodeUrlComponent("${team.name} players: ${players.joinToString()}")}")
                    },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(t.share)
                }
            }
        }
    }
}

@Composable
private fun ParentAttendanceCard(
    state: AppState,
    child: Player,
    event: Event,
    teamId: String,
    onStatusSelected: (AttendanceStatus) -> Unit
) {
    val t = LocalStrings.current
    val current = state.attendance.firstOrNull {
        it.eventId == event.id && it.playerId == child.id && it.teamId == teamId
    }?.status ?: AttendanceStatus.NOT_ANSWERED

    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(child.fullName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("${t.current}: ${t.attendanceStatus(current)}", color = BasketOrange)
                }
                StatusDot(current)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AttendanceStatusButton(t.coming, current == AttendanceStatus.COMING) {
                    onStatusSelected(AttendanceStatus.COMING)
                }
                AttendanceStatusButton(t.cannotComeShort, current == AttendanceStatus.NOT_COMING) {
                    onStatusSelected(AttendanceStatus.NOT_COMING)
                }
                AttendanceStatusButton(t.maybe, current == AttendanceStatus.MAYBE) {
                    onStatusSelected(AttendanceStatus.MAYBE)
                }
            }
        }
    }
}

@Composable
private fun AttendanceStatusButton(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)) {
            Text(label)
        }
    } else {
        OutlinedButton(onClick = onClick, shape = RoundedCornerShape(16.dp)) {
            Text(label)
        }
    }
}

@Composable
private fun AttendanceSummaryCard(summary: se.tabybasket.app.data.AttendanceSummary) {
    val t = LocalStrings.current
    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryNumber(t.coming, summary.coming, Modifier.weight(1f))
            SummaryNumber(t.maybe, summary.maybe, Modifier.weight(1f))
            SummaryNumber(t.no, summary.notComing, Modifier.weight(1f))
            SummaryNumber(t.pending, summary.notAnswered, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SummaryNumber(label: String, value: Int, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), fontWeight = FontWeight.Bold, fontSize = 22.sp, color = PrimaryRed)
        Text(label, fontSize = 12.sp, color = ClubNavy.copy(alpha = 0.64f))
    }
}

@Composable
private fun AttendanceRow(player: Player, team: Team, status: AttendanceStatus) {
    val t = LocalStrings.current
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(player.fullName, fontWeight = FontWeight.SemiBold)
                Text(team.name, color = ClubNavy.copy(alpha = 0.6f), fontSize = 13.sp)
            }
            AssistChip(onClick = {}, label = { Text(t.attendanceStatus(status)) })
        }
    }
}


@Composable
private fun LanguageSelector(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit
) {
    val t = LocalStrings.current
    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(t.languageLabel, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ClubNavy)
            Text("${t.currentLanguage}: ${if (selectedLanguage == AppLanguage.SV) t.swedish else t.english}", color = ClubNavy.copy(alpha = 0.68f))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LanguageButton(
                    label = t.english,
                    selected = selectedLanguage == AppLanguage.EN,
                    modifier = Modifier.weight(1f),
                    onClick = { onLanguageSelected(AppLanguage.EN) }
                )
                LanguageButton(
                    label = t.swedish,
                    selected = selectedLanguage == AppLanguage.SV,
                    modifier = Modifier.weight(1f),
                    onClick = { onLanguageSelected(AppLanguage.SV) }
                )
            }
        }
    }
}

@Composable
private fun LanguageButton(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
        ) {
            Text(label)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(label)
        }
    }
}

@Composable
private fun SimpleInfoCard(title: String, body: String, badge: String) {
    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CardWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                MiniPill(badge, SoftRed)
            }
            Text(body, color = ClubNavy.copy(alpha = 0.72f))
        }
    }
}

@Composable
private fun ScreenTitle(title: String, subtitle: String) {
    Column(Modifier.padding(top = 8.dp, bottom = 4.dp)) {
        Text(title, fontWeight = FontWeight.Black, fontSize = 30.sp, color = ClubNavy)
        Text(subtitle, color = ClubNavy.copy(alpha = 0.68f))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        color = ClubNavy,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, color = BasketOrange, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = ClubNavy)
    }
}

@Composable
private fun TypeChip(type: EventType) {
    AssistChip(
        onClick = {},
        label = { Text(LocalStrings.current.eventType(type)) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = when (type) {
                EventType.MATCH -> SoftOrange
                else -> SoftRed
            },
            labelColor = ClubNavy
        )
    )
}

@Composable
private fun MiniPill(text: String, color: Color) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(50)).background(color).padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, fontSize = 12.sp, color = ClubNavy)
    }
}

@Composable
private fun RoleBadge(role: UserRole) {
    Box(
        modifier = Modifier.size(48.dp).clip(CircleShape).background(roleColor(role)),
        contentAlignment = Alignment.Center
    ) {
        Text(LocalStrings.current.roleName(role).take(1), color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StatusDot(status: AttendanceStatus) {
    Box(
        modifier = Modifier.size(18.dp).clip(CircleShape).background(statusColor(status))
    )
}

private fun roleColor(role: UserRole): Color = when (role) {
    UserRole.PARENT -> PrimaryRed
    UserRole.TRAINER -> BasketOrange
    UserRole.ADMIN -> ClubNavy
}

private fun statusColor(status: AttendanceStatus): Color = when (status) {
    AttendanceStatus.COMING -> PrimaryRed
    AttendanceStatus.NOT_COMING -> Color(0xFFD9534F)
    AttendanceStatus.MAYBE -> BasketOrange
    AttendanceStatus.NOT_ANSWERED -> Color(0xFF9AA39E)
}


@Composable
private fun tabLabel(tab: AppTab): String {
    val t = LocalStrings.current
    return when (tab) {
        AppTab.HOME -> t.home
        AppTab.CALENDAR -> t.calendar
        AppTab.TEAMS -> t.teams
        AppTab.MORE -> t.more
    }
}

private fun tabIcon(tab: AppTab): String = when (tab) {
    AppTab.HOME -> "🏀"
    AppTab.CALENDAR -> "📅"
    AppTab.TEAMS -> "👥"
    AppTab.MORE -> "☰"
}
