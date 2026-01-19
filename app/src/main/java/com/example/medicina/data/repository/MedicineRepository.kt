package com.example.medicina.data.repository

import com.example.medicina.data.local.MedicineDao
import com.example.medicina.data.local.MedicineEntity
import com.example.medicina.data.local.MedicineSchedule
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio que centraliza el acceso a los datos de medicamentos.
 *
 * Actualmente solo usa Room, pero podría agregar:
 * - Caché en memoria
 * - Sincronización con API remota
 * - Validaciones de negocio
 */
class MedicineRepository(private val dao: MedicineDao) {

    // Exponemos los datos como Flow para reactividad
    val todosMedicamentos: Flow<List<MedicineEntity>> = dao.obtenerTodos()

    val medicamentosActivos: Flow<List<MedicineEntity>> = dao.obtenerActivos()

    fun obtenerPorId(id: Int): Flow<MedicineEntity?> {
        return dao.obtenerPorId(id)
    }

    suspend fun agregar(medicina: MedicineEntity) {
        dao.insertar(medicina)
    }

    suspend fun agregarYObtenerID(medicina: MedicineEntity): Long {
        return dao.insertarYObtenerID(medicina)
    }

    suspend fun actualizar(medicina: MedicineEntity) {
        dao.actualizar(medicina)
    }

    suspend fun eliminar(medicina: MedicineEntity) {
        dao.eliminar(medicina)
    }

    // ============ OPERACIONES CON HORARIOS ============

    fun obtenerHorarios(medicineId: Int): Flow<List<MedicineSchedule>> {
        return dao.obtenerHorarios(medicineId)
    }

    suspend fun agregarHorario(horario: MedicineSchedule) {
        dao.insertarHorario(horario)
    }

    suspend fun agregarHorarioYObtenerID(horario: MedicineSchedule): Long {
        return dao.insertarHorarioYObtenerID(horario)
    }

    suspend fun eliminarHorario(horario: MedicineSchedule) {
        dao.eliminarHorario(horario)
    }

    suspend fun eliminarHorariosPorMedicina(medicineId: Int) {
        dao.eliminarHorariosPorMedicina(medicineId)
    }

    fun obtenerHorario(horarioId: Int): Flow<MedicineSchedule?> {
        return dao.obtenerHorario(horarioId)
    }
}
