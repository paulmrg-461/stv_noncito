package pro.devpaul.stvnoncito

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.CircularProgressIndicator
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import pro.devpaul.stvnoncito.data.model.Channel
import pro.devpaul.stvnoncito.presentation.player.PlayerActivity
import pro.devpaul.stvnoncito.presentation.screens.ChannelsScreen
import pro.devpaul.stvnoncito.presentation.viewmodel.ChannelsUiState
import pro.devpaul.stvnoncito.presentation.viewmodel.ChannelsViewModel
import pro.devpaul.stvnoncito.ui.theme.STVNoncitoTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ChannelsViewModel by viewModels()

    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            STVNoncitoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        MainContent(
                            onChannelClick = ::openPlayer
                        )
                    }
                }
            }
        }
    }

    private fun openPlayer(channel: Channel) {
        val intent = Intent(this, PlayerActivity::class.java).apply {
            putExtra(PlayerActivity.EXTRA_CHANNEL_URL, channel.url)
            putExtra(PlayerActivity.EXTRA_CHANNEL_NAME, channel.displayName)
        }
        startActivity(intent)
    }
}

@Composable
fun MainContent(onChannelClick: (Channel) -> Unit) {
    val viewModel: ChannelsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is ChannelsUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is ChannelsUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Error: ${state.message}")
            }
        }
        is ChannelsUiState.Success -> {
            ChannelsScreen(
                channels = state.channels,
                onChannelClick = onChannelClick
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    STVNoncitoTheme {
        MainContent(onChannelClick = {})
    }
}