package com.gramakalyana.sports.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gramakalyana.sports.data.dao.PlayerDao
import com.gramakalyana.sports.data.dao.TeamDao
import com.gramakalyana.sports.data.dao.TournamentDao
import com.gramakalyana.sports.data.entity.Player
import com.gramakalyana.sports.data.entity.Team
import com.gramakalyana.sports.data.entity.Tournament
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi

class TournamentSetupViewModel(
    private val tournamentDao: TournamentDao,
    private val teamDao: TeamDao,
    private val playerDao: PlayerDao
) : ViewModel() {

    val tournaments = tournamentDao.getAllTournaments()

    private val _selectedTournamentId = MutableStateFlow<Long?>(null)
    val selectedTournamentId: StateFlow<Long?> = _selectedTournamentId

    private val _selectedTeamId = MutableStateFlow<Long?>(null)
    val selectedTeamId: StateFlow<Long?> = _selectedTeamId

    @OptIn(ExperimentalCoroutinesApi::class)
    val teamsForSelectedTournament = _selectedTournamentId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else teamDao.getTeamsForTournament(id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val playersForSelectedTeam = _selectedTeamId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else playerDao.getPlayersForTeam(id)
    }

    fun selectTournament(id: Long?) {
        _selectedTournamentId.value = id
        _selectedTeamId.value = null // reset team selection
    }

    fun selectTeam(id: Long?) {
        _selectedTeamId.value = id
    }

    fun addTournament(name: String, sportType: String) {
        viewModelScope.launch {
            val t = Tournament(name = name, sportType = sportType, startDate = System.currentTimeMillis(), status = "Upcoming")
            tournamentDao.insert(t)
        }
    }

    fun addTeam(tournamentId: Long, name: String) {
        viewModelScope.launch {
            teamDao.insert(Team(tournamentId = tournamentId, name = name, logoUri = null))
        }
    }

    fun addPlayer(teamId: Long, name: String, jerseyNumber: Int) {
        viewModelScope.launch {
            playerDao.insert(Player(teamId = teamId, name = name, jerseyNumber = jerseyNumber, photoUri = null, position = null))
        }
    }
}

class TournamentSetupViewModelFactory(
    private val tournamentDao: TournamentDao,
    private val teamDao: TeamDao,
    private val playerDao: PlayerDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TournamentSetupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TournamentSetupViewModel(tournamentDao, teamDao, playerDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
