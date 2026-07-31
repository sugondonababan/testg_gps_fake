package com.example.testg.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.testg.data.FavoriteLocation
import com.example.testg.data.FavoritesRepository
import com.example.testg.data.NominatimClient
import com.example.testg.data.PlaceResult
import com.example.testg.mock.MockLocationService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MapUiState(
    val pinLatitude: Double = DEFAULT_LATITUDE,
    val pinLongitude: Double = DEFAULT_LONGITUDE,
    val pinAddress: String? = null,
    val isResolvingAddress: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<PlaceResult> = emptyList(),
    val isSearching: Boolean = false,
    val favorites: List<FavoriteLocation> = emptyList(),
    /** Diisi saat UI harus memindahkan kamera peta; dikonsumsi sekali lalu di-null-kan. */
    val cameraTarget: Pair<Double, Double>? = null
)

const val DEFAULT_LATITUDE = -6.175392
const val DEFAULT_LONGITUDE = 106.827153

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val favoritesRepository = FavoritesRepository(application)

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var reverseGeocodeJob: Job? = null
    private var searchJob: Job? = null

    init {
        _uiState.update { it.copy(favorites = favoritesRepository.load()) }
        resolveAddress(DEFAULT_LATITUDE, DEFAULT_LONGITUDE)
    }

    /** Dipanggil terus-menerus saat peta digeser, jadi reverse geocode-nya di-debounce. */
    fun onPinMoved(latitude: Double, longitude: Double) {
        _uiState.update {
            it.copy(pinLatitude = latitude, pinLongitude = longitude, pinAddress = null)
        }
        resolveAddress(latitude, longitude)
    }

    private fun resolveAddress(latitude: Double, longitude: Double) {
        reverseGeocodeJob?.cancel()
        reverseGeocodeJob = viewModelScope.launch {
            delay(REVERSE_GEOCODE_DEBOUNCE_MS)
            _uiState.update { it.copy(isResolvingAddress = true) }
            val address = NominatimClient.reverse(latitude, longitude)
            _uiState.update { it.copy(pinAddress = address, isResolvingAddress = false) }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        if (query.isBlank()) {
            searchJob?.cancel()
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
        }
    }

    fun onSearchSubmitted() {
        val query = _uiState.value.searchQuery.trim()
        if (query.isBlank()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            val results = NominatimClient.search(query)
            _uiState.update { it.copy(searchResults = results, isSearching = false) }
        }
    }

    fun onSearchResultPicked(result: PlaceResult) {
        _uiState.update {
            it.copy(
                searchResults = emptyList(),
                searchQuery = "",
                pinLatitude = result.latitude,
                pinLongitude = result.longitude,
                pinAddress = result.label,
                cameraTarget = result.latitude to result.longitude
            )
        }
    }

    fun onFavoritePicked(favorite: FavoriteLocation) {
        _uiState.update {
            it.copy(
                pinLatitude = favorite.latitude,
                pinLongitude = favorite.longitude,
                cameraTarget = favorite.latitude to favorite.longitude
            )
        }
        resolveAddress(favorite.latitude, favorite.longitude)
    }

    fun onCameraTargetConsumed() {
        _uiState.update { it.copy(cameraTarget = null) }
    }

    fun saveCurrentPinAsFavorite(name: String) {
        val state = _uiState.value
        val label = name.ifBlank {
            state.pinAddress?.substringBefore(",") ?: formatCoordinate(state)
        }
        val updated = favoritesRepository.add(label, state.pinLatitude, state.pinLongitude)
        _uiState.update { it.copy(favorites = updated) }
    }

    fun deleteFavorite(favorite: FavoriteLocation) {
        _uiState.update { it.copy(favorites = favoritesRepository.remove(favorite.id)) }
    }

    fun startMocking() {
        val state = _uiState.value
        MockLocationService.start(getApplication(), state.pinLatitude, state.pinLongitude)
    }

    fun stopMocking() {
        MockLocationService.stop(getApplication())
    }

    private fun formatCoordinate(state: MapUiState) =
        "%.5f, %.5f".format(state.pinLatitude, state.pinLongitude)

    private companion object {
        const val REVERSE_GEOCODE_DEBOUNCE_MS = 700L
    }
}
