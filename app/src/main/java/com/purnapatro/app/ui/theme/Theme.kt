package com.purnapatro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object PatroColors {
    val CrimsonTop = Color(0xFF660F24)
    val TempleMiddle = Color(0xFF702D09)
    val AgedBronzeBottom = Color(0xFF241705)
    val SplashBgDark = Color(0xFF16070B)

    val CardBronze = Color(0xB3331A09) // #331A09 @ 70% opacity
    val CardBronzeSolid = Color(0xFF331A09)
    val GoldBorder = Color(0x4DE5B869) // #4DE5B869
    val WarmCream = Color(0xFFF8F1E5)
    val SacredGold = Color(0xFFE5B869)
    val VermilionAccent = Color(0xFFC62828)
    val PillCrimson = Color(0xFFB8292F)

    // Choghadiya Status Colors
    val ChoghadiyaGood = Color(0xFF66BB6A)
    val ChoghadiyaChar = Color(0xFFFFA726)
    val ChoghadiyaBad = Color(0xFFEF5350)

    val BackgroundGradient = Brush.verticalGradient(
        colors = listOf(CrimsonTop, TempleMiddle, AgedBronzeBottom)
    )
}

private val PurnaPatroColorScheme = darkColorScheme(
    primary = PatroColors.SacredGold,
    onPrimary = PatroColors.AgedBronzeBottom,
    secondary = PatroColors.VermilionAccent,
    onSecondary = PatroColors.WarmCream,
    background = PatroColors.AgedBronzeBottom,
    onBackground = PatroColors.WarmCream,
    surface = PatroColors.CardBronzeSolid,
    onSurface = PatroColors.WarmCream,
    outline = PatroColors.GoldBorder
)

private val PurnaPatroTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = PatroColors.WarmCream
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = PatroColors.WarmCream
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = PatroColors.WarmCream
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = PatroColors.SacredGold
    )
)

@Composable
fun PurnaPatroTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PurnaPatroColorScheme,
        typography = PurnaPatroTypography,
        content = content
    )
}
