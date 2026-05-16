package com.gramakalyana.sports.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gramakalyana.sports.data.dao.MatchDao
import com.gramakalyana.sports.data.dao.TeamDao
import com.gramakalyana.sports.data.entity.Match
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class PublicViewModel(
    private val matchDao: MatchDao,
    private val teamDao: TeamDao
) : ViewModel() {

    val allMatches = matchDao.getAllMatches()
    val allTeams = teamDao.getAllTeams()

    private val _selectedMatchId = MutableStateFlow<Long?>(null)
    val selectedMatchId: StateFlow<Long?> = _selectedMatchId

    @OptIn(ExperimentalCoroutinesApi::class)
    val liveMatch = _selectedMatchId.flatMapLatest { id ->
        if (id == null) flowOf(null) else matchDao.getMatchById(id)
    }

    fun selectMatch(id: Long?) {
        _selectedMatchId.value = id
    }
}

class PublicViewModelFactory(
    private val matchDao: MatchDao,
    private val teamDao: TeamDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PublicViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PublicViewModel(matchDao, teamDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
