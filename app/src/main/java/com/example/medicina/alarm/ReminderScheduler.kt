package com.example.medicina.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Clase utilitaria para programar múltiples recordatorios diarios usando AlarmManager.
 * Cada medicamento tiene su propia alarma identificada por su ID.
 * Usa alarmas exactas para garantizar que las notificaciones lleguen a la hora configurada,
 * incluso con optimización de batería activa (Doze mode).
 */
object ReminderScheduler {

    private const val EXTRA_MEDICINE_ID = "medicine_id"
    private const val EXTRA_MEDICINE_NAME = "medicine_name"

    /**
     * Programa un recordatorio diario para un medicamento específico.
     */
    fun programarRecordatorio(context: Context, medicineId: Int, medicineName: String, hora: Int, minuto: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_MEDICINE_ID, medicineId)
            putExtra(EXTRA_MEDICINE_NAME, medicineName)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicineId,  // Usar ID del medicamento como código de solicitud único
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Calcular el tiempo para la próxima alarma
        val calendario = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hora)
            set(Calendar.MINUTE, minuto)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Si ya pasó la hora, programar para mañana
        if (calendario.timeInMillis <= System.currentTimeMillis()) {
            calendario.add(Calendar.DAY_OF_MONTH, 1)
        }

        // Usar setExactAndAllowWhileIdle para que funcione en Doze mode
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendario.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                calendario.timeInMillis,
                pendingIntent
            )
        }
    }

    /**
     * Cancela el recordatorio de un medicamento específico.
     */
    fun cancelarRecordatorio(context: Context, medicineId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicineId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }
}
