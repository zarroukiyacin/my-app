package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ClockUiState(
    val hours: String = "00",
    val minutes: String = "00",
    val seconds: String = "00",
    val secondsProgress: Float = 0f,
    val isColonVisible: Boolean = true,
    val isAm: Boolean = true,
    val formattedDate: String = "",
    val is24HourFormat: Boolean = true,
    val showSeconds: Boolean = true,
    val keepScreenOn: Boolean = true,
    val areControlsVisible: Boolean = true,
) {
    val spokenTime: String
        get() = buildString {
            append(hours)
            append(":")
            append(minutes)
            if (showSeconds) {
                append(":")
                append(seconds)
            }
            if (!is24HourFormat) {
                append(" ")
                append(if (isAm) "AM" else "PM")
            }
        }
}

class ClockViewModel : ViewModel() {

    private val frenchLocale = Locale.FRENCH
    private val dateFormatter = SimpleDateFormat("EEEE d MMMM yyyy", frenchLocale)

    private val _uiState = MutableStateFlow(buildTimeState(ClockUiState()))
    val uiState: StateFlow<ClockUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                _uiState.update { current -> buildTimeState(current) }
                val nowMillis = System.currentTimeMillis()
                val delayToNextSecond = 1000L - (nowMillis % 1000L)
                delay(delayToNextSecond.coerceAtLeast(50L))
            }
        }
    }

    fun toggleHourFormat() {
        _uiState.update { current ->
            buildTimeState(current.copy(is24HourFormat = !current.is24HourFormat))
        }
    }

    fun toggleSecondsVisibility() {
        _uiState.update { current ->
            current.copy(showSeconds = !current.showSeconds)
        }
    }

    fun toggleKeepScreenOn() {
        _uiState.update { current ->
            current.copy(keepScreenOn = !current.keepScreenOn)
        }
    }

    fun toggleControlsVisibility() {
        _uiState.update { current ->
            current.copy(areControlsVisible = !current.areControlsVisible)
        }
    }

    private fun buildTimeState(current: ClockUiState): ClockUiState {
        val calendar = Calendar.getInstance()
        val hourValue = if (current.is24HourFormat) {
            calendar.get(Calendar.HOUR_OF_DAY)
        } else {
            val h = calendar.get(Calendar.HOUR)
            if (h == 0) 12 else h
        }
        val minuteValue = calendar.get(Calendar.MINUTE)
        val secondValue = calendar.get(Calendar.SECOND)
        val isAm = calendar.get(Calendar.AM_PM) == Calendar.AM

        val rawDate = dateFormatter.format(calendar.time)
        val capitalizedDate = rawDate.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(frenchLocale) else char.toString()
        }

        return current.copy(
            hours = String.format(Locale.US, "%02d", hourValue),
            minutes = String.format(Locale.US, "%02d", minuteValue),
            seconds = String.format(Locale.US, "%02d", secondValue),
            secondsProgress = secondValue / 59f,
            isColonVisible = (secondValue % 2 == 0),
            isAm = isAm,
            formattedDate = capitalizedDate
        )
    }
}
