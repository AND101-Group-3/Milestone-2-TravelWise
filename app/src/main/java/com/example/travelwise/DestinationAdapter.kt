
package com.example.travelwise

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class DestinationAdapter(
    private val destinations: List<Destination>,
    private val onDestinationClick: (Destination) -> Unit
) : RecyclerView.Adapter<DestinationAdapter.DestinationViewHolder>() {

    class DestinationViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val image: ImageView =
            itemView.findViewById(R.id.destinationCardImage)

        val name: TextView =
            itemView.findViewById(R.id.destinationCardName)

        val button: Button =
            itemView.findViewById(R.id.destinationCardButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DestinationViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_destination, parent, false)

        return DestinationViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: DestinationViewHolder,
        position: Int
    ) {
        val destination = destinations[position]

        holder.name.text =
            "${destination.name}, ${destination.country}"

        Glide.with(holder.itemView.context)
            .load(destination.imageUrl)
            .centerCrop()
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .into(holder.image)

        holder.button.setOnClickListener {
            onDestinationClick(destination)
        }

        holder.itemView.setOnClickListener {
            onDestinationClick(destination)
        }
    }

    override fun getItemCount(): Int {
        return destinations.size
    }
}
