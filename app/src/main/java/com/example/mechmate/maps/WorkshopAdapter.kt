package com.example.mechmate.maps

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mechmate.R
import com.google.android.gms.maps.model.LatLng

/** The list of workshops under the map. */
class WorkshopAdapter(private val onClick: (Workshop) -> Unit) :
    RecyclerView.Adapter<WorkshopAdapter.Holder>() {

    private var workshops = emptyList<Workshop>()
    private var location = Places.defaultLocation

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.name)
        val distance: TextView = view.findViewById(R.id.distance)
        val address: TextView = view.findViewById(R.id.address)
        val services: TextView = view.findViewById(R.id.services)
    }

    @SuppressLint("NotifyDataSetChanged") // the list is short, and a new position changes every row
    fun show(workshops: List<Workshop>, location: LatLng) {
        this.workshops = workshops
        this.location = location
        notifyDataSetChanged()
    }

    override fun getItemCount() = workshops.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_workshop, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val workshop = workshops[position]
        holder.name.text = workshop.name
        holder.distance.text = "%.1f km".format(Places.distanceKm(location, workshop))
        holder.address.text = workshop.address
        holder.services.text = workshop.services.joinToString(", ")
        holder.itemView.setOnClickListener { onClick(workshop) }
    }
}
