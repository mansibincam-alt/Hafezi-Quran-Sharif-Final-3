package com.mansibit.hafezi.ui.audio

import android.content.ComponentName
import android.os.Bundle
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.mansibit.hafezi.data.ALL_PARAS
import com.mansibit.hafezi.data.ALL_SURAHS
import com.mansibit.hafezi.data.AppPrefs
import com.mansibit.hafezi.data.AyahIndex
import com.mansibit.hafezi.data.RECITERS
import com.mansibit.hafezi.data.Reciter
import com.mansibit.hafezi.playback.AudioDownloader
import com.mansibit.hafezi.playback.AudioPlaybackService
import com.mansibit.hafezi.ui.common.GoldCard
import com.mansibit.hafezi.ui.common.NumberedItemCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.ui.common.SegmentedSwitch
import com.mansibit.hafezi.util.toBn
import com.mansibit.hafezi.util.tr
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.ExpandLess

private const val TAB_SURAH = 0
private const val TAB_PARA = 1

/** UI-side copy of the playback state; the real player lives in AudioPlaybackService. */
private class AudioState {
    var globalNow by mutableIntStateOf(-1)   // ayah number playing now, -1 = nothing queued
    var playing by mutableStateOf(false)
    var position by mutableLongStateOf(0L)
    var duration by mutableLongStateOf(0L)
    var failed by mutableStateOf(false)

