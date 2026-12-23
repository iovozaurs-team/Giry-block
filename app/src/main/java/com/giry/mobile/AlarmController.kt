package com.giry.mobile

import android.media.AudioManager
import android.media.ToneGenerator

object AlarmController {
    private var tone: ToneGenerator? = null

    fun start() {
        if (tone != null) return
        tone = ToneGenerator(AudioManager.STREAM_ALARM, 90).also {
            it.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 5_000)
        }
    }

    fun stop() {
        tone?.stopTone()
        tone?.release()
        tone = null
    }
}
