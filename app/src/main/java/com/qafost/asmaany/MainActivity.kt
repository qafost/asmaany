package com.qafost.asmaany

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Album
import com.qafost.asmaany.data.Artist
import com.qafost.asmaany.data.findDuplicates
import com.qafost.asmaany.data.ListenStats
import com.qafost.asmaany.data.Playlist
import com.qafost.asmaany.data.RadioStations
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.PlayerHub
import com.qafost.asmaany.ui.Accent
import com.qafost.asmaany.ui.AlbumDetailScreen
import com.qafost.asmaany.ui.ArtistDetailScreen
import com.qafost.asmaany.ui.AsmaanyTheme
import com.qafost.asmaany.ui.EmptyState
import com.qafost.asmaany.ui.DriveModeScreen
import com.qafost.asmaany.ui.DuplicatesScreen
import com.qafost.asmaany.ui.design.EditorialHome
import com.qafost.asmaany.ui.Ink
import com.qafost.asmaany.ui.design.EditorialLibrary
import com.qafost.asmaany.ui.FolderDetailScreen
import com.qafost.asmaany.ui.MetadataFixScreen
import com.qafost.asmaany.ui.design.EdMiniPlayer
import com.qafost.asmaany.ui.design.EditorialPlayer
import com.qafost.asmaany.ui.design.LyricsPage
import com.qafost.asmaany.ui.design.NewPlaylistPage
import com.qafost.asmaany.ui.design.SleepTimerPage
import com.qafost.asmaany.ui.PlaylistDetailScreen
import com.qafost.asmaany.ui.PlaylistsScreen
import com.qafost.asmaany.ui.design.EditorialRadio
import com.qafost.asmaany.ui.design.EditorialSearch
import com.qafost.asmaany.ui.StatsScreen
import com.qafost.asmaany.ui.SettingsScreen
import com.qafost.asmaany.ui.ThemeMode
import com.qafost.asmaany.ui.SongPickerPage
import com.qafost.asmaany.ui.TextSecondary
import com.qafost.asmaany.ui.design.EdPillBar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import com.qafost.asmaany.voice.VoiceCommand
import com.qafost.asmaany.voice.VoiceController

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readIntent(intent)
        val prefs = getSharedPreferences("asmaany_settings", MODE_PRIVATE)
        setContent {
            var themeMode by remember {
                mutableStateOf(
                    runCatching { ThemeMode.valueOf(prefs.getString("theme", "SYSTEM") ?: "SYSTEM") }
                        .getOrDefault(ThemeMode.SYSTEM),
                )
            }
            val themeOverride by OpenRequests.theme.collectAsState()
            val appSettings by com.qafost.asmaany.data.SettingsStore.state.collectAsState()
            val effectiveMode = when (themeOverride) {
                "light" -> ThemeMode.LIGHT
                "dark" -> ThemeMode.DARK
                else -> themeMode
            }
            AsmaanyTheme(
                mode = effectiveMode,
                accent = androidx.compose.ui.graphics.Color(appSettings.accent.color),
                fontScale = appSettings.fontScale,
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AsmaanyRoot(
                        themeMode = themeMode,
                        onThemeMode = { mode ->
                            themeMode = mode
                            prefs.edit().putString("theme", mode.name).apply()
                        },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readIntent(intent)
    }

    private fun readIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(EXTRA_OPEN_PLAYER, false)) {
            OpenRequests.openPlayer.value = true
        }
        intent.getStringExtra(EXTRA_SCREEN)?.let { OpenRequests.screen.value = it }
        intent.getStringExtra(EXTRA_THEME)?.let { OpenRequests.theme.value = it }
        if (intent.action == Intent.ACTION_SEND || intent.action == Intent.ACTION_VIEW) {
            val uri = intent.getParcelableExtra(Intent.EXTRA_STREAM) as? android.net.Uri
                ?: intent.data
            if (uri != null && (intent.type?.startsWith("audio/") == true || intent.type == null)) {
                OpenRequests.sharedUri.value = uri.toString()
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_PLAYER = "open_player"
        const val EXTRA_SCREEN = "screen"
        const val EXTRA_THEME = "theme"
    }
}

private const val FAVORITES_ID = "favorites"

/** طلبات فتح شاشات جاية من برّه (زرار الإشعار، أو أمر تشغيل للاختبار). */
object OpenRequests {
    val openPlayer = MutableStateFlow(false)
    val screen = MutableStateFlow<String?>(null)
    val theme = MutableStateFlow<String?>(null)
    val sharedUri = MutableStateFlow<String?>(null)
}

private fun audioPermission(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

private fun hasAudioPermission(context: Context): Boolean =
    context.checkSelfPermission(audioPermission()) == PackageManager.PERMISSION_GRANTED

@Composable
private fun AsmaanyRoot(themeMode: ThemeMode, onThemeMode: (ThemeMode) -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as AsmaanyApp
    val scope = rememberCoroutineScope()

    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var hasPermission by remember { mutableStateOf(hasAudioPermission(context)) }
    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var playlists by remember { mutableStateOf<List<Playlist>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var tab by remember { mutableIntStateOf(0) }
    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var coverBusy by remember { mutableStateOf(false) }
    var coverMessage by remember { mutableStateOf<String?>(null) }
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }

    fun hideSong(song: Song) {
        com.qafost.asmaany.data.HiddenSongs.hide(context, song.id)
        songs = songs.filterNot { it.id == song.id }
        optionsSong = null
        scope.launch { songs = app.library.loadSongs() }
    }

    val coverPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        val target = optionsSong ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        coverBusy = true
        scope.launch {
            val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                com.qafost.asmaany.data.CoverStore.saveFromUri(context, target.id, uri)
            }
            coverBusy = false
            coverMessage = if (ok) "اتحفظت الصورة" else "مش عارف أقرا الصورة دي"
            if (ok) com.qafost.asmaany.data.ArtworkBus.changed()
        }
    }

    val trashLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        val id = pendingDeleteId
        pendingDeleteId = null
        if (result.resultCode == android.app.Activity.RESULT_OK && id != null) {
            songs = songs.filterNot { it.id == id }
            optionsSong = null
            scope.launch { songs = app.library.loadSongs() }
        }
    }

    fun deleteFile(song: Song) {
        val uri = android.content.ContentUris.withAppendedId(
            android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            song.id,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            pendingDeleteId = song.id
            val request = android.provider.MediaStore.createTrashRequest(context.contentResolver, listOf(uri), true)
            trashLauncher.launch(
                androidx.activity.result.IntentSenderRequest.Builder(request.intentSender).build(),
            )
        } else {
            val removed = runCatching { context.contentResolver.delete(uri, null, null) }.getOrDefault(0)
            if (removed > 0) {
                songs = songs.filterNot { it.id == song.id }
                optionsSong = null
            } else {
                coverMessage = "النظام رفض حذف الملف"
            }
        }
    }

    val playerProgress = remember { Animatable(0f) }
    var playerVisible by remember { mutableStateOf(false) }
    fun openPlayer() {
        playerVisible = true
        scope.launch { playerProgress.animateTo(1f, tween(240)) }
    }
    fun closePlayer() {
        scope.launch {
            playerProgress.animateTo(0f, tween(220))
            playerVisible = false
        }
    }
    var albumDetail by remember { mutableStateOf<Album?>(null) }
    var artistDetail by remember { mutableStateOf<Artist?>(null) }
    var playlistDetail by remember { mutableStateOf<Playlist?>(null) }
    var folderDetail by remember { mutableStateOf<Pair<String, List<Song>>?>(null) }
    var showMetadataFixer by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var lyricsPage by remember { mutableStateOf(false) }
    var queuePage by remember { mutableStateOf(false) }
    var newPlaylistPage by remember { mutableStateOf(false) }
    var sleepPage by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<com.qafost.asmaany.data.UpdateInfo?>(null) }
    var updateProgress by remember { mutableStateOf<Float?>(null) }
    var updating by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            val found = com.qafost.asmaany.data.UpdateChecker.check()
            if (found != null) updateInfo = found
            kotlinx.coroutines.delay(6L * 60L * 60L * 1000L)
        }
    }
    var showStats by remember { mutableStateOf(false) }
    var showDuplicates by remember { mutableStateOf(false) }
    var showDrive by remember { mutableStateOf(false) }
    var showHiddenSongs by remember { mutableStateOf(false) }

    val deleteLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { }
    val sharedUri by OpenRequests.sharedUri.collectAsState()
    var voiceHint by remember { mutableStateOf<String?>(null) }
    val voiceController = remember { VoiceController(context) }
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager }
    var showSongPicker by remember { mutableStateOf(false) }

    val nowPlaying by PlayerHub.state.collectAsState()

    var restoredLastSong by remember { mutableStateOf(false) }
    LaunchedEffect(nowPlaying.connected, songs, hasPermission) {
        if (restoredLastSong || !hasPermission || songs.isEmpty() || !nowPlaying.connected) return@LaunchedEffect
        restoredLastSong = true
        val settings = com.qafost.asmaany.data.SettingsStore.current()
        if (settings.resumeLastSong && !nowPlaying.hasItem) {
            val index = songs.indexOfFirst { it.id == com.qafost.asmaany.data.SettingsStore.lastSongId() }
            if (index >= 0) PlayerHub.prepareSongs(songs, index)
        }
    }

    val openPlayerRequest by OpenRequests.openPlayer.collectAsState()
    val screenRequest by OpenRequests.screen.collectAsState()

    val albums = remember(songs) { app.library.albumsOf(songs) }
    val favoriteIds = playlists.firstOrNull { it.id == FAVORITES_ID }?.songIds.orEmpty()
    val favoriteSongs = remember(songs, favoriteIds) { songs.filter { favoriteIds.contains(it.id) } }
    val isCurrentFavorite = nowPlaying.songId?.let { favoriteIds.contains(it) } == true
    val artists = remember(songs) { app.library.artistsOf(songs) }
    val folders = remember(songs) { app.library.foldersOf(songs) }
    val appVersion = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }
    val settingsCounters = remember(songs, playlists, albums, artists, folders, appVersion) {
        com.qafost.asmaany.ui.LibraryCounters(
            songs = songs.size,
            albums = albums.size,
            totalDurationMs = songs.sumOf { it.durationMs },
            version = appVersion,
        )
    }
    val songsToFix = remember(songs) { app.library.songsNeedingFix(songs) }

    fun handleVoiceCommand(command: VoiceCommand, heard: String) {
        when (command) {
            VoiceCommand.PLAY -> PlayerHub.togglePlayPause()
            VoiceCommand.PAUSE -> if (nowPlaying.isPlaying) PlayerHub.togglePlayPause()
            VoiceCommand.NEXT -> PlayerHub.next()
            VoiceCommand.PREVIOUS -> PlayerHub.previous()
            VoiceCommand.VOLUME_UP -> audioManager.adjustStreamVolume(
                android.media.AudioManager.STREAM_MUSIC,
                android.media.AudioManager.ADJUST_RAISE,
                android.media.AudioManager.FLAG_SHOW_UI,
            )
            VoiceCommand.VOLUME_DOWN -> audioManager.adjustStreamVolume(
                android.media.AudioManager.STREAM_MUSIC,
                android.media.AudioManager.ADJUST_LOWER,
                android.media.AudioManager.FLAG_SHOW_UI,
            )
            VoiceCommand.RADIO -> RadioStations.all.firstOrNull()?.let { PlayerHub.playRadio(it) }
            VoiceCommand.UNKNOWN -> voiceHint = "مش فاهم: $heard"
        }
        if (command != VoiceCommand.UNKNOWN) voiceHint = "سمعتك: $heard"
    }

    fun beginVoice() {
        voiceHint = "بسمعك…"
        voiceController.start(
            onPartial = { partial -> voiceHint = partial },
            onCommand = { command, text -> handleVoiceCommand(command, text) },
            onError = { message -> voiceHint = message },
        )
    }

    val voicePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) beginVoice() else voiceHint = "محتاج إذن المايك للأمر الصوتي"
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        hasPermission = hasAudioPermission(context)
    }

    LaunchedEffect(Unit) {
        PlayerHub.start(context, scope)
        playlists = app.library.playlists()
        if (!hasAudioPermission(context)) {
            val wanted = mutableListOf(audioPermission())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                wanted += Manifest.permission.POST_NOTIFICATIONS
            }
            permissionLauncher.launch(wanted.toTypedArray())
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            loading = true
            songs = app.library.loadSongs()
            loading = false
        } else {
            loading = false
        }
    }

    LaunchedEffect(openPlayerRequest) {
        if (openPlayerRequest) {
            openPlayer()
            OpenRequests.openPlayer.value = false
        }
    }

    LaunchedEffect(sharedUri, nowPlaying.connected) {
        val uri = sharedUri ?: return@LaunchedEffect
        if (!nowPlaying.connected) return@LaunchedEffect
        PlayerHub.playUri(uri, "ملف مشترك", "")
        OpenRequests.sharedUri.value = null
        openPlayer()
    }

    LaunchedEffect(screenRequest) {
        if (screenRequest == "reload") {
            songs = app.library.loadSongs()
            OpenRequests.screen.value = null
            return@LaunchedEffect
        }
    }

    LaunchedEffect(screenRequest, songs) {
        val target = screenRequest ?: return@LaunchedEffect
        if (songs.isEmpty() && target == "player") return@LaunchedEffect
        when (target) {
            "player" -> {
                if (songs.isNotEmpty()) PlayerHub.playSongs(songs, 0)
                openPlayer()
            }
            "radio-player" -> {
                RadioStations.all.firstOrNull()?.let { PlayerHub.playRadio(it) }
                openPlayer()
            }
            "library" -> tab = 1
            "search" -> tab = 2
            "radio" -> tab = 3
            "playlists" -> tab = 1
            "settings" -> {
                closePlayer()
                showSettings = true
            }
            "home" -> {
                showSettings = false
                closePlayer()
                albumDetail = null
                artistDetail = null
                folderDetail = null
                playlistDetail = null
                tab = 0
            }
            "album" -> albumDetail = albums.firstOrNull()
            "artist" -> artistDetail = artists.firstOrNull()
        }
        OpenRequests.screen.value = null
    }

    fun playFromList(list: List<Song>, song: Song) {
        val index = list.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        PlayerHub.playSongs(list, index)
    }

    fun persistPlaylists(updated: List<Playlist>) {
        playlists = updated
        app.library.savePlaylists(updated)
    }

    fun toggleFavorite() {
        val songId = nowPlaying.songId ?: return
        val existing = playlists.firstOrNull { it.id == FAVORITES_ID }
        val updated = if (existing == null) {
            playlists + Playlist(id = FAVORITES_ID, name = "المفضلة", songIds = listOf(songId))
        } else {
            val ids = if (existing.songIds.contains(songId)) existing.songIds - songId else existing.songIds + songId
            playlists.map { if (it.id == FAVORITES_ID) existing.copy(songIds = ids) else it }
        }
        persistPlaylists(updated)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink),
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                when {
                    !hasPermission -> PermissionScreen {
                        permissionLauncher.launch(arrayOf(audioPermission()))
                    }

                    loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Accent, strokeWidth = 2.dp)
                    }

                    showDrive -> DriveModeScreen(
                        state = nowPlaying,
                        onToggle = { PlayerHub.togglePlayPause() },
                        onNext = { PlayerHub.next() },
                        onPrevious = { PlayerHub.previous() },
                        onClose = { showDrive = false },
                    )

                    showDuplicates -> DuplicatesScreen(
                        groups = findDuplicates(songs),
                        onDelete = { duplicates ->
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                                runCatching {
                                    val uris = duplicates.map { android.net.Uri.parse(it.uri) }
                                    val request = android.provider.MediaStore.createDeleteRequest(
                                        context.contentResolver,
                                        uris,
                                    )
                                    deleteLauncher.launch(
                                        androidx.activity.result.IntentSenderRequest.Builder(
                                            request.intentSender,
                                        ).build(),
                                    )
                                }
                            }
                        },
                        onBack = { showDuplicates = false },
                    )

                    showStats -> StatsScreen(
                        stats = ListenStats(context),
                        onBack = { showStats = false },
                    )

                    showSettings -> SettingsScreen(
                        counters = settingsCounters,
                        themeMode = themeMode,
                        onThemeMode = onThemeMode,
                        onOpenMetadataFix = { showSettings = false; showMetadataFixer = true },
                        onOpenStats = { showSettings = false; showStats = true },
                        onOpenDuplicates = { showSettings = false; showDuplicates = true },
                        onOpenDrive = { showSettings = false; showDrive = true },
                        onOpenHiddenSongs = { showSettings = false; showHiddenSongs = true },
                        onOpenSleepTimer = { showSettings = false; sleepPage = true },
                        onRescanLibrary = {
                            scope.launch { songs = app.library.loadSongs() }
                        },
                        onBack = { showSettings = false },
                    )

                    showMetadataFixer -> MetadataFixScreen(
                        songs = songs,
                        fixedIds = app.library.metadataFixes().keys,
                        onBack = { showMetadataFixer = false },
                        onSave = { song, title, artist, album ->
                            app.library.saveMetadataFix(song.id, title, artist, album)
                            scope.launch { songs = app.library.loadSongs() }
                        },
                        onReset = { song ->
                            app.library.clearMetadataFix(song.id)
                            scope.launch { songs = app.library.loadSongs() }
                        },
                    )

                    folderDetail != null -> FolderDetailScreen(
                        folderName = folderDetail!!.first,
                        songs = folderDetail!!.second,
                        nowPlaying = nowPlaying,
                        onBack = { folderDetail = null },
                        onPlayAll = {
                            folderDetail?.let { entry ->
                                if (entry.second.isNotEmpty()) PlayerHub.playSongs(entry.second, 0)
                            }
                        },
                        onPlaySong = { song ->
                            folderDetail?.let { entry ->
                                val index = entry.second.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
                                PlayerHub.playSongs(entry.second, index)
                            }
                        },
                    )

                    albumDetail != null -> AlbumDetailScreen(
                        album = albumDetail!!,
                        nowPlaying = nowPlaying,
                        onBack = { albumDetail = null },
                        onPlayAll = { albumDetail?.let { album -> playFromList(album.songs, album.songs.first()) } },
                        onPlaySong = { song -> albumDetail?.let { playFromList(it.songs, song) } },
                    )

                    artistDetail != null -> ArtistDetailScreen(
                        artist = artistDetail!!,
                        nowPlaying = nowPlaying,
                        onBack = { artistDetail = null },
                        onPlayAll = { artistDetail?.let { artist -> playFromList(artist.songs, artist.songs.first()) } },
                        onPlaySong = { song -> artistDetail?.let { playFromList(it.songs, song) } },
                    )

                    playlistDetail != null -> PlaylistDetailScreen(
                        playlist = playlistDetail!!,
                        songs = songs,
                        nowPlaying = nowPlaying,
                        onBack = { playlistDetail = null },
                        onPlayAll = {
                            val list = playlistDetail?.songIds?.mapNotNull { id -> songs.firstOrNull { it.id == id } }.orEmpty()
                            if (list.isNotEmpty()) PlayerHub.playSongs(list, 0)
                        },
                        onPlaySong = { song ->
                            val list = playlistDetail?.songIds?.mapNotNull { id -> songs.firstOrNull { it.id == id } }.orEmpty()
                            if (list.isNotEmpty()) playFromList(list, song)
                        },
                        onAddSongs = { showSongPicker = true },
                        onRemoveSong = { song ->
                            val current = playlistDetail
                            if (current != null) {
                                val updated = current.copy(songIds = current.songIds.filter { it != song.id })
                                playlistDetail = updated
                                persistPlaylists(playlists.map { if (it.id == updated.id) updated else it })
                            }
                        },
                    )

                    songs.isEmpty() -> EmptyState(
                        title = "مفيش أغاني على تليفونك",
                        subtitle = "انقل ملفات MP3 لمجلد Music على تليفونك، وبعدها اضغط تحديث المكتبة.",
                        actionLabel = "حدّث المكتبة",
                        onAction = { hasPermission = false; hasPermission = hasAudioPermission(context) },
                    )

                    else -> when (tab) {
                        0 -> EditorialHome(
                            songs = songs,
                            albums = albums,
                            artists = artists,
                            nowPlaying = nowPlaying,
                            onPlaySong = { song -> playFromList(songs, song) },
                            onOpenAlbum = { albumDetail = it },
                            onOpenArtist = { artistDetail = it },
                            onOpenSearch = { tab = 2 },
                            onOpenSettings = { showSettings = true },
                        )

                        1 -> EditorialLibrary(
                            songs = songs,
                            albums = albums,
                            artists = artists,
                            favorites = favoriteSongs,
                            folders = folders,
                            nowPlaying = nowPlaying,
                            onPlaySong = { song -> playFromList(songs, song) },
                            onOpenAlbum = { albumDetail = it },
                            onOpenArtist = { artistDetail = it },
                            onOpenFolder = { name, list -> folderDetail = name to list },
                            onOpenTools = { showMetadataFixer = true },
                            playlists = playlists.filter { it.id != FAVORITES_ID },
                            onOpenNewPlaylist = { newPlaylistPage = true },
                            onCreatePlaylist = { name ->
                                persistPlaylists(
                                    playlists + Playlist(
                                        id = "pl-${System.currentTimeMillis()}",
                                        name = name,
                                        songIds = emptyList(),
                                    ),
                                )
                            },
                            onOpenPlaylist = { playlistDetail = it },
                            stats = ListenStats(context),
                            onOpenSmart = { title, list ->
                                playlistDetail = Playlist(
                                    id = "smart",
                                    name = title,
                                    songIds = list.map { it.id },
                                )
                            },
                        )

                        2 -> EditorialSearch(
                            songs = songs,
                            albums = albums,
                            artists = artists,
                            nowPlaying = nowPlaying,
                            onPlaySong = { song -> playFromList(songs, song) },
                            onOpenAlbum = { albumDetail = it },
                            onOpenArtist = { artistDetail = it },
                        )

                        3 -> EditorialRadio(
                            stations = RadioStations.all,
                            nowPlaying = nowPlaying,
                            onPlayStation = { PlayerHub.playRadio(it) },
                            onToggle = { PlayerHub.togglePlayPause() },
                        )

                        else -> EditorialHome(
                            songs = songs,
                            albums = albums,
                            artists = artists,
                            nowPlaying = nowPlaying,
                            onPlaySong = { song -> playFromList(songs, song) },
                            onOpenAlbum = { albumDetail = it },
                            onOpenArtist = { artistDetail = it },
                            onOpenSearch = { tab = 2 },
                            onOpenSettings = { showSettings = true },
                        )
                    }
                }
            }

        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            updateInfo?.let { info ->
                com.qafost.asmaany.ui.UpdateBanner(
                    info = info,
                    progress = updateProgress,
                    downloading = updating,
                    onUpdate = {
                        if (!com.qafost.asmaany.data.UpdateChecker.canInstall(context)) {
                            com.qafost.asmaany.data.UpdateInstaller.openInstallPermission(context)
                        } else {
                            updating = true
                            updateProgress = 0f
                            scope.launch {
                                val file = com.qafost.asmaany.data.UpdateInstaller.download(context, info) {
                                    updateProgress = it
                                }
                                updating = false
                                if (file != null) {
                                    com.qafost.asmaany.data.UpdateInstaller.install(context, file)
                                }
                            }
                        }
                    },
                )
            }
            if (nowPlaying.hasItem && !playerVisible) {
                EdMiniPlayer(
                    state = nowPlaying,
                    onOpen = { openPlayer() },
                    modifier = Modifier.draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta ->
                            scope.launch {
                                playerProgress.snapTo((playerProgress.value - delta / 420f).coerceIn(0f, 1f))
                            }
                        },
                        onDragStopped = {
                            if (playerProgress.value > 0.32f) openPlayer() else closePlayer()
                        },
                    ),
                    onToggle = { PlayerHub.togglePlayPause() },
                    onNext = { PlayerHub.next() },
                )
            }

            EdPillBar(
                selected = tab,
                onSelect = { index ->
                    tab = index
                    albumDetail = null
                    artistDetail = null
                    playlistDetail = null
                    folderDetail = null
                    showSettings = false
                    showStats = false
                    showDuplicates = false
                    showDrive = false
                    showMetadataFixer = false
                    queuePage = false
                    lyricsPage = false
                    sleepPage = false
                    newPlaylistPage = false
                    optionsSong = null
                    showHiddenSongs = false
                    closePlayer()
                },
            )
        }

        if (playerVisible) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(bottom = com.qafost.asmaany.ui.design.EdSpace.pillHeight + navBarInset)
                    .graphicsLayer {
                        translationY = (1f - playerProgress.value) * size.height
                        val scale = 0.94f + 0.06f * playerProgress.value
                        scaleX = scale
                        scaleY = scale
                        alpha = playerProgress.value.coerceIn(0f, 1f)
                    },
            ) {
            EditorialPlayer(
                state = nowPlaying,
                song = songs.firstOrNull { it.id == nowPlaying.songId },
                isFavorite = isCurrentFavorite,
                onToggleFavorite = { toggleFavorite() },
                onSleepTimer = { minutes -> PlayerHub.setSleepTimer(minutes) },
                onOpenSleepTimer = { sleepPage = true },
                onOpenLyrics = { lyricsPage = true },
                onOpenQueue = { queuePage = true },
                onOpenOptions = {
                    optionsSong = songs.firstOrNull { it.id == nowPlaying.songId }
                },
                onVoice = {
                    if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        beginVoice()
                    } else {
                        voicePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                voiceHint = voiceHint,
                onClose = { closePlayer() },
                onToggle = { PlayerHub.togglePlayPause() },
                onNext = { PlayerHub.next() },
                onPrevious = { PlayerHub.previous() },
                onSeek = { PlayerHub.seekTo(it) },
                onShuffle = { PlayerHub.toggleShuffle() },
                onRepeat = { PlayerHub.cycleRepeat() },
            )
            }
        }

        if (showHiddenSongs) {
            com.qafost.asmaany.ui.HiddenSongsPage(
                onBack = { showHiddenSongs = false },
                onRestored = {
                    scope.launch { songs = app.library.loadSongs() }
                },
            )
        }

        val editingSong = optionsSong
        if (editingSong != null) {
            com.qafost.asmaany.ui.SongOptionsPage(
                song = editingSong,
                hasCustomCover = com.qafost.asmaany.data.CoverStore.has(context, editingSong.id),
                busy = coverBusy,
                message = coverMessage,
                onBack = { optionsSong = null; coverMessage = null },
                onPickFromDevice = { coverPicker.launch(arrayOf("image/*")) },
                onFetchFromUrl = { link ->
                    coverBusy = true
                    coverMessage = null
                    scope.launch {
                        val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            com.qafost.asmaany.data.CoverStore.saveFromUrl(context, editingSong.id, link)
                        }
                        coverBusy = false
                        coverMessage = if (ok) "نزلت الصورة" else "الرابط مش صورة شغالة"
                        if (ok) com.qafost.asmaany.data.ArtworkBus.changed()
                    }
                },
                onRemoveCover = {
                    com.qafost.asmaany.data.CoverStore.clear(context, editingSong.id)
                    com.qafost.asmaany.data.ArtworkBus.changed()
                    coverMessage = "اتشالت الصورة"
                },
                onHide = { hideSong(editingSong) },
                onDeleteFile = { deleteFile(editingSong) },
            )
        }

        if (queuePage) {
            com.qafost.asmaany.ui.design.QueuePage(
                entries = PlayerHub.queue(),
                onBack = { queuePage = false },
                onPick = { index ->
                    PlayerHub.playQueueIndex(index)
                    queuePage = false
                },
            )
        }

        if (lyricsPage) {
            LyricsPage(
                song = songs.firstOrNull { it.id == nowPlaying.songId },
                positionMs = nowPlaying.positionMs,
                durationMs = nowPlaying.durationMs,
                isPlaying = nowPlaying.isPlaying,
                onBack = { lyricsPage = false },
                onToggle = { PlayerHub.togglePlayPause() },
                onNext = { PlayerHub.next() },
                onPrevious = { PlayerHub.previous() },
                onSeek = { PlayerHub.seekTo(it) },
            )
        }

        if (newPlaylistPage) {
            NewPlaylistPage(
                onBack = { newPlaylistPage = false },
                onCreate = { name ->
                    persistPlaylists(
                        playlists + Playlist(
                            id = "pl-${System.currentTimeMillis()}",
                            name = name,
                            songIds = emptyList(),
                        ),
                    )
                    newPlaylistPage = false
                },
            )
        }

        if (sleepPage) {
            SleepTimerPage(
                activeMinutes = nowPlaying.sleepTimerEndsAt > 0L,
                onPick = { minutes ->
                    PlayerHub.setSleepTimer(minutes)
                    sleepPage = false
                },
                onBack = { sleepPage = false },
            )
        }

        val editingPlaylist = playlistDetail
        if (showSongPicker && editingPlaylist != null) {
            SongPickerPage(
                songs = songs,
                onDone = { showSongPicker = false },
                onPick = { song ->
                    if (!editingPlaylist.songIds.contains(song.id)) {
                        val updated = editingPlaylist.copy(songIds = editingPlaylist.songIds + song.id)
                        playlistDetail = updated
                        persistPlaylists(playlists.map { if (it.id == updated.id) updated else it })
                    }
                },
            )
        }
    }
}

@Composable
private fun PermissionScreen(onRequest: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("أسمعني", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(10.dp))
        Text(
            "محتاج إذن إنه يقرا الأغاني اللي على تليفونك. مفيش حاجة بتترفع ولا بتتنزّل — كل حاجة على جهازك.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(22.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Accent)
                .clickable(onClick = onRequest)
                .padding(horizontal = 26.dp, vertical = 13.dp),
        ) {
            Text("اسمح بالوصول للمكتبة", style = MaterialTheme.typography.titleMedium, color = Ink)
        }
        Spacer(Modifier.height(10.dp))
        Text("من غير الإذن مش هقدر أشغّل حاجة.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
