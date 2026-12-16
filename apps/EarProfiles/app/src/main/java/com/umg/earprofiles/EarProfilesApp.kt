package com.umg.earprofiles

import android.app.Application
import com.umg.earprofiles.bt.EarController
import com.umg.earprofiles.profile.ProfileRepository

class EarProfilesApp : Application() {

    val profiles: ProfileRepository by lazy { ProfileRepository(this) }

    override fun onCreate() {
        super.onCreate()
        EarController.init(this)
    }
}
