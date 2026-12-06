package dev.otherworld.shoppinglist.fork.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.otherworld.shoppinglist.R
import dev.otherworld.shoppinglist.fork.rememberFork
import dev.otherworld.shoppinglist.ui.theme.ShoppingListTheme

/*
 * Fork look: friendly, rounded, bold. Lives in its own files so upstream changes to the
 * original theme merge without conflicts; MainActivity only swaps the theme it calls.
 */

/** Neutral colours of the fork look, light and dark. The strong colours come from each list. */
@Immutable
data class ForkPalette(
    val page: Color,
    val tile: Color,
    val tileDone: Color,
    val text: Color,
    val textMuted: Color,
    val chip: Color,
    val pill: Color,
    val pillText: Color,
    val toast: Color,
    val onToast: Color,
    val toastAction: Color,
    val shadow: Color,
) {
    companion object {
        val Light = ForkPalette(
            page = Color(0xFFF4F5F7),
            tile = Color(0xFFFFFFFF),
            tileDone = Color(0xFFECEEF1),
            text = Color(0xFF1B1D22),
            textMuted = Color(0xFF5F6570),
            chip = Color(0xFFF0F1F4),
            pill = Color(0xFFE4E6EB),
            pillText = Color(0xFF3D424B),
            toast = Color(0xFF1B1D22),
            onToast = Color(0xFFFFFFFF),
            toastAction = Color(0xFFFFD27A),
            shadow = Color(0xFF141828),
        )
        val Dark = ForkPalette(
            page = Color(0xFF121418),
            tile = Color(0xFF1E2127),
            tileDone = Color(0xFF181A1F),
            text = Color(0xFFF1F2F4),
            textMuted = Color(0xFF9AA0AA),
            chip = Color(0xFF2A2D34),
            pill = Color(0xFF2A2D34),
            pillText = Color(0xFFD5D8DE),
            toast = Color(0xFFF1F2F4),
            onToast = Color(0xFF1B1D22),
            toastAction = Color(0xFF8A5A00),
            shadow = Color(0xFF000000),
        )
    }
}

val LocalForkPalette = staticCompositionLocalOf { ForkPalette.Light }

@OptIn(ExperimentalTextApi::class)
private fun nunito(weight: Int) = Font(
    R.font.fork_nunito,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

/** Nunito, shipped with the app (no Google Play services needed), as a variable font. */
val Nunito = FontFamily(nunito(400), nunito(500), nunito(600), nunito(700), nunito(800), nunito(900))

private fun TextStyle.nunito() = copy(fontFamily = Nunito)

private fun Typography.withNunito() = Typography(
    displayLarge = displayLarge.nunito(),
    displayMedium = displayMedium.nunito(),
    displaySmall = displaySmall.nunito(),
    headlineLarge = headlineLarge.nunito().copy(fontWeight = FontWeight.Black),
    headlineMedium = headlineMedium.nunito().copy(fontWeight = FontWeight.Black),
    headlineSmall = headlineSmall.nunito().copy(fontWeight = FontWeight.ExtraBold),
    titleLarge = titleLarge.nunito().copy(fontWeight = FontWeight.ExtraBold),
    titleMedium = titleMedium.nunito().copy(fontWeight = FontWeight.Bold),
    titleSmall = titleSmall.nunito().copy(fontWeight = FontWeight.Bold),
    bodyLarge = bodyLarge.nunito().copy(fontWeight = FontWeight.SemiBold),
    bodyMedium = bodyMedium.nunito().copy(fontWeight = FontWeight.SemiBold),
    bodySmall = bodySmall.nunito(),
    labelLarge = labelLarge.nunito().copy(fontWeight = FontWeight.ExtraBold),
    labelMedium = labelMedium.nunito().copy(fontWeight = FontWeight.Bold),
    labelSmall = labelSmall.nunito().copy(fontWeight = FontWeight.Bold),
)

private val ForkShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * The original [ShoppingListTheme] (server brand colour, light/dark), with the fork's neutral
 * colours, Nunito and rounder shapes laid over it.
 */
@Composable
fun ForkTheme(
    brandColor: Color,
    dark: Boolean,
    content: @Composable () -> Unit,
) {
    // Keeps the fork's data in step with the account and the lists (see ForkHousekeeping).
    val fork = rememberFork()
    LaunchedEffect(fork) { fork.housekeeping().start() }
    FinishOnLastBack()
    ShoppingListTheme(brandColor = brandColor, dark = dark) {
        val p = if (dark) ForkPalette.Dark else ForkPalette.Light
        val scheme = MaterialTheme.colorScheme.copy(
            background = p.page,
            onBackground = p.text,
            surface = p.tile,
            onSurface = p.text,
            onSurfaceVariant = p.textMuted,
            surfaceVariant = p.chip,
            surfaceBright = p.tile,
            surfaceContainerLowest = p.tile,
            surfaceContainerLow = p.tile,
            surfaceContainer = p.tile,
            surfaceContainerHigh = p.tile,
            surfaceContainerHighest = p.chip,
        )
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography().withNunito(),
            shapes = ForkShapes,
        ) {
            CompositionLocalProvider(LocalForkPalette provides p, content = content)
        }
    }
}

/**
 * Back on the first screen closes the app for real. Since Android 12 it would only go to the
 * background and come back on the lists screen, so the start list (Settings, "Open on start")
 * would not open again. Registered here, around everything, so any screen, sheet or dialog
 * that handles Back itself comes first; this one only gets the Back that would leave the app.
 */
@Composable
private fun FinishOnLastBack() {
    val context = LocalContext.current
    BackHandler { context.findActivity()?.finish() }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** A calm, flat page instead of the original gradient, so the list colours stand out. */
@Composable
fun ForkBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        content = content,
    )
}
