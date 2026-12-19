package com.mansibit.hafezi.ui.quick

import com.mansibit.hafezi.util.tr

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mansibit.hafezi.data.ALL_SURAHS
import com.mansibit.hafezi.data.AppPrefs
import com.mansibit.hafezi.data.QuranMap
import com.mansibit.hafezi.ui.common.GoldCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.util.toBn

@Composable
fun QuickSurahsScreen(onBack: () -> Unit, onOpenPage: (Int) -> Unit) {
    val ctx = LocalContext.current
    var list by remember { mutableStateOf(AppPrefs.quickSurahs(ctx)) }
    var showAdd by remember { mutableStateOf(false) }

    fun save(newList: List<Int>) {
        list = newList
        AppPrefs.saveQuickSurahs(ctx, newList)
    }

    ScreenScaffold(
        title = tr("দ্রুত পড়ার সূরাসমূহ"),
        subtitle = tr("সূরা সাজান, যোগ বা মুছুন"),
        onBack = onBack,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Filled.Add, contentDescription = tr("সূরা যোগ করুন"), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(list) { index, number ->
                val surah = ALL_SURAHS.firstOrNull { it.number == number }
                GoldCard(onClick = { onOpenPage(QuranMap.surahStartPage(number)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(surah?.banglaName ?: "${tr("সূরা")} $number", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(
                                "${number.toBn()} • ${surah?.arabicName ?: ""}",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(enabled = index > 0, onClick = {
                            val l = list.toMutableList()
                            l.add(index - 1, l.removeAt(index))
                            save(l)
                        }) { Icon(Icons.Filled.KeyboardArrowUp, contentDescription = tr("উপরে")) }
                        IconButton(enabled = index < list.size - 1, onClick = {
                            val l = list.toMutableList()
                            l.add(index + 1, l.removeAt(index))
                            save(l)
                        }) { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = tr("নিচে")) }
                        IconButton(onClick = { save(list.filterIndexed { i, _ -> i != index }) }) {
                            Icon(Icons.Filled.Delete, contentDescription = tr("মুছুন"), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        val available = ALL_SURAHS.filter { it.number !in list }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(tr("সূরা যোগ করুন"), fontWeight = FontWeight.Bold) },
            text = {
                if (available.isEmpty()) {
                    Text(tr("সব সূরা ইতিমধ্যে যোগ করা আছে।"))
                } else {
                    LazyColumn(Modifier.height(380.dp)) {
                        items(available) { s ->
                            TextButton(
                                onClick = {
                                    save(list + s.number)
                                    showAdd = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${s.number.toBn()}. ${s.banglaName}", modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(tr("বন্ধ করুন")) } }
        )
    }
}
