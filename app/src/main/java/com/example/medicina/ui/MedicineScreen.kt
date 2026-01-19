package com.example.medicina.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.medicina.data.local.MedicineEntity
import com.example.medicina.data.local.MedicineSchedule

/**
 * Pantalla principal de la aplicación de gestión de medicamentos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineScreen(
    viewModel: MedicineViewModel
) {
    // Estados del formulario
    val nombre by viewModel.nombre.collectAsState()
    val dosis by viewModel.dosis.collectAsState()
    val notas by viewModel.notas.collectAsState()
    val activo by viewModel.activo.collectAsState()
    
    // Estados de horarios
    val horariosPendientes by viewModel.horariosPendientes.collectAsState()
    val horariosEdicion by viewModel.horariosEdicion.collectAsState()
    
    val medicamentos by viewModel.medicamentos.collectAsState(initial = emptyList())
    val medicinaEnEdicion by viewModel.medicinaEnEdicion.collectAsState()
    
    // Estado para mostrar el time picker
    var mostrarTimePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (medicinaEnEdicion != null) "Editar Medicamento" else "Mis Medicamentos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Formulario para agregar o editar medicamento
            FormularioMedicamento(
                nombre = nombre,
                dosis = dosis,
                notas = notas,
                activo = activo,
                onNombreChange = { viewModel.actualizarNombre(it) },
                onDosisChange = { viewModel.actualizarDosis(it) },
                onNotasChange = { viewModel.actualizarNotas(it) },
                onActivoChange = { viewModel.cambiarActivo(it) },
                onGuardar = { viewModel.guardarMedicamento() },
                enEdicion = medicinaEnEdicion != null,
                onCancelarEdicion = { viewModel.cancelarEdicion() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Selector de horarios con TimePicker
            SelectorHorariosConReloj(
                onAgregar = { mostrarTimePicker = true },
                horariosPendientes = horariosPendientes,
                horariosExistentes = horariosEdicion,
                onRemoverPendiente = { viewModel.removerHorarioTemporal(it) },
                onRemoverExistente = { viewModel.eliminarHorario(it) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de medicamentos
            Text(
                text = "Medicamentos registrados",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (medicamentos.isEmpty()) {
                Text(
                    text = "No hay medicamentos registrados",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                medicamentos.forEach { medicina ->
                    MedicineItemDisplay(
                        medicina = medicina,
                        onEditar = { viewModel.iniciarEdicion(medicina) },
                        onEliminar = { viewModel.eliminarMedicamento(medicina) }
                    )
                }
            }
        }
    }

    // Diálogo con TimePicker
    if (mostrarTimePicker) {
        TimePickerDialog(
            onConfirm = { hora, minuto ->
                viewModel.agregarHorarioConValores(hora, minuto)
                mostrarTimePicker = false
            },
            onDismiss = { mostrarTimePicker = false }
        )
    }
}

/**
 * Diálogo con TimePicker.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = 8,
        initialMinute = 0,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Selecciona la hora") },
        text = {
            TimePicker(state = timePickerState)
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(timePickerState.hour, timePickerState.minute) }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

/**
 * Formulario para ingresar un nuevo medicamento o editar uno existente.
 */
@Composable
fun FormularioMedicamento(
    nombre: String,
    dosis: String,
    notas: String,
    activo: Boolean,
    onNombreChange: (String) -> Unit,
    onDosisChange: (String) -> Unit,
    onNotasChange: (String) -> Unit,
    onActivoChange: (Boolean) -> Unit,
    onGuardar: () -> Unit,
    enEdicion: Boolean = false,
    onCancelarEdicion: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (enEdicion) "Editar Medicamento" else "Nuevo Medicamento",
                style = MaterialTheme.typography.titleMedium
            )

            // Campo de nombre
            OutlinedTextField(
                value = nombre,
                onValueChange = onNombreChange,
                label = { Text("Nombre del medicamento") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Campo de dosis
            OutlinedTextField(
                value = dosis,
                onValueChange = onDosisChange,
                label = { Text("Dosis (ej: 500mg, 1 comprimido)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Campo de notas
            OutlinedTextField(
                value = notas,
                onValueChange = onNotasChange,
                label = { Text("Notas (opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            // Switch para activar/desactivar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Medicamento activo",
                    style = MaterialTheme.typography.bodyMedium
                )
                Switch(
                    checked = activo,
                    onCheckedChange = onActivoChange
                )
            }

            // Botones de acción
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onGuardar,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(if (enEdicion) "Actualizar" else "Guardar")
                }
                
                if (enEdicion) {
                    Button(
                        onClick = onCancelarEdicion,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancelar")
                    }
                }
            }
        }
    }
}

/**
 * Selector para agregar horarios al medicamento usando TimePicker.
 */
@Composable
fun SelectorHorariosConReloj(
    onAgregar: () -> Unit,
    horariosPendientes: List<MedicineSchedule>,
    horariosExistentes: List<MedicineSchedule>,
    onRemoverPendiente: (Int) -> Unit,
    onRemoverExistente: (MedicineSchedule) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Horarios de toma",
                    style = MaterialTheme.typography.titleMedium
                )
                Button(onClick = onAgregar) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar horario")
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text("Agregar")
                }
            }

            // Mostrar horarios agregados
            val todosHorarios = horariosPendientes + horariosExistentes
            
            if (todosHorarios.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    todosHorarios.forEachIndexed { indice, horario ->
                        HorarioItem(
                            horario = horario,
                            esNuevo = indice < horariosPendientes.size,
                            onEliminar = {
                                if (indice < horariosPendientes.size) {
                                    onRemoverPendiente(indice)
                                } else {
                                    onRemoverExistente(horario)
                                }
                            }
                        )
                    }
                }
            } else {
                Text(
                    text = "Agrega al menos un horario",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

/**
 * Item individual de horario.
 */
@Composable
fun HorarioItem(
    horario: MedicineSchedule,
    esNuevo: Boolean,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (esNuevo) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = String.format("%02d:%02d", horario.hora, horario.minuto),
                style = MaterialTheme.typography.bodyLarge
            )
            
            IconButton(onClick = onEliminar) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Eliminar horario",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

/**
 * Muestra un medicamento individual en la lista.
 * Permite editar o eliminar el medicamento.
 */
@Composable
fun MedicineItemDisplay(
    medicina: MedicineEntity,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = medicina.nombre,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = medicina.dosis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (medicina.notas.isNotEmpty()) {
                    Text(
                        text = medicina.notas,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = if (medicina.activo) "✓" else "✗",
                style = MaterialTheme.typography.titleMedium,
                color = if (medicina.activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )

            IconButton(onClick = onEditar) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onEliminar) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
