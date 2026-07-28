package com.example.exploracaminando.presentation.maps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exploracaminando.domain.model.SavedMap
import com.example.exploracaminando.domain.usecase.DeleteMapUseCase
import com.example.exploracaminando.domain.usecase.GetMapByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedMapDetailViewModel @Inject constructor(
    private val getMapById: GetMapByIdUseCase,
    private val deleteMap: DeleteMapUseCase
) : ViewModel() {

    private val _map = MutableStateFlow<SavedMap?>(null)
    val map: StateFlow<SavedMap?> = _map

    private val _deleted = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val deleted: SharedFlow<Unit> = _deleted

    fun loadMap(id: Long) {
        viewModelScope.launch {
            _map.value = getMapById(id)
        }
    }

    fun deleteMap(id: Long) {
        viewModelScope.launch {
            deleteMap.invoke(id)
            _deleted.emit(Unit)
        }
    }
}
