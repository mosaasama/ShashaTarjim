package com.shashatarjim.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shashatarjim.app.ui.theme.AmberSlang
import com.shashatarjim.app.ui.theme.TealDark
import com.shashatarjim.app.ui.theme.TealDeep
import com.shashatarjim.app.ui.theme.TealPrimary
import kotlinx.coroutines.launch

private data class OnboardingStep(
    val icon: ImageVector,
    val badge: String,
    val title: String,
    val description: String,
    val accent: Color,
    val actionLabel: String? = null,
    val isDone: Boolean = false
)

@Composable
fun OnboardingScreen(
    hasOverlayPermission: Boolean,
    hasAccessibilityEnabled: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onFinish: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val steps = listOf(
        OnboardingStep(
            icon = Icons.Rounded.AutoAwesome,
            badge = "خطوة 1 من 4",
            title = "أهلاً بك في شاشة ترجم",
            description = "ترجم أي نص يظهر على شاشة موبايلك فوراً بدون إنترنت، مع تركيز خاص على العامية العراقية (الجلفية) وعاميات الإنكليزية والألمانية والتركية والكردية.",
            accent = TealPrimary
        ),
        OnboardingStep(
            icon = Icons.Rounded.Layers,
            badge = "خطوة 2 من 4",
            title = "صلاحية الظهور فوق التطبيقات",
            description = "تسمح بإظهار الفقاعة العائمة ومربعات الترجمة الملونة مباشرةً فوق الكلمات في واتساب والمتصفح والألعاب.",
            accent = AmberSlang,
            actionLabel = if (hasOverlayPermission) "تم التفعيل بنجاح" else "تفعيل الصلاحية الآن",
            isDone = hasOverlayPermission
        ),
        OnboardingStep(
            icon = Icons.Rounded.AccessibilityNew,
            badge = "خطوة 3 من 4",
            title = "صلاحية قراءة الشاشة الفورية",
            description = "تمكّن التطبيق من قراءة النصوص ومواقعها بدقة وسرعة عالية داخل جهازك فقط، وبدون إرسال أي بيانات للخارج.",
            accent = Color(0xFF38BDF8),
            actionLabel = if (hasAccessibilityEnabled) "تم التفعيل بنجاح" else "فتح إعدادات الوصول",
            isDone = hasAccessibilityEnabled
        ),
        OnboardingStep(
            icon = Icons.Rounded.Palette,
            badge = "خطوة 4 من 4",
            title = "تحكم كامل بالألوان واللغات",
            description = "اختر بين الترجمة التلقائية لكل اللغات أو لغة واحدة فقط، خصّص ألوان الترجمة على الشاشة، وحمّل اللغات من تبويب «اللغات» لتعمل أوفلاين.",
            accent = Color(0xFFC084FC)
        )
    )

    val pagerState = rememberPagerState(pageCount = { steps.size })

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                // Top bar with Skip All button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "دليل الاستخدام السريع",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onFinish) {
                        Text(
                            text = "تخطي الكل",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Smooth Pager Cards
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { page ->
                    val step = steps[page]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Visual Emblem
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(step.accent.copy(alpha = 0.24f), TealDeep.copy(alpha = 0.55f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = step.icon,
                                contentDescription = null,
                                tint = step.accent,
                                modifier = Modifier.size(54.dp)
                            )
                        }

                        Spacer(Modifier.height(24.dp))

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = step.accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = step.badge,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = step.accent,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = step.description,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        if (step.actionLabel != null) {
                            Spacer(Modifier.height(22.dp))
                            Surface(
                                onClick = {
                                    if (!step.isDone) {
                                        if (page == 1) onRequestOverlayPermission()
                                        if (page == 2) onOpenAccessibilitySettings()
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (step.isDone) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    step.accent.copy(alpha = 0.16f)
                                },
                                border = BorderStroke(
                                    1.2.dp,
                                    if (step.isDone) MaterialTheme.colorScheme.primary else step.accent
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (step.isDone) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = step.actionLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (step.isDone) MaterialTheme.colorScheme.primary else step.accent
                                    )
                                }
                            }
                        }

                        if (page == 3) {
                            Spacer(Modifier.height(22.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MiniFeatureChip(Icons.Rounded.Translate, "تلقائي / لغة محددة")
                                MiniFeatureChip(Icons.Rounded.Download, "أوفلاين 50+ لغة")
                            }
                        }
                    }
                }

                // Step Indicators
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(steps.size) { index ->
                        val active = pagerState.currentPage == index
                        val dotColor by animateColorAsState(
                            targetValue = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline,
                            animationSpec = tween(220),
                            label = "dot"
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(8.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                // Bottom Controls: Skip This Step + Next / Start
                val isLastPage = pagerState.currentPage == steps.lastIndex
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isLastPage) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("تخطي الخطوة", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Button(
                        onClick = {
                            if (isLastPage) {
                                onFinish()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(if (isLastPage) 1f else 1.2f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TealDark,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (isLastPage) "ابدأ الاستخدام الآن" else "التالي",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniFeatureChip(icon: ImageVector, label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
