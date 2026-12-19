package com.mansibit.hafezi.ui.bookmark

import com.mansibit.hafezi.util.tr

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.mansibit.hafezi.data.AppPrefs
import com.mansibit.hafezi.data.Bookmark
import com.mansibit.hafezi.data.QuranMap
import com.mansibit.hafezi.ui.common.AppSearchField
import com.mansibit.hafezi.ui.common.EmptyState
import com.mansibit.hafezi.ui.common.GoldCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.ui.common.rememberResumeTick
import com.mansibit.hafezi.util.normalizeDigits
import com.mansibit.hafezi.util.toBn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BookmarkScreen(onBack: () -> Unit, onOpenPage: (Int) -> Unit) {
    val ctx = LocalContext.current
    val tick = rememberResumeTick()
    var all by remember(tick) { mutableStateOf(AppPrefs.bookmarks(ctx)) }
    var query by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }

    val shown = all.filter {
        query.isBlank() || it.title.contains(query, ignoreCase = true) || it.page.toString().contains(query.normalizeDigits())
    }

    ScreenScaffold(
        title = tr("বুকমার্ক"),
        subtitle = "${all.size.toBn()} ${tr("সংরক্ষিত")}",
        onBack = onBack,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Filled.Add, contentDescription = tr("বুকমার্ক যোগ করুন"), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            AppSearchField(query, { query = it }, tr("বুকমার্ক বা পৃষ্ঠা খুঁজুন"))
            Spacer(Modifier.height(12.dp))
            if (shown.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.Bookmark,
                    title = tr("এখনো কোনো বুকমার্ক নেই"),
                    message = tr("পড়ার সময় উপরের বুকমার্ক আইকনে চাপলে পৃষ্ঠা সংরক্ষিত হবে। অথবা + চাপুন।")
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(shown, key = { it.id }) { bm ->
                        BookmarkRow(
                            bm = bm,
                            onOpen = { onOpenPage(bm.page) },
                            onDelete = {
                                AppPrefs.deleteBookmark(ctx, bm.id)
                                all = AppPrefs.bookmarks(ctx)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddBookmarkDialog(
            onDismiss = { showAdd = false },
            onSave = { page, title ->
                AppPrefs.addBookmark(ctx, page, title)
                all = AppPrefs.bookmarks(ctx)
                showAdd = false
            }
        )
    }
}

@Composable
private fun BookmarkRow(bm: Bookmark, onOpen: () -> Unit, onDelete: () -> Unit) {
    GoldCard(onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(bm.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "পৃষ্ঠা ${bm.page.toBn()} • পারা ${QuranMap.paraForPage(bm.page).number.toBn()} • ${
                        SimpleDateFormat("d MMM yyyy", Locale("bn", "BD")).format(Date(bm.createdAt))
                    }",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = tr("মুছুন"), tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun AddBookmarkDialog(onDismiss: () -> Unit, onSave: (Int, String) -> Unit) {
    var pageText by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    val page = pageText.normalizeDigits().toIntOrNull()?.takeIf { it in 1..QuranMap.TOTAL_PAGES }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("নতুন বুকমার্ক"), fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = pageText,
                    onValueChange = { pageText = it },
                    singleLine = true,
                    label = { Text("${tr("পৃষ্ঠা নম্বর")} (১-${QuranMap.TOTAL_PAGES.toBn()})") },
                    isError = pageText.isNotBlank() && page == null,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    label = { Text(tr("নাম (ঐচ্ছিক)")) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { page?.let { onSave(it, title.trim()) } }, enabled = page != null) {
                Text(tr("সংরক্ষণ"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("বাতিল")) } }
    )
}
