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
    Rouge(rawId = "rouge", displayName = "Rouge"),
    Bleu(rawId = "bleu", displayName = "Bleu"),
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
)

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
    lightColorScheme(
        primary = Color(0xFFBE0020),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFF4BDB8),
        onPrimaryContainer = Color(0xFF3A0A10),
        inversePrimary = Color(0xFFFFB3B8),
        secondary = Color(0xFF6B333B),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFF8D6CF),
        onSecondaryContainer = Color(0xFF3A0A10),
        tertiary = Color(0xFF6B333B),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFF8D6CF),
        onTertiaryContainer = Color(0xFF3A0A10),
        background = Color(0xFFBE0020),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFFFCE9E5),
        onSurface = Color(0xFF3A0A10),
        surfaceVariant = Color(0xFFF8D6CF),
        onSurfaceVariant = Color(0xFF6B333B),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFF3A0A10),
        inverseOnSurface = Color(0xFFFCE9E5),
        surfaceDim = Color(0xFFF3E0DD),
        surfaceBright = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFFDF1EE),
        surfaceContainerHigh = Color(0xFFF9E0DB),
        surfaceContainerHighest = Color(0xFFF5D3CD),
        outline = Color(0xFF9C6B70),
        outlineVariant = Color(0xFFE8C7C4),
        error = Color(0xFF8C1D18),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD4),
        onErrorContainer = Color(0xFF410002),
        scrim = Color.Black,
    )

val RougeChromeScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFFFD6D9),
        onPrimary = Color(0xFF9E001A),
        primaryContainer = Color(0xFF6E0014),
        onPrimaryContainer = Color(0xFFFFFFFF),
        inversePrimary = Color(0xFFBE0020),
        secondary = Color(0xFFFFE3E2),
        onSecondary = Color(0xFF5A0010),
        secondaryContainer = Color(0xFF870017),
        onSecondaryContainer = Color(0xFFFFFFFF),
        tertiary = Color(0xFFFFE3E2),
        onTertiary = Color(0xFF5A0010),
        tertiaryContainer = Color(0xFF870017),
        onTertiaryContainer = Color(0xFFFFFFFF),
        background = Color(0xFFBE0020),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFFA5001C),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF870017),
        onSurfaceVariant = Color(0xFFFFE3E2),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFFFFFFFF),
        inverseOnSurface = Color(0xFFA5001C),
        surfaceDim = Color(0xFF9E001A),
        surfaceBright = Color(0xFFD0103A),
        surfaceContainerLowest = Color(0xFF8F0018),
        surfaceContainerLow = Color(0xFFAE001D),
        surfaceContainer = Color(0xFFA5001C),
        surfaceContainerHigh = Color(0xFF930019),
        surfaceContainerHighest = Color(0xFF870017),
        outline = Color(0xFFFFC9CB),
        outlineVariant = Color(0xFFD9566A),
        error = Color(0xFFFFD9D4),
        onError = Color(0xFF5F0A06),
        errorContainer = Color(0xFF5F0A06),
        onErrorContainer = Color(0xFFFFE9E6),
        scrim = Color.Black,
    )

val RougeImmersiveScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFFFB3B8),
        onPrimary = Color(0xFF4A000C),
        primaryContainer = Color(0xFF6E1424),
        onPrimaryContainer = Color(0xFFFFF5F4),
        inversePrimary = Color(0xFFBE0020),
        secondary = Color(0xFFF0C4C7),
        onSecondary = Color(0xFF4A000C),
        secondaryContainer = Color(0xFF571822),
        onSecondaryContainer = Color(0xFFFFF5F4),
        tertiary = Color(0xFFF0C4C7),
        onTertiary = Color(0xFF4A000C),
        tertiaryContainer = Color(0xFF571822),
        onTertiaryContainer = Color(0xFFFFF5F4),
        background = Color(0xFF2A0007),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF3D0A12),
        onSurface = Color(0xFFFFF5F4),
        surfaceVariant = Color(0xFF571822),
        onSurfaceVariant = Color(0xFFF0C4C7),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFFFFF5F4),
        inverseOnSurface = Color(0xFF3D0A12),
        surfaceDim = Color(0xFF2A0007),
        surfaceBright = Color(0xFF65222D),
        surfaceContainerLowest = Color(0xFF1F0005),
        surfaceContainerLow = Color(0xFF33050D),
        surfaceContainer = Color(0xFF3D0A12),
        surfaceContainerHigh = Color(0xFF4A101A),
        surfaceContainerHighest = Color(0xFF571822),
        outline = Color(0xFFB9858A),
        outlineVariant = Color(0xFF5E2A31),
        error = Color(0xFFFFD9D4),
        onError = Color(0xFF5F0A06),
        errorContainer = Color(0xFF5F0A06),
        onErrorContainer = Color(0xFFFFE9E6),
        scrim = Color.Black,
    )

