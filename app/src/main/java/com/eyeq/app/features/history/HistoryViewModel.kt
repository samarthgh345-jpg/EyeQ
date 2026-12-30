package com.eyeq.app.features.history

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyeq.app.core.database.TestSessionEntity
import com.eyeq.app.core.utils.CsvExporter
import com.eyeq.app.data.repository.EyeQRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val selectedActivityFilter: String? = null,
    val selectedSession: TestSessionEntity? = null,
    val statusMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private val filterFlow = MutableStateFlow<String?>(null)

    val sessions: StateFlow<List<TestSessionEntity>> = filterFlow
        .flatMapLatest { filter ->
            if (filter == null) repository.allSessions else repository.sessionsByActivity(filter)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectFilter(activityId: String?) {
        filterFlow.value = activityId
        _uiState.update { it.copy(selectedActivityFilter = activityId) }
    }

    fun openSessionDetail(session: TestSessionEntity) {
        _uiState.update { it.copy(selectedSession = session) }
    }

    fun closeSessionDetail() {
        _uiState.update { it.copy(selectedSession = null) }
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            repository.deleteSession(id)
            _uiState.update {
                it.copy(
                    selectedSession = if (it.selectedSession?.id == id) null else it.selectedSession,
                    statusMessage = "Entry deleted."
                )
            }
        }
    }

    fun exportCsv(context: Context, onIntentReady: (Intent) -> Unit) {
        viewModelScope.launch {
            val all = repository.getAllSessionsOnce()
            if (all.isEmpty()) {
                _uiState.update { it.copy(statusMessage = "No completed history to export.") }
                return@launch
            }
            val file = CsvExporter.writeCsvToCache(context, all)
            val intent = CsvExporter.createShareIntent(context, file)
            onIntentReady(Intent.createChooser(intent, "Share EyeQ History CSV"))
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
