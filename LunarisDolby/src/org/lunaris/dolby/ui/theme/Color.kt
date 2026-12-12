/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val Blue40 = Color(0xFF0381FE)
private val Blue80 = Color(0xFF3E91FF)
private val Blue90 = Color(0xFFD9EAFF)
private val Blue10 = Color(0xFF00305E)
private val Blue20 = Color(0xFF00264D)
private val Blue30 = Color(0xFF123F73)
private val Blue95 = Color(0xFFD6E7FF)
private val BlueInverseLight = Color(0xFF7DB8FF)

private val Steel40 = Color(0xFF5F6B7A)
private val Steel80 = Color(0xFFAEB8C6)
private val Steel90 = Color(0xFFE4E9F0)
private val Steel10 = Color(0xFF1B2430)
private val Steel20 = Color(0xFF1F2933)
private val Steel30 = Color(0xFF33383F)
private val Steel95 = Color(0xFFDDE3EA)

private val Teal40 = Color(0xFF00897F)
private val Teal80 = Color(0xFF4FD1C5)
private val Teal90 = Color(0xFFD5F3F0)
private val Teal10 = Color(0xFF00201D)
private val Teal20 = Color(0xFF00332F)
private val Teal30 = Color(0xFF124B46)
private val Teal95 = Color(0xFFC9F5F0)

private val Red40 = Color(0xFFE5484D)
private val Red80 = Color(0xFFFF6B6B)
private val Red90 = Color(0xFFFFE3E1)
private val Red10 = Color(0xFF4A0004)
private val Red20 = Color(0xFF4A0004)
private val Red30 = Color(0xFF5A1517)
private val Red95 = Color(0xFFFFDAD8)

private val White = Color(0xFFFFFFFF)
private val Black = Color(0xFF000000)

private val LightBackground = Color(0xFFF6F6F6)
private val LightOnSurface = Color(0xFF121212)
private val LightSurfaceVariant = Color(0xFFE8E8EA)
private val LightOnSurfaceVariant = Color(0xFF6B6B70)
private val LightOutline = Color(0xFF9A9AA0)
private val LightOutlineVariant = Color(0xFFDADADF)
private val LightContainerHigh = Color(0xFFEEF0F3)
private val LightContainerHighest = Color(0xFFE5E8EC)
private val LightSurfaceDim = Color(0xFFE0E0E2)
private val LightInverseSurface = Color(0xFF2A2A2E)
private val LightInverseOnSurface = Color(0xFFF2F2F5)

private val DarkBackground = Color(0xFF0B0B0B)
private val DarkOnSurface = Color(0xFFF2F2F2)
private val DarkSurfaceVariant = Color(0xFF2C2C2E)
private val DarkOnSurfaceVariant = Color(0xFFA8A8AE)
private val DarkOutline = Color(0xFF7C7C82)
private val DarkOutlineVariant = Color(0xFF3A3A3D)
private val DarkContainerLow = Color(0xFF1E1E1F)
private val DarkContainerHigh = Color(0xFF2A2A2C)
private val DarkContainerHighest = Color(0xFF353538)
private val DarkSurfaceBright = Color(0xFF3A3A3D)

internal val DolbyLightColorScheme = lightColorScheme(
    primary = Blue40,
    onPrimary = White,
    primaryContainer = Blue90,
    onPrimaryContainer = Blue10,
    inversePrimary = BlueInverseLight,

    secondary = Steel40,
    onSecondary = White,
    secondaryContainer = Steel90,
    onSecondaryContainer = Steel10,

    tertiary = Teal40,
    onTertiary = White,
    tertiaryContainer = Teal90,
    onTertiaryContainer = Teal10,

    error = Red40,
    onError = White,
    errorContainer = Red90,
    onErrorContainer = Red10,

    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightBackground,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceTint = Blue40,
    surfaceBright = White,
    surfaceDim = LightSurfaceDim,
    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = LightBackground,
    surfaceContainerHigh = LightContainerHigh,
    surfaceContainerHighest = LightContainerHighest,

    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    scrim = Black
)

internal val DolbyDarkColorScheme = darkColorScheme(
    primary = Blue80,
    onPrimary = Blue20,
    primaryContainer = Blue30,
    onPrimaryContainer = Blue95,
    inversePrimary = Blue40,

    secondary = Steel80,
    onSecondary = Steel20,
    secondaryContainer = Steel30,
    onSecondaryContainer = Steel95,

    tertiary = Teal80,
    onTertiary = Teal20,
    tertiaryContainer = Teal30,
    onTertiaryContainer = Teal95,

    error = Red80,
    onError = Red20,
    errorContainer = Red30,
    onErrorContainer = Red95,

    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkBackground,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = Blue80,
    surfaceBright = DarkSurfaceBright,
    surfaceDim = DarkBackground,
    surfaceContainerLowest = Black,
    surfaceContainerLow = DarkContainerLow,
    surfaceContainer = DarkBackground,
    surfaceContainerHigh = DarkContainerHigh,
    surfaceContainerHighest = DarkContainerHighest,

    inverseSurface = DarkOnSurface,
    inverseOnSurface = LightInverseSurface,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    scrim = Black
)