    fun sync(player: Player) {
        globalNow = if (player.mediaItemCount > 0) {
            val id = player.currentMediaItem?.mediaId.orEmpty()
            // "b<n>" is the Bismillah before the surah that starts at ayah n.
            if (id.startsWith("b")) id.drop(1).toIntOrNull() ?: -1 else id.toIntOrNull() ?: -1
        } else {
            -1
        }
        playing = player.isPlaying
        failed = false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val st = remember { AudioState() }
    var controller by remember { mutableStateOf<MediaController?>(null) }

    // Connects to the background playback service. It keeps playing after this screen closes.
    DisposableEffect(Unit) {
        val future = MediaController.Builder(
            ctx,
            SessionToken(ctx, ComponentName(ctx, AudioPlaybackService::class.java))
        ).buildAsync()
        future.addListener({ controller = future.get() }, ContextCompat.getMainExecutor(ctx))
        onDispose {
            MediaController.releaseFuture(future)
            controller = null
        }
    }

    val player = controller

    DisposableEffect(player) {
        if (player == null) return@DisposableEffect onDispose { }
        st.sync(player)
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                st.sync(player)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                st.playing = isPlaying
            }

            override fun onPlayerError(error: PlaybackException) {
                st.failed = true
                st.playing = false
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    // Keeps the progress bar moving while the controller is connected.
    LaunchedEffect(player) {
        if (player != null) {
            while (true) {
                st.position = player.currentPosition
                st.duration = player.duration.coerceAtLeast(0L)
                delay(400)
            }
        }
    }

    var tab by remember { mutableIntStateOf(TAB_SURAH) }
    var reciterId by remember { mutableStateOf(AppPrefs.reciterId(ctx)) }
    var askReciter by remember { mutableStateOf(false) }
    var showReciterSheet by remember { mutableStateOf(false) }
    var pendingStart by remember { mutableIntStateOf(-1) }
    var fullScreen by remember { mutableStateOf(false) }
    var dlSurah by remember { mutableIntStateOf(-1) }
    var dlDone by remember { mutableIntStateOf(0) }
    var dlTotal by remember { mutableIntStateOf(0) }
    var refreshTick by remember { mutableIntStateOf(0) }
    val reciter: Reciter = RECITERS.firstOrNull { it.id == reciterId } ?: RECITERS[0]

    fun playFrom(globalStart: Int, r: Reciter) {
        val p = player ?: return
        val items = ArrayList<MediaItem>(AyahIndex.total - globalStart + 128)
        for (g in globalStart until AyahIndex.total) {
            val (surah, ayah) = AyahIndex.locate(g)
            // Every surah opens with Bismillah, except At-Tawbah (9) and the Fatiha, where it is verse 1.
            if (ayah == 1 && surah != 1 && surah != 9) {
                items.add(
                    MediaItem.Builder()
                        .setUri(AudioDownloader.playbackUri(ctx, r, 0))
                        .setMediaId("b$g")
                        .build()
                )
            }
            items.add(
                MediaItem.Builder()
                    .setUri(AudioDownloader.playbackUri(ctx, r, g))
                    .setMediaId(g.toString())
                    .build()
            )
        }
        st.failed = false
        p.setMediaItems(items)
        p.prepare()
        setPauseAtEnd(p, false)
        p.play()
    }

    fun requestPlay(globalStart: Int) {
        if (AppPrefs.reciterId(ctx) == null) {
            // First time: the listener picks a reciter, which then becomes the default.
            pendingStart = globalStart
            askReciter = true
        } else {
            playFrom(globalStart, reciter)
        }
    }

    fun chooseReciter(r: Reciter) {
        AppPrefs.setReciterId(ctx, r.id)
        reciterId = r.id
        // Switching while playing continues from the current ayah with the new reciter.
        if (st.globalNow >= 0) playFrom(st.globalNow, r)
    }

    fun downloadSurah(surah: Int) {
        if (dlSurah >= 0) return
        dlSurah = surah
        dlDone = 0
        scope.launch {
            val ok = AudioDownloader.downloadSurah(ctx, reciter, surah) { done, total ->
                dlDone = done
                dlTotal = total
            }
            dlSurah = -1
            refreshTick++
            if (!ok) Toast.makeText(ctx, tr("ডাউনলোড ব্যর্থ হয়েছে"), Toast.LENGTH_SHORT).show()
        }
    }

    val currentGlobal = st.globalNow
    val current = if (currentGlobal >= 0) AyahIndex.locate(currentGlobal) else null
    val currentSurah = current?.first ?: 1

    ScreenScaffold(
        title = tr("অডিও কুরআন"),
        subtitle = reciter.displayName,
        onBack = { player?.let { setPauseAtEnd(it, true) }; onBack() },
        floatingActionButton = {
            FloatingActionButton(onClick = { showReciterSheet = true }) {
                Icon(Icons.Filled.SupportAgent, contentDescription = tr("কারী পরিবর্তন করুন"))
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize()) {
                SegmentedSwitch(
                    labels = listOf(tr("সূরা"), tr("পারা")),
                    selected = tab,
                    onSelect = { tab = it },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (tab == TAB_SURAH) {
                        items(ALL_SURAHS) { s ->
                            // refreshTick is read here so downloaded marks update after a download finishes.
                            val downloaded = remember(refreshTick, reciter.id) {
                                AudioDownloader.isSurahDownloaded(ctx, reciter, s.number)
                            }
                            AudioSurahRow(
                                number = s.number,
                                title = s.banglaName,
                                subtitle = "${s.verseCount.toBn()} ${tr("আয়াত")} • ${s.arabicName}",
                                downloaded = downloaded,
                                busy = dlSurah == s.number,
                                progressText = if (dlSurah == s.number) "${dlDone.toBn()}/${dlTotal.toBn()}" else null,
                                onPlay = { requestPlay(AyahIndex.surahStart(s.number)) },
                                onDownload = { downloadSurah(s.number) }
                            )
                        }
                    } else {
                        items(ALL_PARAS) { p ->
                            NumberedItemCard(
                                number = p.number,
                                title = p.banglaName,
                                subtitle = p.arabicName,
                                onClick = { requestPlay(AyahIndex.juzStart(p.number)) }
                            )
                        }
                    }
                }
            }

            // Floating player card at the bottom; tap it to slide the full-screen player up.
            current?.let { cur ->
                AnimatedVisibility(
                    visible = currentGlobal >= 0 && !fullScreen,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it },
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    FloatingPlayerCard(
                        surahName = ALL_SURAHS[cur.first - 1].banglaName,
                        ayah = cur.second,
                        playing = st.playing,
                        failed = st.failed,
                        position = st.position,
                        duration = st.duration,
                        onOpen = { fullScreen = true },
                        onToggle = { player?.let { if (it.isPlaying) it.pause() else { setPauseAtEnd(it, false); it.play() } } },
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 88.dp, bottom = 14.dp)
                    )
                }
            }

            current?.let { cur ->
                AnimatedVisibility(
                    visible = fullScreen && currentGlobal >= 0,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it },
                    modifier = Modifier.fillMaxSize()
                ) {
                    FullPlayer(
                        reciter = reciter,
                        surahName = ALL_SURAHS[cur.first - 1].banglaName,
                        surahArabic = ALL_SURAHS[cur.first - 1].arabicName,
                        ayah = cur.second,
                        playing = st.playing,
                        failed = st.failed,
                        position = st.position,
                        duration = st.duration,
                        onClose = { fullScreen = false },
                        onToggle = { player?.let { if (it.isPlaying) it.pause() else { setPauseAtEnd(it, false); it.play() } } },
                        onSeek = { fraction -> player?.seekTo((fraction * st.duration).toLong()) },
                        onPrevSurah = {
                            if (cur.first > 1) playFrom(AyahIndex.surahStart(cur.first - 1), reciter)
                        },
                        onNextSurah = {
                            if (cur.first < 114) playFrom(AyahIndex.surahStart(cur.first + 1), reciter)
                        }
                    )
                }
            }

            if (askReciter) {
                ReciterPickerDialog(
                    onPick = { r ->
                        askReciter = false
                        AppPrefs.setReciterId(ctx, r.id)
                        reciterId = r.id
                        playFrom(pendingStart, r)
                    },
                    onDismiss = { askReciter = false }
                )
            }

            if (showReciterSheet) {
                ReciterSheet(
                    selectedId = reciter.id,
                    onPick = { r ->
                        showReciterSheet = false
                        chooseReciter(r)
                    },
                    onDismiss = { showReciterSheet = false }
                )
            }
        }
    }
}

