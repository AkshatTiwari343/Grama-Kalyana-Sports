package com.gramakalyana.sports.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gramakalyana.sports.data.dao.PlayerDao
import com.gramakalyana.sports.data.dao.ScoreEventDao
import com.gramakalyana.sports.data.entity.Player
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

class PlayerStatsViewModel(
    private val playerDao: PlayerDao,
    private val scoreEventDao: ScoreEventDao
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            playerDao.getAllPlayers()
        } else {
            playerDao.searchPlayers(query)
        }
    }

    private val _selectedPlayerId = MutableStateFlow<Long?>(null)
    val selectedPlayerId: StateFlow<Long?> = _selectedPlayerId

    @OptIn(ExperimentalCoroutinesApi::class)
    val playerEvents = _selectedPlayerId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else scoreEventDao.getEventsForPlayer(id)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectPlayer(id: Long?) {
        _selectedPlayerId.value = id
    }
}

class PlayerStatsViewModelFactory(
    private val playerDao: PlayerDao,
    private val scoreEventDao: ScoreEventDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlayerStatsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PlayerStatsViewModel(playerDao, scoreEventDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
