package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Native offline audio alert generator for 5-minute warnings and expired timers */
class SoundAlertManager {
    private var toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_ALARM, 90)
    } catch (_: Throwable) {
        null
    }

    fun playWarningAlert(scope: CoroutineScope) {
        scope.launch(Dispatchers.Default) {
            runCatching {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
                delay(420)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
            }
        }
    }

    fun playExpiredAlert(scope: CoroutineScope) {
        scope.launch(Dispatchers.Default) {
            runCatching {
                repeat(3) { index ->
                    toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 350)
                    if (index < 2) delay(420)
                }
            }
        }
    }

    fun playConfirmBeep(scope: CoroutineScope) {
        scope.launch(Dispatchers.Default) {
            runCatching {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
            }
        }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
