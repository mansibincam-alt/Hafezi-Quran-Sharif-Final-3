package com.mansibit.hafezi.ui.dua

import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Shield
import com.mansibit.hafezi.util.tr

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mansibit.hafezi.data.AppPrefs
import com.mansibit.hafezi.data.Content
import com.mansibit.hafezi.data.Dua
import com.mansibit.hafezi.ui.common.AppSearchField
import com.mansibit.hafezi.ui.common.GoldCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.ui.common.rememberResumeTick

private val DUA_ICONS = listOf(
    Icons.Filled.Star, Icons.Filled.Home, Icons.Filled.Info,
    Icons.Filled.Create, Icons.Filled.Place, Icons.Filled.Notifications
)

/** Icon that matches what the dua is about (car for travel, moon for sleep, etc.). */
private fun categoryIcon(category: String) = when {
    category.contains("নামাজ") -> Icons.Filled.MenuBook
    category.contains("খাবার") -> Icons.Filled.Restaurant
    category.contains("ঘুম") -> Icons.Filled.Bedtime
    category.contains("ভ্রমণ") -> Icons.Filled.DirectionsCar
    category.contains("সকাল") -> Icons.Filled.WbSunny
    category.contains("অযু") -> Icons.Filled.WaterDrop
    category.contains("বিপদ") -> Icons.Filled.Shield
    category.contains("মসজিদ") -> Icons.Filled.Place
    else -> DUA_ICONS[category.hashCode().mod(DUA_ICONS.size)]
}

private const val ALL = "সবগুলো"
private const val FAVORITES = "পছন্দের"

@Composable
fun DuaScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val tick = rememberResumeTick()
    val duas = remember { Content.duas(ctx) }
    val categories = remember { Content.duaCategories(ctx) }
    val favorites = remember(tick) { AppPrefs.favoriteDuas(ctx) }

    var selected by remember { mutableStateOf(ALL) }
    var query by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<Int?>(null) }
    var favState by remember(tick) { mutableStateOf(favorites) }

    val shown = remember(selected, query, favState, duas) {
        duas.filter { d ->
            val inCategory = when (selected) {
                ALL -> true
                FAVORITES -> favState.contains(d.id)
                else -> d.category == selected
            }
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                d.title.contains(q, ignoreCase = true) ||
                d.meaning.contains(q, ignoreCase = true) ||
                d.arabic.contains(q)
            inCategory && matchesQuery
        }
    }

    ScreenScaffold(
        title = tr("গুরুত্বপূর্ণ দো'আ"),
        subtitle = tr("দৈনন্দিন জীবনের প্রয়োজনীয় মাসনূন দো'আসমূহ"),
        onBack = onBack
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            AppSearchField(query, { query = it }, tr("দো'আ, আরবি বা ক্যাটাগরি দিয়ে খুঁজুন"))
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(ALL, FAVORITES) + categories) { label ->
                    FilterChip(
                        selected = selected == label,
                        onClick = { selected = label },
                        label = { Text(tr(label), maxLines = 1) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(shown, key = { it.id }) { dua ->
                    DuaCard(
                        dua = dua,
                        expanded = expandedId == dua.id,
                        favorite = favState.contains(dua.id),
                        onToggleExpand = { expandedId = if (expandedId == dua.id) null else dua.id },
                        onToggleFavorite = {
                            AppPrefs.toggleFavoriteDua(ctx, dua.id)
                            favState = AppPrefs.favoriteDuas(ctx)
                        }
                    )
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun DuaCard(
    dua: Dua,
    expanded: Boolean,
    favorite: Boolean,
    onToggleExpand: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    GoldCard(onClick = onToggleExpand) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (dua.title.contains("মসজিদ")) {
                    Text("🕌", fontSize = 20.sp)
                } else {
                    Icon(
                        categoryIcon(dua.category),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(dua.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(dua.category, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = tr("পছন্দের"),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
        if (expanded) {
            HorizontalDivider(Modifier.padding(vertical = 10.dp))
            if (dua.arabic.isNotBlank()) {
                Text(
                    dua.arabic,
                    fontSize = 20.sp,
                    textAlign = TextAlign.End,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
            }
            if (dua.pronunciation.isNotBlank()) {
                Text(tr("উচ্চারণ"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Text(dua.pronunciation, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
            }
            if (dua.meaning.isNotBlank()) {
                Text(tr("অর্থ"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Text(dua.meaning, fontSize = 14.sp)
            }
            if (dua.reference.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text("${tr("সূত্র:")} ${dua.reference}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
