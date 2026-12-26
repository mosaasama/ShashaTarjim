package com.shashatarjim.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shashatarjim.app.model.AppSettings
import com.shashatarjim.app.model.CaptureEngineMode
import com.shashatarjim.app.ui.theme.AmberSlang
import com.shashatarjim.app.ui.theme.TealDeep

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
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
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Capture Engine Selector
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "محرك قراءة الشاشة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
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

        // Dialect & Highlight Toggles
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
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
                        title = "تمييز المصطلحات العامية باللون الذهبي",
                        subtitle = "يحيط الكلمات العامية بإطار ذهبي فوق الشاشة لتمييزها فوراً",
                        checked = settings.highlightSlangOnOverlay,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(highlightSlangOnOverlay = v) } }
                    )
                    ToggleRow(
                        title = "الوضع الداكن",
                        subtitle = "مريح للعين ومناسب للقراءة الليلية",
                        checked = settings.darkTheme,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(darkTheme = v) } }
                    )
                }
            }
        }

        // Overlay Appearance Sliders + Live Preview
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "مظهر الترجمة فوق الكلمة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))

                    // Mini live pill preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        val alpha = settings.overlayOpacity
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = (if (settings.highlightSlangOnOverlay) Color(0xFF45270A) else TealDeep).copy(alpha = alpha),
                            border = BorderStroke(
                                2.dp,
                                if (settings.highlightSlangOnOverlay) AmberSlang else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                text = "شدتسوي؟ ← ماذا تفعل؟",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = (14f * settings.overlayFontScale).sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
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

        // Clear Cache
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

        // Privacy guarantee card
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
