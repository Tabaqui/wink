package ru.alexgyver.gyver_twink.calibrate.model

import ru.alexgyver.gyver_twink.calibrate.LightEvent

const val STIPE_LENGTH = 10

data class CalibrateState(
    val isLoading: Boolean,
    val isLaunched: Boolean,
    val connected: String,
    val ledNumToSeek: Int,
    val currentEvent: LightEvent?
    ) {
    companion object {
        val INIT = CalibrateState(
            isLoading = false,
            isLaunched = false,
            connected = "Not connected",
            ledNumToSeek = STIPE_LENGTH,
            currentEvent = null
        )
    }
}