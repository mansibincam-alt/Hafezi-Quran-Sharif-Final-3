package com.mansibit.hafezi.ui.lastread

import com.mansibit.hafezi.util.tr

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mansibit.hafezi.data.AppPrefs
import com.mansibit.hafezi.data.QuranMap
import com.mansibit.hafezi.ui.common.EmptyState
import com.mansibit.hafezi.ui.common.GoldCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.ui.common.rememberResumeTick
import com.mansibit.hafezi.util.toBn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LastReadScreen(onBack: () -> Unit, onOpenPage: (Int) -> Unit) {
    val ctx = LocalContext.current
    val tick = rememberResumeTick()
    val page = remember(tick) { AppPrefs.lastReadPage(ctx) }
    val savedAt = remember(tick) { AppPrefs.lastReadAt(ctx) }

    ScreenScaffold(title = tr("সর্বশেষ পঠিত"), onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (page == null) {
                EmptyState(
                    icon = Icons.Filled.History,
                    title = tr("এখনো কোনো পড়া শুরু হয়নি"),
                    message = tr("কোরআন পড়া শুরু করলে এখানে আপনার শেষ পৃষ্ঠাটি দেখা যাবে।")
                )
            } else {
                val surah = QuranMap.surahForPage(page)
                val para = QuranMap.paraForPage(page)
                GoldCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            tr("সর্বশেষ পড়া"),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            surah.arabicName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoBox(tr("পৃষ্ঠা"), page.toBn(), Modifier.weight(1f))
                        InfoBox(tr("পারা"), para.number.toBn(), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("${tr("সূরা:")} ${surah.banglaName}", fontWeight = FontWeight.Medium)
                    if (savedAt > 0L) {
                        Text(
                            "${tr("সময়:")} ${SimpleDateFormat("d MMMM yyyy, hh:mm a", Locale("bn", "BD")).format(Date(savedAt))}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { onOpenPage(page) },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("এখান থেকে পড়া শুরু করুন"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoBox(label: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}
