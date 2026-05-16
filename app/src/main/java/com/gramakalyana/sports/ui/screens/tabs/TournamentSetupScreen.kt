package com.gramakalyana.sports.ui.screens.tabs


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

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gramakalyana.sports.data.AppDatabase
import com.gramakalyana.sports.data.entity.Player
import com.gramakalyana.sports.data.entity.Team
import com.gramakalyana.sports.data.entity.Tournament
import com.gramakalyana.sports.ui.viewmodel.TournamentSetupViewModel
import com.gramakalyana.sports.ui.viewmodel.TournamentSetupViewModelFactory

enum class SetupState { TOURNAMENTS, TEAMS, PLAYERS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentSetupScreen(isLoggedIn: Boolean, onLoginClick: () -> Unit) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val factory = remember { 
        TournamentSetupViewModelFactory(
            database.tournamentDao(), 
            database.teamDao(), 
            database.playerDao()
        ) 
    }
    val viewModel: TournamentSetupViewModel = viewModel(factory = factory)
    
    val tournaments by viewModel.tournaments.collectAsState(initial = emptyList())
    val teams by viewModel.teamsForSelectedTournament.collectAsState(initial = emptyList())
    val players by viewModel.playersForSelectedTeam.collectAsState(initial = emptyList())
    
    val selectedTournamentId by viewModel.selectedTournamentId.collectAsState()
    val selectedTeamId by viewModel.selectedTeamId.collectAsState()

    var currentState by remember { mutableStateOf(SetupState.TOURNAMENTS) }

    when (currentState) {
        SetupState.TOURNAMENTS -> {
            TournamentsView(
                tournaments = tournaments,
                onTournamentSelected = { id -> 
                    viewModel.selectTournament(id)
                    currentState = SetupState.TEAMS
                },
                onAddTournament = { name, sport -> viewModel.addTournament(name, sport) },
                isLoggedIn = isLoggedIn,
                onLoginClick = onLoginClick
            )
        }
        SetupState.TEAMS -> {
            TeamsView(
                teams = teams,
                onBack = { 
                    viewModel.selectTournament(null)
                    currentState = SetupState.TOURNAMENTS 
                },
                onTeamSelected = { id ->
                    viewModel.selectTeam(id)
                    currentState = SetupState.PLAYERS
                },
                onAddTeam = { name -> 
                    selectedTournamentId?.let { viewModel.addTeam(it, name) }
                },
                isLoggedIn = isLoggedIn,
                onLoginClick = onLoginClick
            )
        }
        SetupState.PLAYERS -> {
            PlayersView(
                players = players,
                onBack = {
                    viewModel.selectTeam(null)
                    currentState = SetupState.TEAMS
                },
                onAddPlayer = { name, jersey ->
                    selectedTeamId?.let { viewModel.addPlayer(it, name, jersey) }
                },
                isLoggedIn = isLoggedIn,
                onLoginClick = onLoginClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentsView(
    tournaments: List<Tournament>,
    onTournamentSelected: (Long) -> Unit,
    onAddTournament: (String, String) -> Unit,
    isLoggedIn: Boolean,
    onLoginClick: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var newTournamentName by remember { mutableStateOf("") }
    var newSportType by remember { mutableStateOf("Cricket") }

    Scaffold(
        floatingActionButton = {
            if (isLoggedIn) {
                FloatingActionButton(onClick = { showDialog = true }) { Text("+") }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            Text("Tournaments", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            if (tournaments.isEmpty()) {
                Text("No tournaments created yet.${if (isLoggedIn) " Tap + to add one." else ""}")
            } else {
                LazyColumn {
                    items(tournaments) { tournament ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable { onTournamentSelected(tournament.id) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(tournament.name, style = MaterialTheme.typography.titleLarge)
                                Text("Sport: ${tournament.sportType}")
                                Text("Status: ${tournament.status}")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog && isLoggedIn) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Create Tournament") },
            text = {
                Column {
                    OutlinedTextField(value = newTournamentName, onValueChange = { newTournamentName = it }, label = { Text("Tournament Name") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = newSportType, onValueChange = { newSportType = it }, label = { Text("Sport") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newTournamentName.isNotBlank()) {
                        onAddTournament(newTournamentName, newSportType)
                        showDialog = false
                        newTournamentName = ""
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamsView(
    teams: List<Team>,
    onBack: () -> Unit,
    onTeamSelected: (Long) -> Unit,
    onAddTeam: (String) -> Unit,
    isLoggedIn: Boolean,
    onLoginClick: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var newTeamName by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Teams") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                }
            )
        },
        floatingActionButton = {
            if (isLoggedIn) {
                FloatingActionButton(onClick = { showDialog = true }) { Text("+") }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            if (teams.isEmpty()) {
                Text("No teams added yet.${if (isLoggedIn) " Tap + to add one." else ""}")
            } else {
                LazyColumn {
                    items(teams) { team ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable { onTeamSelected(team.id) }
                        ) {
                            Text(team.name, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }

    if (showDialog && isLoggedIn) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add Team") },
            text = {
                OutlinedTextField(value = newTeamName, onValueChange = { newTeamName = it }, label = { Text("Team Name") })
            },
            confirmButton = {
                Button(onClick = {
                    if (newTeamName.isNotBlank()) {
                        onAddTeam(newTeamName)
                        showDialog = false
                        newTeamName = ""
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayersView(
    players: List<Player>,
    onBack: () -> Unit,
    onAddPlayer: (String, Int) -> Unit,
    isLoggedIn: Boolean,
    onLoginClick: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var newPlayerName by remember { mutableStateOf("") }
    var newJerseyNumber by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Players") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                }
            )
        },
        floatingActionButton = {
            if (isLoggedIn) {
                FloatingActionButton(onClick = { showDialog = true }) { Text("+") }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            if (players.isEmpty()) {
                Text("No players added yet.${if (isLoggedIn) " Tap + to add one." else ""}")
            } else {
                LazyColumn {
                    items(players) { player ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("#${player.jerseyNumber}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.width(48.dp))
                                Text(player.name, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog && isLoggedIn) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add Player") },
            text = {
                Column {
                    OutlinedTextField(value = newPlayerName, onValueChange = { newPlayerName = it }, label = { Text("Player Name") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = newJerseyNumber, onValueChange = { newJerseyNumber = it }, label = { Text("Jersey Number") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newPlayerName.isNotBlank() && newJerseyNumber.isNotBlank()) {
                        onAddPlayer(newPlayerName, newJerseyNumber.toIntOrNull() ?: 0)
                        showDialog = false
                        newPlayerName = ""
                        newJerseyNumber = ""
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}
