package pro.devpaul.stvnoncito.data.parser

import pro.devpaul.stvnoncito.data.model.Channel

/**
 * Parses M3U8 playlist files and extracts channel information.
 */
class M3u8Parser {
    
    /**
     * Parses M3U8 content string into a list of channels.
     */
    fun parse(content: String): List<Channel> {
        val channels = mutableListOf<Channel>()
        val lines = content.lines()
        var i = 0
        
        while (i < lines.size) {
            val line = lines[i].trim()
            
            if (line.startsWith("#EXTINF:")) {
                val channelInfo = parseExtInfo(line)
                var url: String? = null
                
                // Next non-comment line should be the URL
                var j = i + 1
                while (j < lines.size) {
                    val nextLine = lines[j].trim()
                    if (nextLine.isNotEmpty() && !nextLine.startsWith("#")) {
                        url = nextLine
                        break
                    }
                    j++
                }
                
                if (url != null) {
                    channels.add(
                        Channel(
                            id = channelInfo.id,
                            name = channelInfo.name,
                            logo = channelInfo.logo,
                            group = channelInfo.group,
                            url = url
                        )
                    )
                    i = j + 1
                } else {
                    i++
                }
            } else {
                i++
            }
        }
        
        return channels.distinctBy { it.url }
    }
    
    private data class ExtInfo(
        val id: String = "",
        val name: String = "",
        val logo: String? = null,
        val group: String? = null
    )
    
    private fun parseExtInfo(line: String): ExtInfo {
        val id = extractAttribute(line, "tvg-id")
        val name = extractAttribute(line, "tvg-name")
        val logo = extractAttribute(line, "tvg-logo")
        val group = extractAttribute(line, "group-title")
        
        // Channel name is after the last comma
        val commaIndex = line.lastIndexOf(',')
        val displayName = if (commaIndex != -1 && commaIndex < line.length - 1) {
            line.substring(commaIndex + 1).trim()
        } else {
            name
        }
        
        return ExtInfo(
            id = id.ifBlank { "channel_${System.currentTimeMillis()}_${Math.random()}" },
            name = displayName.ifBlank { name },
            logo = logo.ifBlank { null },
            group = group.ifBlank { null }
        )
    }
    
    private fun extractAttribute(line: String, attributeName: String): String {
        val pattern = """$attributeName="([^"]*)"""".toRegex()
        return pattern.find(line)?.groupValues?.get(1) ?: ""
    }
}
