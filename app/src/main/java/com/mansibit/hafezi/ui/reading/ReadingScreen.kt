package com.mansibit.hafezi.ui.reading

import androidx.compose.material3.Slider
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.navigationBarsPadding
import com.mansibit.hafezi.util.tr

import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.ViewStream
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mansibit.hafezi.data.AppPrefs
import com.mansibit.hafezi.data.PdfBook
import com.mansibit.hafezi.data.QuranMap
import com.mansibit.hafezi.util.toBn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.mansibit.hafezi.R
import androidx.compose.animation.core.animateFloatAsState
import kotlinx.coroutines.delay
import androidx.compose.foundation.Canvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.clip
import kotlin.math.min

// Inverts a white page into a dark page for night reading.
private val NightInvert = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

private const val MAX_ZOOM = 4f
private const val DOUBLE_TAP_ZOOM = 2.5f
// The printed website link sits at the foot of every PDF page; this share of the height is cut away.
private const val CROP_BOTTOM = 0.025f
private const val PAGE_ZOOM = 1.05f
private val GreenRing = Color(0xFF1E8A5A)

@Composable
fun ReadingScreen(startPage: Int, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val book = remember { PdfBook.open(ctx) }
    DisposableEffect(book) { onDispose { book?.close() } }

    val keepAwake = remember { AppPrefs.keepAwake(ctx) }
    DisposableEffect(keepAwake) {
        view.keepScreenOn = keepAwake
        onDispose { view.keepScreenOn = false }
    }

    val initialIndex = (startPage - 1).coerceIn(0, QuranMap.TOTAL_PAGES - 1)
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { QuranMap.TOTAL_PAGES }
    )
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    var verticalMode by remember { mutableStateOf(AppPrefs.verticalReadMode(ctx)) }
    var zoomed by remember { mutableStateOf(false) }
    var showChrome by remember { mutableStateOf(true) }
    // 1 = guide asks to open lift mode, 2 = guide asks to go back, 0 = guide off.
    var tutorialStep by remember {
        mutableIntStateOf(if (AppPrefs.readTutorialSeen(ctx)) 0 else 1)
    }

    // The page currently on screen, whichever reading mode is active.
    val printed by remember {
        derivedStateOf {
            if (verticalMode) listState.firstVisibleItemIndex + 1 else pagerState.currentPage + 1
        }
    }
    var bookmarked by remember(printed) { mutableStateOf(AppPrefs.isBookmarked(ctx, printed)) }
    LaunchedEffect(printed) { AppPrefs.setLastRead(ctx, printed) }

    val pageSound = rememberPageSound()
    var turnTrigger by remember { mutableIntStateOf(0) }
    var lastSettled by remember { mutableIntStateOf(pagerState.settledPage) }
    LaunchedEffect(pagerState.settledPage) {
        if (!verticalMode && pagerState.settledPage != lastSettled) {
            lastSettled = pagerState.settledPage
            pageSound.play()
            turnTrigger++
        }
    }

    fun switchMode(toVertical: Boolean) {
        val current = printed
        zoomed = false
        scope.launch {
            if (toVertical) listState.scrollToItem(current - 1) else pagerState.scrollToPage(current - 1)
        }
        verticalMode = toVertical
        AppPrefs.setVerticalReadMode(ctx, toVertical)
    }

    fun jumpTo(page: Int) {
        scope.launch {
            if (verticalMode) listState.scrollToItem(page - 1) else pagerState.scrollToPage(page - 1)
        }
    }

    val night = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val pageBg = if (night) Color.Black else Color.White
    val filter = if (night) NightInvert else null

    Box(Modifier.fillMaxSize().background(pageBg)) {
        if (book == null) {
            MissingBookNotice(onBack)
        } else if (verticalMode) {
            ZoomablePage(
                modifier = Modifier.fillMaxSize(),
                onTap = { showChrome = !showChrome },
                onZoomChange = {}
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(QuranMap.TOTAL_PAGES) { index ->
                        val printedPage = index + 1
                        val ratio = remember(index) { book.aspectRatio(index) / (1f - CROP_BOTTOM) }
                        Box(Modifier.fillMaxWidth().padding(horizontal = 4.dp).aspectRatio(ratio)) {
                            PageBitmap(book, printedPage, filter)
                        }
                    }
                }
            }
        } else {
            HorizontalPager(
                state = pagerState,
                // Quran is read right-to-left: swiping left goes to the next page.
                reverseLayout = true,
                beyondViewportPageCount = 1,
                userScrollEnabled = !zoomed,
                modifier = Modifier.fillMaxSize()
            ) { index ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // 3D page turn: the page rotates around its inner edge as it moves.
                            val f = (index - (pagerState.currentPage + pagerState.currentPageOffsetFraction)).coerceIn(-1f, 1f)
                            rotationY = f * 60f
                            cameraDistance = 14f * density
                            transformOrigin = TransformOrigin(if (f >= 0f) 0f else 1f, 0.5f)
                        }
                ) {
                    ZoomablePage(
                        onTap = { showChrome = !showChrome },
                        onZoomChange = { zoomed = it },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        PageBitmap(book, index + 1, filter)
                    }
                }
            }
        }

        if (verticalMode && listState.isScrollInProgress && book != null) {
            ScrollBubble(
                printed = printed,
                surahName = QuranMap.surahForPage(printed).banglaName,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)
            )
        }
        if (verticalMode && book != null) {
            PageWatermark(
                printed = printed,
                surahName = QuranMap.surahForPage(printed).banglaName,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        if (showChrome && book != null && !verticalMode) {
            PageScrubber(
                printed = printed,
                total = QuranMap.TOTAL_PAGES,
                onJump = { jumpTo(it) },
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
            )
        }

        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            ReadingTopBar(
                printed = printed,
                bookmarked = bookmarked,
                verticalMode = verticalMode,
                onBack = onBack,
                onToggleMode = { switchMode(!verticalMode) },
                onToggleBookmark = { bookmarked = AppPrefs.toggleBookmark(ctx, printed) }
            )
        }

        if (!verticalMode && book != null) {
            TurnPill(
                trigger = turnTrigger,
                printed = printed,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 92.dp)
            )
        }
        if (verticalMode && book != null) {
            LiftScrollbar(
                listState = listState,
                total = QuranMap.TOTAL_PAGES,
                onJump = { idx -> scope.launch { listState.scrollToItem(idx) } },
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp)
            )
        }

        if (book != null && tutorialStep > 0) {
            ModeTutorialOverlay(
                step = tutorialStep,
                onHighlightTap = {
                    if (tutorialStep == 1) {
                        switchMode(true)
                        tutorialStep = 2
                    } else {
                        switchMode(false)
                        tutorialStep = 0
                        AppPrefs.setReadTutorialSeen(ctx, true)
                    }
                },
                onSkip = {
                    tutorialStep = 0
                    AppPrefs.setReadTutorialSeen(ctx, true)
                }
            )
        }
    }
}

