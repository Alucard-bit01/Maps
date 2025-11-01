package mx.edu.utng.eapd.doloreshidalgoturismo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import mx.edu.utng.eapd.doloreshidalgoturismo.data.model.PlaceEntity
import mx.edu.utng.eapd.doloreshidalgoturismo.data.repository.PlaceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import mx.edu.utng.eapd.doloreshidalgoturismo.utils.Logger


/**
 * ViewModel que maneja el estado del mapa y los lugares
 * Sigue el patrón MVVM (Model-View-ViewModel)
 */
class MapViewModel(
    private val repository: PlaceRepository
) : ViewModel() {

    // Estado de los lugares (observado por la UI)
    val places: StateFlow<List<PlaceEntity>> = repository.allPlaces
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Lugar seleccionado para editar
    private val _selectedPlace = MutableStateFlow<PlaceEntity?>(null)
    val selectedPlace: StateFlow<PlaceEntity?> = _selectedPlace.asStateFlow()

    // Categoría filtrada actualmente
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    // Estado del diálogo de agregar/editar
    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog.asStateFlow()

    // Coordenadas del centro del mapa (Dolores Hidalgo por defecto)
    private val _mapCenter = MutableStateFlow(LatLng(21.1560, -100.9318))
    val mapCenter: StateFlow<LatLng> = _mapCenter.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
    }


    init {
        // Cargar lugares predeterminados si la base de datos está vacía
        viewModelScope.launch {
            places.first().let { placesList ->
                if (placesList.isEmpty()) {
                    repository.insertDefaultPlaces()
                }
            }
        }
    }

    /**
     * Agregar un nuevo lugar turístico
     */
    fun addPlace(
        name: String,
        description: String,
        latLng: LatLng,
        category: String,
        markerColor: String
    ) {
        viewModelScope.launch {
            try {
                Logger.d("Agregando nuevo lugar: $name")
                val newPlace = PlaceEntity(
                    name = name,
                    description = description,
                    latitude = latLng.latitude,
                    longitude = latLng.longitude,
                    category = category,
                    markerColor = markerColor
                )
                repository.insertPlace(newPlace)
                Logger.i("Lugar agregado exitosamente con ID: ${newPlace.id}")
            } catch (e: Exception) {
                Logger.e("Error al agregar lugar", e)
                _errorMessage.value = "No se pudo agregar el lugar. Intenta nuevamente."
            } finally {
                _showDialog.value = false
            }
        }
    }

    // ✅ Todas las siguientes funciones deben estar FUERA de addPlace()
    fun updatePlace(place: PlaceEntity) {
        viewModelScope.launch {
            repository.updatePlace(place)
            _selectedPlace.value = null
            _showDialog.value = false
        }
    }

    fun deletePlace(place: PlaceEntity) {
        viewModelScope.launch {
            repository.deletePlace(place)
        }
    }

    fun toggleFavorite(place: PlaceEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(place.id, place.isFavorite)
        }
    }

    fun filterByCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun showAddDialog(latLng: LatLng) {
        _mapCenter.value = latLng
        _selectedPlace.value = null
        _showDialog.value = true
    }

    fun showEditDialog(place: PlaceEntity) {
        _selectedPlace.value = place
        _showDialog.value = true
    }

    fun dismissDialog() {
        _showDialog.value = false
        _selectedPlace.value = null
    }}