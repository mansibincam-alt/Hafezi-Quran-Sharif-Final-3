package com.mansibit.hafezi.ui.home

import com.mansibit.hafezi.util.tr

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import com.mansibit.hafezi.util.toBn
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mansibit.hafezi.R
import com.mansibit.hafezi.data.AppPrefs
import com.mansibit.hafezi.data.Content
import com.mansibit.hafezi.data.QuranMap
import com.mansibit.hafezi.navigation.Routes
import com.mansibit.hafezi.ui.common.AppLogo
import com.mansibit.hafezi.ui.common.GoldCard
import com.mansibit.hafezi.ui.common.SectionTitle
import com.mansibit.hafezi.ui.common.rememberResumeTick
import com.mansibit.hafezi.ui.theme.Gold
import com.mansibit.hafezi.ui.theme.GoldSoft
import com.mansibit.hafezi.data.ALL_SURAHS
import kotlinx.coroutines.delay
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset

private val BANNERS = listOf(
    R.drawable.banner_1, R.drawable.banner_2, R.drawable.banner_3, R.drawable.banner_4,
    R.drawable.banner_5, R.drawable.banner_6, R.drawable.banner_7, R.drawable.banner_8
)

private data class Feature(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: String,
    val art: FeatureArt
)

private val FEATURES = listOf(
    Feature("সূরা তালিকা", Icons.Filled.MenuBook, Routes.SURAHS, FeatureArt.QURAN_REHAL),
    Feature("পারা তালিকা", Icons.Filled.LibraryBooks, Routes.PARAS, FeatureArt.QURAN_PARA),
    Feature("পৃষ্ঠা খোঁজ", Icons.Filled.Search, Routes.SEARCH, FeatureArt.SEARCH),
    Feature("বুকমার্ক", Icons.Filled.Bookmark, Routes.BOOKMARKS, FeatureArt.BOOKMARK),
    Feature("ডিজিটাল তাসবীহ", Icons.Filled.TouchApp, Routes.TASBEEH, FeatureArt.TASBIH),
    Feature("গুরুত্বপূর্ণ দো'আ", Icons.Filled.Favorite, Routes.DUA, FeatureArt.DUA),
    Feature("কিবলা কম্পাস", Icons.Filled.Explore, Routes.QIBLA, FeatureArt.QIBLA),
    Feature("অডিও কুরআন", Icons.Filled.Headphones, Routes.AUDIO, FeatureArt.AUDIO)
)

@Composable
fun HomeScreen(
    night: Boolean,
    onToggleNight: (Offset) -> Unit,
    onNavigate: (String) -> Unit,
    onOpenPage: (Int) -> Unit
) {
    val ctx = LocalContext.current
    val tick = rememberResumeTick()
    val quick = remember(tick) { AppPrefs.quickSurahs(ctx) }
    val lastPage = remember(tick) { AppPrefs.lastReadPage(ctx) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Header(night, onToggleNight, onOpenSettings = { onNavigate(Routes.SETTINGS) }) }
            item { BannerSlider() }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(tr("দ্রুত পড়ার সূরাসমূহ"), Modifier.weight(1f))
                    TextButton(onClick = { onNavigate(Routes.QUICK) }) { Text(tr("সবগুলো")) }
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(quick) { surahNumber ->
                        val surah = ALL_SURAHS.firstOrNull { it.number == surahNumber }
                        QuickSurahPill(
                            label = surah?.banglaName ?: "${tr("সূরা")} $surahNumber",
                            onClick = { onOpenPage(QuranMap.surahStartPage(surahNumber)) }
                        )
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(tr("প্রধান ফিচারসমূহ"), Modifier.weight(1f))
                    if (lastPage != null) {
                        LastReadButton(page = lastPage, onClick = { onOpenPage(lastPage) })
                    }
                }
            }
            val rows = FEATURES.chunked(2)
            items(rows) { pair ->
                val isLastSingle = pair.size == 1
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (isLastSingle) {
                        FeatureTile(pair[0], Modifier.fillMaxWidth()) { onNavigate(pair[0].route) }
                    } else {
                        pair.forEach { feature ->
                            FeatureTile(feature, Modifier.weight(1f)) { onNavigate(feature.route) }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

/** Green-bordered shortcut to the last read page, shown in the features header row. */
@Composable
private fun LastReadButton(page: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.5.dp, Color(0xFF1E8A5A), RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.History, contentDescription = null, tint = Color(0xFF1E8A5A), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Column {
            Text(tr("সর্বশেষ পঠিত"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E8A5A))
            Text("${tr("পৃষ্ঠা")} ${page.toBn()}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF1E8A5A), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun QuickSurahPill(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun Header(night: Boolean, onToggleNight: (Offset) -> Unit, onOpenSettings: () -> Unit) {
    var toggleCenter by remember { mutableStateOf(Offset.Unspecified) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        AppLogo(size = 48.dp, modifier = Modifier.clip(CircleShape), zoom = 1.45f)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(tr("হাফেজি কুরআন শরীফ"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(tr("হাফেজি এডিশন"), fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
        }
        IconButton(
            onClick = { onToggleNight(toggleCenter) },
            modifier = Modifier.onGloballyPositioned { coords ->
                toggleCenter = coords.positionInWindow() + Offset(coords.size.width / 2f, coords.size.height / 2f)
            }
        ) {
            Icon(
                if (night) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = if (night) tr("সানলাইট মোড") else tr("নাইট মোড"),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        IconButton(onClick = onOpenSettings) {
            Icon(Icons.Filled.Settings, contentDescription = tr("সেটিংস"), tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun BannerSlider() {
    val pagerState = rememberPagerState(pageCount = { BANNERS.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(5000)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % BANNERS.size)
        }
    }

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(200.dp),
            pageSpacing = 12.dp
        ) { page ->
            BannerSlide(BANNERS[page])
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            BANNERS.indices.forEach { i ->
                val selected = i == pagerState.currentPage
                val w by animateDpAsState(if (selected) 22.dp else 8.dp, label = "dot")
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .height(8.dp)
                        .width(w)
                        .background(
                            if (selected) Gold else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(4.dp)
                        )
                )
            }
        }
    }
}

@Composable
private fun BannerSlide(imageRes: Int) {
    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp))) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun FeatureTile(feature: Feature, modifier: Modifier, onClick: () -> Unit) {
    FeatureCard(label = feature.label, art = feature.art, modifier = modifier, onClick = onClick)
}
