package com.povquci2.kilrar.presentation.collection

import androidx.lifecycle.ViewModel
import com.povquci2.kilrar.data.sample.SampleData
import com.povquci2.kilrar.domain.model.SignalCard
import com.povquci2.kilrar.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CollectionUiState(
    val cards: List<SignalCard> = emptyList(),
    val decoded: Set<Int> = emptySet(),
    val expanded: Int = 0
)

class CollectionViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CollectionUiState(cards = SampleData.signalCards))
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update {
            it.copy(cards = SampleData.signalCards, decoded = progressRepository.decodedCards())
        }
    }

    fun expand(cardId: Int) {
        if (!_state.value.decoded.contains(cardId)) return
        _state.update { it.copy(expanded = if (it.expanded == cardId) 0 else cardId) }
    }
}
