package com.example.jemaatgbilebakwangi

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat

import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    private lateinit var dbHelper: DatabaseHelper

    // =========================
    // SCAN RESULT
    // =========================
    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {

            val idJemaat = result.contents.trim()

            val tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val jam = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

            val nama = dbHelper.getNamaJemaat(idJemaat)

            if (nama == null) {
                Toast.makeText(this, "ID tidak terdaftar", Toast.LENGTH_SHORT).show()
            } else {

                val success = dbHelper.insertKehadiran(idJemaat, tanggal, jam)

                if (success) {
                    Toast.makeText(this, "Hadir: $nama", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "$nama sudah absen hari ini", Toast.LENGTH_SHORT).show()
                }
            }

        } else {
            Toast.makeText(this, "Scan dibatalkan", Toast.LENGTH_SHORT).show()
        }
    }

    // =========================
    // PERMISSION CAMERA
    // =========================
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                startScan()
            } else {
                Toast.makeText(this, "Permission kamera ditolak", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dbHelper = DatabaseHelper(this)

        setContent {

            var currentScreen by remember { mutableStateOf("main") }

            when (currentScreen) {

                // =========================
                // MAIN MENU
                // =========================
                "main" -> MainScreen(
                    onScanClick = { checkCameraPermission() },

                    onInputClick = {
                        currentScreen = "input"
                    },

                    onHistoryClick = {
                        startActivity(Intent(this, HistoryActivity::class.java))
                    }
                )

                // =========================
                // INPUT SCREEN
                // =========================
                "input" -> InputScreen(

                    onSaveClick = { id, nama ->
                        if (id.isEmpty() || nama.isEmpty()) {
                            Toast.makeText(this, "Data tidak boleh kosong", Toast.LENGTH_SHORT).show()
                        } else {
                            dbHelper.insertJemaat(id.trim(), nama.trim())
                            Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
                        }
                    },

                    onBackClick = {
                        currentScreen = "main"
                    }
                )
            }
        }
    }

    // =========================
    // CHECK PERMISSION
    // =========================
    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                startScan()
            }

            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    // =========================
    // START SCAN
    // =========================
    private fun startScan() {
        val options = ScanOptions()
        options.setPrompt("Scan QR Jemaat")
        options.setBeepEnabled(true)
        options.setOrientationLocked(true)

        barcodeLauncher.launch(options)
    }
}