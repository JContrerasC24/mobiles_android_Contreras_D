package com.tecsup.avisoscampus
import com.tecsup.avisoscampus.data.*
import com.tecsup.avisoscampus.viewmodel.*
import com.tecsup.avisoscampus.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import kotlinx.coroutines.flow.collect
import org.junit.*
import org.junit.Assert.*
@OptIn(ExperimentalCoroutinesApi::class)
class AvisosViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun preparar() { Dispatchers.setMain(dispatcher) }
    @After fun limpiar() { Dispatchers.resetMain() }
    @Test fun recordatorioNoSeDuplicaYLlegaAlFinal() = runTest(dispatcher) {
        val vm = AvisosViewModel(AvisosRepositoryMemoria())
        vm.recordarEn(10); vm.recordarEn(10); runCurrent()
        assertEquals(10, vm.faltan.value)
        advanceTimeBy(9000); runCurrent()
        assertEquals(1, vm.faltan.value)
        assertTrue(vm.avisos.value.isEmpty())
        advanceTimeBy(1000); runCurrent()
        assertNull(vm.faltan.value)
        assertEquals(1, vm.avisos.value.size)
        assertEquals(Origen.RECORDATORIO, vm.avisos.value.single().origen)
    }
    @Test fun cancelarNoGeneraAvisoYPermiteReiniciar() = runTest(dispatcher) {
        val vm = AvisosViewModel(AvisosRepositoryMemoria())
        vm.recordarEn(); runCurrent(); advanceTimeBy(4000)
        vm.cancelarRecordatorio(); runCurrent(); advanceTimeBy(10000)
        assertNull(vm.faltan.value); assertTrue(vm.avisos.value.isEmpty())
        vm.recordarEn(1); advanceUntilIdle()
        assertEquals(1, vm.avisos.value.size)
    }
    @Test fun avisosTienenIdDistintoYOrdenReciente() = runTest(dispatcher) {
        val vm = AvisosViewModel(AvisosRepositoryMemoria())
        vm.avisarAhora(); vm.avisarAhora(); runCurrent()
        assertEquals(listOf(2, 1), vm.avisos.value.map { it.id })
    }
    @Test fun modoAvionSoloRegistraMientrasEscucha() = runTest(dispatcher) {
        val vm = AvisosViewModel(AvisosRepositoryMemoria())
        vm.alCambiarModoAvion(true); runCurrent()
        assertTrue(vm.avisos.value.isEmpty())
        vm.cambiarEscucha(true); vm.alCambiarModoAvion(true); runCurrent()
        assertEquals("Activado", vm.avisos.value.single().texto)
        vm.cambiarEscucha(false); vm.alCambiarModoAvion(false); runCurrent()
        assertEquals(1, vm.avisos.value.size)
    }
    @Test fun errorDePermisoNoBorraHistorialYSeLimpiaAlConceder() = runTest(dispatcher) {
        val vm = AvisosViewModel(AvisosRepositoryMemoria())
        vm.permisoRespondido(false); vm.avisarAhora(); runCurrent(); vm.noSePudoMostrar()
        assertEquals(1, vm.avisos.value.size)
        assertNotNull(vm.mensaje.value)
        vm.permisoRespondido(true)
        assertNull(vm.mensaje.value)
        assertEquals(1, vm.avisos.value.size)
    }
    @Test fun soloElRecordatorioSeEmiteComoUrgente() = runTest(dispatcher) {
        val vm = AvisosViewModel(AvisosRepositoryMemoria())
        val recibidos = mutableListOf<Aviso>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.eventos.collect { recibidos.add(it) } }
        vm.avisarAhora(); runCurrent()
        vm.recordarEn(1); advanceTimeBy(1000); runCurrent()
        assertEquals(listOf(false, true), recibidos.map { it.urgente })
    }
    @Test fun cargadorTieneEscuchaIndependiente() = runTest(dispatcher) {
        val vm = AvisosViewModel(AvisosRepositoryMemoria())
        vm.alCambiarCargador(true); runCurrent()
        assertTrue(vm.avisos.value.isEmpty())
        vm.cambiarEscuchaCargador(true)
        vm.alCambiarCargador(true); vm.alCambiarCargador(false); runCurrent()
        assertEquals(listOf("Desconectado", "Conectado"), vm.avisos.value.map { it.texto })
        assertTrue(vm.avisos.value.all { it.origen == Origen.CARGADOR })
        assertFalse(vm.escuchandoAvion.value)
        vm.cambiarEscuchaCargador(false); vm.alCambiarCargador(true); runCurrent()
        assertEquals(2, vm.avisos.value.size)
    }
}
