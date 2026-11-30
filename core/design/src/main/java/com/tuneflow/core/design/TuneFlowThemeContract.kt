package com.tuneflow.core.design

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

enum class TuneFlowThemeId(
    val rawId: String,
    val displayName: String,
) {
    Default(rawId = "default", displayName = "Default"),
    PlainDark(rawId = "plain_dark", displayName = "Plain Dark"),
    BananaBob(rawId = "bananabob", displayName = "bananabob"),
    Matrix(rawId = "matrix", displayName = "Matrix"),
    Rouge(rawId = "rouge", displayName = "Red"),
    Bleu(rawId = "bleu", displayName = "Blue"),
    Sorbet(rawId = "sorbet", displayName = "Sorbet"),
    Arcade(rawId = "arcade", displayName = "Arcade"),
    Jungle(rawId = "jungle", displayName = "Jungle Pop"),
    ;

    companion object {
        fun fromId(id: String?): TuneFlowThemeId {
            if (id.isNullOrBlank()) return Default
            return entries.firstOrNull {
                it.rawId.equals(id, ignoreCase = true) ||
                    it.name.equals(id, ignoreCase = true) ||
                    it.displayName.equals(id, ignoreCase = true)
            } ?: Default
        }
    }
}

enum class ArtworkTreatment {
    Standard,
    HighContrastBorder,
}

data class ThemePreviewColors(
    val background: Color,
    val surface: Color,
    val highlight: Color,
    val text: Color,
)

data class TuneFlowThemeDefinition(
    val id: TuneFlowThemeId,
    val displayName: String,
    val description: String,
    val colorScheme: ColorScheme,
    val previewColors: ThemePreviewColors,
    val artworkTreatment: ArtworkTreatment = ArtworkTreatment.Standard,
    val zones: TuneFlowThemeZones = TuneFlowThemeZones(),
    /** Colors of the pages in light mode. A theme without them stays dark. */
    val lightColorScheme: ColorScheme? = null,
) {
    /**
     * The theme as drawn in dark or light mode. In light mode the player, the screensaver and the video
     * controls keep their dark colors: they are laid over artwork.
     */
    fun forAppearance(dark: Boolean): TuneFlowThemeDefinition {
        val light = lightColorScheme
        if (dark || light == null) return this
        return copy(
            colorScheme = light,
            zones = TuneFlowThemeZones(chrome = null, immersive = zones.immersive ?: colorScheme),
        )
    }
}

val TuneFlowDarkScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFD8BE91),
        onPrimary = Color(0xFF211B12),
        primaryContainer = Color(0xFF3B3224),
        onPrimaryContainer = Color(0xFFF0DBB8),
        inversePrimary = Color(0xFF705B36),
        secondary = Color(0xFFC5BFB3),
        onSecondary = Color(0xFF20201C),
        secondaryContainer = Color(0xFF34332D),
        onSecondaryContainer = Color(0xFFE7E2D7),
        tertiary = Color(0xFFAFBDAA),
        onTertiary = Color(0xFF172015),
        tertiaryContainer = Color(0xFF2D382A),
        onTertiaryContainer = Color(0xFFD8E6D2),
        background = Color(0xFF101211),
        onBackground = Color(0xFFF2F0EA),
        surface = Color(0xFF191C1A),
        onSurface = Color(0xFFF2F0EA),
        surfaceVariant = Color(0xFF303530),
        onSurfaceVariant = Color(0xFFB7BCB5),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFFE6E8E1),
        inverseOnSurface = Color(0xFF292D29),
        surfaceDim = Color(0xFF101211),
        surfaceBright = Color(0xFF373C37),
        surfaceContainerLowest = Color(0xFF0C0E0D),
        surfaceContainerLow = Color(0xFF151815),
        surfaceContainer = Color(0xFF1D211D),
        surfaceContainerHigh = Color(0xFF272C27),
        surfaceContainerHighest = Color(0xFF323832),
        outline = Color(0xFF858C83),
        outlineVariant = Color(0xFF383E37),
        error = Color(0xFFF2AAA0),
        onError = Color(0xFF3B0907),
        errorContainer = Color(0xFF662723),
        onErrorContainer = Color(0xFFFFDAD4),
        scrim = Color.Black,
    )

val PlainDarkScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFFFFFFF),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF282828),
        onPrimaryContainer = Color(0xFFFFFFFF),
        inversePrimary = Color(0xFF333333),
        secondary = Color(0xFFE0E0E0),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF202020),
        onSecondaryContainer = Color(0xFFFFFFFF),
        tertiary = Color(0xFFCCCCCC),
        onTertiary = Color(0xFF000000),
        tertiaryContainer = Color(0xFF1C1C1C),
        onTertiaryContainer = Color(0xFFEEEEEE),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF121212),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF242424),
        onSurfaceVariant = Color(0xFFCCCCCC),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFFFFFFFF),
        inverseOnSurface = Color(0xFF000000),
        surfaceDim = Color(0xFF000000),
        surfaceBright = Color(0xFF303030),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF0A0A0A),
        surfaceContainer = Color(0xFF141414),
        surfaceContainerHigh = Color(0xFF1E1E1E),
        surfaceContainerHighest = Color(0xFF282828),
        outline = Color(0xFF888888),
        outlineVariant = Color(0xFF404040),
        error = Color(0xFFF2AAA0),
        onError = Color(0xFF3B0907),
        errorContainer = Color(0xFF662723),
        onErrorContainer = Color(0xFFFFDAD4),
        scrim = Color.Black,
    )

val BananaBobScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFFFFFFF),
        onPrimary = Color(0xFF333333),
        primaryContainer = Color(0xFF333333),
        onPrimaryContainer = Color(0xFFFFFFFF),
        inversePrimary = Color(0xFF990000),
        secondary = Color(0xFF333333),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFF424242),
        onSecondaryContainer = Color(0xFFFFFFFF),
        tertiary = Color(0xFFE0E0E0),
        onTertiary = Color(0xFF333333),
        tertiaryContainer = Color(0xFF333333),
        onTertiaryContainer = Color(0xFFFFFFFF),
        background = Color(0xFF990000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF800000),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF333333),
        onSurfaceVariant = Color(0xFFE8E8E8),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFFFFFFFF),
        inverseOnSurface = Color(0xFF333333),
        surfaceDim = Color(0xFF6E0000),
        surfaceBright = Color(0xFFA61111),
        surfaceContainerLowest = Color(0xFF590000),
        surfaceContainerLow = Color(0xFF700000),
        surfaceContainer = Color(0xFF800000),
        surfaceContainerHigh = Color(0xFF940000),
        surfaceContainerHighest = Color(0xFFA61111),
        outline = Color(0xFFCCCCCC),
        outlineVariant = Color(0xFF333333),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        scrim = Color.Black,
    )

val MatrixScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFF00FF66),
        onPrimary = Color(0xFF00220A),
        primaryContainer = Color(0xFF003814),
        onPrimaryContainer = Color(0xFF66FFA3),
        inversePrimary = Color(0xFF00B344),
        secondary = Color(0xFF33FF77),
        onSecondary = Color(0xFF00220A),
        secondaryContainer = Color(0xFF0D2E14),
        onSecondaryContainer = Color(0xFF80FFAC),
        tertiary = Color(0xFF00E55B),
        onTertiary = Color(0xFF00220A),
        tertiaryContainer = Color(0xFF004D1E),
        onTertiaryContainer = Color(0xFF85FFB2),
        background = Color(0xFF000000),
        onBackground = Color(0xFF00FF66),
        surface = Color(0xFF0B140D),
        onSurface = Color(0xFF00FF66),
        surfaceVariant = Color(0xFF122415),
        onSurfaceVariant = Color(0xFF80EE9E),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFF00FF66),
        inverseOnSurface = Color(0xFF00220A),
        surfaceDim = Color(0xFF050B06),
        surfaceBright = Color(0xFF1A331E),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF060F07),
        surfaceContainer = Color(0xFF0B170D),
        surfaceContainerHigh = Color(0xFF102012),
        surfaceContainerHighest = Color(0xFF162B1A),
        outline = Color(0xFF00993D),
        outlineVariant = Color(0xFF0D3316),
        error = Color(0xFFFF5555),
        onError = Color(0xFF3B0000),
        errorContainer = Color(0xFF590000),
        onErrorContainer = Color(0xFFFFB3B3),
        scrim = Color.Black,
    )

val RougeScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFFF5C6C),
        onPrimary = Color(0xFF1C0004),
        primaryContainer = Color(0xFF5A0C18),
        onPrimaryContainer = Color(0xFFFFFFFF),
        inversePrimary = Color(0xFFBE0020),
        secondary = Color(0xFFCDB9BB),
        onSecondary = Color(0xFF1C0004),
        secondaryContainer = Color(0xFF33191E),
        onSecondaryContainer = Color(0xFFFFFFFF),
        tertiary = Color(0xFFCDB9BB),
        onTertiary = Color(0xFF1C0004),
        tertiaryContainer = Color(0xFF33191E),
        onTertiaryContainer = Color(0xFFFFFFFF),
        background = Color(0xFF000000),
        onBackground = Color(0xFFF2F0F0),
        surface = Color(0xFF141011),
        onSurface = Color(0xFFF2F0F0),
        surfaceVariant = Color(0xFF2A1A1D),
        onSurfaceVariant = Color(0xFFCDB9BB),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFFF2F0F0),
        inverseOnSurface = Color(0xFF141011),
        surfaceDim = Color(0xFF000000),
        surfaceBright = Color(0xFF3D262A),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF0B0809),
        surfaceContainer = Color(0xFF141011),
        surfaceContainerHigh = Color(0xFF1F1618),
        surfaceContainerHighest = Color(0xFF33191E),
        outline = Color(0xFF9C7A7E),
        outlineVariant = Color(0xFF3D2A2D),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF5F0A06),
        errorContainer = Color(0xFF5F0A06),
        onErrorContainer = Color(0xFFFFE9E6),
        scrim = Color.Black,
    )

/** Navigation rail, home banner and sign-in screen: the same black, with a hint of the color on cards. */
val RougeChromeScheme: ColorScheme =
    RougeScheme.copy(surface = Color(0xFF24070C))

val BleuScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFF7C93FF),
        onPrimary = Color(0xFF00083A),
        primaryContainer = Color(0xFF18267A),
        onPrimaryContainer = Color(0xFFFFFFFF),
        inversePrimary = Color(0xFF1F3DFF),
        secondary = Color(0xFFBBBFD6),
        onSecondary = Color(0xFF00083A),
        secondaryContainer = Color(0xFF1C2142),
        onSecondaryContainer = Color(0xFFFFFFFF),
        tertiary = Color(0xFFBBBFD6),
        onTertiary = Color(0xFF00083A),
        tertiaryContainer = Color(0xFF1C2142),
        onTertiaryContainer = Color(0xFFFFFFFF),
        background = Color(0xFF000000),
        onBackground = Color(0xFFF2F0F0),
        surface = Color(0xFF101116),
        onSurface = Color(0xFFF2F0F0),
        surfaceVariant = Color(0xFF1B1E30),
        onSurfaceVariant = Color(0xFFBBBFD6),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFFF2F0F0),
        inverseOnSurface = Color(0xFF101116),
        surfaceDim = Color(0xFF000000),
        surfaceBright = Color(0xFF282D45),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF08090D),
        surfaceContainer = Color(0xFF101116),
        surfaceContainerHigh = Color(0xFF161826),
        surfaceContainerHighest = Color(0xFF1C2142),
        outline = Color(0xFF7C82A8),
        outlineVariant = Color(0xFF2B2F45),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF5F0A06),
        errorContainer = Color(0xFF5F0A06),
        onErrorContainer = Color(0xFFFFE9E6),
        scrim = Color.Black,
    )

/** Navigation rail, home banner and sign-in screen: the same black, with a hint of the color on cards. */
val BleuChromeScheme: ColorScheme =
    BleuScheme.copy(surface = Color(0xFF0A1030))

