package com.example.formula1

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.formula1.viewmodel.ResultItem
import com.example.formula1.viewmodel.ResultMarker

/** Adapter za rezultate jedne trke: jedan red po vozacu, od prvog do poslednjeg mesta. */
class ResultsAdapter(
    private val onItemClick: (ResultItem) -> Unit
) : RecyclerView.Adapter<ResultsAdapter.ResultViewHolder>() {

    private var items: List<ResultItem> = emptyList()

    class ResultViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val position: TextView = view.findViewById(R.id.tvResultPosition)
        val photo: ImageView = view.findViewById(R.id.ivResultPhoto)
        val name: TextView = view.findViewById(R.id.tvResultName)
        val subtitle: TextView = view.findViewById(R.id.tvResultSubtitle)
        val detail: TextView = view.findViewById(R.id.tvResultDetail)
        val points: TextView = view.findViewById(R.id.tvResultPoints)
    }

    fun setItems(newItems: List<ResultItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResultViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_result, parent, false)
        return ResultViewHolder(view)
    }

    override fun onBindViewHolder(holder: ResultViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        // Klasifikovani vozaci imaju broj mesta, a ostali oznaku (DNF, DSQ...)
        holder.position.text = when (item.marker) {
            ResultMarker.CLASSIFIED -> positionText(context, item.position)
            ResultMarker.RETIRED -> context.getString(R.string.result_marker_dnf)
            ResultMarker.DISQUALIFIED -> context.getString(R.string.result_marker_dsq)
            ResultMarker.NOT_STARTED -> context.getString(R.string.result_marker_dns)
            ResultMarker.OTHER -> context.getString(R.string.result_marker_other)
        }
        val colorRes = if (item.marker == ResultMarker.CLASSIFIED) positionColorRes(item.position) else R.color.muted
        holder.position.setTextColor(ContextCompat.getColor(context, colorRes))

        holder.photo.showDriverPhoto(item.driverId)
        holder.name.text = item.driverName
        holder.subtitle.text =
            if (item.grid > 0) context.getString(R.string.result_subtitle_format, item.teamName, item.grid)
            else item.teamName
        holder.detail.text = item.detail
        // Bodovi se pisu samo kad ih je vozac osvojio
        holder.points.text = if (item.points == "0" || item.points == "0.0") "" else pointsText(context, item.points)

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size
}
