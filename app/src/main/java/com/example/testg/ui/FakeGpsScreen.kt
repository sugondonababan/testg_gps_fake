package com.example.testg.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.testg.R
import com.example.testg.data.FavoriteLocation
import com.example.testg.data.PlaceResult
import com.example.testg.mock.MockError
import com.example.testg.mock.MockStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FakeGpsScreen(
    state: MapUiState,
    status: MockStatus,
    onPinMoved: (Double, Double) -> Unit,
    onCameraTargetConsumed: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onSearchSubmitted: () -> Unit,
    onSearchResultPicked: (PlaceResult) -> Unit,
    onFavoritePicked: (FavoriteLocation) -> Unit,
    onFavoriteSaved: (String) -> Unit,
    onFavoriteDeleted: (FavoriteLocation) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onErrorDismissed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFavorites by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        OsmMap(
            pinLatitude = state.pinLatitude,
            pinLongitude = state.pinLongitude,
            cameraTarget = state.cameraTarget,
            onCenterChanged = onPinMoved,
            onCameraTargetConsumed = onCameraTargetConsumed,
            modifier = Modifier.fillMaxSize()
        )

        CenterPin(isRunning = status.isRunning, modifier = Modifier.align(Alignment.Center))

        SearchPanel(
            state = state,
            onQueryChanged = onSearchQueryChanged,
            onSubmit = onSearchSubmitted,
            onResultPicked = onSearchResultPicked,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(12.dp)
        )

        ControlPanel(
            state = state,
            status = status,
            onStart = onStart,
            onStop = onStop,
            onSaveFavorite = { showSaveDialog = true },
            onOpenFavorites = { showFavorites = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(12.dp)
        )
    }

    if (showFavorites) {
        ModalBottomSheet(
            onDismissRequest = { showFavorites = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            FavoritesSheet(
                favorites = state.favorites,
                onPicked = {
                    onFavoritePicked(it)
                    showFavorites = false
                },
                onDeleted = onFavoriteDeleted
            )
        }
    }

    if (showSaveDialog) {
        SaveFavoriteDialog(
            suggestedName = state.pinAddress?.substringBefore(",").orEmpty(),
            onDismiss = { showSaveDialog = false },
            onConfirm = {
                onFavoriteSaved(it)
                showSaveDialog = false
            }
        )
    }

    status.error?.let { error ->
        MockErrorDialog(
            error = error,
            onOpenDeveloperOptions = {
                onErrorDismissed()
                onOpenDeveloperOptions()
            },
            onDismiss = onErrorDismissed
        )
    }
}

/**
 * Pin diam di tengah layar dan petanya yang bergerak — pola standar aplikasi fake GPS,
 * jauh lebih presisi daripada menyeret marker dengan jari.
 */
@Composable
private fun CenterPin(isRunning: Boolean, modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Default.Place,
        contentDescription = stringResource(R.string.pin_description),
        tint = if (isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        // Ujung bawah ikon harus jatuh tepat di titik tengah peta, bukan tengah ikon.
        modifier = modifier
            .size(48.dp)
            .offset(y = (-24).dp)
    )
}

@Composable
private fun SearchPanel(
    state: MapUiState,
    onQueryChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onResultPicked: (PlaceResult) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Card(shape = CardDefaults.elevatedShape) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.search_hint)) },
                singleLine = true,
                leadingIcon = {
                    IconButton(onClick = onSubmit) {
                        Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search))
                    }
                },
                trailingIcon = {
                    when {
                        state.isSearching -> CircularProgressIndicator(
                            modifier = Modifier
                                .padding(12.dp)
                                .size(20.dp),
                            strokeWidth = 2.dp
                        )

                        state.searchQuery.isNotEmpty() -> IconButton(onClick = { onQueryChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear))
                        }
                    }
                }
            )
        }

        if (state.searchResults.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Card {
                LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                    items(state.searchResults) { result ->
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = result.label,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            leadingContent = { Icon(Icons.Default.Place, contentDescription = null) },
                            modifier = Modifier.clickable { onResultPicked(result) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlPanel(
    state: MapUiState,
    status: MockStatus,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onSaveFavorite: () -> Unit,
    onOpenFavorites: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = when {
                    state.isResolvingAddress -> stringResource(R.string.resolving_address)
                    else -> state.pinAddress ?: stringResource(R.string.unknown_address)
                },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "%.6f, %.6f".format(state.pinLatitude, state.pinLongitude),
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (status.isRunning) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        R.string.running_at,
                        status.latitude,
                        status.longitude
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (status.isRunning) {
                    Button(onClick = onStop, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Close, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_stop))
                    }
                } else {
                    Button(onClick = onStart, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_start))
                    }
                }
                FilledTonalButton(onClick = onSaveFavorite) {
                    Icon(Icons.Default.Star, contentDescription = stringResource(R.string.save_favorite))
                }
                FilledTonalButton(onClick = onOpenFavorites) {
                    Icon(Icons.Default.Place, contentDescription = stringResource(R.string.favorites))
                }
            }

            Spacer(Modifier.height(8.dp))
            // Wajib tampil (bukan cuma di overlay peta) — panel ini menutupi
            // sudut kiri-bawah tempat CopyrightOverlay osmdroid biasa digambar.
            Text(
                text = stringResource(R.string.map_attribution),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FavoritesSheet(
    favorites: List<FavoriteLocation>,
    onPicked: (FavoriteLocation) -> Unit,
    onDeleted: (FavoriteLocation) -> Unit
) {
    Column(modifier = Modifier.navigationBarsPadding()) {
        Text(
            text = stringResource(R.string.favorites),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        if (favorites.isEmpty()) {
            Text(
                text = stringResource(R.string.favorites_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 400.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(favorites, key = { it.id }) { favorite ->
                    ListItem(
                        headlineContent = { Text(favorite.name) },
                        supportingContent = {
                            Text(
                                text = "%.5f, %.5f".format(favorite.latitude, favorite.longitude),
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingContent = { Icon(Icons.Default.Star, contentDescription = null) },
                        trailingContent = {
                            IconButton(onClick = { onDeleted(favorite) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.delete)
                                )
                            }
                        },
                        modifier = Modifier.clickable { onPicked(favorite) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SaveFavoriteDialog(
    suggestedName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(suggestedName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.save_favorite)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text(stringResource(R.string.favorite_name)) }
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(name) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

@Composable
private fun MockErrorDialog(
    error: MockError,
    onOpenDeveloperOptions: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.mock_error_title)) },
        text = {
            Text(
                when (error) {
                    MockError.NotSelectedAsMockApp -> stringResource(R.string.mock_error_not_selected)
                    MockError.NoProviderAvailable -> stringResource(R.string.mock_error_no_provider)
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onOpenDeveloperOptions) {
                Text(stringResource(R.string.open_developer_options))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
    )
}