val BleuScheme: ColorScheme =
    lightColorScheme(
        primary = Color(0xFF1F3DFF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFC7C3F4),
        onPrimaryContainer = Color(0xFF15154A),
        inversePrimary = Color(0xFFBAC3FF),
        secondary = Color(0xFF3F3F70),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFDFDAF8),
        onSecondaryContainer = Color(0xFF15154A),
        tertiary = Color(0xFF3F3F70),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFDFDAF8),
        onTertiaryContainer = Color(0xFF15154A),
        background = Color(0xFF1F3DFF),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFFEDEAFB),
        onSurface = Color(0xFF15154A),
        surfaceVariant = Color(0xFFDFDAF8),
        onSurfaceVariant = Color(0xFF3F3F70),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFF15154A),
        inverseOnSurface = Color(0xFFEDEAFB),
        surfaceDim = Color(0xFFE2E0EF),
        surfaceBright = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFF5F3FD),
        surfaceContainerHigh = Color(0xFFE7E3FA),
        surfaceContainerHighest = Color(0xFFD9D4F6),
        outline = Color(0xFF6F6F9C),
        outlineVariant = Color(0xFFCBC8E6),
        error = Color(0xFF8C1D18),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD4),
        onErrorContainer = Color(0xFF410002),
        scrim = Color.Black,
    )

val BleuChromeScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFD3D9FF),
        onPrimary = Color(0xFF1128B5),
        primaryContainer = Color(0xFF0D1F94),
        onPrimaryContainer = Color(0xFFFFFFFF),
        inversePrimary = Color(0xFF1F3DFF),
        secondary = Color(0xFFE6E9FF),
        onSecondary = Color(0xFF0A1670),
        secondaryContainer = Color(0xFF1229B8),
        onSecondaryContainer = Color(0xFFFFFFFF),
        tertiary = Color(0xFFE6E9FF),
        onTertiary = Color(0xFF0A1670),
        tertiaryContainer = Color(0xFF1229B8),
        onTertiaryContainer = Color(0xFFFFFFFF),
        background = Color(0xFF1F3DFF),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF1A34DD),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF1229B8),
        onSurfaceVariant = Color(0xFFE6E9FF),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFFFFFFFF),
        inverseOnSurface = Color(0xFF1A34DD),
        surfaceDim = Color(0xFF1830CC),
        surfaceBright = Color(0xFF3A55FF),
        surfaceContainerLowest = Color(0xFF142CC2),
        surfaceContainerLow = Color(0xFF1C37E8),
        surfaceContainer = Color(0xFF1A34DD),
        surfaceContainerHigh = Color(0xFF162FCB),
        surfaceContainerHighest = Color(0xFF1229B8),
        outline = Color(0xFFC6CDFF),
        outlineVariant = Color(0xFF6F81F5),
        error = Color(0xFFFFD9D4),
        onError = Color(0xFF5F0A06),
        errorContainer = Color(0xFF5F0A06),
        onErrorContainer = Color(0xFFFFE9E6),
        scrim = Color.Black,
    )

val BleuImmersiveScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFBAC3FF),
        onPrimary = Color(0xFF0A1046),
        primaryContainer = Color(0xFF2A3699),
        onPrimaryContainer = Color(0xFFF5F5FF),
        inversePrimary = Color(0xFF1F3DFF),
        secondary = Color(0xFFC9CCF2),
        onSecondary = Color(0xFF0A1046),
        secondaryContainer = Color(0xFF232C7C),
        onSecondaryContainer = Color(0xFFF5F5FF),
        tertiary = Color(0xFFC9CCF2),
        onTertiary = Color(0xFF0A1046),
        tertiaryContainer = Color(0xFF232C7C),
        onTertiaryContainer = Color(0xFFF5F5FF),
        background = Color(0xFF0A1046),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF141B5C),
        onSurface = Color(0xFFF5F5FF),
        surfaceVariant = Color(0xFF232C7C),
        onSurfaceVariant = Color(0xFFC9CCF2),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFFF5F5FF),
        inverseOnSurface = Color(0xFF141B5C),
        surfaceDim = Color(0xFF0A1046),
        surfaceBright = Color(0xFF303A8F),
        surfaceContainerLowest = Color(0xFF070B33),
        surfaceContainerLow = Color(0xFF0F1550),
        surfaceContainer = Color(0xFF141B5C),
        surfaceContainerHigh = Color(0xFF1B236C),
        surfaceContainerHighest = Color(0xFF232C7C),
        outline = Color(0xFF8F96D0),
        outlineVariant = Color(0xFF2E3678),
        error = Color(0xFFFFD9D4),
        onError = Color(0xFF5F0A06),
        errorContainer = Color(0xFF5F0A06),
        onErrorContainer = Color(0xFFFFE9E6),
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
            displayName = "Rouge",
            description = "Bright red frame with white and rose cards",
            colorScheme = RougeScheme,
            previewColors =
                ThemePreviewColors(
                    background = Color(0xFFBE0020),
                    surface = Color(0xFFFFFFFF),
                    highlight = Color(0xFFF8D6CF),
                    text = Color(0xFF3A0A10),
                ),
            zones = TuneFlowThemeZones(chrome = RougeChromeScheme, immersive = RougeImmersiveScheme),
        )

    val Bleu =
        TuneFlowThemeDefinition(
            id = TuneFlowThemeId.Bleu,
            displayName = "Bleu",
            description = "Bright blue frame with white and lavender cards",
            colorScheme = BleuScheme,
            previewColors =
                ThemePreviewColors(
                    background = Color(0xFF1F3DFF),
                    surface = Color(0xFFFFFFFF),
                    highlight = Color(0xFFDFDAF8),
                    text = Color(0xFF15154A),
                ),
            zones = TuneFlowThemeZones(chrome = BleuChromeScheme, immersive = BleuImmersiveScheme),
        )

    val all: List<TuneFlowThemeDefinition> = listOf(Default, PlainDark, BananaBob, Matrix, Rouge, Bleu)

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
