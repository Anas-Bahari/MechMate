package com.example.mechmate.maps

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mechmate.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

/** Shows one workshop, and starts navigation or a call to it. */
class WorkshopDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workshop_details)
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        val workshop = WorkshopData.find(intent.getStringExtra(ID)) ?: return finish()
        findViewById<TextView>(R.id.name).text = workshop.name
        findViewById<TextView>(R.id.distance).text =
            "%.1f km away".format(intent.getFloatExtra(DISTANCE, 0f))
        findViewById<TextView>(R.id.address).text = workshop.address
        findViewById<TextView>(R.id.hours).text = workshop.openingHours
        findViewById<TextView>(R.id.phone).text = workshop.phone

        val services = findViewById<ChipGroup>(R.id.services)
        for (service in workshop.services) {
            services.addView(Chip(this).apply { text = service; isClickable = false })
        }

        findViewById<Button>(R.id.navigate).setOnClickListener { navigate(workshop) }
        findViewById<Button>(R.id.call).setOnClickListener {
            open(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", workshop.phone, null)))
        }
    }

    /** Starts turn-by-turn directions in Google Maps, or in the browser if Maps is not installed. */
    private fun navigate(workshop: Workshop) {
        val target = "${workshop.latitude},${workshop.longitude}"
        val maps = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$target"))
            .setPackage("com.google.android.apps.maps")
        try {
            startActivity(maps)
        } catch (_: ActivityNotFoundException) {
            open(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$target&travelmode=driving"),
                ),
            )
        }
    }

    private fun open(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No app on this phone can open that.", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val ID = "workshopId"
        const val DISTANCE = "distanceKm"
    }
}
