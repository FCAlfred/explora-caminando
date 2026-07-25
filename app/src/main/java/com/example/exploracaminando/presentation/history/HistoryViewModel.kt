package com.example.exploracaminando.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exploracaminando.domain.model.SavedRoute
import com.example.exploracaminando.domain.usecase.ObserveRouteHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeRouteHistory: ObserveRouteHistoryUseCase
) : ViewModel() {

    val routes: StateFlow<List<SavedRoute>> = observeRouteHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
