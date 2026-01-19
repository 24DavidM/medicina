package com.example.medicina

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.medicina.data.local.AppDatabase
import com.example.medicina.data.repository.MedicineRepository
import com.example.medicina.ui.MedicineScreen
import com.example.medicina.ui.MedicineViewModel
import com.example.medicina.ui.MedicineViewModelFactory
import com.example.medicina.ui.theme.MedicinaTheme

class MainActivity : ComponentActivity() {

    // Launcher para pedir permiso de notificaciones
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // Permiso concedido o denegado
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Pedir permiso de notificaciones (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Crear dependencias
        val database = AppDatabase.getInstance(applicationContext)
        val repository = MedicineRepository(database.medicineDao())

        val viewModelFactory = MedicineViewModelFactory(repository, this)

        setContent {
            MedicinaTheme() {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: MedicineViewModel = viewModel(factory = viewModelFactory)

                    MedicineScreen(viewModel = viewModel)
                }
            }
        }
    }
}
