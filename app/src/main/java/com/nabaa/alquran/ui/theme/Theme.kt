package com.nabaa.alquran.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// لوحة الألوان الملكية: أزرق ليلي داكن مع لمسات ذهبية
val NightBlueBackground = Color(0xFF0A1628)   // خلفية التطبيق الرئيسية
val NightBlueSurface = Color(0xFF13243D)      // لون البطاقات والقوائم
val NightBlueHeader = Color(0xFF07101E)       // لون الشريط العلوي والسفلي
val RoyalGold = Color(0xFFD4AF37)             // الذهبي الأساسي للأيقونات والحدود
val SoftGold = Color(0xFFE8C868)              // الذهبي الفاتح للنصوص المميزة
val PearlWhite = Color(0xFFF8FAFC)            // الأبيض اللؤلؤي للنصوص والآيات
val MutedSilver = Color(0xFFA8B5C8)           // الفضي الهادئ للنصوص الفرعية

// الإبقاء على الأسماء القديمة لضمان عدم حدوث أي خطأ في الملفات الأخرى
val RoyalEmerald = NightBlueHeader
val CreamBackground = NightBlueBackground
val CreamSurface = NightBlueSurface
val DarkBackground = NightBlueBackground
val DarkSurface = NightBlueSurface

private val RoyalNightColors = darkColorScheme(
    primary = RoyalGold,
    onPrimary = NightBlueHeader,
    primaryContainer = NightBlueHeader,
    onPrimaryContainer = SoftGold,
    secondary = SoftGold,
    onSecondary = NightBlueHeader,
    background = NightBlueBackground,
    onBackground = PearlWhite,
    surface = NightBlueSurface,
    onSurface = PearlWhite,
    surfaceVariant = NightBlueSurface,
    onSurfaceVariant = MutedSilver,
    outline = RoyalGold.copy(alpha = 0.4f)
)

@Composable
fun NabaaAlQuranTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = NightBlueHeader.toArgb()
            window.navigationBarColor = NightBlueHeader.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = RoyalNightColors,
        content = content
    )
}
