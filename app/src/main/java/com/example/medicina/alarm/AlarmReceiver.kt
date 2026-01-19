package com.example.medicina.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.example.medicina.MainActivity
import com.example.medicina.R

/**
 * BroadcastReceiver que se ejecuta cuando la alarma de un medicamento se dispara.
 * Funciona incluso con la app completamente cerrada.
 * Envía notificación con sonido y vibración.
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Si es un boot completed, reprogramar todos los recordatorios activos
        if (intent.action == BOOT_ACTION) {
            // Aquí se podría reprogramar todos los medicamentos activos
            // Por ahora, la app se encargará de ello al iniciarse
            return
        }

        // Obtener información del medicamento desde el intent
        val medicineId = intent.getIntExtra(EXTRA_MEDICINE_ID, -1)
        val medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME) ?: "Medicamento"

        // Mostrar notificación con sonido y vibración
        mostrarNotificacion(context, medicineId, medicineName)
        
        // Reproducir vibración
        reproducirVibracion(context)

        // Reprogramar para el día siguiente (será reprogramado por la app cuando se inicie)
    }

    private fun mostrarNotificacion(context: Context, medicineId: Int, medicineName: String) {
        val notificationManager = context
            .getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Crear el canal (obligatorio desde Android 8.0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios de Medicamentos",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Recordatorios para tomar medicamentos"
                enableVibration(true)
                vibrationPattern = longArrayOf(100, 500, 100, 500)
            }
            notificationManager.createNotificationChannel(canal)
        }

        // Intent para abrir la app al tocar la notificación
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            medicineId,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notificacion = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("¡Hora de tu medicamento!")
            .setContentText("Debes tomar: $medicineName")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVibrate(longArrayOf(100, 500, 100, 500))
            .build()

        notificationManager.notify(medicineId, notificacion)
    }

    /**
     * Reproduce el patrón de vibración en el dispositivo.
     */
    private fun reproducirVibracion(context: Context) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            if (vibrator.hasVibrator()) {
                val pattern = longArrayOf(0, 500, 200, 500)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val effect = VibrationEffect.createWaveform(pattern, -1)
                    vibrator.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(pattern, -1)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    companion object {
        const val CHANNEL_ID = "medicine_reminder_channel"
        const val BOOT_ACTION = "android.intent.action.BOOT_COMPLETED"
        const val EXTRA_MEDICINE_ID = "medicine_id"
        const val EXTRA_MEDICINE_NAME = "medicine_name"
    }
}
