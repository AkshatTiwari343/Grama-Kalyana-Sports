package com.gramakalyana.sports.ui.screens.tabs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gramakalyana.sports.data.AppDatabase
import com.gramakalyana.sports.data.entity.Player
import com.gramakalyana.sports.ui.viewmodel.PlayerStatsViewModel
import com.gramakalyana.sports.ui.viewmodel.PlayerStatsViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerStatsScreen() {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val factory = remember { 
        PlayerStatsViewModelFactory(database.playerDao(), database.scoreEventDao()) 
    }
    val viewModel: PlayerStatsViewModel = viewModel(factory = factory)
    
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState(initial = emptyList())
    val selectedPlayerId by viewModel.selectedPlayerId.collectAsState()
    val playerEvents by viewModel.playerEvents.collectAsState(initial = emptyList())

    if (selectedPlayerId == null) {
        // Search & List View
        Scaffold(
            topBar = { TopAppBar(title = { Text("Player Stats") }) }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search player by name...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                if (searchResults.isEmpty()) {
                    Text("No players found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn {
                        items(searchResults) { player ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { viewModel.selectPlayer(player.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                "#${player.jerseyNumber}",
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(player.name, style = MaterialTheme.typography.titleLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Detailed Stats View
        val player = searchResults.find { it.id == selectedPlayerId }
        if (player != null) {
            val totalPoints = playerEvents.sumOf { it.points }
            val manOfTheMatchAwards = 0 // Placeholder until we add MOTM table
            
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Career Profile") },
                        navigationIcon = {
                            IconButton(onClick = { viewModel.selectPlayer(null) }) {
                                Icon(Icons.Default.ArrowBack, "Back")
                            }
                        }
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Header
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(100.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                player.name.firstOrNull()?.toString() ?: "?",
                                fontSize = 48.sp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(player.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Jersey #${player.jerseyNumber}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Stats Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatCard(title = "Career Points", value = totalPoints.toString())
                        StatCard(title = "MOTM Awards", value = manOfTheMatchAwards.toString())
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Timeline/Recent Activity (Mock)
                    Text("Recent Activity", style = MaterialTheme.typography.titleLarge, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (playerEvents.isEmpty()) {
                        Text("No recorded events yet.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.Start))
                    } else {
                        LazyColumn {
                            items(playerEvents) { event ->
                                ListItem(
                                    headlineContent = { Text(event.eventType) },
                                    trailingContent = { Text("+${event.points}", fontWeight = FontWeight.Bold) }
                                )
                                Divider()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String) {
    Card(
        modifier = Modifier.width(140.dp).height(100.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}
