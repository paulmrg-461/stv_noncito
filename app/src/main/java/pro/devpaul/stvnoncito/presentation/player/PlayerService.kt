package pro.devpaul.stvnoncito.presentation.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer

/**
 * Background service placeholder for future audio‑only playback.
 * Currently not implemented to keep the app simple for Android TV.
 * This file is kept as a stub for future extensibility.
 */
@UnstableApi
class PlayerService {
    companion object {
        const val EXTRA_CHANNEL_URL = "extra_channel_url"
        const val EXTRA_CHANNEL_NAME = "extra_channel_name"

        fun startService(context: Context, url: String, name: String) {
            // No-op for now
        }

        fun stopService(context: Context) {
            // No-op for now
        }
    }
}