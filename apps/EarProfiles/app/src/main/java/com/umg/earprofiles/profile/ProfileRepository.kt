package com.umg.earprofiles.profile

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Stores profiles in a JSON file inside the app's private storage and
 * imports/exports them as JSON documents chosen by the user.
 */
class ProfileRepository(context: Context) {

    private val file = File(context.filesDir, "profiles.json")
    private val resolver = context.contentResolver

    private val _profiles = MutableStateFlow(load())
    val profiles: StateFlow<List<Profile>> = _profiles.asStateFlow()

    fun save(profile: Profile) {
        val current = _profiles.value.toMutableList()
        val index = current.indexOfFirst { it.id == profile.id }
        if (index >= 0) current[index] = profile else current.add(profile)
        persist(current)
    }

    fun delete(id: String) {
        persist(_profiles.value.filterNot { it.id == id })
    }

    /** Writes every profile to [uri]. Returns the number of profiles exported. */
    fun exportTo(uri: Uri): Int {
        val profiles = _profiles.value
        resolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(Profile.listToJson(profiles)) }
            ?: error("Cannot open the destination file")
        return profiles.size
    }

    /**
     * Reads profiles from [uri] and merges them into the current list.
     * Profiles with an id that already exists are replaced. Returns how many were imported.
     */
    fun importFrom(uri: Uri): Int {
        val text = resolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: error("Cannot open the file")
        val imported = Profile.listFromJson(text)
        val merged = _profiles.value.associateBy { it.id }.toMutableMap()
        imported.forEach { merged[it.id] = it }
        persist(merged.values.toList())
        return imported.size
    }

    private fun load(): List<Profile> = try {
        if (file.exists()) Profile.listFromJson(file.readText()) else emptyList()
    } catch (e: Exception) {
        // A corrupt file must not crash the app; keep the bad file aside for inspection.
        file.renameTo(File(file.parentFile, "profiles.corrupt.json"))
        emptyList()
    }

    private fun persist(list: List<Profile>) {
        file.writeText(Profile.listToJson(list))
        _profiles.value = list
    }
}