/** Plays the page-turn sound from res/raw/page_flip (any audio format). Silent if the file is missing. */
private class PageSound(val pool: SoundPool, private val soundId: Int) {
    fun play() {
        if (soundId != 0) pool.play(soundId, 1f, 1f, 1, 0, 1f)
    }
}

@Composable
private fun rememberPageSound(): PageSound {
    val ctx = LocalContext.current
    val sound = remember {
        val pool = SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
        // Looked up by name so the app still builds when the sound file has not been added yet.
        val resId = ctx.resources.getIdentifier("page_flip", "raw", ctx.packageName)
        val id = if (resId != 0) pool.load(ctx, resId, 1) else 0
        PageSound(pool, id)
    }
    DisposableEffect(sound) {
        onDispose { sound.pool.release() }
    }
    return sound
}

/**
 * Pinch-to-zoom, pan when zoomed, double-tap to zoom in/out, single tap to toggle the top bar.
 * Single-finger drags pass through to the pager or list while the page is not zoomed.
 */
@Composable
private fun ZoomablePage(
    modifier: Modifier,
    onTap: () -> Unit,
    onZoomChange: (Boolean) -> Unit,
    content: @Composable () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }

    fun clamp(o: Offset, s: Float): Offset {
        val maxX = (s - 1f) * size.width / 2f
        val maxY = (s - 1f) * size.height / 2f
        return Offset(o.x.coerceIn(-maxX, maxX), o.y.coerceIn(-maxY, maxY))
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { size = it }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = { pos ->
                        if (scale > 1f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            val target = DOUBLE_TAP_ZOOM
                            val center = Offset(size.width / 2f, size.height / 2f)
                            scale = target
                            offset = clamp((center - pos) * (target - 1f), target)
                        }
                        onZoomChange(scale > 1f)
                    }
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.count { it.pressed }
                        if (pressed >= 2) {
                            scale = (scale * event.calculateZoom()).coerceIn(1f, MAX_ZOOM)
                            offset = if (scale > 1f) clamp(offset + event.calculatePan(), scale) else Offset.Zero
                            event.changes.forEach { it.consume() }
                            onZoomChange(scale > 1f)
                        } else if (scale > 1f && pressed == 1) {
                            offset = clamp(offset + event.calculatePan(), scale)
                            event.changes.forEach { it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
        ) {
            content()
        }
    }
}

