package pro.devpaul.stvnoncito.presentation.viewmodel

import android.app.Application
import android.content.res.AssetManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pro.devpaul.stvnoncito.data.model.Channel
import pro.devpaul.stvnoncito.data.parser.M3u8Parser

/**
 * ViewModel that manages channel data and state.
 */
class ChannelsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val parser = M3u8Parser()
    
    private val _uiState = MutableStateFlow<ChannelsUiState>(ChannelsUiState.Loading)
    val uiState: StateFlow<ChannelsUiState> = _uiState.asStateFlow()
    
    init {
        loadChannelsFromAssets()
    }
    
    private fun loadChannelsFromAssets() {
        viewModelScope.launch {
            try {
                val assetManager = getApplication<Application>().assets
                val content = assetManager.open("colombia.m3u8")
                    .bufferedReader()
                    .use { it.readText() }
                
                val channels = parser.parse(content)
                _uiState.value = ChannelsUiState.Success(channels)
            } catch (e: Exception) {
                _uiState.value = ChannelsUiState.Error(e.message ?: "Unknown error")
            }
        }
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
