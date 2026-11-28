package com.v2ray.ang.ui.mobile.compose

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.v2ray.ang.AppConfig
import com.v2ray.ang.handler.AppNotificationManager
import com.v2ray.ang.handler.MmkvManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Dark VPN brand palette: deep black-blue with ice blue accent
private val DarkColor = darkColorScheme(
    primary = Color(0xFF7DD3FC), // Ice blue
    onPrimary = Color(0xFF04222E),
    primaryContainer = Color(0xFF123B52),
    onPrimaryContainer = Color(0xFFBDEBFF),
    secondary = Color(0xFF38BDF8), // Sky blue
    onSecondary = Color(0xFF04222E),
    secondaryContainer = Color(0xFF0F3047),
    onSecondaryContainer = Color(0xFFCDEEFF),
    tertiary = Color(0xFF86EFAC), // Soft green
    onTertiary = Color(0xFF053B1E),
    tertiaryContainer = Color(0xFF0F3D26),
    onTertiaryContainer = Color(0xFFC3F7D6),
    error = Color(0xFFFF5D73),
    errorContainer = Color(0xFF5C1320),
    onError = Color(0xFF3A0610),
    onErrorContainer = Color(0xFFFFD9DE),
    background = Color(0xFF070B12), // Abyss
    onBackground = Color(0xFFE6F6FF), // Frost
    surface = Color(0xFF0D1420),
    onSurface = Color(0xFFE6F6FF),
    surfaceVariant = Color(0xFF162132),
    onSurfaceVariant = Color(0xFF8FA3BA),
    outline = Color(0xFF3B4A60),
    outlineVariant = Color(0xFF1F2A3B),
    inverseSurface = Color(0xFFE6F6FF),
    inverseOnSurface = Color(0xFF070B12),
    inversePrimary = Color(0xFF1B6C94),
    scrim = Color(0xFF000000),
    surfaceTint = Color(0xFF7DD3FC),
    surfaceContainerLowest = Color(0xFF05080D),
    surfaceContainerLow = Color(0xFF0A101A),
    surfaceContainer = Color(0xFF0D1420),
    surfaceContainerHigh = Color(0xFF131C2B),
    surfaceContainerHighest = Color(0xFF1A2538),
)

// Semantic Colors
val colorPing = Color(0xFF7DD3FC) // Ice blue (good ping)
val colorPingRed = Color(0xFFFF5D73) // Red (bad ping)
val colorConfigType = Color(0xFF38BDF8) // Sky blue
val colorFabActive = Color(0xFF7DD3FC) // Ice blue
val colorFabInactiveLight = Color(0xFF3B4A60)
val colorFabInactiveDark = Color(0xFF3B4A60)
val dividerColorLight = Color(0xFF1F2A3B)
val dividerColorDark = Color(0xFF1F2A3B)

object ThemeManager {
    private val _themeMode = MutableStateFlow(
        MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
    )
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _dynamicColorEnabled = MutableStateFlow(
        MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, true)
    )
    val dynamicColorEnabled: StateFlow<Boolean> = _dynamicColorEnabled.asStateFlow()

    fun setThemeMode(mode: String) {
        MmkvManager.encodeSettings(AppConfig.PREF_UI_MODE_NIGHT, mode)
        _themeMode.value = mode
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        MmkvManager.encodeSettings(AppConfig.PREF_DYNAMIC_COLOR, enabled)
        _dynamicColorEnabled.value = enabled
    }

    fun refresh() {
        _themeMode.value =
            MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
        _dynamicColorEnabled.value =
            MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, true)
    }
}

// Dark VPN is always dark
@Composable
fun resolveDarkTheme(): Boolean = true

val LocalDarkTheme = compositionLocalOf { false }

@Composable
fun AppTheme(
    darkTheme: Boolean = resolveDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColor
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalAppNotification provides AppNotificationManager
    ) {
        MaterialTheme(
            colorScheme = colorScheme
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AppNotificationBridge()
                content()
            }
        }
    }
}
