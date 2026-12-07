package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.NoteColor

// Brand Teal Palette anchored on #0B7F83
val TealPrimaryLight = Color(0xFF0B7F83)
val TealOnPrimaryLight = Color(0xFFFFFFFF)
val TealPrimaryContainerLight = Color(0xFFC5EFF0)
val TealOnPrimaryContainerLight = Color(0xFF002021)

val TealSecondaryLight = Color(0xFF3E6365)
val TealOnSecondaryLight = Color(0xFFFFFFFF)
val TealSecondaryContainerLight = Color(0xFFC1E8EA)
val TealOnSecondaryContainerLight = Color(0xFF022021)

val TealTertiaryLight = Color(0xFF565E7D)
val TealOnTertiaryLight = Color(0xFFFFFFFF)
val TealTertiaryContainerLight = Color(0xFFDDE1FF)
val TealOnTertiaryContainerLight = Color(0xFF121A36)

val BackgroundLight = Color(0xFFF6FAFA)
val OnBackgroundLight = Color(0xFF161D1D)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF161D1D)
val SurfaceVariantLight = Color(0xFFE3EDED)
val OnSurfaceVariantLight = Color(0xFF3E4949)
val OutlineLight = Color(0xFF6E7979)
val OutlineVariantLight = Color(0xFFD0DCDC)
val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)

// Dark Mode Teal Palette
val TealPrimaryDark = Color(0xFF5CD6DA)
val TealOnPrimaryDark = Color(0xFF003739)
val TealPrimaryContainerDark = Color(0xFF0B7F83)
val TealOnPrimaryContainerDark = Color(0xFFE6FCFC)

val TealSecondaryDark = Color(0xFFA5CCCE)
val TealOnSecondaryDark = Color(0xFF0D3537)
val TealSecondaryContainerDark = Color(0xFF254B4D)
val TealOnSecondaryContainerDark = Color(0xFFC1E8EA)

val TealTertiaryDark = Color(0xFFBEC5EB)
val TealOnTertiaryDark = Color(0xFF28304D)
val TealTertiaryContainerDark = Color(0xFF3E4664)
val TealOnTertiaryContainerDark = Color(0xFFDDE1FF)

val BackgroundDark = Color(0xFF0E1415)
val OnBackgroundDark = Color(0xFFDFE4E4)
val SurfaceDark = Color(0xFF151D1E)
val OnSurfaceDark = Color(0xFFDFE4E4)
val SurfaceVariantDark = Color(0xFF253132)
val OnSurfaceVariantDark = Color(0xFFB8C6C7)
val OutlineDark = Color(0xFF889495)
val OutlineVariantDark = Color(0xFF2E3B3C)
val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)

data class NoteCardColors(
  val container: Color,
  val border: Color,
  val swatch: Color,
  val accent: Color,
)

@Composable
fun noteCardColors(
  noteColor: NoteColor,
  darkTheme: Boolean = isSystemInDarkTheme(),
): NoteCardColors {
  return if (darkTheme) {
    when (noteColor) {
      NoteColor.DEFAULT ->
        NoteCardColors(
          container = Color(0xFF182122),
          border = Color(0xFF2D3A3B),
          swatch = Color(0xFF4F5E60),
          accent = Color(0xFF5CD6DA),
        )
      NoteColor.TEAL ->
        NoteCardColors(
          container = Color(0xFF0F2D2F),
          border = Color(0xFF1D5659),
          swatch = Color(0xFF249FA4),
          accent = Color(0xFF5CD6DA),
        )
      NoteColor.AMBER ->
        NoteCardColors(
          container = Color(0xFF2E2616),
          border = Color(0xFF5A4925),
          swatch = Color(0xFFD4A24C),
          accent = Color(0xFFF0C674),
        )
      NoteColor.SAGE ->
        NoteCardColors(
          container = Color(0xFF192B20),
          border = Color(0xFF2F533C),
          swatch = Color(0xFF65A87C),
          accent = Color(0xFF8CD1A3),
        )
      NoteColor.CORAL ->
        NoteCardColors(
          container = Color(0xFF311E1D),
          border = Color(0xFF623836),
          swatch = Color(0xFFD67872),
          accent = Color(0xFFF29D98),
        )
      NoteColor.INDIGO ->
        NoteCardColors(
          container = Color(0xFF1A2535),
          border = Color(0xFF334968),
          swatch = Color(0xFF6A94CC),
          accent = Color(0xFF93B8EA),
        )
      NoteColor.PLUM ->
        NoteCardColors(
          container = Color(0xFF291E2E),
          border = Color(0xFF523B5D),
          swatch = Color(0xFFA97FBE),
          accent = Color(0xFFCBA6DE),
        )
    }
  } else {
    when (noteColor) {
      NoteColor.DEFAULT ->
        NoteCardColors(
          container = Color(0xFFFFFFFF),
          border = Color(0xFFD5E0E0),
          swatch = Color(0xFFCBD8D9),
          accent = Color(0xFF0B7F83),
        )
      NoteColor.TEAL ->
        NoteCardColors(
          container = Color(0xFFE3F5F5),
          border = Color(0xFFA6DCE0),
          swatch = Color(0xFF0B7F83),
          accent = Color(0xFF086568),
        )
      NoteColor.AMBER ->
        NoteCardColors(
          container = Color(0xFFFDF3DD),
          border = Color(0xFFEBD49E),
          swatch = Color(0xFFD99E30),
          accent = Color(0xFF8F6310),
        )
      NoteColor.SAGE ->
        NoteCardColors(
          container = Color(0xFFE6F4EA),
          border = Color(0xFFB3DABF),
          swatch = Color(0xFF479464),
          accent = Color(0xFF2A6943),
        )
      NoteColor.CORAL ->
        NoteCardColors(
          container = Color(0xFFFCEAE8),
          border = Color(0xFFF0BEBA),
          swatch = Color(0xFFD46A64),
          accent = Color(0xFF9C3B36),
        )
      NoteColor.INDIGO ->
        NoteCardColors(
          container = Color(0xFFE8F0FA),
          border = Color(0xFFBCD0EE),
          swatch = Color(0xFF4E7EC2),
          accent = Color(0xFF2F5894),
        )
      NoteColor.PLUM ->
        NoteCardColors(
          container = Color(0xFFF3EBF8),
          border = Color(0xFFD8C2E6),
          swatch = Color(0xFF8D5FA8),
          accent = Color(0xFF663C7E),
        )
    }
  }
}
