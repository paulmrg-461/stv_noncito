package pro.devpaul.stvnoncito.presentation.player

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.util.EventLogger

/**
 * Utility class for player optimizations specific to IPTV streaming.
 */
@UnstableApi
object PlayerOptimizations {

    /**
     * Creates an optimized ExoPlayer instance for IPTV live streams.
     */
    fun createOptimizedPlayer(context: Context): ExoPlayer {
        // Adaptive bitrate selection
        val trackSelector = DefaultTrackSelector(context).apply {
            parameters = parameters
                .buildUpon()
                .setMaxVideoSizeSd()
                .setPreferredAudioLanguage("es")
                .setTunnelingEnabled(false)
                .build()
        }

        // HTTP data source with better timeouts for live streams
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(15000)
            .setReadTimeoutMs(30000)
            .setAllowCrossProtocolRedirects(true)

        // Create media source factory that supports HLS (with HLS module dependency)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)

        return ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setTrackSelector(trackSelector)
            .setSeekForwardIncrementMs(10000)
            .setSeekBackIncrementMs(10000)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .setPauseAtEndOfMediaItems(false)
            .build()
            .apply {
                // Add event logger for debugging (remove in release)
                addAnalyticsListener(EventLogger())
                
                // Error handling
                addListener(object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        // Log or handle playback errors
                        error.printStackTrace()
                    }
                    
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        when (playbackState) {
                            Player.STATE_BUFFERING -> {
                                // Could show buffering indicator
                            }
                            Player.STATE_READY -> {
                                // Playback ready
                            }
                        }
                    }
                })
            }
    }

    /**
     * Creates a MediaItem optimized for live IPTV streams.
     */
    fun createLiveMediaItem(url: String, channelName: String): MediaItem {
        return MediaItem.Builder()
            .setUri(url)
            .setLiveConfiguration(
                MediaItem.LiveConfiguration.Builder()
                    .setMaxPlaybackSpeed(1.02f)
                    .setMinPlaybackSpeed(0.98f)
                    .setTargetOffsetMs(0)
                    .build()
            )
            .setMediaMetadata(
                androidx.media3.common.MediaMetadata.Builder()
                    .setTitle(channelName)
                    .build()
            )
            .build()
    }

    /**
     * Applies buffer optimizations to an existing player.
     */
    fun applyBufferOptimizations(player: ExoPlayer) {
        // Ensure repeat mode is appropriate for live streams
        player.repeatMode = Player.REPEAT_MODE_ONE
    }

    /**
     * Releases player resources safely.
     */
    fun safeReleasePlayer(player: ExoPlayer?) {
        player?.let {
            it.playWhenReady = false
            it.stop()
            it.release()
        }
    }
}