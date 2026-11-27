package com.tecsup.avisoscampus.ui.theme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
private val Colores = lightColorScheme(primary = Color(0xFF174A88), secondary = Color(0xFF277A77),
    background = Color(0xFFF2F5FA), surface = Color.White)
@Composable fun AvisosTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, content = content)
}
