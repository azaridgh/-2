package il.radio.radioil

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class StationAdapter(
    val stations: MutableList<Station>,
    private val onPlay: (Station) -> Unit,
    private val onLongPress: (Station) -> Unit,
    private val onDragStart: (RecyclerView.ViewHolder) -> Unit
) : RecyclerView.Adapter<StationAdapter.Holder>() {

    class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.stationName)
        val source: TextView = v.findViewById(R.id.stationSource)
        val logo: TextView = v.findViewById(R.id.logo)
        val play: ImageButton = v.findViewById(R.id.playButton)
        val drag: TextView = v.findViewById(R.id.dragHandle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_station, parent, false))

    override fun getItemCount() = stations.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val s = stations[position]
        holder.name.text = s.name
        holder.source.text = s.url
        holder.logo.text = s.logo.ifBlank { "♪" }
        val bg = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(s.color)
        }
        holder.logo.background = bg
        holder.play.setOnClickListener { onPlay(s) }
        holder.itemView.setOnLongClickListener { onLongPress(s); true }
        holder.drag.setOnTouchListener { _, event ->
            if (event.actionMasked == MotionEvent.ACTION_DOWN) onDragStart(holder)
            false
        }
    }

    fun move(from: Int, to: Int) {
        if (from == to) return
        val item = stations.removeAt(from)
        stations.add(to, item)
        notifyItemMoved(from, to)
    }
}
