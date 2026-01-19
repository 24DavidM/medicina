package com.example.medicina.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.medicina.alarm.ReminderScheduler
import com.example.medicina.data.local.MedicineEntity
import com.example.medicina.data.local.MedicineSchedule
import com.example.medicina.data.repository.MedicineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla principal.
 *
 * Mantiene el estado de la UI y coordina las operaciones con el repositorio.
 * Cada medicamento puede tener múltiples horarios de recordatorio.
 */
class MedicineViewModel(
    private val repository: MedicineRepository,
    private val context: Context
) : ViewModel() {

    // Estado del formulario de nuevo medicamento
    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _dosis = MutableStateFlow("")
    val dosis: StateFlow<String> = _dosis.asStateFlow()

    private val _notas = MutableStateFlow("")
    val notas: StateFlow<String> = _notas.asStateFlow()

    private val _activo = MutableStateFlow(true)
    val activo: StateFlow<Boolean> = _activo.asStateFlow()

    // Horarios pendientes a agregar (lista temporal)
    private val _horariosPendientes = MutableStateFlow<List<MedicineSchedule>>(emptyList())
    val horariosPendientes: StateFlow<List<MedicineSchedule>> = _horariosPendientes.asStateFlow()

    // Hora y minuto temporales para agregar nuevo horario
    private val _horaTemp = MutableStateFlow(8)
    val horaTemp: StateFlow<Int> = _horaTemp.asStateFlow()

    private val _minutoTemp = MutableStateFlow(0)
    val minutoTemp: StateFlow<Int> = _minutoTemp.asStateFlow()

    // Lista de medicamentos (viene directo del repositorio)
    val medicamentos = repository.todosMedicamentos

    val medicamentosActivos = repository.medicamentosActivos

    // Estado para la edición de medicamentos
    private val _medicinaEnEdicion = MutableStateFlow<MedicineEntity?>(null)
    val medicinaEnEdicion: StateFlow<MedicineEntity?> = _medicinaEnEdicion.asStateFlow()

    // Estado para los horarios de la medicina en edición
    private val _horariosEdicion = MutableStateFlow<List<MedicineSchedule>>(emptyList())
    val horariosEdicion: StateFlow<List<MedicineSchedule>> = _horariosEdicion.asStateFlow()

    // Funciones para actualizar el formulario
    fun actualizarNombre(valor: String) {
        _nombre.value = valor
    }

    fun actualizarDosis(valor: String) {
        _dosis.value = valor
    }

    fun actualizarNotas(valor: String) {
        _notas.value = valor
    }

    fun cambiarActivo(valor: Boolean) {
        _activo.value = valor
    }

    fun actualizarHoraTemp(valor: Int) {
        if (valor in 0..23) {
            _horaTemp.value = valor
        }
    }

    fun actualizarMinutoTemp(valor: Int) {
        if (valor in 0..59) {
            _minutoTemp.value = valor
        }
    }

    /**
     * Agrega un horario temporalmente con valores específicos.
     */
    fun agregarHorarioConValores(hora: Int, minuto: Int) {
        val nuevoHorario = MedicineSchedule(
            medicineId = 0,
            hora = hora,
            minuto = minuto
        )
        
        val listaActual = _horariosPendientes.value.toMutableList()
        listaActual.add(nuevoHorario)
        _horariosPendientes.value = listaActual
    }

    /**
     * Agrega un horario temporalmente (antes de guardar el medicamento).
     */
    fun agregarHorarioTemporal() {
        val nuevoHorario = MedicineSchedule(
            medicineId = 0, // Se actualizará cuando se guarde el medicamento
            hora = _horaTemp.value,
            minuto = _minutoTemp.value
        )
        
        val listaActual = _horariosPendientes.value.toMutableList()
        listaActual.add(nuevoHorario)
        _horariosPendientes.value = listaActual
        
        // Resetear campos temporales
        _horaTemp.value = 8
        _minutoTemp.value = 0
    }

    /**
     * Remueve un horario temporal.
     */
    fun removerHorarioTemporal(indice: Int) {
        val listaActual = _horariosPendientes.value.toMutableList()
        if (indice in listaActual.indices) {
            listaActual.removeAt(indice)
            _horariosPendientes.value = listaActual
        }
    }

    /**
     * Inicia la edición de un medicamento existente.
     * Carga sus datos en el formulario y carga sus horarios.
     */
    fun iniciarEdicion(medicina: MedicineEntity) {
        _medicinaEnEdicion.value = medicina
        _nombre.value = medicina.nombre
        _dosis.value = medicina.dosis
        _notas.value = medicina.notas
        _activo.value = medicina.activo
        _horariosPendientes.value = emptyList()
        _horaTemp.value = 8
        _minutoTemp.value = 0
        
        // Cargar horarios existentes
        viewModelScope.launch {
            repository.obtenerHorarios(medicina.id).collect { horarios ->
                _horariosEdicion.value = horarios
            }
        }
    }

    /**
     * Cancela la edición y limpia el formulario.
     */
    fun cancelarEdicion() {
        _medicinaEnEdicion.value = null
        _horariosEdicion.value = emptyList()
        limpiarFormulario()
    }

    /**
     * Limpia los campos del formulario.
     */
    private fun limpiarFormulario() {
        _nombre.value = ""
        _dosis.value = ""
        _notas.value = ""
        _activo.value = true
        _horariosPendientes.value = emptyList()
        _horaTemp.value = 8
        _minutoTemp.value = 0
    }

    /**
     * Guarda un nuevo medicamento o actualiza uno existente según el estado.
     * Guarda todos los horarios asociados.
     */
    fun guardarMedicamento() {
        // Validación básica
        if (_nombre.value.isBlank()) return
        if (_dosis.value.isBlank()) return
        if (_horariosPendientes.value.isEmpty() && _horariosEdicion.value.isEmpty()) {
            return // Se necesita al menos un horario
        }

        viewModelScope.launch {
            val medicinaActual = _medicinaEnEdicion.value
            
            if (medicinaActual != null) {
                // Actualizar medicamento existente
                val medicinaActualizada = medicinaActual.copy(
                    nombre = _nombre.value.trim(),
                    dosis = _dosis.value.trim(),
                    notas = _notas.value.trim(),
                    activo = _activo.value
                )
                repository.actualizar(medicinaActualizada)

                // Guardar nuevos horarios pendientes
                for (horario in _horariosPendientes.value) {
                    val horarioConId = horario.copy(medicineId = medicinaActualizada.id)
                    repository.agregarHorario(horarioConId)
                    
                    // Programar alarma si el medicamento está activo
                    if (_activo.value) {
                        ReminderScheduler.programarRecordatorio(
                            context,
                            medicinaActualizada.id,
                            medicinaActualizada.nombre,
                            horarioConId.hora,
                            horarioConId.minuto
                        )
                    }
                }

                // Reprogramar alarmas existentes
                for (horario in _horariosEdicion.value) {
                    if (_activo.value) {
                        ReminderScheduler.programarRecordatorio(
                            context,
                            medicinaActualizada.id,
                            medicinaActualizada.nombre,
                            horario.hora,
                            horario.minuto
                        )
                    } else {
                        ReminderScheduler.cancelarRecordatorio(context, medicinaActualizada.id)
                    }
                }
            } else {
                // Crear nuevo medicamento
                val nuevoMedicamento = MedicineEntity(
                    nombre = _nombre.value.trim(),
                    dosis = _dosis.value.trim(),
                    notas = _notas.value.trim(),
                    activo = _activo.value
                )
                val id = repository.agregarYObtenerID(nuevoMedicamento).toInt()
                
                // Guardar horarios y programar alarmas
                for (horario in _horariosPendientes.value) {
                    val horarioConId = horario.copy(medicineId = id)
                    repository.agregarHorario(horarioConId)
                    
                    if (_activo.value) {
                        ReminderScheduler.programarRecordatorio(
                            context,
                            id,
                            _nombre.value.trim(),
                            horarioConId.hora,
                            horarioConId.minuto
                        )
                    }
                }
            }

            // Limpiar formulario después de guardar
            cancelarEdicion()
        }
    }

    /**
     * Elimina un horario de la base de datos.
     */
    fun eliminarHorario(horario: MedicineSchedule) {
        viewModelScope.launch {
            ReminderScheduler.cancelarRecordatorio(context, horario.medicineId)
            repository.eliminarHorario(horario)
        }
    }

    /**
     * Elimina un medicamento de la base de datos y cancela todas sus alarmas.
     */
    fun eliminarMedicamento(medicina: MedicineEntity) {
        viewModelScope.launch {
            // Cancelar todos los horarios de esta medicina
            repository.eliminarHorariosPorMedicina(medicina.id)
            ReminderScheduler.cancelarRecordatorio(context, medicina.id)
            repository.eliminar(medicina)
        }
    }
}

/**
 * Factory para crear el ViewModel con sus dependencias.
 *
 * Esto es necesario porque ViewModel no puede recibir parámetros
 * en su constructor directamente.
 */
class MedicineViewModelFactory(
    private val repository: MedicineRepository,
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MedicineViewModel::class.java)) {
            return MedicineViewModel(repository, context) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}
