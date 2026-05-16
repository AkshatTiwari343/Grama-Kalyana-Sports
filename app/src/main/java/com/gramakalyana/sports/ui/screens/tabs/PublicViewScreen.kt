package com.gramakalyana.sports.ui.screens.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gramakalyana.sports.data.AppDatabase
import com.gramakalyana.sports.ui.viewmodel.PublicViewModel
import com.gramakalyana.sports.ui.viewmodel.PublicViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicViewScreen() {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val factory = remember { 
        PublicViewModelFactory(database.matchDao(), database.teamDao()) 
    }
    val viewModel: PublicViewModel = viewModel(factory = factory)
    
    val matches by viewModel.allMatches.collectAsState(initial = emptyList())
    val teams by viewModel.allTeams.collectAsState(initial = emptyList())
    val selectedMatch by viewModel.liveMatch.collectAsState(initial = null)
    
    val selectedMatchId by viewModel.selectedMatchId.collectAsState()

    if (selectedMatchId == null) {
        // List of Matches
        Scaffold(
            topBar = { TopAppBar(title = { Text("Live Matches") }) }
        ) { padding ->
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
                items(matches) { m ->
                    val t1 = teams.find { it.id == m.team1Id }?.name ?: "Team 1"
                    val t2 = teams.find { it.id == m.team2Id }?.name ?: "Team 2"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable { viewModel.selectMatch(m.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "LIVE",
                                color = Color.Red,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(t1, fontWeight = FontWeight.SemiBold)
                                Text("${m.team1Score} - ${m.team2Score}", fontWeight = FontWeight.Bold)
                                Text(t2, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Detailed High-Contrast Scoreboard
        val match = selectedMatch
        if (match != null) {
            val t1 = teams.find { it.id == match.team1Id }?.name ?: "Team 1"
            val t2 = teams.find { it.id == match.team2Id }?.name ?: "Team 2"
            
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Match Center") },
                        navigationIcon = {
                            IconButton(onClick = { viewModel.selectMatch(null) }) {
                                Icon(Icons.Default.ArrowBack, "Back")
                            }
                        }
                    )
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .background(Color(0xFF121212)) // Dark mode background for high contrast
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Red.copy(alpha = 0.2f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("● LIVE", color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text(t1, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    match.team1Score.toString(),
                                    color = Color(0xFF03DAC5), // Neon cyan
                                    fontSize = 72.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            
                            Text("VS", color = Color.Gray, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
                            
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text(t2, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    match.team2Score.toString(),
                                    color = Color(0xFF03DAC5),
                                    fontSize = 72.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(48.dp))
                        
                        Text(
                            "Status: ${match.status}",
                            color = Color.LightGray,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}
