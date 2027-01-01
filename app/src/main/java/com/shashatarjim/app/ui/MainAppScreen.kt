package com.shashatarjim.app.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.shashatarjim.app.ShashaApp
import com.shashatarjim.app.data.ScreenNodeStore
import com.shashatarjim.app.overlay.FloatingTranslatorService
import com.shashatarjim.app.ui.components.LanguagePickerSheet
import com.shashatarjim.app.ui.screens.DictionaryScreen
import com.shashatarjim.app.ui.screens.HomeScreen
import com.shashatarjim.app.ui.screens.LanguagesScreen
import com.shashatarjim.app.ui.screens.OnboardingScreen
import com.shashatarjim.app.ui.screens.SettingsScreen
import com.shashatarjim.app.ui.screens.TranslateScreen
import kotlinx.coroutines.launch

private enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("الرئيسية", Icons.Rounded.Home),
    TRANSLATE("ترجمة", Icons.Rounded.Translate),
    LANGUAGES("اللغات", Icons.Rounded.Download),
    DICTIONARY("القاموس", Icons.Rounded.Book),
    SETTINGS("الإعدادات", Icons.Rounded.Settings)
}

@Composable
fun MainAppScreen(
    hasOverlayPermission: Boolean,
    hasAccessibilityEnabled: Boolean,
    hasNotificationPermission: Boolean,
    onRefreshPermissions: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val app = remember { ShashaApp.instance }

    val settings by app.preferences.settings.collectAsState()
    val history by app.preferences.history.collectAsState()
    val downloadStates by app.offlineModelManager.states.collectAsState()
    val isOverlayRunning by ScreenNodeStore.isOverlayRunning.collectAsState()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var pickingSource by remember { mutableStateOf(false) }
    var pickingTarget by remember { mutableStateOf(false) }
    var dictRefreshToken by remember { mutableIntStateOf(0) }

    val dictEntries = remember(dictRefreshToken) { app.dictionaryRepository.allEntries.toList() }
    val packCounts = remember(dictRefreshToken) { app.dictionaryRepository.countByPack() }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        onRefreshPermissions()
    }

    fun requestOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        context.startActivity(intent)
    }

    fun openAccessibilitySettings() {
        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        Toast.makeText(
            context,
            "اختر «شاشة ترجم» وفعّل صلاحية قراءة الشاشة",
            Toast.LENGTH_LONG
        ).show()
    }

    fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun toggleFloatingService() {
        if (isOverlayRunning) {
            context.stopService(Intent(context, FloatingTranslatorService::class.java))
            return
        }
        if (!Settings.canDrawOverlays(context)) {
            Toast.makeText(context, "يرجى تفعيل إذن الظهور فوق التطبيقات أولاً", Toast.LENGTH_SHORT).show()
            requestOverlayPermission()
            return
        }
        val intent = Intent(context, FloatingTranslatorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
        Toast.makeText(context, "تم تشغيل فقاعة شاشة ترجم العائمة", Toast.LENGTH_SHORT).show()
    }

    // Show interactive first-launch onboarding steps with Skip All / Skip Step
    if (!settings.hasCompletedOnboarding) {
        OnboardingScreen(
            hasOverlayPermission = hasOverlayPermission,
            hasAccessibilityEnabled = hasAccessibilityEnabled,
            onRequestOverlayPermission = ::requestOverlayPermission,
            onOpenAccessibilitySettings = ::openAccessibilitySettings,
            onFinish = { app.preferences.setOnboardingCompleted(true) }
        )
        return
    }

    // Force authentic RTL Arabic layout across the entire app
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (tab == AppTab.DICTIONARY) dictRefreshToken++
                                currentTab = tab
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    AppTab.HOME -> HomeScreen(
                        settings = settings,
                        hasOverlayPermission = hasOverlayPermission,
                        hasAccessibilityEnabled = hasAccessibilityEnabled,
                        hasNotificationPermission = hasNotificationPermission,
                        isOverlayRunning = isOverlayRunning,
                        dialectCount = dictEntries.size,
                        downloadedPacksCount = app.offlineModelManager.getDownloadedCount(),
                        cacheHits = app.translationEngine.cacheHits.get(),
                        onToggleOverlay = ::toggleFloatingService,
                        onRequestOverlayPermission = ::requestOverlayPermission,
                        onOpenAccessibilitySettings = ::openAccessibilitySettings,
                        onRequestNotificationPermission = ::requestNotifications,
                        onPickSource = { pickingSource = true },
                        onPickTarget = { pickingTarget = true },
                        onSwapLanguages = { app.preferences.swapLanguages() },
                        onSourceFilterModeSelected = { app.preferences.setSourceFilterMode(it) },
                        onModeSelected = { app.preferences.setTranslationMode(it) },
                        onOpenTranslatorTab = { currentTab = AppTab.TRANSLATE }
                    )

                    AppTab.TRANSLATE -> TranslateScreen(
                        settings = settings,
                        history = history,
                        onPickSource = { pickingSource = true },
                        onPickTarget = { pickingTarget = true },
                        onSwapLanguages = { app.preferences.swapLanguages() },
                        onModeSelected = { app.preferences.setTranslationMode(it) },
                        onClearHistory = { app.preferences.clearHistory() }
                    )

                    AppTab.LANGUAGES -> LanguagesScreen(
                        downloadStates = downloadStates,
                        packCounts = packCounts,
                        wifiOnly = settings.wifiOnlyDownloads,
                        onToggleWifiOnly = { enabled ->
                            app.preferences.updateSettings { it.copy(wifiOnlyDownloads = enabled) }
                        },
                        onDownloadLanguage = { code ->
                            scope.launch {
                                val res = app.offlineModelManager.downloadLanguage(code, settings.wifiOnlyDownloads)
                                res.onSuccess {
                                    Toast.makeText(context, "تم تحميل الحزمة بنجاح للعمل بدون إنترنت", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onDeleteLanguage = { code ->
                            scope.launch {
                                app.offlineModelManager.deleteLanguage(code)
                            }
                        }
                    )

                    AppTab.DICTIONARY -> DictionaryScreen(
                        entries = dictEntries,
                        onEntryAdded = { dictRefreshToken++ }
                    )

                    AppTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        onUpdateSettings = { app.preferences.updateSettings(it) },
                        onApplyPreset = { app.preferences.applyOverlayPreset(it) },
                        onThemeModeSelected = { app.preferences.setThemeMode(it) },
                        onClearCache = { app.translationEngine.clearCache() }
                    )
                }
            }
        }

        if (pickingSource) {
            LanguagePickerSheet(
                title = "اختر لغة المصدر",
                includeAuto = true,
                selectedCode = settings.sourceLang,
                onSelect = { app.preferences.setSourceLang(it) },
                onDismiss = { pickingSource = false }
            )
        }

        if (pickingTarget) {
            LanguagePickerSheet(
                title = "اختر لغة الترجمة",
                includeAuto = false,
                selectedCode = settings.targetLang,
                onSelect = { app.preferences.setTargetLang(it) },
                onDismiss = { pickingTarget = false }
            )
        }
    }
}