@Composable
private fun AudioSurahRow(
    number: Int,
    title: String,
    subtitle: String,
    downloaded: Boolean,
    busy: Boolean,
    progressText: String?,
    onPlay: () -> Unit,
    onDownload: () -> Unit
) {
    GoldCard(onClick = onPlay) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(46.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(number.toBn(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (busy) {
                Text(progressText.orEmpty(), fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                IconButton(onClick = onDownload) {
                    Icon(
                        if (downloaded) Icons.Filled.DownloadDone else Icons.Filled.Download,
                        contentDescription = if (downloaded) tr("ডাউনলোড হয়েছে") else tr("ডাউনলোড"),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingPlayerCard(
    surahName: String,
    ayah: Int,
    playing: Boolean,
    failed: Boolean,
    position: Long,
    duration: Long,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier
) {
    val fraction = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .shadow(14.dp, RoundedCornerShape(40.dp), clip = false)
            .clip(RoundedCornerShape(40.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onOpen)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Round play/pause button with a progress ring around it.
        Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { fraction },
                modifier = Modifier.size(52.dp),
                color = primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                strokeWidth = 3.dp
            )
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(42.dp)
                    .background(primary, CircleShape)
            ) {
                Icon(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (playing) tr("পজ") else tr("প্লে"),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                surahName,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                if (failed) tr("ইন্টারনেট সংযোগ নেই বা ফাইল পাওয়া যায়নি") else "${tr("আয়াত")} ${ayah.toBn()}",
                fontSize = 12.sp,
                maxLines = 1,
                color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.Filled.ExpandLess,
            contentDescription = tr("পূর্ণ প্লেয়ার"),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun FullPlayer(
    reciter: Reciter,
    surahName: String,
    surahArabic: String,
    ayah: Int,
    playing: Boolean,
    failed: Boolean,
    position: Long,
    duration: Long,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onSeek: (Float) -> Unit,
    onPrevSurah: () -> Unit,
    onNextSurah: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.ExpandMore, contentDescription = tr("ছোট করুন"), tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(Modifier.weight(1f))
            Text(reciter.displayName, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
        }
        Spacer(Modifier.height(32.dp))
        Text(surahArabic, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(surahName, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            if (failed) tr("ইন্টারনেট সংযোগ নেই বা ফাইল পাওয়া যায়নি") else "${tr("আয়াত")} ${ayah.toBn()}",
            fontSize = 14.sp,
            color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(36.dp))
        Slider(
            value = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f,
            onValueChange = onSeek,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevSurah) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = tr("আগের সূরা"), modifier = Modifier.size(40.dp))
            }
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(80.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(40.dp))
            ) {
                Icon(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (playing) tr("পজ") else tr("প্লে"),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(44.dp)
                )
            }
            IconButton(onClick = onNextSurah) {
                Icon(Icons.Filled.SkipNext, contentDescription = tr("পরের সূরা"), modifier = Modifier.size(40.dp))
            }
        }
    }
}

/** Reciter list opened from the support button at the bottom right. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReciterSheet(selectedId: String, onPick: (Reciter) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(tr("কারী নির্বাচন করুন"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(12.dp))
            RECITERS.forEach { r ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onPick(r) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = r.id == selectedId, onClick = { onPick(r) })
                    Text(r.displayName)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ReciterPickerDialog(onPick: (Reciter) -> Unit, onDismiss: () -> Unit) {
    var selected by remember { mutableStateOf(RECITERS[0].id) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("কারী নির্বাচন করুন"), fontWeight = FontWeight.Bold) },
        text = {
            Column {
                RECITERS.forEach { r ->
                    Row(
                        Modifier.fillMaxWidth().clickable { selected = r.id },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected == r.id, onClick = { selected = r.id })
                        Text(r.displayName)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(RECITERS.first { it.id == selected }) }) { Text(tr("শুরু করুন")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("বাতিল করুন")) } }
    )
}

/** Turns "pause at end of media items" on or off inside the playback service. */
private fun setPauseAtEnd(controller: MediaController, pause: Boolean) {
    controller.sendCustomCommand(
        SessionCommand(AudioPlaybackService.CMD_SET_PAUSE_AT_END, Bundle.EMPTY),
        Bundle().apply { putBoolean(AudioPlaybackService.KEY_PAUSE, pause) }
    )
}
