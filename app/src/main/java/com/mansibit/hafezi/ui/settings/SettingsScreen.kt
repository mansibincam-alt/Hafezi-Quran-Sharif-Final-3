package com.mansibit.hafezi.ui.settings

import com.mansibit.hafezi.util.tr
import com.mansibit.hafezi.util.AppLang

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.RoundedCornerShape
import com.mansibit.hafezi.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import com.mansibit.hafezi.BuildConfig
import com.mansibit.hafezi.data.AppPrefs
import com.mansibit.hafezi.ui.common.GoldCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.ui.common.SectionTitle

@Composable
fun SettingsScreen(night: Boolean, onToggleNight: () -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var keepAwake by remember { mutableStateOf(AppPrefs.keepAwake(ctx)) }
    var pageBadge by remember { mutableStateOf(AppPrefs.showPageBadge(ctx)) }
    var haptic by remember { mutableStateOf(AppPrefs.haptic(ctx)) }

    ScreenScaffold(title = tr("সেটিংস"), onBack = onBack) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionTitle(tr("ডিসপ্লে ও পড়া"))
            GoldCard {
                SettingRow(
                    title = tr("নাইট মোড"),
                    subtitle = tr("পুরো অ্যাপ এবং কোরআনের পৃষ্ঠা ডার্ক রঙে দেখাবে"),
                    checked = night,
                    onChange = { onToggleNight() }
                )
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                SettingRow(
                    title = tr("স্ক্রিন অন রাখুন"),
                    subtitle = tr("পড়ার সময় স্ক্রিন বন্ধ হবে না"),
                    checked = keepAwake,
                    onChange = { keepAwake = it; AppPrefs.setKeepAwake(ctx, it) }
                )
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                SettingRow(
                    title = tr("পৃষ্ঠা নম্বর দেখান"),
                    subtitle = tr("পড়ার সময় উপরে ছোট পৃষ্ঠা ও পারার ব্যাজ"),
                    checked = pageBadge,
                    onChange = { pageBadge = it; AppPrefs.setShowPageBadge(ctx, it) }
                )
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                SettingRow(
                    title = tr("হ্যাপ্টিক ফিডব্যাক"),
                    subtitle = tr("তাসবীহ গোনার সময় হালকা কম্পন"),
                    checked = haptic,
                    onChange = { haptic = it; AppPrefs.setHaptic(ctx, it) }
                )
            }

            Spacer(Modifier.height(6.dp))
            SectionTitle(tr("ভাষা"))
            GoldCard {
                SettingRow(
                    title = tr("ভাষা"),
                    subtitle = if (AppLang.english) "English" else "বাংলা",
                    checked = AppLang.english,
                    onChange = { AppLang.english = it; AppPrefs.setEnglish(ctx, it) }
                )
            }

            Spacer(Modifier.height(6.dp))
            SectionTitle(tr("অ্যাপ সম্পর্কিত"))
            GoldCard {
                InfoLine(tr("অ্যাপ ভার্সন"), BuildConfig.VERSION_NAME)
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                InfoLine(tr("ডেভেলপার"), "Mansibur Rahman (Mansib IT)")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
    }
}
