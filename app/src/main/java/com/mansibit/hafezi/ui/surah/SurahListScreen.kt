package com.mansibit.hafezi.ui.surah

import com.mansibit.hafezi.ui.common.SegmentedSwitch
import com.mansibit.hafezi.util.tr

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mansibit.hafezi.data.ALL_SURAHS
import com.mansibit.hafezi.data.QuranMap
import com.mansibit.hafezi.data.SurahInfo
import com.mansibit.hafezi.ui.common.AppSearchField
import com.mansibit.hafezi.ui.common.NumberedItemCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.util.toBn
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.Alignment

@Composable
fun SurahListScreen(onBack: () -> Unit, onOpenPage: (Int) -> Unit, onSwitch: () -> Unit = {}) {
    var query by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    val results = remember(query) { filterSurahs(query) }

    ScreenScaffold(title = tr("সূরা তালিকা"), subtitle = tr("১১৪টি সূরা"), onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SegmentedSwitch(listOf(tr("সূরা"), tr("পারা")), 0, { if (it == 1) onSwitch() }, modifier = Modifier.weight(1f))
                IconButton(onClick = { searchOpen = !searchOpen; if (!searchOpen) query = "" }) {
                    Icon(Icons.Filled.Search, contentDescription = tr("সূরা খোঁজ"), tint = MaterialTheme.colorScheme.primary)
                }
            }
            if (searchOpen) AppSearchField(query, { query = it }, tr("সূরা খুঁজুন (বাংলা, আরবি বা নম্বর)"))
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(results, key = { it.number }) { s ->
                    NumberedItemCard(
                        number = s.number,
                        title = s.banglaName,
                        subtitle = "${s.type} • ${s.verseCount.toBn()} আয়াত • পারা ${QuranMap.paraForPage(QuranMap.surahStartPage(s.number)).number.toBn()}",
                        trailing = s.arabicName,
                        onClick = { onOpenPage(QuranMap.surahStartPage(s.number)) }
                    )
                }
            }
        }
    }
}

internal fun filterSurahs(query: String): List<SurahInfo> {
    val q = query.trim()
    if (q.isEmpty()) return ALL_SURAHS
    val asNumber = q.toIntOrNull()
    return ALL_SURAHS.filter { s ->
        (asNumber != null && s.number == asNumber) ||
            s.banglaName.contains(q, ignoreCase = true) ||
            s.arabicName.contains(q) ||
            s.aliases.any { it.contains(q, ignoreCase = true) }
    }
}
