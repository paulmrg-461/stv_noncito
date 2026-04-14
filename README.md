# STVNoncito - Android TV IPTV Player

A simple and optimized Android TV application for consuming IPTV .m3u8 video streams with a beautiful grid view interface.

## Features

✅ **Channel Grid Display**: Browse available IPTV channels in a responsive grid layout  
✅ **Fullscreen Video Player**: Play channels in fullscreen with ExoPlayer  
✅ **Search Functionality**: Quick search to find channels by name or category  
✅ **Logo Loading**: Channel logos are loaded from the M3U8 metadata  
✅ **Optimized for Android TV**: D-pad navigation friendly  
✅ **Clean Architecture**: Follows SOLID principles and Hexagonal Architecture  

## Architecture

The app follows Clean Architecture principles with the following structure:

```
├── data/
│   ├── model/          # Domain models (Channel)
│   └── parser/         # M3U8 parser utility
├── presentation/
│   ├── components/     # Reusable UI components
│   ├── player/         # Video player activity
│   ├── screens/        # Main screens
│   └── viewmodel/      # ViewModels and UI state
```

## Technologies

- **Kotlin** - Primary language
- **Jetpack Compose** - Modern UI toolkit
- **Android TV Foundation** - TV-optimized components
- **Media3 ExoPlayer** - Video playback
- **Coil** - Image loading for channel logos
- **Coroutines & Flow** - Asynchronous programming

## Build & Run

### Prerequisites
- Android Studio (latest version)
- JDK 11 or higher
- Android SDK 36

### Building the APK

```bash
./gradlew assembleDebug
```

The APK will be generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

### Installing on Android TV

1. Enable Developer Options on your Android TV
2. Enable USB Debugging
3. Connect via ADB: `adb connect <tv-ip-address>`
4. Install: `adb install app/build/outputs/apk/debug/app-debug.apk`

## Usage

1. **Launch the app** from your Android TV home screen
2. **Browse channels** using the D-pad to navigate the grid
3. **Search** by focusing on the search bar and typing channel names
4. **Play a channel** by clicking on any channel card
5. **Exit fullscreen** using the back button or player controls

## M3U8 Playlist

The app loads the `colombia.m3u8` file from the assets directory. The playlist contains:

- **Regional channels**: Telecaribe, Caracol, RCN, etc.
- **Sports channels**: Win Sports, ESPN variants, Directv Sports, etc.
- **Entertainment channels**: Various Colombian and Latin American channels

### Customizing the Playlist

To use a different M3U8 file:
1. Place your `.m3u8` file in `app/src/main/assets/`
2. Update the filename in `ChannelsViewModel.kt` (line 28)

## M3U8 Parser

The built-in parser supports the following attributes:
- `tvg-id` - Channel identifier
- `tvg-name` - Channel name
- `tvg-logo` - Logo URL
- `group-title` - Channel category/group
- Stream URL (from the line after #EXTINF)

## Permissions

- `INTERNET` - Required for streaming video content
- `ACCESS_NETWORK_STATE` - Network connectivity monitoring

## Project Structure

```
STVNoncito/
├── app/
│   ├── src/main/
│   │   ├── assets/
│   │   │   └── colombia.m3u8          # IPTV playlist
│   │   ├── java/pro/devpaul/stvnoncito/
│   │   │   ├── data/
│   │   │   │   ├── model/
│   │   │   │   │   └── Channel.kt     # Channel data model
│   │   │   │   └── parser/
│   │   │   │       └── M3u8Parser.kt  # M3U8 file parser
│   │   │   ├── presentation/
│   │   │   │   ├── components/
│   │   │   │   │   ├── ChannelCard.kt # Channel grid item
│   │   │   │   │   └── SearchBar.kt   # Search input
│   │   │   │   ├── player/
│   │   │   │   │   └── PlayerActivity.kt
│   │   │   │   ├── screens/
│   │   │   │   │   └── ChannelsScreen.kt
│   │   │   │   └── viewmodel/
│   │   │   │       └── ChannelsViewModel.kt
│   │   │   ├── ui/theme/              # App theming
│   │   │   └── MainActivity.kt        # Main entry point
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
└── build.gradle.kts
```

## Troubleshooting

### Channels not loading
- Ensure the `colombia.m3u8` file exists in the assets directory
- Check that the M3U8 file has valid format with #EXTINF entries

### Videos not playing
- Verify internet connection
- Some stream URLs may be geo-restricted or offline
- Check that streams are using supported codecs (HLS/m3u8)

### Logos not showing
- Logo URLs in the M3U8 must be publicly accessible
- Check network permissions

## License

This project is for personal/educational use. Please respect content copyrights.

## Credits

- **Developer**: devpaul
- **IPTV Playlist**: Colombia M3U8
- **Libraries**: 
  - AndroidX Media3 ExoPlayer
  - Coil Image Loading
  - Jetpack Compose
  - Android TV Foundation
