package com.exam.moviles.viewmodel

import com.exam.moviles.model.Item
import com.exam.moviles.repository.DataRepository
import com.exam.moviles.util.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val items: List<Item> = emptyList(),
    val activeEngine: String = "",
    val isUsingSql: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null
)

class MainViewModel(
    private val sqlRepository: DataRepository,
    private val noSqlRepository: DataRepository,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
) {
    private val tag = "MainViewModel"

    private val _uiState = MutableStateFlow(UiState(activeEngine = sqlRepository.engineName))
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val currentRepo: DataRepository
        get() = if (_uiState.value.isUsingSql) sqlRepository else noSqlRepository

    init {
        Logger.info(tag, "ViewModel iniciado — motor por defecto: ${sqlRepository.engineName}")
        loadItems()
    }

    fun switchEngine(useSql: Boolean) {
        val target = if (useSql) sqlRepository else noSqlRepository
        Logger.info(tag, "Conmutando motor → ${target.engineName}")
        _uiState.update { it.copy(isUsingSql = useSql, activeEngine = target.engineName) }
        loadItems()
    }

    fun insertItem(name: String, description: String) {
        scope.launch {
            Logger.debug(tag, "INSERT '${name}' en ${currentRepo.engineName}")
            _uiState.update { it.copy(isLoading = true) }
            val item = Item(name = name.trim(), description = description.trim())
            currentRepo.insert(item)
                .onSuccess {
                    Logger.info(tag, "INSERT OK → '${item.name}'")
                    loadItems()
                }
                .onFailure { e ->
                    Logger.error(tag, "INSERT FAILED", e)
                    _uiState.update { it.copy(error = e.message, isLoading = false) }
                }
        }
    }

    fun clearAll() {
        scope.launch {
            Logger.debug(tag, "DELETE ALL en ${currentRepo.engineName}")
            currentRepo.deleteAll()
                .onSuccess {
                    Logger.info(tag, "DELETE ALL OK")
                    loadItems()
                }
                .onFailure { e ->
                    Logger.error(tag, "DELETE FAILED", e)
                    _uiState.update { it.copy(error = e.message) }
                }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }

    private fun loadItems() {
        scope.launch {
            Logger.debug(tag, "SELECT ALL desde ${currentRepo.engineName}")
            _uiState.update { it.copy(isLoading = true) }
            currentRepo.getAll()
                .onSuccess { items ->
                    Logger.info(tag, "SELECT OK — ${items.size} item(s) en ${currentRepo.engineName}")
                    _uiState.update { it.copy(items = items, isLoading = false, error = null) }
                }
                .onFailure { e ->
                    Logger.error(tag, "SELECT FAILED", e)
                    _uiState.update { it.copy(error = e.message, isLoading = false) }
                }
        }
    }
}
