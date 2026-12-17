package ir.milad.dlinkmifi.ui.theme

import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import dlinkmifimanager.composeapp.generated.resources.Res
import dlinkmifimanager.composeapp.generated.resources.vazirmatn_bold
import dlinkmifimanager.composeapp.generated.resources.vazirmatn_medium
import dlinkmifimanager.composeapp.generated.resources.vazirmatn_regular
import dlinkmifimanager.composeapp.generated.resources.vazirmatn_semibold
import org.jetbrains.compose.resources.Font

@Immutable
data class ModemColors(
    val background: Color,
    val card: Color,
    val cardElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val signalInfo: Color,
    val warning: Color,
    val destructive: Color,
    val onDestructive: Color,
    val isDark: Boolean
)

val DarkModemColors = ModemColors(
    background = Color(0xFF0F172A),
    card = Color(0xFF1B2336),
    cardElevated = Color(0xFF272F42),
    border = Color(0xFF334155),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    accent = Color(0xFF22C55E),
    onAccent = Color(0xFF052E16),
    signalInfo = Color(0xFF38BDF8),
    warning = Color(0xFFF59E0B),
    destructive = Color(0xFFEF4444),
    onDestructive = Color(0xFFFFFFFF),
    isDark = true
)

val LightModemColors = ModemColors(
    background = Color(0xFFF1F5F9),
    card = Color(0xFFFFFFFF),
    cardElevated = Color(0xFFE2E8F0),
    border = Color(0xFFCBD5E1),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    accent = Color(0xFF16A34A),
    onAccent = Color(0xFFFFFFFF),
    signalInfo = Color(0xFF0284C7),
    warning = Color(0xFFD97706),
    destructive = Color(0xFFDC2626),
    onDestructive = Color(0xFFFFFFFF),
    isDark = false
)

val LocalModemColors = staticCompositionLocalOf { DarkModemColors }

private fun ModemColors.toMaterialScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        secondary = signalInfo,
        onSecondary = Color(0xFF082F49),
        background = background,
        onBackground = textPrimary,
        surface = card,
        onSurface = textPrimary,
        surfaceVariant = cardElevated,
        onSurfaceVariant = textSecondary,
        outline = border,
        error = destructive,
        onError = onDestructive
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        secondary = signalInfo,
        onSecondary = Color.White,
        background = background,
        onBackground = textPrimary,
        surface = card,
        onSurface = textPrimary,
        surfaceVariant = cardElevated,
        onSurfaceVariant = textSecondary,
        outline = border,
        error = destructive,
        onError = onDestructive
    )
}

@Composable
fun vazirmatnFontFamily(): FontFamily = FontFamily(
    Font(Res.font.vazirmatn_regular, FontWeight.Normal),
    Font(Res.font.vazirmatn_medium, FontWeight.Medium),
    Font(Res.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(Res.font.vazirmatn_bold, FontWeight.Bold)
)

@Composable
fun ModemTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkModemColors else LightModemColors
    val vazir = vazirmatnFontFamily()
    val typography = Typography(
        headlineMedium = TextStyle(
            fontFamily = vazir,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 30.sp
        ),
        titleLarge = TextStyle(
            fontFamily = vazir,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 26.sp
        ),
        titleMedium = TextStyle(
            fontFamily = vazir,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = vazir,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 23.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = vazir,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 20.sp
        ),
        labelLarge = TextStyle(
            fontFamily = vazir,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        labelMedium = TextStyle(
            fontFamily = vazir,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalModemColors provides palette
    ) {
        MaterialTheme(
            colorScheme = palette.toMaterialScheme(),
            typography = typography,
            content = content
        )
    }
}

@Composable
fun LtrText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = LocalModemColors.current.textPrimary,
    maxLines: Int = Int.MAX_VALUE
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BasicText(
            text = text,
            modifier = modifier,
            style = style.copy(color = color),
            maxLines = maxLines
        )
    }
}
