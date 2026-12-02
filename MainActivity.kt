package il.radio.radioil

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.common.util.concurrent.MoreExecutors
import il.radio.radioil.databinding.ActivityMainBinding
import java.util.concurrent.ExecutionException

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var store: StationStore
    private lateinit var adapter: StationAdapter
    private var controller: MediaController? = null
    private var currentStationId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        store = StationStore(this)

        adapter = StationAdapter(store.load(), ::playStation, ::showStationMenu) { holder ->
            touchHelper.startDrag(holder)
        }
        binding.stationList.layoutManager = LinearLayoutManager(this)
        binding.stationList.adapter = adapter

        touchHelper.attachToRecyclerView(binding.stationList)
        binding.addStation.setOnClickListener { showEditDialog(null) }
        connectController()
    }

    private val touchHelper by lazy {
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                adapter.move(vh.bindingAdapterPosition, target.bindingAdapterPosition)
                store.save(adapter.stations)
                return true
            }
            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) = Unit
        })
    }

    private fun connectController() {
        val token = SessionToken(this, android.content.ComponentName(this, RadioPlaybackService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        future.addListener({
            try { controller = future.get() } catch (_: ExecutionException) { }
        }, MoreExecutors.directExecutor())
    }

    private fun playStation(station: Station) {
        val c = controller
        if (c == null) {
            binding.nowPlaying.text = "מתחבר לנגן… נסה שוב בעוד רגע"
            return
        }
        try {
            if (currentStationId == station.id && c.isPlaying) {
                c.pause()
                binding.nowPlaying.text = "מושהה · ${station.name}"
            } else {
                c.setMediaItem(MediaItem.Builder().setUri(station.url)
                    .setMediaId(station.id.toString())
                    .setMediaMetadata(androidx.media3.common.MediaMetadata.Builder()
                        .setTitle(station.name).setArtist("Radio IL").build()).build())
                c.prepare()
                c.play()
                currentStationId = station.id
                binding.nowPlaying.text = "משדר עכשיו · ${station.name}"
            }
        } catch (_: Exception) {
            binding.nowPlaying.text = "לא ניתן להפעיל את התחנה. בדוק את כתובת השידור."
        }
    }

    private fun showStationMenu(station: Station) {
        AlertDialog.Builder(this)
            .setTitle(station.name)
            .setItems(arrayOf("עריכת תחנה", "הסרת תחנה")) { _, which ->
                if (which == 0) showEditDialog(station)
                else AlertDialog.Builder(this).setMessage("להסיר את ${station.name}?")
                    .setNegativeButton("ביטול", null)
                    .setPositiveButton("הסרה") { _, _ ->
                        adapter.stations.removeAll { it.id == station.id }
                        adapter.notifyDataSetChanged()
                        store.save(adapter.stations)
                        if (currentStationId == station.id) {
                            controller?.stop()
                            currentStationId = null
                            binding.nowPlaying.text = "בחר תחנה כדי להתחיל להאזין"
                        }
                    }.show()
            }.show()
    }

    private fun showEditDialog(existing: Station?) {
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 12, 48, 0)
        }
        fun field(hint: String, value: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText {
            return EditText(this).apply {
                this.hint = hint
                setText(value)
                inputType = type
                textDirection = android.view.View.TEXT_DIRECTION_LTR
                layoutDirection = android.view.View.LAYOUT_DIRECTION_LTR
            }.also { fields.addView(it, ViewGroup.LayoutParams(-1, -2)) }
        }
        val name = field("שם התחנה", existing?.name.orEmpty())
        val url = field("כתובת מקור השידור (URL)", existing?.url.orEmpty(), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI)
        val logo = field("טקסט קצר ללוגו", existing?.logo ?: "♪")
        AlertDialog.Builder(this)
            .setTitle(if (existing == null) "הוספת תחנה" else "עריכת תחנה")
            .setView(fields)
            .setNegativeButton("ביטול", null)
            .setPositiveButton("שמירה") { _, _ ->
                val n = name.text.toString().trim()
                val u = url.text.toString().trim()
                if (n.isNotEmpty() && (u.startsWith("https://") || u.startsWith("http://"))) {
                    if (existing == null) {
                        adapter.stations.add(Station(System.currentTimeMillis(), n, u, logo.text.toString().trim(), 0xFF176B87.toInt()))
                    } else {
                        existing.name = n
                        existing.url = u
                        existing.logo = logo.text.toString().trim()
                    }
                    adapter.notifyDataSetChanged()
                    store.save(adapter.stations)
                } else {
                    AlertDialog.Builder(this).setMessage("יש להזין שם וכתובת שידור תקינה (http או https).")
                        .setPositiveButton("אישור", null).show()
                }
            }.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        controller?.release()
        controller = null
    }
}
