package com.mansibit.hafezi.ui.search

import com.mansibit.hafezi.util.tr

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mansibit.hafezi.data.QuranMap
import com.mansibit.hafezi.ui.common.GoldCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.util.normalizeDigits
import com.mansibit.hafezi.util.toBn
import com.mansibit.hafezi.ui.common.SegmentedSwitch

@Composable
fun PageSearchScreen(onBack: () -> Unit, onOpenPage: (Int) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }

    ScreenScaffold(title = tr("পৃষ্ঠা নম্বর খোঁজ"), subtitle = "১ থেকে ${QuranMap.TOTAL_PAGES.toBn()} পর্যন্ত", onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            SegmentedSwitch(
                labels = listOf(tr("পৃষ্ঠা"), tr("পারা")),
                selected = tab,
                onSelect = { tab = it },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            if (tab == 0) PageTab(onOpenPage) else ParaTab(onOpenPage)
        }
    }
}

@Composable
private fun PageTab(onOpenPage: (Int) -> Unit) {
    var input by remember { mutableStateOf("") }
    val parsed = input.normalizeDigits().toIntOrNull()
    val valid = parsed != null && parsed in 1..QuranMap.TOTAL_PAGES

    GoldCard {
        Text(tr("পৃষ্ঠা নম্বর লিখুন"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("${tr("পৃষ্ঠা")} (১-${QuranMap.TOTAL_PAGES.toBn()})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = input.isNotBlank() && !valid
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { parsed?.let { onOpenPage(it) } },
            enabled = valid,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.Filled.Search, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(tr("পৃষ্ঠা খুলুন"), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ParaTab(onOpenPage: (Int) -> Unit) {
    var paraInput by remember { mutableStateOf("") }
    var pageInput by remember { mutableStateOf("") }
    val para = paraInput.normalizeDigits().toIntOrNull()?.takeIf { it in 1..30 }
    val pageInPara = pageInput.normalizeDigits().toIntOrNull()
    val paraValid = para != null
    val targetPage: Int? = para?.let { p ->
        val start = QuranMap.paraStartPage(p)
        val end = QuranMap.paraEndPage(p)
        if (pageInPara == null) start else (start + pageInPara - 1).coerceIn(start, end)
    }

    GoldCard {
        Text(tr("পারা নম্বর লিখুন (১-৩০)"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = paraInput,
            onValueChange = { paraInput = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(tr("পারা")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = paraInput.isNotBlank() && !paraValid
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = pageInput,
            onValueChange = { pageInput = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(tr("পারার ভেতরের পৃষ্ঠা (ঐচ্ছিক)")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { targetPage?.let(onOpenPage) },
            enabled = paraValid,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(tr("পারা খুলুন"), fontWeight = FontWeight.Bold)
        }
    }
}
