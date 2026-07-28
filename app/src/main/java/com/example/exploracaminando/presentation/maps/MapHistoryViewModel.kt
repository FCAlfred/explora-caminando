package com.example.exploracaminando.presentation.maps

import androidx.lifecycle.ViewModel
import com.example.exploracaminando.domain.usecase.ObserveMapsUseCase
import com.example.exploracaminando.domain.model.SavedMap
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class MapHistoryViewModel @Inject constructor(
    observeMaps: ObserveMapsUseCase
) : ViewModel() {
    val maps: Flow<List<SavedMap>> = observeMaps()
}
