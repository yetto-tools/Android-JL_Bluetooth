package com.umg.earprofiles

import android.app.Application
import com.umg.earprofiles.audio.EqStore
import com.umg.earprofiles.audio.HeadsetController
import com.umg.earprofiles.profile.ProfileRepository

class EarProfilesApp : Application() {

    val profiles: ProfileRepository by lazy { ProfileRepository(this) }

    override fun onCreate() {
        super.onCreate()
        EqStore.init(this)
        HeadsetController.init(this) { id -> profiles.profiles.value.firstOrNull { it.id == id } }
    }
}
