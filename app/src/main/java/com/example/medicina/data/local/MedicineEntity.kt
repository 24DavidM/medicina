package com.example.medicina.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
/**
 * Representa un medicamento en la base de datos.
 *
 * La anotación @Entity le dice a Room que esta clase es una tabla.
 * Cada propiedad será una columna.
 */
@Entity(tableName = "medicamentos")
data class MedicineEntity(

    // La clave primaria identifica cada registro de forma única.
    // autoGenerate = true hace que Room asigne el ID automáticamente.
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Nombre del medicamento.
    val nombre: String,

    // Dosis del medicamento (ej: "500mg", "1 comprimido").
    val dosis: String,

    // Notas adicionales sobre el medicamento.
    val notas: String = "",

    // Si el medicamento está activo.
    val activo: Boolean = true,

    // Guardamos la fecha de creación como timestamp (milisegundos desde 1970).
    val fechaCreacion: Long = System.currentTimeMillis()
)
