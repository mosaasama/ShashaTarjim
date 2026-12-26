package com.shashatarjim.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shashatarjim.app.ShashaApp
import com.shashatarjim.app.model.AppSettings
import com.shashatarjim.app.model.HistoryItem
import com.shashatarjim.app.model.TranslationMode
import com.shashatarjim.app.model.TranslationResult
import com.shashatarjim.app.ui.components.LanguagePairBar
import com.shashatarjim.app.ui.components.ModeChipRow
import com.shashatarjim.app.ui.theme.AmberSlang
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslateScreen(
    settings: AppSettings,
    history: List<HistoryItem>,
    onPickSource: () -> Unit,
    onPickTarget: () -> Unit,
    onSwapLanguages: () -> Unit,
    onModeSelected: (TranslationMode) -> Unit,
    onClearHistory: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<TranslationResult?>(null) }

    val quickExamples = remember {
        listOf(
            "شدتسوي هسة يا معود؟" to "ar",
            "شكو ماكو، شلون الوضع؟" to "ar",
            "دير بالك لا تشيل هم" to "ar",
            "what's up bro no cap" to "ar",
            "piece of cake" to "ar",
            "Kein Bock heute, Alter" to "ar",
            "Boş ver kanka takma kafana" to "ar",
            "چۆنی دەست خۆش" to "ar"
        )
    }

    // Instant live translation as the user types (debounced 100ms for smooth UX)
    LaunchedEffect(inputText, settings.sourceLang, settings.targetLang, settings.translationMode, settings.preferIraqiJilfiOutput) {
        if (inputText.isBlank()) {
            result = null
            return@LaunchedEffect
        }
        delay(90)
        val res = ShashaApp.instance.translationEngine.translate(
            rawText = inputText,
            requestedSourceLang = settings.sourceLang,
            targetLang = settings.targetLang,
            mode = settings.translationMode,
            preferIraqiJilfi = settings.preferIraqiJilfiOutput
        )
        result = res
    }

    fun copyText(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("translation", text))
        Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "الترجمة الفورية للنص والعامية",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }

        item {
            LanguagePairBar(
                sourceCode = settings.sourceLang,
                targetCode = settings.targetLang,
                onPickSource = onPickSource,
                onPickTarget = onPickTarget,
                onSwap = onSwapLanguages
            )
        }

        item {
            ModeChipRow(
                selectedMode = settings.translationMode,
                onModeSelected = onModeSelected
            )
        }

        // Input Box
        item {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("اكتب أو الصق جملة عامية / جلفية أو أجنبية...") },
                trailingIcon = {
                    if (inputText.isNotEmpty()) {
                        IconButton(onClick = { inputText = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "مسح")
                        }
                    }
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Quick Try Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickExamples) { (sample, target) ->
                    SuggestionChip(
                        onClick = {
                            ShashaApp.instance.preferences.setTargetLang(target)
                            inputText = sample
                        },
                        label = { Text(sample) }
                    )
                }
            }
        }

        // Save to history button when result available
        result?.let { res ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (res.fromCache) {
                                "رد فوري (0 ms • من الكاش)"
                            } else {
                                "${res.latencyMs} ms • أوفلاين"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    res.detectedDialectTag?.let { tag ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AmberSlang.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AmberSlang,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Formal Translation Result Card
            item {
                TranslationOutputCard(
                    title = "الترجمة الرسمية (فصحى / Formal)",
                    text = res.formalTranslation,
                    accent = MaterialTheme.colorScheme.primary,
                    onCopy = { copyText(res.formalTranslation) },
                    onSpeak = { ShashaApp.instance.ttsManager.speak(res.formalTranslation, res.targetLang) }
                )
            }

            // Colloquial / Iraqi Jilfi Translation Result Card
            item {
                TranslationOutputCard(
                    title = "الترجمة العامية (جلفي عراقي / Slang)",
                    text = res.colloquialTranslation,
                    accent = AmberSlang,
                    onCopy = { copyText(res.colloquialTranslation) },
                    onSpeak = { ShashaApp.instance.ttsManager.speak(res.colloquialTranslation, res.targetLang) }
                )
            }

            item {
                Button(
                    onClick = {
                        scope.launch {
                            ShashaApp.instance.preferences.addHistoryItem(
                                HistoryItem(
                                    sourceText = res.sourceText,
                                    translatedText = res.primaryTranslation,
                                    sourceLang = res.sourceLang,
                                    targetLang = res.targetLang,
                                    dialectTag = res.detectedDialectTag
                                )
                            )
                            Toast.makeText(context, "حُفظت في السجل", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("حفظ في سجل الترجمة")
                }
            }

            // Matched Colloquial Terms Breakdown
            if (res.matchedTerms.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, AmberSlang.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = AmberSlang,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "المصطلحات العامية المكتشفة (${res.matchedTerms.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                res.matchedTerms.forEach { term ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = AmberSlang.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "${term.originalSpan} ← ${term.formalMeaning}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AmberSlang,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            res.matchedTerms.firstOrNull()?.noteAr?.takeIf { it.isNotBlank() }?.let { note ->
                                Text(
                                    text = "💡 $note",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Translation History
        if (history.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "السجل الأخير",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(onClick = onClearHistory) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("مسح")
                    }
                }
            }

            items(history.take(15), key = { it.id }) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { inputText = item.sourceText },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.sourceText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            item.dialectTag?.let { tag ->
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberSlang
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.translatedText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TranslationOutputCard(
    title: String,
    text: String,
    accent: androidx.compose.ui.graphics.Color,
    onCopy: () -> Unit,
    onSpeak: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Row {
                    IconButton(onClick = onSpeak, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Rounded.VolumeUp,
                            contentDescription = "نطق",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onCopy, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = "نسخ",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
