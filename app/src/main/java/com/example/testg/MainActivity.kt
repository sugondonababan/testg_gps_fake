package com.example.testg

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.testg.mock.FakeGpsState
import com.example.testg.ui.FakeGpsScreen
import com.example.testg.ui.MainViewModel
import com.example.testg.ui.theme.TestGTheme
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureOsmdroid()
        requestRequiredPermissions()
        enableEdgeToEdge()
        setContent {
            TestGTheme {
                val viewModel: MainViewModel = viewModel()
                val state by viewModel.uiState.collectAsState()
                val status by FakeGpsState.status.collectAsState()

                FakeGpsScreen(
                    state = state,
                    status = status,
                    onPinMoved = viewModel::onPinMoved,
                    onCameraTargetConsumed = viewModel::onCameraTargetConsumed,
                    onSearchQueryChanged = viewModel::onSearchQueryChanged,
                    onSearchSubmitted = viewModel::onSearchSubmitted,
                    onSearchResultPicked = viewModel::onSearchResultPicked,
                    onFavoritePicked = viewModel::onFavoritePicked,
                    onFavoriteSaved = viewModel::saveCurrentPinAsFavorite,
                    onFavoriteDeleted = viewModel::deleteFavorite,
                    onStart = viewModel::startMocking,
                    onStop = viewModel::stopMocking,
                    onOpenDeveloperOptions = ::openDeveloperOptions,
                    onErrorDismissed = FakeGpsState::clearError,
                    modifier = Modifier
                )
            }
        }
    }

    /**
     * osmdroid menulis cache tile ke disk dan memanggil server tile OSM, yang menolak
     * User-Agent bawaan. Keduanya harus diatur sebelum MapView pertama dibuat.
     */
    private fun configureOsmdroid() {
        Configuration.getInstance().apply {
            load(this@MainActivity, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
            userAgentValue = packageName
            osmdroidBasePath = cacheDir
            osmdroidTileCache = cacheDir.resolve("tiles")
        }
    }

    /**
     * ACCESS_FINE_LOCATION dibutuhkan supaya foreground service bertipe "location"
     * boleh jalan di API 34+. POST_NOTIFICATIONS supaya notifikasinya terlihat di API 33+.
     */
    private fun requestRequiredPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions += Manifest.permission.POST_NOTIFICATIONS
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    private fun openDeveloperOptions() {
        val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { startActivity(intent) }.onFailure {
            startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
