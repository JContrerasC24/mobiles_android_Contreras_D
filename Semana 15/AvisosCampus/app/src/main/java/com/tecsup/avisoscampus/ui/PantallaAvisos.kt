package com.tecsup.avisoscampus.ui
import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.tecsup.avisoscampus.model.*
import com.tecsup.avisoscampus.viewmodel.AvisosViewModel
import com.tecsup.avisoscampus.notificacion.Notificador
import com.tecsup.avisoscampus.receiver.ModoAvionReceiver
import com.tecsup.avisoscampus.receiver.CargadorReceiver

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun PantallaAvisos(vm: AvisosViewModel) {
    val contexto = LocalContext.current
    val permiso by vm.permiso.collectAsState()
    val avisos by vm.avisos.collectAsState()
    LaunchedEffect(vm) {
        // Se mantiene la colección mientras la Activity está en composición, incluso minimizada.
        vm.eventos.collect { aviso ->
            val mostrado = Notificador.mostrar(contexto, aviso)
            if (!mostrado) vm.noSePudoMostrar()
        }
    }
    val lanzador = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.permisoRespondido(it)
    }
    LaunchedEffect(Unit) {
        if (Notificador.tienePermiso(contexto)) vm.permisoRespondido(true)
    }
    val faltan by vm.faltan.collectAsState()
    val escuchando by vm.escuchandoAvion.collectAsState()
    DisposableEffect(escuchando) {
        if (escuchando) {
            val receptor = ModoAvionReceiver(vm::alCambiarModoAvion)
            ContextCompat.registerReceiver(contexto, receptor,
                IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED)
            onDispose { contexto.unregisterReceiver(receptor) }
        } else { onDispose { } }
    }
    val cargador by vm.escuchandoCargador.collectAsState()
    DisposableEffect(cargador) {
        if (cargador) {
            val receptor = CargadorReceiver(vm::alCambiarCargador)
            val filtro = IntentFilter().apply {
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
            }
            ContextCompat.registerReceiver(contexto, receptor, filtro, ContextCompat.RECEIVER_NOT_EXPORTED)
            onDispose { contexto.unregisterReceiver(receptor) }
        } else { onDispose { } }
    }
    val mensaje by vm.mensaje.collectAsState()
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
            .verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.fillMaxWidth().background(
                Brush.linearGradient(listOf(Color(0xFF164D5B), Color(0xFF23365D))), RoundedCornerShape(24.dp))
                .padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CAMPUS / NOTIFICACIONES", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("Todo a tiempo.", style = MaterialTheme.typography.headlineMedium)
                Text("Tus avisos, recordatorios y conexiones en un solo lugar.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${avisos.size} avisos en esta sesión", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Tarjeta("01  ·  Activa tus notificaciones") {
                val etiqueta = when (permiso) {
                    PermisoUi.SinPedir -> "Sin pedir"
                    PermisoUi.Concedido -> "Permitido"
                    PermisoUi.Denegado -> "Denegado"
                }
                val color = when (permiso) {
                    PermisoUi.SinPedir -> Color(0xFFB8C7DD)
                    PermisoUi.Concedido -> Color(0xFF72E2D1)
                    PermisoUi.Denegado -> Color(0xFFFFB4AB)
                }
                Surface(color = color.copy(alpha = .12f), shape = MaterialTheme.shapes.small) {
                    Text(etiqueta, Modifier.padding(8.dp), color = color)
                }
                Button(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), onClick = {
                    if (Build.VERSION.SDK_INT >= 33) lanzador.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else vm.permisoRespondido(true)
                }) { Text("Permitir notificaciones") }
                mensaje?.let {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium) {
                        Text(it, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                    OutlinedButton(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), onClick = {
                        val ajustes = if (Build.VERSION.SDK_INT >= 26) {
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)
                        } else {
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.parse("package:${contexto.packageName}"))
                        }
                        contexto.startActivity(ajustes)
                    }) { Text("Abrir ajustes") }
                }
            }
            Tarjeta("02  ·  Envía un aviso") {
                Text("Prueba una notificación y toca su tarjeta para volver aquí.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), onClick = vm::avisarAhora) { Text("Mostrar aviso") }
            }
            Tarjeta("03  ·  Programa un recordatorio") {
                Text("Te avisaremos en 10 segundos. Puedes cancelarlo antes de que termine.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), onClick = { vm.recordarEn() }, enabled = faltan == null) { Text("Recordar en 10 s") }
                OutlinedButton(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), onClick = vm::cancelarRecordatorio, enabled = faltan != null) { Text("Cancelar") }
                faltan?.let {
                    Text("Faltan $it s", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    LinearProgressIndicator(progress = { (10 - it).coerceIn(0, 10) / 10f }, modifier = Modifier.fillMaxWidth())
                }
            }
            Tarjeta("04  ·  Modo avión") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Escuchar el modo avión", Modifier.weight(1f))
                    Switch(checked = escuchando, onCheckedChange = vm::cambiarEscucha)
                }
            }
            Tarjeta("05  ·  Conexión de energía") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Escuchar el cargador", Modifier.weight(1f))
                    Switch(checked = cargador, onCheckedChange = vm::cambiarEscuchaCargador)
                }
            }
            HistorialAvisos(avisos)
        }
    }
}
@Composable fun Tarjeta(titulo: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth().animateContentSize(), shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .5f)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}
