package com.example.medicina.data.local


import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Define las operaciones disponibles para la tabla de medicamentos.
 *
 * Room genera la implementación automáticamente basándose
 * en las anotaciones y los tipos de retorno.
 */
@Dao
interface MedicineDao {

    /**
     * Obtiene todos los medicamentos ordenados por ID.
     *
     * Retorna Flow para que la UI se actualice automáticamente
     * cuando haya cambios en la base de datos.
     */
    @Query("SELECT * FROM medicamentos ORDER BY id DESC")
    fun obtenerTodos(): Flow<List<MedicineEntity>>

    /**
     * Obtiene un medicamento específico por su ID.
     */
    @Query("SELECT * FROM medicamentos WHERE id = :id")
    fun obtenerPorId(id: Int): Flow<MedicineEntity?>

    /**
     * Obtiene todos los medicamentos activos.
     */
    @Query("SELECT * FROM medicamentos WHERE activo = 1 ORDER BY id DESC")
    fun obtenerActivos(): Flow<List<MedicineEntity>>

    /**
     * Inserta un nuevo medicamento.
     * suspend indica que es una operación asíncrona (no bloquea el hilo principal).
     */
    @Insert
    suspend fun insertar(medicina: MedicineEntity)

    /**
     * Inserta un medicamento y retorna su ID.
     */
    @Insert
    suspend fun insertarYObtenerID(medicina: MedicineEntity): Long

    /**
     * Actualiza un medicamento existente.
     * Room usa el ID para saber cuál actualizar.
     */
    @Update
    suspend fun actualizar(medicina: MedicineEntity)

    /**
     * Elimina un medicamento.
     */
    @Delete
    suspend fun eliminar(medicina: MedicineEntity)

    // ============ OPERACIONES CON HORARIOS ============

    /**
     * Obtiene todos los horarios de un medicamento.
     */
    @Query("SELECT * FROM medicamento_horarios WHERE medicineId = :medicineId ORDER BY hora, minuto")
    fun obtenerHorarios(medicineId: Int): Flow<List<MedicineSchedule>>

    /**
     * Inserta un nuevo horario.
     */
    @Insert
    suspend fun insertarHorario(horario: MedicineSchedule)

    /**
     * Inserta un horario y retorna su ID.
     */
    @Insert
    suspend fun insertarHorarioYObtenerID(horario: MedicineSchedule): Long

    /**
     * Elimina un horario específico.
     */
    @Delete
    suspend fun eliminarHorario(horario: MedicineSchedule)

    /**
     * Elimina todos los horarios de un medicamento.
     */
    @Query("DELETE FROM medicamento_horarios WHERE medicineId = :medicineId")
    suspend fun eliminarHorariosPorMedicina(medicineId: Int)

    /**
     * Obtiene un horario específico.
     */
    @Query("SELECT * FROM medicamento_horarios WHERE id = :horarioId")
    fun obtenerHorario(horarioId: Int): Flow<MedicineSchedule?>
}
