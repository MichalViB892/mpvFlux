package app.marlboroadvance.mpvex.ui.theme

import androidx.compose.ui.graphics.Color

// Shared colors that do not vary by theme. Per-theme colors live in AppTheme and ThemeRoles.

/** Player glyphs drawn directly on video. */
val controlColor = Color(0xFFFFFFFF)

// Error roles, shared by every theme except Monochrome.
internal val errorLight = Color(0xFFBA1A1A)
internal val onErrorLight = Color(0xFFFFFFFF)
internal val errorContainerLight = Color(0xFFFFDAD6)
internal val onErrorContainerLight = Color(0xFF93000A)
internal val errorDark = Color(0xFFFFB4AB)
internal val onErrorDark = Color(0xFF690005)
internal val errorContainerDark = Color(0xFF93000A)
internal val onErrorContainerDark = Color(0xFFFFDAD6)

// Neutral bases that a static theme's AMOLED surfaces are tinted over.
internal val amoledSurfaceVariantBase = Color(0xFF1A1A1A)
internal val amoledContainerLowBase = Color(0xFF050505)
internal val amoledContainerBase = Color(0xFF0A0A0A)
internal val amoledContainerHighBase = Color(0xFF151515)
internal val amoledContainerHighestBase = Color(0xFF1F1F1F)
internal val amoledSurfaceBrightBase = Color(0xFF2A2A2A)

// Pure black surfaces applied over the wallpaper (Dynamic) scheme in AMOLED mode.
internal val backgroundPureBlack = Color(0xFF000000)
internal val surfacePureBlack = Color(0xFF000000)
internal val surfaceDimPureBlack = Color(0xFF000000)
internal val surfaceBrightPureBlack = Color(0xFF1A1A1A)
internal val surfaceContainerLowestPureBlack = Color(0xFF000000)
internal val surfaceContainerLowPureBlack = Color(0xFF0A0A0A)
internal val surfaceContainerPureBlack = Color(0xFF121212)
internal val surfaceContainerHighPureBlack = Color(0xFF1A1A1A)
internal val surfaceContainerHighestPureBlack = Color(0xFF222222)
