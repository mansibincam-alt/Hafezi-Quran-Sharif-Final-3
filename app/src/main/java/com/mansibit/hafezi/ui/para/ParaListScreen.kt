package com.mansibit.hafezi.ui.para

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
import com.mansibit.hafezi.data.ALL_PARAS
import com.mansibit.hafezi.data.ParaInfo
import com.mansibit.hafezi.data.QuranMap
import com.mansibit.hafezi.ui.common.AppSearchField
import com.mansibit.hafezi.ui.common.NumberedItemCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.util.normalizeDigits
import com.mansibit.hafezi.util.toBn
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.Alignment

@Composable
fun ParaListScreen(onBack: () -> Unit, onOpenPage: (Int) -> Unit, onSwitch: () -> Unit = {}) {
    var query by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    val results = remember(query) { filterParas(query) }

    ScreenScaffold(title = tr("পারা তালিকা"), subtitle = tr("৩০ পারা"), onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SegmentedSwitch(listOf(tr("সূরা"), tr("পারা")), 1, { if (it == 0) onSwitch() }, modifier = Modifier.weight(1f))
                IconButton(onClick = { searchOpen = !searchOpen; if (!searchOpen) query = "" }) {
                    Icon(Icons.Filled.Search, contentDescription = tr("পারা খোঁজ"), tint = MaterialTheme.colorScheme.primary)
                }
            }
            if (searchOpen) AppSearchField(query, { query = it }, tr("পারা খুঁজুন (বাংলা, আরবি বা নম্বর)"))
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(results, key = { it.number }) { para ->
                    NumberedItemCard(
                        number = para.number,
                        title = para.banglaName,
                        subtitle = "${tr("পৃষ্ঠা")} ${QuranMap.paraStartPage(para.number).toBn()} থেকে ${QuranMap.paraEndPage(para.number).toBn()}",
                        trailing = para.arabicName,
                        onClick = { onOpenPage(QuranMap.paraStartPage(para.number)) }
                    )
                }
            }
        }
    }
}

internal fun filterParas(query: String): List<ParaInfo> {
    val q = query.normalizeDigits()
    if (q.isEmpty()) return ALL_PARAS
    val asNumber = q.toIntOrNull()
    return ALL_PARAS.filter { p ->
        (asNumber != null && p.number == asNumber) ||
            p.banglaName.contains(q, ignoreCase = true) ||
            p.arabicName.contains(q)
    }
}
