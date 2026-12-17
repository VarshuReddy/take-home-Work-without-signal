package com.example.fieldvisits.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fieldvisits.data.VisitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class TodayVisitsViewModel @Inject constructor(repository: VisitRepository) : ViewModel() {

    val visits = repository.observeToday().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList())

    private val visitRepository = repository

    fun retry(visitId: Long) = visitRepository.retry(visitId)
}
