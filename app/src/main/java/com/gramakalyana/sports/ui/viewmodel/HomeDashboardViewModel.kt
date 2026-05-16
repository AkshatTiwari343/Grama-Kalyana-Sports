package com.gramakalyana.sports.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gramakalyana.sports.data.dao.MatchDao
import com.gramakalyana.sports.data.dao.TournamentDao

class HomeDashboardViewModel(
    private val tournamentDao: TournamentDao,
    private val matchDao: MatchDao
) : ViewModel() {
    val tournaments = tournamentDao.getAllTournaments()
}

class HomeDashboardViewModelFactory(
    private val tournamentDao: TournamentDao,
    private val matchDao: MatchDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeDashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeDashboardViewModel(tournamentDao, matchDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
