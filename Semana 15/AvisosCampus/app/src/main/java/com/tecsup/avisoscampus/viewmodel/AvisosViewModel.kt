package com.tecsup.avisoscampus.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.avisoscampus.data.AvisosRepository
import com.tecsup.avisoscampus.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
class AvisosViewModel(private val repo: AvisosRepository) : ViewModel() {
    val avisos = repo.avisos
    private val _eventos = MutableSharedFlow<Aviso>()
    val eventos = _eventos.asSharedFlow()
    private val _permiso = MutableStateFlow<PermisoUi>(PermisoUi.SinPedir)
    val permiso = _permiso.asStateFlow()
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()
    fun permisoRespondido(concedido: Boolean) {
        _permiso.value = if (concedido) PermisoUi.Concedido else PermisoUi.Denegado
        if (concedido) _mensaje.value = null
    }
    private suspend fun registrarYEmitir(titulo: String, texto: String, origen: Origen) {
        val aviso = repo.registrar(titulo, texto, origen)
        _eventos.emit(aviso.copy(urgente = origen == Origen.RECORDATORIO))
    }
    fun avisarAhora() { viewModelScope.launch {
        registrarYEmitir("Tarea lista", "Tu entrega fue registrada. Revisa los archivos enviados y confirma que incluyan las evidencias del laboratorio. Puedes volver a AvisosCampus tocando esta notificación.", Origen.BOTON)
    } }
    private var trabajo: Job? = null
    private val _faltan = MutableStateFlow<Int?>(null)
    val faltan = _faltan.asStateFlow()
    fun recordarEn(segundos: Int = 10) {
        require(segundos > 0)
        if (trabajo?.isActive == true) return
        trabajo = viewModelScope.launch {
            try {
                for (segundo in segundos downTo 1) {
                    _faltan.value = segundo
                    delay(1000)
                }
                registrarYEmitir("Recordatorio", "Revisa tu laboratorio pendiente", Origen.RECORDATORIO)
            } finally { _faltan.value = null }
        }
    }
    fun cancelarRecordatorio() { trabajo?.cancel() }
    private val _escuchandoAvion = MutableStateFlow(false)
    val escuchandoAvion = _escuchandoAvion.asStateFlow()
    fun cambiarEscucha(valor: Boolean) { _escuchandoAvion.value = valor }
    fun alCambiarModoAvion(activo: Boolean) {
        if (!_escuchandoAvion.value) return
        viewModelScope.launch {
            registrarYEmitir("Modo aviÃ³n", if (activo) "Activado" else "Desactivado", Origen.MODO_AVION)
        }
    }
    private val _escuchandoCargador = MutableStateFlow(false)
    val escuchandoCargador = _escuchandoCargador.asStateFlow()
    fun cambiarEscuchaCargador(valor: Boolean) { _escuchandoCargador.value = valor }
    fun alCambiarCargador(conectado: Boolean) {
        if (!_escuchandoCargador.value) return
        viewModelScope.launch {
            registrarYEmitir("Cargador", if (conectado) "Conectado" else "Desconectado", Origen.CARGADOR)
        }
    }
    fun noSePudoMostrar() {
        _mensaje.value = "Sin permiso: el aviso se guardÃ³ en el historial, pero no se mostrÃ³"
    }
}
