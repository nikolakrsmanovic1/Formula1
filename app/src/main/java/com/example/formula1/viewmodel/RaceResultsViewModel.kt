package com.example.formula1.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.formula1.data.F1Repository
import com.example.formula1.model.DataException
import kotlinx.coroutines.launch

/** Stanje ekrana Rezultati trke (runda stize iz ekrana Detalj trke). */
class RaceResultsViewModel(
    private val repository: F1Repository,
    private val round: Int
) : ViewModel() {

    private val _state = MutableLiveData<UiState<List<ResultItem>>>(UiState.Loading)
    val state: LiveData<UiState<List<ResultItem>>> get() = _state

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = try {
                val results = repository.getRaceResults(round)
                // Prazna lista = trka jos nije odrzana
                if (results.isEmpty()) UiState.Empty else UiState.Success(results.map { it.toResultItem() })
            } catch (e: DataException) {
                UiState.Error(e.kind)
            }
        }
    }
}
