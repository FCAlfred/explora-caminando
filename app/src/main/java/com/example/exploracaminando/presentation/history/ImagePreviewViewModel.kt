package com.example.exploracaminando.presentation.history

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exploracaminando.domain.usecase.DeleteRouteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImagePreviewViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val deleteRouteUseCase: DeleteRouteUseCase
) : ViewModel() {

    private val _routeDeleted = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val routeDeleted: SharedFlow<Unit> = _routeDeleted

    fun deleteRoute(id: Long, screenshotUri: String) {
        viewModelScope.launch {
            deleteRouteUseCase(id)
            runCatching { appContext.contentResolver.delete(Uri.parse(screenshotUri), null, null) }
            _routeDeleted.emit(Unit)
        }
    }
}
