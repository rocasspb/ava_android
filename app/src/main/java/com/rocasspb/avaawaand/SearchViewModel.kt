package com.rocasspb.avaawaand

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.rocasspb.avaawaand.data.GeocodingRepository
import com.rocasspb.avaawaand.data.GeocodingRepositoryImpl
import com.rocasspb.avaawaand.data.MIN_QUERY_LENGTH
import com.rocasspb.avaawaand.data.PlaceResult
import com.rocasspb.avaawaand.utils.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface SearchUiState {
    /** Nothing typed yet (or query too short). */
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Results(val places: List<PlaceResult>) : SearchUiState
    data object Empty : SearchUiState
    data object Error : SearchUiState
}

/** Predictive place search: debounces the query and drops stale responses. */
class SearchViewModel(
    private val repository: GeocodingRepository,
    private val language: String = AppLanguage.DEFAULT,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val debounceMs: Long = DEBOUNCE_MS
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _state = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var proximity: Pair<Double, Double>? = null
    private var searchJob: Job? = null

    /** Bias results toward the current map center. */
    fun setProximity(lat: Double, lon: Double) {
        proximity = lat to lon
    }

    fun onQueryChange(text: String) {
        _query.value = text
        searchJob?.cancel()
        if (text.trim().length < MIN_QUERY_LENGTH) {
            _state.value = SearchUiState.Idle
            return
        }
        searchJob = viewModelScope.launch {
            delay(debounceMs)
            _state.value = SearchUiState.Loading
            _state.value = try {
                val places = withContext(ioDispatcher) {
                    repository.search(text, language, proximity?.first, proximity?.second)
                }
                if (places.isEmpty()) SearchUiState.Empty else SearchUiState.Results(places)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SearchUiState.Error
            }
        }
    }

    companion object {
        const val DEBOUNCE_MS = 250L

        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                return SearchViewModel(
                    GeocodingRepositoryImpl(BuildConfig.MAPTILER_KEY),
                    AppLanguage.current(application)
                ) as T
            }
        }
    }
}
