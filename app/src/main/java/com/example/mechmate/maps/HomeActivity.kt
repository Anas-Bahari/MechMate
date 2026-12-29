package com.example.mechmate.maps

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import com.example.mechmate.BuildConfig
import com.example.mechmate.MainActivity
import com.example.mechmate.R
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

/** Home screen: nearby workshops as map pins and as a list, with search and a service filter. */
class HomeActivity : AppCompatActivity() {

    private lateinit var search: EditText
    private lateinit var locationNote: TextView
    private lateinit var empty: View
    private val adapter = WorkshopAdapter(::openWorkshop)

    private var map: GoogleMap? = null
    private var service: String? = null // null shows every service
    private var location: LatLng = Places.defaultLocation

    private val askLocation =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { locate() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        service = savedInstanceState?.getString(SERVICE)

        search = findViewById(R.id.search)
        locationNote = findViewById(R.id.locationNote)
        empty = findViewById(R.id.empty)
        findViewById<RecyclerView>(R.id.list).adapter = adapter
        search.doAfterTextChanged { refresh() }
        findViewById<MaterialToolbar>(R.id.toolbar).setOnMenuItemClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            true
        }

        showServices()
        showLocationNote(found = false)
        openMap()
        refresh()

        if (Places.hasPermission(this)) locate()
        else if (savedInstanceState == null) askLocation.launch(Places.permissions)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SERVICE, service)
    }

    /** One filter chip for each service, after an "All" chip. */
    private fun showServices() {
        val chips = findViewById<ChipGroup>(R.id.chips)
        val services = WorkshopData.workshops.flatMap { it.services }.distinct().sorted()
        for (choice in listOf(null) + services) {
            val chip = Chip(this, null, com.google.android.material.R.attr.chipStyle)
            chip.id = View.generateViewId()
            chip.isSaveEnabled = false // the choice is saved in onSaveInstanceState
            chip.text = choice ?: "All"
            chip.isCheckable = true
            chip.isChecked = choice == service
            chip.setOnClickListener {
                service = choice
                refresh()
            }
            chips.addView(chip)
        }
    }

    private fun openMap() {
        findViewById<View>(R.id.mapHint).isVisible = !BuildConfig.HAS_MAPS_KEY
        if (!BuildConfig.HAS_MAPS_KEY) return
        val fragment = supportFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment
            ?: SupportMapFragment.newInstance().also {
                supportFragmentManager.beginTransaction().replace(R.id.map, it).commit()
            }
        fragment.getMapAsync { ready ->
            map = ready
            ready.uiSettings.isZoomControlsEnabled = true
            ready.setOnInfoWindowClickListener { marker -> openWorkshop(marker.tag as Workshop) }
            ready.moveCamera(CameraUpdateFactory.newLatLngZoom(location, ZOOM))
            showMyLocation()
            refresh()
        }
    }

    /** Gets the phone's position, then sorts the list and moves the map to match. */
    private fun locate() = Places.currentLocation(this) { found ->
        if (found != null) location = found
        showLocationNote(found != null)
        showMyLocation()
        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(location, ZOOM))
        refresh()
    }

    private fun showLocationNote(found: Boolean) {
        locationNote.text = if (found) "Nearest to you first"
        else "Distances are from ${Places.DEFAULT_LOCATION_NAME}. Tap here to use your location."
        locationNote.setOnClickListener { askLocation.launch(Places.permissions) }
        locationNote.isClickable = !found
    }

    /** Shows the blue dot and the "my location" button. */
    @SuppressLint("MissingPermission") // hasPermission is checked first
    private fun showMyLocation() {
        if (Places.hasPermission(this)) map?.isMyLocationEnabled = true
    }

    /** Applies the search and the service filter to both the list and the pins. */
    private fun refresh() {
        val shown = Places.filter(WorkshopData.workshops, search.text.toString(), service, location)
        adapter.show(shown, location)
        empty.isVisible = shown.isEmpty()

        val map = map ?: return
        map.clear()
        for (workshop in shown) {
            val pin = MarkerOptions()
                .position(LatLng(workshop.latitude, workshop.longitude))
                .title(workshop.name)
                .snippet(workshop.services.joinToString(", "))
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE))
            map.addMarker(pin)?.tag = workshop
        }
    }

    private fun openWorkshop(workshop: Workshop) {
        startActivity(
            Intent(this, WorkshopDetailsActivity::class.java)
                .putExtra(WorkshopDetailsActivity.ID, workshop.id)
                .putExtra(WorkshopDetailsActivity.DISTANCE, Places.distanceKm(location, workshop)),
        )
    }

    private companion object {
        const val SERVICE = "service"
        const val ZOOM = 12f
    }
}
