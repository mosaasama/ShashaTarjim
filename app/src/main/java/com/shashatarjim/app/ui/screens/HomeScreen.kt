package com.shashatarjim.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shashatarjim.app.model.AppSettings
import com.shashatarjim.app.model.LanguageCatalog
import com.shashatarjim.app.model.SourceFilterMode
import com.shashatarjim.app.model.TranslationMode
import com.shashatarjim.app.ui.components.LanguagePairBar
import com.shashatarjim.app.ui.components.ModeChipRow
import com.shashatarjim.app.ui.components.PermissionStatusRow
import com.shashatarjim.app.ui.components.StatBadge
import com.shashatarjim.app.ui.theme.AmberSlang
import com.shashatarjim.app.ui.theme.TealDark
import com.shashatarjim.app.ui.theme.TealDeep
import com.shashatarjim.app.ui.theme.TealLight
import com.shashatarjim.app.ui.theme.parseHexColor

@Composable
fun HomeScreen(
    settings: AppSettings,
    hasOverlayPermission: Boolean,
    hasAccessibilityEnabled: Boolean,
    hasNotificationPermission: Boolean,
    isOverlayRunning: Boolean,
    dialectCount: Int,
    downloadedPacksCount: Int,
    cacheHits: Int,
    onToggleOverlay: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onPickSource: () -> Unit,
    onPickTarget: () -> Unit,
    onSwapLanguages: () -> Unit,
    onSourceFilterModeSelected: (SourceFilterMode) -> Unit,
    onModeSelected: (TranslationMode) -> Unit,
    onOpenTranslatorTab: () -> Unit
) {
    val selectedSourceName = LanguageCatalog.findByCode(settings.sourceLang).nameAr
    val permissionsReady = hasOverlayPermission && hasAccessibilityEnabled

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Clean Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(TealDeep, Color(0xFF0E2A36), Color(0xFF162238))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "شاشة ترجم",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (permissionsReady) {
                                    "جاهز لترجمة الشاشة مباشرةً بدون إنترنت"
                                } else {
                                    "فعّل الصلاحيات بالأسفل لتشغيل الفقاعة العائمة"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (isOverlayRunning) TealLight.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isOverlayRunning) TealLight else AmberSlang)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isOverlayRunning) "يعمل الآن" else "متوقف",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Button(
                        onClick = onToggleOverlay,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isOverlayRunning) Color(0xFFDC2626) else TealDark,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = if (isOverlayRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isOverlayRunning) "إيقاف الفقاعة العائمة" else "تشغيل الترجمة الفورية للشاشة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Quick Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadge(
                    value = "$dialectCount+",
                    label = "مصطلح عامي وجلفي",
                    accent = AmberSlang,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    value = "$downloadedPacksCount",
                    label = "حزمة أوفلاين",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    value = "$cacheHits",
                    label = "رد فوري من الكاش",
                    accent = Color(0xFF38BDF8),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Organized Language & Source Filter Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "إعدادات الترجمة السريعة",
                        style = MaterialTheme.typography.titleSmall
                    )

                    LanguagePairBar(
                        sourceCode = settings.sourceLang,
                        targetCode = settings.targetLang,
                        onPickSource = onPickSource,
                        onPickTarget = onPickTarget,
                        onSwap = onSwapLanguages
                    )

                    // Auto vs Only This Language Selector
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "نطاق ترجمة الشاشة:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = settings.sourceFilterMode == SourceFilterMode.AUTO_ALL,
                            onClick = { onSourceFilterModeSelected(SourceFilterMode.AUTO_ALL) },
                            label = {
                                Text(
                                    text = "تلقائي (الكل)",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                        FilterChip(
                            selected = settings.sourceFilterMode == SourceFilterMode.ONLY_SELECTED_LANGUAGE,
                            onClick = { onSourceFilterModeSelected(SourceFilterMode.ONLY_SELECTED_LANGUAGE) },
                            label = {
                                Text(
                                    text = if (settings.sourceLang == "auto") "لغة محددة فقط" else "$selectedSourceName فقط",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }

                    Text(
                        text = settings.sourceFilterMode.descriptionAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ModeChipRow(
                        selectedMode = settings.translationMode,
                        onModeSelected = onModeSelected
                    )
                }
            }
        }

        // 4. Live Overlay Color Preview Card
        item {
            val normalBg = parseHexColor(settings.overlayBgColorHex, TealDeep).copy(alpha = settings.overlayOpacity)
            val normalBorder = parseHexColor(settings.overlayBorderColorHex, MaterialTheme.colorScheme.primary)
            val normalText = parseHexColor(settings.overlayTextColorHex, Color.White)
            val slangBg = parseHexColor(settings.overlaySlangBgColorHex, Color(0xFF45270A)).copy(alpha = settings.overlayOpacity)
            val slangBorder = parseHexColor(settings.overlaySlangBorderColorHex, AmberSlang)
            val slangText = parseHexColor(settings.overlaySlangTextColorHex, Color(0xFFFDE68A))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = AmberSlang,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "معاينة ألوان الترجمة على الشاشة",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PreviewWordPill(
                            top = "شدتسوي هسة؟",
                            bottom = "ماذا تفعل الآن؟",
                            bg = if (settings.highlightSlangOnOverlay) slangBg else normalBg,
                            border = if (settings.highlightSlangOnOverlay) slangBorder else normalBorder,
                            textColor = if (settings.highlightSlangOnOverlay) slangText else normalText,
                            modifier = Modifier.weight(1f)
                        )
                        PreviewWordPill(
                            top = "Good morning",
                            bottom = "صباح الخير",
                            bg = normalBg,
                            border = normalBorder,
                            textColor = normalText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 5. Permissions Checklist
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "صلاحيات قراءة وترجمة الشاشة",
                    style = MaterialTheme.typography.titleSmall
                )
                PermissionStatusRow(
                    title = "الظهور فوق التطبيقات",
                    subtitle = "لإظهار الفقاعة العائمة والترجمة فوق الكلمات",
                    isGranted = hasOverlayPermission,
                    icon = Icons.Rounded.Layers,
                    actionLabel = "تفعيل",
                    onClick = onRequestOverlayPermission
                )
                PermissionStatusRow(
                    title = "صلاحية قراءة الشاشة (Accessibility)",
                    subtitle = "لقراءة النصوص الظاهرة ومواقعها الدقيقة بسرعة فائقة",
                    isGranted = hasAccessibilityEnabled,
                    icon = Icons.Rounded.AccessibilityNew,
                    actionLabel = "فتح الإعدادات",
                    onClick = onOpenAccessibilitySettings
                )
                PermissionStatusRow(
                    title = "إذن الإشعارات",
                    subtitle = "للتحكم السريع بإيقاف أو مسح الشاشة من شريط الإشعارات",
                    isGranted = hasNotificationPermission,
                    icon = Icons.Rounded.NotificationsActive,
                    actionLabel = "السماح",
                    onClick = onRequestNotificationPermission
                )
            }
        }

        // 6. Direct text translator shortcut
        item {
            Surface(
                onClick = onOpenTranslatorTab,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, AmberSlang.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AmberSlang
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "جرّب مترجم الجلفية والعامية مباشرةً",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "اكتب أو الصق أي جملة عراقية أو أجنبية عامية وشاهد المعنى الرسمي والعامي",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewWordPill(
    top: String,
    bottom: String,
    bg: Color,
    border: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.8.dp, border)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text(
                text = top,
                fontSize = 11.sp,
                color = textColor.copy(alpha = 0.72f),
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = bottom,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1
            )
        }
    }
}
