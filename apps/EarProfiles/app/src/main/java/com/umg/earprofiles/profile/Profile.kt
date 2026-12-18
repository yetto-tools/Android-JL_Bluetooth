package com.umg.earprofiles.profile

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * A saved listening profile: an equalizer curve for the phone output.
 * [phoneGainsDb] holds one gain (dB) per band of the phone's equalizer.
 */
data class Profile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val phoneGainsDb: List<Int>
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("phoneGainsDb", JSONArray(phoneGainsDb))

    companion object {
        fun fromJson(obj: JSONObject): Profile = Profile(
            id = obj.optString("id").ifEmpty { UUID.randomUUID().toString() },
            name = obj.getString("name"),
            phoneGainsDb = obj.optJSONArray("phoneGainsDb")?.toIntList() ?: emptyList()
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
