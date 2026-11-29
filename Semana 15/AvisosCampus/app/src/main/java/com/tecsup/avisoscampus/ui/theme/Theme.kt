package com.tecsup.avisoscampus.ui.theme
import androidx.compose.material3.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
private val Colores = darkColorScheme(
    primary = Color(0xFF72E2D1), onPrimary = Color(0xFF00382F),
    secondary = Color(0xFFAFC6FF), background = Color(0xFF0C1626),
    surface = Color(0xFF18263B), onSurface = Color(0xFFF1F5FF),
    onSurfaceVariant = Color(0xFFB8C7DD), outline = Color(0xFF3C526A))
private val Letras = Typography(
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 30.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp))
@Composable fun AvisosTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, typography = Letras,
        shapes = Shapes(medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(24.dp)), content = content)
}
