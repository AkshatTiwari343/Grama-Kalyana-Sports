package com.gramakalyana.sports.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gramakalyana.sports.data.dao.MatchDao
import com.gramakalyana.sports.data.dao.ScoreEventDao
import com.gramakalyana.sports.data.dao.TeamDao
import com.gramakalyana.sports.data.dao.TournamentDao
import com.gramakalyana.sports.data.entity.Match
import com.gramakalyana.sports.data.entity.ScoreEvent
import com.gramakalyana.sports.data.entity.Team
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

import com.gramakalyana.sports.data.dao.PlayerDao

class LiveScorerViewModel(
    private val tournamentDao: TournamentDao,
    private val teamDao: TeamDao,
    private val matchDao: MatchDao,
    private val scoreEventDao: ScoreEventDao,
    private val playerDao: PlayerDao
) : ViewModel() {

    val tournaments = tournamentDao.getAllTournaments()
    
    private val _selectedTournamentId = MutableStateFlow<Long?>(null)
    val selectedTournamentId: StateFlow<Long?> = _selectedTournamentId

    @OptIn(ExperimentalCoroutinesApi::class)
    val teamsForSelectedTournament = _selectedTournamentId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else teamDao.getTeamsForTournament(id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val matchesForSelectedTournament = _selectedTournamentId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else matchDao.getMatchesForTournament(id)
    }

    private val _currentMatchId = MutableStateFlow<Long?>(null)
    val currentMatchId: StateFlow<Long?> = _currentMatchId

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentMatch = _currentMatchId.flatMapLatest { id ->
        if (id == null) flowOf(null) else matchDao.getMatchById(id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val playersTeam1 = currentMatch.flatMapLatest { match ->
        if (match == null) flowOf(emptyList()) else playerDao.getPlayersForTeam(match.team1Id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val playersTeam2 = currentMatch.flatMapLatest { match ->
        if (match == null) flowOf(emptyList()) else playerDao.getPlayersForTeam(match.team2Id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val recentEvents = currentMatch.flatMapLatest { match ->
        if (match == null) flowOf(emptyList()) else scoreEventDao.getEventsForMatch(match.id)
    }

    fun selectTournament(id: Long?) {
        _selectedTournamentId.value = id
        _currentMatchId.value = null
    }

    fun selectMatch(id: Long?) {
        _currentMatchId.value = id
    }

    fun startNewMatch(team1Id: Long, team2Id: Long) {
        val tId = _selectedTournamentId.value ?: return
        viewModelScope.launch {
            val matchId = matchDao.insert(
                Match(
                    tournamentId = tId,
                    team1Id = team1Id,
                    team2Id = team2Id,
                    status = "Live",
                    team1Score = 0,
                    team2Score = 0
                )
            )
            _currentMatchId.value = matchId
        }
    }

    fun addPoints(match: Match, teamNumber: Int, points: Int, eventType: String, playerId: Long?) {
        viewModelScope.launch {
            val updatedMatch = if (teamNumber == 1) {
                match.copy(team1Score = match.team1Score + points)
            } else {
                match.copy(team2Score = match.team2Score + points)
            }
            matchDao.update(updatedMatch)
            
            scoreEventDao.insert(
                ScoreEvent(
                    matchId = match.id,
                    teamId = if (teamNumber == 1) match.team1Id else match.team2Id,
                    playerId = playerId,
                    points = points,
                    eventType = eventType,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}

class LiveScorerViewModelFactory(
    private val tournamentDao: TournamentDao,
    private val teamDao: TeamDao,
    private val matchDao: MatchDao,
    private val scoreEventDao: ScoreEventDao,
    private val playerDao: PlayerDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LiveScorerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LiveScorerViewModel(tournamentDao, teamDao, matchDao, scoreEventDao, playerDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
