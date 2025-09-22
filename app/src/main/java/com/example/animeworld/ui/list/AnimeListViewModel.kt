package com.example.animeworld.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animeworld.data.Repository
import com.example.animeworld.data.local.AnimeEntity
import com.example.animeworld.ui.common.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AnimeListViewModel(
    private val repository: Repository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<AnimeEntity>>>(UiState.Loading)
    val state: StateFlow<UiState<List<AnimeEntity>>> = _state

    init {
        observeCache()
        refresh()
    }

    private fun observeCache() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.observeTopAnime()
                .catch { e -> _state.value = UiState.Error("Failed to load cached anime", e) }
                .collectLatest { list ->
                    if (list.isEmpty()) {
                        // Don't override an existing Error state with Loading
                        if (_state.value !is UiState.Error) {
                            _state.value = UiState.Loading
                        }
                    } else {
                        _state.value = UiState.Success(list)
                    }
                }
        }
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.refreshTopAnime() }
                .onFailure { e ->
                    if (_state.value !is UiState.Success) {
                        _state.value = UiState.Error("Unable to fetch top anime. Please check your connection and try again.", e)
                    }
                }
        }
    }
}
