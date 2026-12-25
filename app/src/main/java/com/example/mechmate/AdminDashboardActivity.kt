package com.example.mechmate

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class AdminDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        val tvStatus = findViewById<TextView>(R.id.tvAdminBookingStatus)
        val btnInProgress = findViewById<Button>(R.id.btnMarkInProgress)
        val btnCompleted = findViewById<Button>(R.id.btnMarkCompleted)
        val btnBack = findViewById<Button>(R.id.btnBackToBookings)

        btnInProgress.setOnClickListener {
            tvStatus.text = "Current Status: In Progress"
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_in_progress))
            Toast.makeText(this, "Status updated to In Progress", Toast.LENGTH_SHORT).show()
            // TODO (when compiling): Update "status" in Firebase Firestore
        }

        btnCompleted.setOnClickListener {
            tvStatus.text = "Current Status: Ready for Pickup"
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_completed))
            Toast.makeText(this, "Customer notified: Ready for Pickup!", Toast.LENGTH_LONG).show()
            // TODO (when compiling): Update "status" in Firestore & trigger FCM Push Notification
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}