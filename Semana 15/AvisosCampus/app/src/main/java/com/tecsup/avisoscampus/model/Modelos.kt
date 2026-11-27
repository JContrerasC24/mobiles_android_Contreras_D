package com.tecsup.avisoscampus.model
enum class Origen(val texto: String) { BOTON("BotÃ³n"), RECORDATORIO("Recordatorio"), MODO_AVION("Modo aviÃ³n") }
data class Aviso(val id: Int, val titulo: String, val texto: String, val origen: Origen, val hora: String, val urgente: Boolean = false)
sealed interface PermisoUi {
    data object SinPedir : PermisoUi
    data object Concedido : PermisoUi
    data object Denegado : PermisoUi
}
