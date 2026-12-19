package com.mansibit.hafezi.ui.tasbeeh

import com.mansibit.hafezi.util.tr

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.mansibit.hafezi.data.AppPrefs
import com.mansibit.hafezi.data.TasbeehSession
import com.mansibit.hafezi.ui.common.GoldCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.ui.common.rememberResumeTick
import com.mansibit.hafezi.util.normalizeDigits
import com.mansibit.hafezi.util.toBn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class Dhikr(val bangla: String, val arabic: String)

private val DHIKRS = listOf(
    Dhikr(tr("সুবহানাল্লাহ"), "سُبْحَانَ اللّٰهِ"),
    Dhikr(tr("আলহামদুলিল্লাহ"), "ٱلْحَمْدُ لِلَّهِ"),
    Dhikr(tr("আল্লাহু আকবার"), "ٱللَّهُ أَكْبَرُ"),
    Dhikr(tr("লা ইলাহা ইল্লাল্লাহ"), "لَا إِلَٰهَ إِلَّا ٱللَّهُ"),
    Dhikr(tr("আস্তাগফিরুল্লাহ"), "أَسْتَغْفِرُ ٱللَّهَ")
)

private val TARGETS = listOf(33, 99, 100, 1000)

@Composable
fun TasbeehScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val tick = rememberResumeTick()

    var dhikrIndex by rememberSaveable { mutableStateOf(0) }
    var target by rememberSaveable { mutableStateOf(33) }
    var custom by rememberSaveable { mutableStateOf(false) }
    var customText by rememberSaveable { mutableStateOf("") }
    var count by rememberSaveable { mutableStateOf(0) }
    val history = remember(tick) { AppPrefs.tasbeehHistory(ctx) }

    val effectiveTarget = if (custom) customText.normalizeDigits().toIntOrNull()?.takeIf { it > 0 } ?: 1 else target
    val progress = (count.toFloat() / effectiveTarget).coerceIn(0f, 1f)
    val dhikr = DHIKRS[dhikrIndex]

    ScreenScaffold(title = tr("ডিজিটাল তাসবীহ"), subtitle = tr("ট্যাপ করে গণনা করুন"), onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DHIKRS.indices.toList()) { i ->
                        FilterChip(
                            selected = i == dhikrIndex,
                            onClick = { if (i != dhikrIndex) { dhikrIndex = i; count = 0 } },
                            label = { Text(DHIKRS[i].bangla) }
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TARGETS.forEach { t ->
                        FilterChip(
                            selected = !custom && t == target,
                            onClick = { custom = false; target = t; count = 0 },
                            label = { Text(t.toBn()) }
                        )
                    }
                    FilterChip(
                        selected = custom,
                        onClick = { custom = true; count = 0 },
                        label = { Text(tr("কাস্টম")) }
                    )
                }
            }
            if (custom) {
                item {
                    OutlinedTextField(
                        value = customText,
                        onValueChange = { customText = it },
                        singleLine = true,
                        label = { Text(tr("লক্ষ্য সংখ্যা")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            item {
                GoldCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            IconButton(onClick = {
                                dhikrIndex = (dhikrIndex - 1 + DHIKRS.size) % DHIKRS.size
                                count = 0
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("আগের যিকির"), tint = MaterialTheme.colorScheme.primary)
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(vertical = 14.dp, horizontal = 8.dp)
                            ) {
                                Text(dhikr.bangla, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(Modifier.height(4.dp))
                                Text(dhikr.arabic, fontSize = 22.sp, color = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = {
                                dhikrIndex = (dhikrIndex + 1) % DHIKRS.size
                                count = 0
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = tr("পরের যিকির"), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Text("${tr("লক্ষ্য:")} ${effectiveTarget.toBn()} ${tr("বার")}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(18.dp))
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
                            CircularProgressIndicator(
                                progress = progress,
                                modifier = Modifier.size(240.dp),
                                strokeWidth = 10.dp,
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.outlineVariant
                            )
                            Box(
                                modifier = Modifier
                                    .size(200.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        count++
                                        if (AppPrefs.haptic(ctx)) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(count.toBn(), fontSize = 56.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                                    Text(tr("ট্যাপ করুন"), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { if (count > 0) count-- },
                                modifier = Modifier.weight(1f)
                            ) { Text(tr("পূর্বাবস্থা")) }
                            OutlinedButton(onClick = { count = 0 }, modifier = Modifier.weight(1f)) { Text(tr("রিসেট")) }
                            Button(
                                onClick = {
                                    if (count > 0) {
                                        AppPrefs.addTasbeehSession(ctx, TasbeehSession(dhikr.bangla, effectiveTarget, count, System.currentTimeMillis()))
                                        count = 0
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text(tr("সংরক্ষণ")) }
                        }
                    }
                }
            }
            item {
                Text(tr("তাসবীহ ইতিহাস"), fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
            if (history.isEmpty()) {
                item {
                    GoldCard {
                        Text(
                            tr("এখনও কোনো তাসবীহ সেশন সংরক্ষিত হয়নি।"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(history) { s ->
                    GoldCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(s.dhikr, fontWeight = FontWeight.Bold)
                                Text(
                                    SimpleDateFormat("d MMM yyyy, hh:mm a", Locale("bn", "BD")).format(Date(s.savedAt)),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${s.count.toBn()} / ${s.target.toBn()}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}