val TuneFlowLightScheme: ColorScheme =
    lightColorScheme(
        primary = Color(0xFF74561C),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFF1E3C5),
        onPrimaryContainer = Color(0xFF2A1F08),
        inversePrimary = Color(0xFFF1E3C5),
        secondary = Color(0xFF565248),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE5DECF),
        onSecondaryContainer = Color(0xFF1D1B16),
        tertiary = Color(0xFF565248),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFE5DECF),
        onTertiaryContainer = Color(0xFF1D1B16),
        background = Color(0xFFFBF8F2),
        onBackground = Color(0xFF1D1B16),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1D1B16),
        surfaceVariant = Color(0xFFE5DECF),
        onSurfaceVariant = Color(0xFF565248),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFF1D1B16),
        inverseOnSurface = Color(0xFFFBF8F2),
        surfaceDim = Color(0xFFDDD5C5),
        surfaceBright = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF2EDE3),
        surfaceContainer = Color(0xFFECE6DA),
        surfaceContainerHigh = Color(0xFFE5DECF),
        surfaceContainerHighest = Color(0xFFDDD5C5),
        outline = Color(0xFF7A7465),
        outlineVariant = Color(0xFFD5CDBD),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        scrim = Color.Black,
    )

val RougeLightScheme: ColorScheme =
    lightColorScheme(
        primary = Color(0xFFB3001E),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDADB),
        onPrimaryContainer = Color(0xFF40000A),
        inversePrimary = Color(0xFFFFDADB),
        secondary = Color(0xFF5C4A4C),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFEFDCDD),
        onSecondaryContainer = Color(0xFF201A1A),
        tertiary = Color(0xFF5C4A4C),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFEFDCDD),
        onTertiaryContainer = Color(0xFF201A1A),
        background = Color(0xFFFFF8F7),
        onBackground = Color(0xFF201A1A),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF201A1A),
        surfaceVariant = Color(0xFFEFDCDD),
        onSurfaceVariant = Color(0xFF5C4A4C),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFF201A1A),
        inverseOnSurface = Color(0xFFFFF8F7),
        surfaceDim = Color(0xFFE8D2D3),
        surfaceBright = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFBEEEE),
        surfaceContainer = Color(0xFFF5E5E5),
        surfaceContainerHigh = Color(0xFFEFDCDD),
        surfaceContainerHighest = Color(0xFFE8D2D3),
        outline = Color(0xFF857274),
        outlineVariant = Color(0xFFD8C2C3),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        scrim = Color.Black,
    )

val BleuLightScheme: ColorScheme =
    lightColorScheme(
        primary = Color(0xFF1F3DFF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDEE1FF),
        onPrimaryContainer = Color(0xFF00105C),
        inversePrimary = Color(0xFFDEE1FF),
        secondary = Color(0xFF4A4C63),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE3E2EE),
        onSecondaryContainer = Color(0xFF1A1B23),
        tertiary = Color(0xFF4A4C63),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFE3E2EE),
        onTertiaryContainer = Color(0xFF1A1B23),
        background = Color(0xFFFBF8FF),
        onBackground = Color(0xFF1A1B23),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1A1B23),
        surfaceVariant = Color(0xFFE3E2EE),
        onSurfaceVariant = Color(0xFF4A4C63),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFF1A1B23),
        inverseOnSurface = Color(0xFFFBF8FF),
        surfaceDim = Color(0xFFDCDBE8),
        surfaceBright = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF1F0FA),
        surfaceContainer = Color(0xFFEAE9F4),
        surfaceContainerHigh = Color(0xFFE3E2EE),
        surfaceContainerHighest = Color(0xFFDCDBE8),
        outline = Color(0xFF76788C),
        outlineVariant = Color(0xFFC6C7DA),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        scrim = Color.Black,
    )

