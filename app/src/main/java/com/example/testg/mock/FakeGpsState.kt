package com.example.testg.mock

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MockStatus(
    val isRunning: Boolean = false,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val error: MockError? = null
)

/**
 * Jembatan antara [MockLocationService] dan UI. Service berumur lebih panjang dari
 * Activity, jadi status disimpan di sini, bukan di ViewModel.
 */
object FakeGpsState {
    private val _status = MutableStateFlow(MockStatus())
    val status: StateFlow<MockStatus> = _status.asStateFlow()

    fun onStarted(latitude: Double, longitude: Double) {
        _status.value = MockStatus(isRunning = true, latitude = latitude, longitude = longitude)
    }

    fun onStopped() {
        _status.value = _status.value.copy(isRunning = false, error = null)
    }

    fun onError(error: MockError) {
        _status.value = _status.value.copy(isRunning = false, error = error)
    }

    fun clearError() {
        _status.value = _status.value.copy(error = null)
    }
}
