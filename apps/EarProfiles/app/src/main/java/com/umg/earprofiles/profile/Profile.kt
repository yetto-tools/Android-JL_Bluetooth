package com.umg.earprofiles.profile

import com.jieli.bluetooth.bean.device.eq.EqInfo
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * A saved listening profile: volume, noise mode and an equalizer curve.
 * [eqGains] is one value per band and [eqFreqs] holds the band center frequencies.
 */
data class Profile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val volume: Int,
    val noiseMode: Int,
    val eqMode: Int = EqInfo.MODE_CUSTOM,
    val eqGains: List<Int>,
    val eqFreqs: List<Int>
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("volume", volume)
        .put("noiseMode", noiseMode)
        .put("eqMode", eqMode)
        .put("eqGains", JSONArray(eqGains))
        .put("eqFreqs", JSONArray(eqFreqs))

    companion object {
        fun fromJson(obj: JSONObject): Profile = Profile(
            id = obj.optString("id").ifEmpty { UUID.randomUUID().toString() },
            name = obj.getString("name"),
            volume = obj.getInt("volume"),
            noiseMode = obj.getInt("noiseMode"),
            eqMode = obj.optInt("eqMode", EqInfo.MODE_CUSTOM),
            eqGains = obj.getJSONArray("eqGains").toIntList(),
            eqFreqs = obj.getJSONArray("eqFreqs").toIntList()
        )

        /** Format version written into exported files, so future changes can be detected. */
        const val FILE_FORMAT = 1

        fun listToJson(profiles: List<Profile>): String = JSONObject()
            .put("format", FILE_FORMAT)
            .put("profiles", JSONArray(profiles.map { it.toJson() }))
            .toString(2)

        fun listFromJson(text: String): List<Profile> {
            val root = JSONObject(text)
            val array = root.getJSONArray("profiles")
            return List(array.length()) { fromJson(array.getJSONObject(it)) }
        }
    }
}

private fun JSONArray.toIntList(): List<Int> = List(length()) { getInt(it) }
