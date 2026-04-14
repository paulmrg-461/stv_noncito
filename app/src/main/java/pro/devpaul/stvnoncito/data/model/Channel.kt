package pro.devpaul.stvnoncito.data.model

/**
 * Represents an IPTV channel parsed from M3U8 playlist.
 */
data class Channel(
    val id: String,
    val name: String,
    val logo: String?,
    val group: String?,
    val url: String
) {
    val displayName: String
        get() = name.takeIf { it.isNotBlank() } ?: "Unknown Channel"
    
    val displayGroup: String
        get() = group?.takeIf { it.isNotBlank() } ?: "Other"
}
