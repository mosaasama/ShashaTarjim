package com.shashatarjim.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.shashatarjim.app.ShashaApp
import com.shashatarjim.app.model.DialectEntry
import com.shashatarjim.app.ui.theme.AmberSlang

@Composable
fun DictionaryScreen(
    entries: List<DialectEntry>,
    onEntryAdded: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedPack by remember { mutableStateOf("iraqi_jilfi") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filters = remember {
        listOf(
            "iraqi_jilfi" to "عراقي جلفي 🇮🇶",
            "all" to "الكل",
            "arabic_other_dialects" to "لهجات عربية",
            "english_slang" to "English Slang 🇺🇸",
            "german_slang" to "Deutsch 🇩🇪",
            "turkish_slang" to "Türkçe 🇹🇷",
            "kurdish_phrases" to "کوردی ☀️",
            "custom" to "مضاف يدوياً"
        )
    }

    val filteredEntries = remember(entries, selectedPack, query) {
        val byPack = if (selectedPack == "all") entries else entries.filter { it.sourcePackId == selectedPack }
        val q = query.trim().lowercase()
        if (q.isEmpty()) byPack else byPack.filter {
            it.term.lowercase().contains(q) ||
                it.formal.lowercase().contains(q) ||
                it.colloquial.lowercase().contains(q) ||
                it.en.lowercase().contains(q) ||
                it.de.lowercase().contains(q) ||
                it.tr.lowercase().contains(q) ||
                it.noteAr.lowercase().contains(q)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "قاموس اللهجات والمصطلحات العامية",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "تصفّح ${entries.size} مصطلحاً جاهزاً بدون إنترنت أو أضف مصطلحاتك الخاصة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث في الجلفية أو العامية أو المعنى...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { (id, label) ->
                        FilterChip(
                            selected = selectedPack == id,
                            onClick = { selectedPack = id },
                            label = { Text(label) }
                        )
                    }
                }
            }

            items(filteredEntries, key = { "${it.sourcePackId}_${it.term}_${it.formal}" }) { entry ->
                DialectEntryCard(
                    entry = entry,
                    onSpeak = {
                        val langCode = when (entry.sourcePackId) {
                            "english_slang" -> "en"
                            "german_slang" -> "de"
                            "turkish_slang" -> "tr"
                            "kurdish_phrases" -> "ku"
                            else -> "ar"
                        }
                        ShashaApp.instance.ttsManager.speak(entry.term, langCode)
                    }
                )
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = AmberSlang,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "إضافة مصطلح عامي")
        }
    }

    if (showAddDialog) {
        AddCustomEntryDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newEntry ->
                ShashaApp.instance.dictionaryRepository.addCustomEntry(newEntry)
                ShashaApp.instance.translationEngine.clearCache()
                onEntryAdded()
                selectedPack = "custom"
                showAddDialog = false
                Toast.makeText(context, "تمت إضافة المصطلح وحفظه أوفلاين", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun DialectEntryCard(entry: DialectEntry, onSpeak: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = entry.term,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = AmberSlang
                    )
                    if (entry.dialectTag.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AmberSlang.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = entry.dialectTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberSlang,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = onSpeak, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = "نطق",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "رسمي / فصحى: ${entry.formal}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            if (entry.colloquial.isNotBlank() && entry.colloquial != entry.term) {
                Text(
                    text = "بالمصطلح العراقي: ${entry.colloquial}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "EN: ${entry.en}   •   DE: ${entry.de}   •   TR: ${entry.tr}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (entry.ku.isNotBlank()) {
                Text(
                    text = "کوردی: ${entry.ku}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (entry.noteAr.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "💡 ${entry.noteAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (entry.example.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "مثال: «${entry.example}»",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun AddCustomEntryDialog(
    onDismiss: () -> Unit,
    onSave: (DialectEntry) -> Unit
) {
    var term by remember { mutableStateOf("") }
    var formal by remember { mutableStateOf("") }
    var en by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مصطلح عامي جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = term,
                    onValueChange = { term = it },
                    label = { Text("الكلمة / العبارة العامية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = formal,
                    onValueChange = { formal = it },
                    label = { Text("المعنى الرسمي (فصحى)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = en,
                    onValueChange = { en = it },
                    label = { Text("المعنى بالإنكليزية (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ملاحظة أو مثال (اختياري)") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = term.isNotBlank() && formal.isNotBlank(),
                onClick = {
                    onSave(
                        DialectEntry(
                            term = term.trim(),
                            formal = formal.trim(),
                            colloquial = term.trim(),
                            en = en.trim(),
                            dialectTag = "مصطلح مخصص",
                            category = "مخصص",
                            noteAr = note.trim()
                        )
                    )
                }
            ) {
                Text("حفظ أوفلاين")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
