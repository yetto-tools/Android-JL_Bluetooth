@file:OptIn(UnstableApi::class)

package com.umg.earprofiles.audio

import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/**
 * Keeps playback running in the background with a media notification and lock-screen controls.
 * It uses the same player as [FilePlayer].
 */
class PlaybackService : MediaSessionService() {

    private var session: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val player = FilePlayer.player(this)
        val created = MediaSession.Builder(this, player).build()
        session = created
        // Without this the media notification and foreground state never start (no controller connects first).
        addSession(created)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onDestroy() {
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }
}
