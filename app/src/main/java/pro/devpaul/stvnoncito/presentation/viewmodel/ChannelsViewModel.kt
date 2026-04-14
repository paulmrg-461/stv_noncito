package pro.devpaul.stvnoncito.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import pro.devpaul.stvnoncito.data.model.Channel
import pro.devpaul.stvnoncito.data.repository.AssetChannelRepository
import pro.devpaul.stvnoncito.data.repository.ChannelRepository

/**
 * ViewModel that manages channel data and state following Clean Architecture.
 */
class ChannelsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: ChannelRepository = AssetChannelRepository(application)
    
    private val _uiState = MutableStateFlow<ChannelsUiState>(ChannelsUiState.Loading)
    val uiState: StateFlow<ChannelsUiState> = _uiState.asStateFlow()
    
    init {
        loadChannels()
    }
    
    fun loadChannels() {
        viewModelScope.launch {
            repository.loadChannels()
                .onStart {
                    _uiState.value = ChannelsUiState.Loading
                }
                .catch { e ->
                    _uiState.value = ChannelsUiState.Error(
                        e.message ?: "Unknown error"
                    )
                }
                .collect { result ->
                    result.fold(
                        onSuccess = { channels ->
                            _uiState.value = ChannelsUiState.Success(channels)
                        },
                        onFailure = { e ->
                            _uiState.value = ChannelsUiState.Error(
                                e.message ?: "Unknown error"
                            )
                        }
                    )
                }
        }
    }
    
    fun refresh() {
        loadChannels()
    }
}

/**
 * Represents the UI state for channels screen.
 */
sealed class ChannelsUiState {
    object Loading : ChannelsUiState()
    data class Success(val channels: List<Channel>) : ChannelsUiState()
    data class Error(val message: String) : ChannelsUiState()
}
