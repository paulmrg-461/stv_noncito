package pro.devpaul.stvnoncito.presentation.player

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

class PlayerActivity : ComponentActivity() {
    
    private var player: ExoPlayer? = null
    
    @OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val channelUrl = intent.getStringExtra(EXTRA_CHANNEL_URL) ?: ""
        val channelName = intent.getStringExtra(EXTRA_CHANNEL_NAME) ?: "Channel"
        
        if (channelUrl.isEmpty()) {
            finish()
            return
        }
        
        setContent {
            PlayerScreen(channelUrl, channelName) { finish() }
        }
    }
    
    @OptIn(UnstableApi::class)
    @Composable
    private fun PlayerScreen(url: String, name: String, onBack: () -> Unit) {
        val context = LocalContext.current
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ctx ->
                    player = ExoPlayer.Builder(ctx).build().also { exoPlayer ->
                        val mediaItem = MediaItem.fromUri(Uri.parse(url))
                        exoPlayer.setMediaItem(mediaItem)
                        exoPlayer.prepare()
                        exoPlayer.playWhenReady = true
                    }
                    
                    val playerView = PlayerView(ctx).apply {
                        this.player = player
                        useController = true
                        showController()
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                    playerView
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
    
    override fun onPause() {
        super.onPause()
        player?.pause()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
    }
    
    companion object {
        const val EXTRA_CHANNEL_URL = "extra_channel_url"
        const val EXTRA_CHANNEL_NAME = "extra_channel_name"
    }
}
