package mx.edu.utng.eapd.doloreshidalgoturismo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import mx.edu.utng.eapd.doloreshidalgoturismo.ui.viewmodel.MapViewModel
import mx.edu.utng.eapd.doloreshidalgoturismo.data.model.PlaceEntity
import mx.edu.utng.eapd.doloreshidalgoturismo.ui.components.PlaceDialog
import mx.edu.utng.eapd.doloreshidalgoturismo.ui.components.PlacesList

/**
 * Pantalla principal que muestra el mapa con los marcadores
 * @param viewModel: ViewModel que maneja la lógica
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MapViewModel = viewModel()
) {
    // Observar los lugares desde el ViewModel
    val places by viewModel.places.collectAsState()
    val showDialog by viewModel.showDialog.collectAsState()
    val selectedPlace by viewModel.selectedPlace.collectAsState()

    // Estado del mapa
    val doloreshidalgoCenter = LatLng(21.1560, -100.9318)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(doloreshidalgoCenter, 14f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Turismo Dolores Hidalgo") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.showAddDialog(cameraPositionState.position.target)
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar lugar")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Mapa de Google
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = false // Cambiar a true si necesitas ubicación
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    myLocationButtonEnabled = false
                ),
                onMapLongClick = { latLng ->
                    // Agregar marcador con pulsación larga
                    viewModel.showAddDialog(latLng)
                }
            ) {
                // Dibujar marcadores para cada lugar
                places.forEach { place ->
                    val position = LatLng(place.latitude, place.longitude)

                    Marker(
                        state = MarkerState(position = position),
                        title = place.name,
                        snippet = place.description,
                        onInfoWindowClick = {
                            viewModel.showEditDialog(place)
                        }
                    )
                }
            }

            // Lista de lugares en la parte inferior
            PlacesList(
                places = places,
                onPlaceClick = { place ->
                    // Mover cámara al lugar seleccionado
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(
                        LatLng(place.latitude, place.longitude),
                        16f
                    )
                },
                onEditClick = { place ->
                    viewModel.showEditDialog(place)
                },
                onDeleteClick = { place ->
                    viewModel.deletePlace(place)
                },
                onFavoriteClick = { place ->
                    viewModel.toggleFavorite(place)
                }
            )
        }

        // Diálogo para agregar/editar lugar
        if (showDialog) {
            PlaceDialog(
                place = selectedPlace,
                onDismiss = { viewModel.dismissDialog() },
                onSave = { name, description, latLng, category, color ->
                    if (selectedPlace != null) {
                        // Editar lugar existente
                        viewModel.updatePlace(
                            selectedPlace!!.copy(
                                name = name,
                                description = description,
                                latitude = latLng.latitude,
                                longitude = latLng.longitude,
                                category = category,
                                markerColor = color
                            )
                        )
                    } else {
                        // Agregar nuevo lugar
                        viewModel.addPlace(name, description, latLng, category, color)
                    }
                }
            )
        }
    }
}
