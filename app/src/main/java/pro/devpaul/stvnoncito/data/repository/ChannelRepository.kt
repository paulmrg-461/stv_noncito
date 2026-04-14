package pro.devpaul.stvnoncito.data.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import pro.devpaul.stvnoncito.data.model.Channel
import pro.devpaul.stvnoncito.data.parser.M3u8Parser
import java.io.InputStream

/**
 * Repository for channel data following Clean Architecture.
 * Abstracts data source (assets, network, cache) from ViewModel.
 */
interface ChannelRepository {
    fun loadChannels(): Flow<Result<List<Channel>>>
}

/**
 * Default implementation that loads channels from assets.
 */
class AssetChannelRepository(
    private val context: Context,
    private val assetName: String = "colombia.m3u8",
    private val parser: M3u8Parser = M3u8Parser()
) : ChannelRepository {
    
    private var cachedChannels: List<Channel>? = null
    
    override fun loadChannels(): Flow<Result<List<Channel>>> = flow {
        try {
            // Return cached channels if available
            cachedChannels?.let {
                emit(Result.success(it))
                return@flow
            }
            
            // Load from assets using Android AssetManager
            val inputStream = context.assets.open(assetName)
            
            val content = inputStream.bufferedReader().use { it.readText() }
            val channels = parser.parse(content)
            
            // Cache for future calls
            cachedChannels = channels
            
            emit(Result.success(channels))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    /**
     * Clear cache (useful for testing or when source changes).
     */
    fun clearCache() {
        cachedChannels = null
    }
}

/**
 * In-memory repository for testing or preview.
 */
class InMemoryChannelRepository(
    private val channels: List<Channel> = emptyList()
) : ChannelRepository {
    override fun loadChannels(): Flow<Result<List<Channel>>> = flow {
        emit(Result.success(channels))
    }
}