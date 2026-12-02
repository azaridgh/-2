package il.radio.radioil

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class StationStore(context: Context) {
    private val prefs = context.getSharedPreferences("radio_il", Context.MODE_PRIVATE)

    fun load(): MutableList<Station> {
        val raw = prefs.getString("stations", null)
        if (raw == null) return defaultStations().toMutableList()
        return try {
            val arr = JSONArray(raw)
            MutableList(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                Station(o.getLong("id"), o.getString("name"), o.getString("url"),
                    o.optString("logo", "♪"), o.optInt("color", 0xFF176B87.toInt()))
            }
        } catch (_: Exception) { defaultStations().toMutableList() }
    }

    fun save(stations: List<Station>) {
        val arr = JSONArray()
        stations.forEach { s ->
            arr.put(JSONObject().put("id", s.id).put("name", s.name).put("url", s.url)
                .put("logo", s.logo).put("color", s.color))
        }
        prefs.edit().putString("stations", arr.toString()).apply()
    }

    private fun defaultStations() = listOf(
        Station(1, "רדיוס 100FM", "https://cdn.cybercdn.live/Radios_100FM/Audio/icecast.audio", "100", 0xFFE09A32.toInt()),
        Station(2, "כאן גימל", "https://27873.live.streamtheworld.com/KAN_GIMMEL.mp3", "ג", 0xFF168A72.toInt()),
        Station(3, "כאן 88", "https://playerservices.streamtheworld.com/api/livestream-redirect/KAN_88.mp3", "88", 0xFF3478C8.toInt())
    )
}