object TuneFlowThemes {
    val Default =
        TuneFlowThemeDefinition(
            id = TuneFlowThemeId.Default,
            displayName = "Default",
            description = "Champagne accents with deep charcoal surfaces",
            colorScheme = TuneFlowDarkScheme,
            previewColors =
                ThemePreviewColors(
                    background = Color(0xFF101211),
                    surface = Color(0xFF191C1A),
                    highlight = Color(0xFFD8BE91),
                    text = Color(0xFFF2F0EA),
                ),
            artworkTreatment = ArtworkTreatment.Standard,
            lightColorScheme = TuneFlowLightScheme,
        )

    val PlainDark =
        TuneFlowThemeDefinition(
            id = TuneFlowThemeId.PlainDark,
            displayName = "Plain Dark",
            description = "High-contrast pure black surfaces with white text",
            colorScheme = PlainDarkScheme,
            previewColors =
                ThemePreviewColors(
                    background = Color(0xFF000000),
                    surface = Color(0xFF121212),
                    highlight = Color(0xFFFFFFFF),
                    text = Color(0xFFFFFFFF),
                ),
            artworkTreatment = ArtworkTreatment.HighContrastBorder,
        )

    val BananaBob =
        TuneFlowThemeDefinition(
            id = TuneFlowThemeId.BananaBob,
            displayName = "bananabob",
            description = "Crimson red background with white text and charcoal highlights",
            colorScheme = BananaBobScheme,
            previewColors =
                ThemePreviewColors(
                    background = Color(0xFF990000),
                    surface = Color(0xFF800000),
                    highlight = Color(0xFF333333),
                    text = Color(0xFFFFFFFF),
                ),
            artworkTreatment = ArtworkTreatment.Standard,
        )

    val Matrix =
        TuneFlowThemeDefinition(
            id = TuneFlowThemeId.Matrix,
            displayName = "Matrix",
            description = "Neon green typography on deep cyber black surfaces",
            colorScheme = MatrixScheme,
            previewColors =
                ThemePreviewColors(
                    background = Color(0xFF000000),
                    surface = Color(0xFF0B140D),
                    highlight = Color(0xFF00FF66),
                    text = Color(0xFF00FF66),
                ),
            artworkTreatment = ArtworkTreatment.HighContrastBorder,
        )

    val Rouge =
        TuneFlowThemeDefinition(
            id = TuneFlowThemeId.Rouge,
            displayName = "Red",
            description = "Black background with red accents",
            colorScheme = RougeScheme,
            previewColors =
                ThemePreviewColors(
                    background = Color(0xFF000000),
                    surface = Color(0xFF141011),
                    highlight = Color(0xFFFF5C6C),
                    text = Color(0xFFF2F0F0),
                ),
            zones = TuneFlowThemeZones(chrome = RougeChromeScheme, immersive = RougeScheme),
            lightColorScheme = RougeLightScheme,
        )

    val Bleu =
        TuneFlowThemeDefinition(
            id = TuneFlowThemeId.Bleu,
            displayName = "Blue",
            description = "Black background with blue accents",
            colorScheme = BleuScheme,
            previewColors =
                ThemePreviewColors(
                    background = Color(0xFF000000),
                    surface = Color(0xFF101116),
                    highlight = Color(0xFF7C93FF),
                    text = Color(0xFFF2F0F0),
                ),
            zones = TuneFlowThemeZones(chrome = BleuChromeScheme, immersive = BleuScheme),
            lightColorScheme = BleuLightScheme,
        )

    val all: List<TuneFlowThemeDefinition> =
        listOf(Default, PlainDark, BananaBob, Matrix, Rouge, Bleu, SorbetTheme, ArcadeTheme, JungleTheme)

    fun fromId(id: String?): TuneFlowThemeDefinition {
        val resolvedId = TuneFlowThemeId.fromId(id)
        return all.firstOrNull { it.id == resolvedId } ?: Default
    }
}

fun calculateContrastRatio(
    foreground: Color,
    background: Color,
): Double {
    val l1 = calculateRelativeLuminance(foreground)
    val l2 = calculateRelativeLuminance(background)
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
}

private fun calculateRelativeLuminance(color: Color): Double {
    fun toLinear(c: Float): Double {
        val v = c.toDouble()
        return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }

    val r = toLinear(color.red)
    val g = toLinear(color.green)
    val b = toLinear(color.blue)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
}
