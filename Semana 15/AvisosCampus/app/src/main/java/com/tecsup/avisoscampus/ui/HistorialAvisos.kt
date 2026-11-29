package com.tecsup.avisoscampus.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecsup.avisoscampus.model.Aviso
@Composable fun HistorialAvisos(avisos: List<Aviso>) {
    Tarjeta("06  ·  Tu actividad") {
        if (avisos.isEmpty()) Text("Aún no hay avisos. Envía el primero con Mostrar aviso.")
        avisos.take(20).forEach { aviso ->
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text("${aviso.origen.texto} · ${aviso.hora}", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
                Text(aviso.titulo, style = MaterialTheme.typography.titleMedium)
                Text(aviso.texto)
            }
            HorizontalDivider()
        }
    }
}
