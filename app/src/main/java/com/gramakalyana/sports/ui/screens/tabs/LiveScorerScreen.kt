package com.gramakalyana.sports.ui.screens.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gramakalyana.sports.data.AppDatabase
import com.gramakalyana.sports.data.entity.Match
import com.gramakalyana.sports.data.entity.Player
import com.gramakalyana.sports.data.entity.ScoreEvent
import com.gramakalyana.sports.data.entity.Team
import com.gramakalyana.sports.data.entity.Tournament
import com.gramakalyana.sports.ui.viewmodel.LiveScorerViewModel
import com.gramakalyana.sports.ui.viewmodel.LiveScorerViewModelFactory

enum class ScorerState { SELECT_TOURNAMENT, SELECT_MATCH, SCORING_DASHBOARD }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScorerScreen(isLoggedIn: Boolean = false, onLoginClick: () -> Unit = {}) {
    // Auth gate: show locked screen if not logged in
    if (!isLoggedIn) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Card(
                modifier = Modifier.padding(32.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "🔒 Scorer Login Required",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        "Only a logged-in scorer can change the score for a match.",
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Button(
                        onClick = onLoginClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                            disabledContainerColor = MaterialTheme.colorScheme.error,
                            disabledContentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("Login to Score", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val factory = remember { 
        LiveScorerViewModelFactory(
            database.tournamentDao(), 
            database.teamDao(), 
            database.matchDao(),
            database.scoreEventDao(),
            database.playerDao()
        ) 
    }
    val viewModel: LiveScorerViewModel = viewModel(factory = factory)
    
    val tournaments by viewModel.tournaments.collectAsState(initial = emptyList())
    val matches by viewModel.matchesForSelectedTournament.collectAsState(initial = emptyList())
    val teams by viewModel.teamsForSelectedTournament.collectAsState(initial = emptyList())
    val currentMatch by viewModel.currentMatch.collectAsState(initial = null)
    
    val playersTeam1 by viewModel.playersTeam1.collectAsState(initial = emptyList())
    val playersTeam2 by viewModel.playersTeam2.collectAsState(initial = emptyList())
    val recentEvents by viewModel.recentEvents.collectAsState(initial = emptyList())

    var currentState by remember { mutableStateOf(ScorerState.SELECT_TOURNAMENT) }

    when (currentState) {
        ScorerState.SELECT_TOURNAMENT -> {
            ScorerTournamentsView(
                tournaments = tournaments,
                onTournamentSelected = { id -> 
                    viewModel.selectTournament(id)
                    currentState = ScorerState.SELECT_MATCH
                }
            )
        }
        ScorerState.SELECT_MATCH -> {
            ScorerMatchesView(
                matches = matches,
                teams = teams,
                onBack = { currentState = ScorerState.SELECT_TOURNAMENT },
                onMatchSelected = { id ->
                    viewModel.selectMatch(id)
                    currentState = ScorerState.SCORING_DASHBOARD
                },
                onStartNewMatch = { t1, t2 ->
                    viewModel.startNewMatch(t1, t2)
                    currentState = ScorerState.SCORING_DASHBOARD
                }
            )
        }
        ScorerState.SCORING_DASHBOARD -> {
            currentMatch?.let { match ->
                val team1 = teams.find { it.id == match.team1Id }
                val team2 = teams.find { it.id == match.team2Id }
                if (team1 != null && team2 != null) {
                    ScoringDashboardView(
                        match = match,
                        team1 = team1,
                        team2 = team2,
                        playersTeam1 = playersTeam1,
                        playersTeam2 = playersTeam2,
                        recentEvents = recentEvents,
                        onBack = {
                            viewModel.selectMatch(null)
                            currentState = ScorerState.SELECT_MATCH
                        },
                        onAddPoints = { teamNum, pts, event, playerId ->
                            viewModel.addPoints(match, teamNum, pts, event, playerId)
                        }
                    )
                } else {
                    Text("Loading teams...")
                }
            } ?: Text("Loading match...")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScorerTournamentsView(tournaments: List<Tournament>, onTournamentSelected: (Long) -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Select Tournament to Score") }) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            items(tournaments) { t ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { onTournamentSelected(t.id) }
                ) {
                    Text(t.name, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScorerMatchesView(
    matches: List<Match>,
    teams: List<Team>,
    onBack: () -> Unit,
    onMatchSelected: (Long) -> Unit,
    onStartNewMatch: (Long, Long) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var team1Id by remember { mutableStateOf<Long?>(null) }
    var team2Id by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Matches") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) { Text("+") }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (matches.isEmpty()) {
                Text("No matches found. Tap + to start a new match.", modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn {
                    items(matches) { m ->
                        val t1 = teams.find { it.id == m.team1Id }?.name ?: "Team 1"
                        val t2 = teams.find { it.id == m.team2Id }?.name ?: "Team 2"
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { onMatchSelected(m.id) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("$t1 vs $t2", style = MaterialTheme.typography.titleLarge)
                                Text("Status: ${m.status}")
                                Text("Score: ${m.team1Score} - ${m.team2Score}")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Start New Match") },
            text = {
                Column {
                    Text("Select Team 1:")
                    LazyColumn(modifier = Modifier.height(100.dp)) {
                        items(teams) { t ->
                            Text(t.name, modifier = Modifier.clickable { team1Id = t.id }.padding(4.dp), 
                                 color = if(team1Id == t.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Select Team 2:")
                    LazyColumn(modifier = Modifier.height(100.dp)) {
                        items(teams) { t ->
                            Text(t.name, modifier = Modifier.clickable { team2Id = t.id }.padding(4.dp),
                                 color = if(team2Id == t.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (team1Id != null && team2Id != null && team1Id != team2Id) {
                        onStartNewMatch(team1Id!!, team2Id!!)
                        showDialog = false
                    }
                }) { Text("Start") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoringDashboardView(
    match: Match,
    team1: Team,
    team2: Team,
    playersTeam1: List<Player>,
    playersTeam2: List<Player>,
    recentEvents: List<ScoreEvent>,
    onBack: () -> Unit,
    onAddPoints: (Int, Int, String, Long?) -> Unit
) {
    var showPlayerSelectDialog by remember { mutableStateOf(false) }
    var pendingTeam by remember { mutableStateOf(1) }
    var pendingPoints by remember { mutableStateOf(1) }
    var pendingEvent by remember { mutableStateOf("") }
    
    val pendingPlayersList = if (pendingTeam == 1) playersTeam1 else playersTeam2

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Scorer") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().background(Color(0xFF121212)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // High Contrast Scoreboard Header
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(team1.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                        Text(match.team1Score.toString(), fontSize = 48.sp, fontWeight = FontWeight.Black, color = Color(0xFF03DAC5))
                    }
                    Text("VS", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(team2.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                        Text(match.team2Score.toString(), fontSize = 48.sp, fontWeight = FontWeight.Black, color = Color(0xFF03DAC5))
                    }
                }
            }

            // Recent Events
            if (recentEvents.isNotEmpty()) {
                Text("Recent Scores", color = Color.LightGray, modifier = Modifier.padding(8.dp))
                val lastTwo = recentEvents.takeLast(2).reversed()
                lastTwo.forEach { event ->
                    val teamName = if (event.teamId == team1.id) team1.name else team2.name
                    val playersList = if (event.teamId == team1.id) playersTeam1 else playersTeam2
                    val playerName = playersList.find { it.id == event.playerId }?.name ?: "Team Point"
                    
                    Text("$teamName +${event.points} ($playerName)", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Scoring Controls
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                // Team 1 Controls
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Score for ${team1.name}", color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { 
                        pendingTeam = 1; pendingPoints = 1; pendingEvent = "Point"; showPlayerSelectDialog = true 
                    }, modifier = Modifier.width(120.dp).height(60.dp)) { Text("+1 Point", fontSize = 18.sp) }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { 
                        pendingTeam = 1; pendingPoints = 4; pendingEvent = "Boundary"; showPlayerSelectDialog = true 
                    }, modifier = Modifier.width(120.dp)) { Text("+4") }
                    Button(onClick = { 
                        pendingTeam = 1; pendingPoints = 6; pendingEvent = "Six"; showPlayerSelectDialog = true 
                    }, modifier = Modifier.width(120.dp)) { Text("+6") }
                }

                // Team 2 Controls
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Score for ${team2.name}", color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { 
                        pendingTeam = 2; pendingPoints = 1; pendingEvent = "Point"; showPlayerSelectDialog = true 
                    }, modifier = Modifier.width(120.dp).height(60.dp)) { Text("+1 Point", fontSize = 18.sp) }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { 
                        pendingTeam = 2; pendingPoints = 4; pendingEvent = "Boundary"; showPlayerSelectDialog = true 
                    }, modifier = Modifier.width(120.dp)) { Text("+4") }
                    Button(onClick = { 
                        pendingTeam = 2; pendingPoints = 6; pendingEvent = "Six"; showPlayerSelectDialog = true 
                    }, modifier = Modifier.width(120.dp)) { Text("+6") }
                }
            }
        }
    }

    if (showPlayerSelectDialog) {
        AlertDialog(
            onDismissRequest = { showPlayerSelectDialog = false },
            title = { Text("Who Scored?") },
            text = {
                LazyColumn(modifier = Modifier.height(200.dp)) {
                    items(pendingPlayersList) { p ->
                        Text(p.name, modifier = Modifier.fillMaxWidth().clickable {
                            onAddPoints(pendingTeam, pendingPoints, pendingEvent, p.id)
                            showPlayerSelectDialog = false
                        }.padding(16.dp), fontSize = 18.sp)
                    }
                    item {
                        Text("Unknown / Team Point", modifier = Modifier.fillMaxWidth().clickable {
                            onAddPoints(pendingTeam, pendingPoints, pendingEvent, null)
                            showPlayerSelectDialog = false
                        }.padding(16.dp), fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPlayerSelectDialog = false }) { Text("Cancel") }
            }
        )
    }
}
