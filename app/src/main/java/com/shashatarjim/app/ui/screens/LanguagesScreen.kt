package com.shashatarjim.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shashatarjim.app.model.DownloadState
import com.shashatarjim.app.model.LanguageCatalog
import com.shashatarjim.app.model.LanguageInfo
import com.shashatarjim.app.ui.theme.AmberSlang

@Composable
fun LanguagesScreen(
    downloadStates: Map<String, DownloadState>,
    packCounts: Map<String, Int>,
    wifiOnly: Boolean,
    onToggleWifiOnly: (Boolean) -> Unit,
    onDownloadLanguage: (String) -> Unit,
    onDeleteLanguage: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }

    val featured = remember(query) {
        LanguageCatalog.featuredLanguages.filter { matches(it, query) }
    }
    val world = remember(query) {
        LanguageCatalog.worldLanguages.filter { matches(it, query) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "حزم اللغات للعمل بدون إنترنت",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "حمّل أي لغة على جهازك لتعمل الترجمة الفورية للشاشة بسرعة 100% أوفلاين.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن لغة (مثال: فرنسي، German، تركي)...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "التحميل عبر Wi-Fi فقط",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Switch(checked = wifiOnly, onCheckedChange = onToggleWifiOnly)
                }
            }
        }

        if (featured.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "اللغات الأساسية (مدعومة بقواميس العامية)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AmberSlang
                )
            }
            items(featured, key = { "f_${it.code}" }) { lang ->
                val slangCount = when (lang.code) {
                    "ar" -> (packCounts["iraqi_jilfi"] ?: 0) + (packCounts["arabic_other_dialects"] ?: 0)
                    "en" -> packCounts["english_slang"] ?: 0
                    "de" -> packCounts["german_slang"] ?: 0
                    "tr" -> packCounts["turkish_slang"] ?: 0
                    "ku" -> packCounts["kurdish_phrases"] ?: 0
                    else -> 0
                }
                LanguagePackCard(
                    lang = lang,
                    state = downloadStates[lang.code] ?: DownloadState(isDownloaded = lang.code == "ku"),
                    bundledSlangCount = slangCount,
                    onDownload = { onDownloadLanguage(lang.code) },
                    onDelete = { onDeleteLanguage(lang.code) }
                )
            }
        }

        if (world.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "باقي لغات العالم (${world.size}+ لغة أوفلاين)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(world, key = { "w_${it.code}" }) { lang ->
                LanguagePackCard(
                    lang = lang,
                    state = downloadStates[lang.code] ?: DownloadState(),
                    bundledSlangCount = 0,
                    onDownload = { onDownloadLanguage(lang.code) },
                    onDelete = { onDeleteLanguage(lang.code) }
                )
            }
        }
    }
}

private fun matches(lang: LanguageInfo, query: String): Boolean {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return true
    return lang.nameAr.contains(q) ||
        lang.nativeName.lowercase().contains(q) ||
        lang.code.lowercase().contains(q)
}

@Composable
private fun LanguagePackCard(
    lang: LanguageInfo,
    state: DownloadState,
    bundledSlangCount: Int,
    onDownload: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (state.isDownloaded) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(lang.flagEmoji, fontSize = 26.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = lang.nameAr,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "~${lang.estimatedSizeMb} MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (lang.hasColloquialPack) lang.colloquialPackLabel else lang.nativeName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (bundledSlangCount > 0) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AmberSlang.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = AmberSlang,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "قاموس عامي مدمج أوفلاين: $bundledSlangCount مصطلح",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberSlang,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                state.error?.let { err ->
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            when {
                state.isDownloading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                }
                state.isDownloaded -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "محمّلة أوفلاين",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        if (lang.code != "ku") {
                            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف الحزمة",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                else -> {
                    FilledTonalIconButton(onClick = onDownload) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "تحميل أوفلاين"
                        )
                    }
                }
            }
        }
    }
}
