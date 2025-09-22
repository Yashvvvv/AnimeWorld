package com.example.animeworld.ui.detail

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

class AnimeDetailViewModel(
    private val animeId: Int,
    private val repository: Repository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<AnimeEntity>>(UiState.Loading)
    val state: StateFlow<UiState<AnimeEntity>> = _state

    init {
        observe()
        refresh()
    }

    private fun observe() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.observeAnime(animeId)
                .catch { e -> _state.value = UiState.Error("Failed to load cached details", e) }
                .collectLatest { entity ->
                    if (entity == null) {
                        _state.value = UiState.Loading
                    } else {
                        _state.value = UiState.Success(entity)
                    }
                }
        }
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.refreshAnimeDetail(animeId) }
                .onFailure { e ->
                    if (_state.value !is UiState.Success) {
                        _state.value = UiState.Error("Unable to fetch anime details.", e)
                    }
                }
        }
    }
}

