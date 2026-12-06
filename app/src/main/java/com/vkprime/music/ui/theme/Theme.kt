package com.vkprime.music.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vkprime.music.model.AccentPreset
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.DesignStyle

data class PrimeDesignTokens(
    val style: DesignStyle = DesignStyle.MD3,
    val background: Color = Color(0xFF14110E),
    val surfaceCard: Color = Color(0xFF201C17),
    val surfaceElevated: Color = Color(0xFF2B2620),
    val borderStroke: Color = Color(0x22FFFFFF),
    val borderWidth: Dp = 0.dp,
    val cardCorner: Dp = 18.dp,
    val buttonCorner: Dp = 24.dp,
    val accent: Color = Color(0xFFE8D5A3),
    val secondaryAccent: Color = Color(0xFFF2A8C2),
    val onAccent: Color = Color(0xFF1A140C),
    val textPrimary: Color = Color(0xFFF6F1E9),
    val textSecondary: Color = Color(0xFFACA498),
    val divider: Color = Color(0x18FFFFFF)
)

val LocalPrimeDesign = staticCompositionLocalOf { PrimeDesignTokens() }

@Composable
fun VKPrimeTheme(
    settings: AppSettings,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val presetAccent = Color(settings.accentPreset.primaryHex)
    val presetSecondary = Color(settings.accentPreset.secondaryHex)

    val dynamicScheme = if (settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(context)
    } else {
        null
    }

    val activeAccent = dynamicScheme?.primary ?: presetAccent
    val activeSecondary = dynamicScheme?.secondary ?: presetSecondary

    val tokens = when (settings.designStyle) {
        DesignStyle.MD3 -> PrimeDesignTokens(
            style = DesignStyle.MD3,
            background = if (settings.amoledBlack) Color(0xFF000000) else Color(0xFF14110E),
            surfaceCard = if (settings.amoledBlack) Color(0xFF100F0D) else Color(0xFF201C17),
            surfaceElevated = if (settings.amoledBlack) Color(0xFF1A1815) else Color(0xFF2B2620),
            borderStroke = Color(0x16FFFFFF),
            borderWidth = 0.dp,
            cardCorner = 20.dp,
            buttonCorner = 28.dp,
            accent = activeAccent,
            secondaryAccent = activeSecondary,
            onAccent = Color(0xFF1B150E),
            textPrimary = Color(0xFFF5F1EB),
            textSecondary = Color(0xFFA9A197),
            divider = Color(0x18FFFFFF)
        )

        DesignStyle.FLUENT -> PrimeDesignTokens(
            style = DesignStyle.FLUENT,
            background = if (settings.amoledBlack) Color(0xFF05070A) else Color(0xFF11151C),
            surfaceCard = if (settings.amoledBlack) Color(0xCC121720) else Color(0xD91B212C),
            surfaceElevated = Color(0xE6242C3B),
            borderStroke = Color(0x38FFFFFF),
            borderWidth = 1.dp,
            cardCorner = 12.dp,
            buttonCorner = 8.dp,
            accent = activeAccent,
            secondaryAccent = activeSecondary,
            onAccent = Color(0xFF0E131A),
            textPrimary = Color(0xFFF2F6FC),
            textSecondary = Color(0xFF9AA7BC),
            divider = Color(0x24FFFFFF)
        )

        DesignStyle.MINIMAL -> PrimeDesignTokens(
            style = DesignStyle.MINIMAL,
            background = Color(0xFF000000),
            surfaceCard = Color(0xFF0A0A0A),
            surfaceElevated = Color(0xFF141414),
            borderStroke = Color(0x28FFFFFF),
            borderWidth = 0.75.dp,
            cardCorner = 6.dp,
            buttonCorner = 6.dp,
            accent = if (settings.accentPreset == AccentPreset.VK_GOLD) Color(0xFFFFFFFF) else activeAccent,
            secondaryAccent = Color(0xFF888888),
            onAccent = Color(0xFF000000),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFF8A8A8A),
            divider = Color(0x22FFFFFF)
        )
    }

    val colorScheme = darkColorScheme(
        primary = tokens.accent,
        onPrimary = tokens.onAccent,
        secondary = tokens.secondaryAccent,
        onSecondary = tokens.onAccent,
        background = tokens.background,
        onBackground = tokens.textPrimary,
        surface = tokens.surfaceCard,
        onSurface = tokens.textPrimary,
        surfaceVariant = tokens.surfaceElevated,
        onSurfaceVariant = tokens.textSecondary,
        outline = tokens.borderStroke
    )

    val typography = Typography(
        headlineMedium = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            letterSpacing = (-0.3).sp
        ),
        titleLarge = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 26.sp
        ),
        titleMedium = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        bodyLarge = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 21.sp
        ),
        bodyMedium = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 19.sp
        ),
        labelLarge = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    )

    val shapes = Shapes(
        small = RoundedCornerShape(tokens.cardCorner / 2),
        medium = RoundedCornerShape(tokens.cardCorner),
        large = RoundedCornerShape(tokens.buttonCorner)
    )

    CompositionLocalProvider(LocalPrimeDesign provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
