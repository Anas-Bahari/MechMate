package com.example.mechmate

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class MainActivity : AppCompatActivity() {

    private lateinit var tvBookingStatus: TextView

    private val qrScannerLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents == null) {
            Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show()
        } else {
            val scannedData = result.contents
            tvBookingStatus.text = "Status: Checked In ($scannedData)"
            tvBookingStatus.setTextColor(ContextCompat.getColor(this, R.color.status_in_progress))
            Toast.makeText(this, "Check-in successful!", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvBookingStatus = findViewById(R.id.tvBookingStatus)
        val btnScanQr = findViewById<Button>(R.id.btnScanQr)

        btnScanQr.setOnClickListener {
            val options = ScanOptions()
            options.setPrompt("Scan the Workshop QR Code to Check-In")
            options.setBeepEnabled(true)
            options.setOrientationLocked(true)
            qrScannerLauncher.launch(options)
        }

        val btnOpenAdmin = findViewById<Button>(R.id.btnOpenAdmin)
        btnOpenAdmin.setOnClickListener {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            startActivity(intent)
        }
    }
}