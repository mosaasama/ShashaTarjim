package com.shashatarjim.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shashatarjim.app.model.AppSettings
import com.shashatarjim.app.model.CaptureEngineMode
import com.shashatarjim.app.model.OverlayColorPreset
import com.shashatarjim.app.model.OverlayColorPresets
import com.shashatarjim.app.model.ThemeMode
import com.shashatarjim.app.ui.theme.AmberSlang
import com.shashatarjim.app.ui.theme.TealDeep
import com.shashatarjim.app.ui.theme.parseHexColor

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onApplyPreset: (OverlayColorPreset) -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onClearCache: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "إعدادات الترجمة والمظهر",
                style = MaterialTheme.typography.titleLarge
            )
        }

        // 1. App Theme Mode: System / Dark / Light
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "مظهر التطبيق",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val options = listOf(
                            Triple(ThemeMode.SYSTEM, "النظام", Icons.Rounded.BrightnessAuto),
                            Triple(ThemeMode.DARK, "المظلم", Icons.Rounded.DarkMode),
                            Triple(ThemeMode.LIGHT, "المشرق", Icons.Rounded.LightMode)
                        )
                        options.forEach { (mode, label, icon) ->
                            val selected = settings.themeMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onThemeModeSelected(mode) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(label, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. Overlay Color Customization + Live Preview
        item {
            val normalBg = parseHexColor(settings.overlayBgColorHex, TealDeep).copy(alpha = settings.overlayOpacity)
            val normalBorder = parseHexColor(settings.overlayBorderColorHex, MaterialTheme.colorScheme.primary)
            val normalText = parseHexColor(settings.overlayTextColorHex, Color.White)
            val slangBg = parseHexColor(settings.overlaySlangBgColorHex, Color(0xFF45270A)).copy(alpha = settings.overlayOpacity)
            val slangBorder = parseHexColor(settings.overlaySlangBorderColorHex, AmberSlang)
            val slangText = parseHexColor(settings.overlaySlangTextColorHex, Color(0xFFFDE68A))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ألوان الترجمة التي تظهر على الشاشة",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    // Live dual pill preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = normalBg,
                            border = BorderStroke(2.dp, normalBorder)
                        ) {
                            Text(
                                text = "عادي: مرحباً",
                                color = normalText,
                                fontWeight = FontWeight.Bold,
                                fontSize = (13f * settings.overlayFontScale).sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = slangBg,
                            border = BorderStroke(2.dp, slangBorder)
                        ) {
                            Text(
                                text = "عامي: شدتسوي؟",
                                color = slangText,
                                fontWeight = FontWeight.Bold,
                                fontSize = (13f * settings.overlayFontScale).sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Text(
                        text = "قوالب ألوان جاهزة:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(OverlayColorPresets.presets, key = { it.id }) { preset ->
                            val isSelected = settings.overlayBgColorHex.equals(preset.bgHex, true) &&
                                settings.overlayBorderColorHex.equals(preset.borderHex, true)
                            Surface(
                                onClick = { onApplyPreset(preset) },
                                shape = RoundedCornerShape(12.dp),
                                color = parseHexColor(preset.bgHex, TealDeep),
                                border = BorderStroke(
                                    width = if (isSelected) 2.5.dp else 1.2.dp,
                                    color = parseHexColor(preset.borderHex, MaterialTheme.colorScheme.primary)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = parseHexColor(preset.textHex, Color.White),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = preset.labelAr,
                                        color = parseHexColor(preset.textHex, Color.White),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    ColorSwatchRow(
                        label = "لون الخلفية",
                        swatches = OverlayColorPresets.normalBgSwatches,
                        selectedHex = settings.overlayBgColorHex,
                        onSelect = { hex -> onUpdateSettings { it.copy(overlayBgColorHex = hex) } }
                    )
                    ColorSwatchRow(
                        label = "لون الإطار",
                        swatches = OverlayColorPresets.borderSwatches,
                        selectedHex = settings.overlayBorderColorHex,
                        onSelect = { hex -> onUpdateSettings { it.copy(overlayBorderColorHex = hex) } }
                    )
                    ColorSwatchRow(
                        label = "لون الخط",
                        swatches = OverlayColorPresets.textSwatches,
                        selectedHex = settings.overlayTextColorHex,
                        onSelect = { hex -> onUpdateSettings { it.copy(overlayTextColorHex = hex) } }
                    )

                    Text(
                        text = "شفافية الخلفية: ${(settings.overlayOpacity * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Slider(
                        value = settings.overlayOpacity,
                        onValueChange = { v -> onUpdateSettings { it.copy(overlayOpacity = v) } },
                        valueRange = 0.5f..1.0f
                    )

                    Text(
                        text = "حجم الخط داخل الكلمة: ${(settings.overlayFontScale * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Slider(
                        value = settings.overlayFontScale,
                        onValueChange = { v -> onUpdateSettings { it.copy(overlayFontScale = v) } },
                        valueRange = 0.8f..1.35f
                    )
                }
            }
        }

        // 3. Capture Engine Selector
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "محرك قراءة الشاشة",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(6.dp))
                    CaptureEngineMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateSettings { it.copy(captureMode = mode) } }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.captureMode == mode,
                                onClick = { onUpdateSettings { it.copy(captureMode = mode) } }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mode.labelAr, fontWeight = FontWeight.SemiBold)
                                Text(
                                    mode.descriptionAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Dialect & Highlight Toggles
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToggleRow(
                        title = "تفضيل الجلفية العراقية في العامية",
                        subtitle = "عند الترجمة إلى العربية بالوضع العامي يعطي مصطلحات عراقية أصيلة",
                        checked = settings.preferIraqiJilfiOutput,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(preferIraqiJilfiOutput = v) } }
                    )
                    ToggleRow(
                        title = "تمييز المصطلحات العامية بلون خاص",
                        subtitle = "يحيط الكلمات العامية بإطار مميز فوق الشاشة لتمييزها فوراً",
                        checked = settings.highlightSlangOnOverlay,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(highlightSlangOnOverlay = v) } }
                    )
                }
            }
        }

        // 5. Clear Cache
        item {
            Button(
                onClick = {
                    onClearCache()
                    Toast.makeText(context, "تم تفريغ ذاكرة التخزين المؤقت", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.CleaningServices, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("مسح ذاكرة الكاش للترجمة")
            }
        }

        // 6. Privacy card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "خصوصيتك أولاً: جميع عمليات قراءة الشاشة والترجمة تتم محلياً داخل جهازك 100% بدون إرسال أي نصوص أو صور إلى خوادم خارجية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchRow(
    label: String,
    swatches: List<String>,
    selectedHex: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(swatches) { hex ->
                val color = parseHexColor(hex, TealDeep)
                val selected = selectedHex.equals(hex, ignoreCase = true)
                val checkTint = if (hex.equals("#F8FAFC", true) || hex.equals("#FFFFFF", true) || hex.equals("#FDE68A", true) || hex.equals("#CCFBF1", true) || hex.equals("#E0F2FE", true)) {
                    Color(0xFF0F172A)
                } else {
                    Color.White
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clickable { onSelect(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = checkTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