@Composable
private fun PageBitmap(book: PdfBook, printed: Int, filter: ColorFilter?) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val widthPx = with(LocalDensity.current) { maxWidth.roundToPx() }
        // Render 1.5x so zoomed-in pages stay sharp.
        val renderWidth = (widthPx * 1.5f).toInt()
        val bitmap by produceState<Bitmap?>(initialValue = null, printed, renderWidth) {
            value = withContext(Dispatchers.IO) { book.render(printed - 1, renderWidth) }
        }
        val bmp = bitmap
        if (bmp != null) {
            val image = remember(bmp) { bmp.asImageBitmap() }
            Canvas(Modifier.fillMaxSize()) {
                val srcW = image.width.toFloat()
                val srcH = image.height * (1f - CROP_BOTTOM)
                val scale = min(size.width / srcW, size.height / srcH) * PAGE_ZOOM
                val dw = (srcW * scale).roundToInt()
                val dh = (srcH * scale).roundToInt()
                drawImage(
                    image = image,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(image.width, srcH.roundToInt()),
                    dstOffset = IntOffset(((size.width - dw) / 2f).roundToInt(), ((size.height - dh) / 2f).roundToInt()),
                    dstSize = IntSize(dw, dh),
                    colorFilter = filter
                )
            }
        } else {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ReadingTopBar(
    printed: Int,
    bookmarked: Boolean,
    verticalMode: Boolean,
    onBack: () -> Unit,
    onToggleMode: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val surah = QuranMap.surahForPage(printed)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f))
            .padding(top = 4.dp, start = 4.dp, end = 4.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("ফিরে যান"), tint = MaterialTheme.colorScheme.onBackground)
        }
        Column(Modifier.weight(1f)) {
            Text("${tr("সূরা:")} ${surah.banglaName}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
            Text("${tr("পৃষ্ঠা")} ${printed.toBn()}", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
        }
        IconButton(onClick = onToggleMode) {
            Icon(
                if (verticalMode) Icons.Filled.ViewCarousel else Icons.Filled.ViewStream,
                contentDescription = if (verticalMode) tr("পৃষ্ঠা উল্টানো মোড") else tr("লিফট মোড"),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        IconButton(onClick = onToggleBookmark) {
            Icon(
                if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                contentDescription = tr("বুকমার্ক"),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * First-run guide: darkens the screen and points a moving finger at the lift-mode button.
 * Step 1 asks to switch to lift mode, step 2 asks to switch back to page-turn mode.
 */
@Composable
private fun ModeTutorialOverlay(step: Int, onHighlightTap: () -> Unit, onSkip: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "guide")
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "bob"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            // Swallows taps everywhere except the highlighted button.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
    ) {
        // Highlight ring placed over the lift-mode button in the top bar.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 4.dp, end = 52.dp)
                .size(48.dp)
                .border(2.dp, GreenRing, CircleShape)
                .clickable(onClick = onHighlightTap)
        )
        Column(
            Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 64.dp, end = 12.dp, start = 40.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = if (step == 1) {
                    tr("পৃষ্ঠা একটার পর একটা নিচে দেখতে (লিফট মোড) এখানে ট্যাপ করুন")
                } else {
                    tr("আবার পৃষ্ঠা উল্টানোর মোডে ফিরতে এখানে ট্যাপ করুন")
                },
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "👆",
                fontSize = 44.sp,
                modifier = Modifier
                    .padding(end = 14.dp)
                    .offset(y = bob.dp)
            )
        }
        TextButton(
            onClick = onSkip,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 36.dp)
        ) {
            Text(tr("এড়িয়ে যান"), color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
private fun MissingBookNotice(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text(tr("কোরআনের পৃষ্ঠা পাওয়া যায়নি"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            tr("আপনার কোরআন শরীফের PDF ফাইলটি app/src/main/assets/book.pdf নামে রাখুন, তারপর আবার বিল্ড করুন।"),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))
        androidx.compose.material3.Button(onClick = onBack) { Text(tr("ফিরে যান")) }
    }
}

/** Shown while scrolling in lift mode: big page number with the surah name. */
@Composable
private fun ScrollBubble(printed: Int, surahName: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(printed.toBn(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
        Text(surahName, fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
    }
}

/** Bottom page scrubber: drag to jump to any page. */
@Composable
private fun PageScrubber(printed: Int, total: Int, onJump: (Int) -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${tr("পৃষ্ঠা")} ${printed.toBn()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("${tr("মোট")} ${total.toBn()}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(
            value = printed.toFloat(),
            onValueChange = { onJump(it.roundToInt()) },
            valueRange = 1f..total.toFloat(),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        )
    }
}

/**
 * Lift mode: when the page changes, the page number and surah name flash
 * faintly over the page like a watermark and fade out after about 1.5 seconds.
 */
@Composable
private fun PageWatermark(printed: Int, surahName: String, modifier: Modifier) {
    var show by remember { mutableStateOf(false) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(printed) {
        if (first) {
            first = false
            return@LaunchedEffect
        }
        show = true
        delay(1000)
        show = false
    }
    val alpha by animateFloatAsState(
        targetValue = if (show) 0.22f else 0f,
        animationSpec = tween(durationMillis = if (show) 120 else 500),
        label = "pageWatermark"
    )
    if (alpha > 0.001f) {
        Column(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surface.copy(alpha = alpha * 0.85f), RoundedCornerShape(28.dp))
                .padding(horizontal = 26.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "${tr("পৃষ্ঠা")} ${printed.toBn()}",
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary.copy(alpha = alpha)
            )
            Text(
                surahName,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = alpha)
            )
        }
    }
}

/** Lift mode: a slim scrollbar on the right. Drag the thumb to move through the book. */
@Composable
private fun LiftScrollbar(listState: LazyListState, total: Int, onJump: (Int) -> Unit, modifier: Modifier) {
    val thumbHeight = 46.dp
    val fraction by remember {
        derivedStateOf {
            if (total <= 1) 0f else (listState.firstVisibleItemIndex.toFloat() / (total - 1)).coerceIn(0f, 1f)
        }
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight(0.8f)
            .width(30.dp)
            .pointerInput(total) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val f = (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onJump((f * (total - 1)).roundToInt())
                }
            }
    ) {
        val travel = maxHeight - thumbHeight
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(y = travel * fraction)
                .size(width = 14.dp, height = thumbHeight)
                .clip(RoundedCornerShape(7.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

/** Flip mode: a short pill with page, para and surah that shows after each page turn, then fades. */
@Composable
private fun TurnPill(trigger: Int, printed: Int, modifier: Modifier) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            visible = true
            delay(1400)
            visible = false
        }
    }
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        Row(
            Modifier
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f), RoundedCornerShape(24.dp))
                .padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${tr("পৃষ্ঠা")} ${printed.toBn()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("  |  ", fontSize = 13.sp, color = MaterialTheme.colorScheme.outline)
            Text("${tr("পারা")} ${QuranMap.paraForPage(printed).number.toBn()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB8860B))
            Text("  |  ", fontSize = 13.sp, color = MaterialTheme.colorScheme.outline)
            Text("${tr("সূরা:")} ${QuranMap.surahForPage(printed).banglaName}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
