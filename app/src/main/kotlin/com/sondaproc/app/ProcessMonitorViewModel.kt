package com.sondaproc.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppSection(val label: String) {
    MONITOR("Monitor"),
    PROCESSES("Procesos"),
    SUBPROCESSES("Subprocesos"),
    SETTINGS("Ajustes")
}

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro suave"),
    DARK("Oscuro suave")
}

enum class SortOrder(val label: String) {
    AUDIO_FIRST("Audio primero"),
    MEMORY_DESC("Mayor memoria"),
    CPU_DESC("Mayor CPU"),
    NAME_ASC("Nombre A-Z")
}

enum class SubprocessStateFilter(val label: String) {
    ALL("Todos"),
    RUNNING("Ejecutando"),
    SLEEPING("En espera")
}

enum class CategoryFilter(val key: String, val label: String) {
    ALL("all", "Todas"),
    AUDIO_MEDIA("audio_media", "Audio y Media"),
    BACKGROUND_APP("background_app", "Apps"),
    SERVICE_WORKER("service_worker", "Servicios"),
    SYSTEM("system", "Sistema")
}

data class MonitorUiState(
    val isLoading: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val systemDark: Boolean = false,
    val activeSection: AppSection = AppSection.MONITOR,
    val categoryFilter: CategoryFilter = CategoryFilter.ALL,
    val sortOrder: SortOrder = SortOrder.AUDIO_FIRST,
    val subprocessStateFilter: SubprocessStateFilter = SubprocessStateFilter.ALL,
    val searchQuery: String = "",
    val summary: ScanSummaryUi? = null,
    val statusBanner: String? = null,
    val fallbackPackage: String? = null,
    val expandedProcessPids: Set<String> = emptySet()
) {
    val isDarkTheme: Boolean
        get() = when (themeMode) {
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
}

class ProcessMonitorViewModel(application: Application) : AndroidViewModel(application) {

    private val bridge = AndroidSystemBridge(application.applicationContext)
    private val _uiState = MutableStateFlow(MonitorUiState())
    val uiState: StateFlow<MonitorUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun setSystemDark(isDark: Boolean) {
        _uiState.update { it.copy(systemDark = isDark) }
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun toggleQuickTheme() {
        _uiState.update { state ->
            val next = if (state.isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
            state.copy(themeMode = next)
        }
    }

    fun setSection(section: AppSection) {
        _uiState.update { it.copy(activeSection = section) }
    }

    fun setCategory(category: CategoryFilter) {
        _uiState.update { it.copy(categoryFilter = category) }
    }

    fun setSortOrder(order: SortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
    }

    fun setSubprocessStateFilter(filter: SubprocessStateFilter) {
        _uiState.update { it.copy(subprocessStateFilter = filter) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun navigateToCategory(section: AppSection, category: CategoryFilter) {
        _uiState.update {
            it.copy(
                activeSection = section,
                categoryFilter = category
            )
        }
    }

    fun toggleProcessExpanded(key: String) {
        _uiState.update { state ->
            val next = if (state.expandedProcessPids.contains(key)) {
                state.expandedProcessPids - key
            } else {
                state.expandedProcessPids + key
            }
            state.copy(expandedProcessPids = next)
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBanner = null, fallbackPackage = null) }
    }

    fun openUsageSettings() {
        bridge.openUsageStatsSettings()
    }

    fun openAppSettings(pkg: String) {
        bridge.openAppDetailsSettings(pkg)
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }
            val result = bridge.scanAll()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    summary = result
                )
            }
        }
    }

    fun killProcess(proc: ProcessUi) {
        viewModelScope.launch(Dispatchers.IO) {
            val feedback = bridge.killSingleProcess(proc)
            val refreshed = bridge.scanAll()
            _uiState.update {
                it.copy(
                    summary = refreshed,
                    statusBanner = feedback.message,
                    fallbackPackage = feedback.fallbackPackage
                )
            }
        }
    }

    fun killSubprocess(sub: SubprocessUi) {
        viewModelScope.launch(Dispatchers.IO) {
            val feedback = bridge.killSingleSubprocess(sub)
            val refreshed = bridge.scanAll()
            _uiState.update {
                it.copy(
                    summary = refreshed,
                    statusBanner = feedback.message,
                    fallbackPackage = feedback.fallbackPackage
                )
            }
        }
    }

    fun killCategory(category: CategoryFilter, targetKind: String) {
        val currentProcs = _uiState.value.summary?.processes ?: return
        if (category == CategoryFilter.ALL) return
        viewModelScope.launch(Dispatchers.IO) {
            val feedback = bridge.killCategory(currentProcs, category.key, targetKind)
            val refreshed = bridge.scanAll()
            _uiState.update {
                it.copy(
                    summary = refreshed,
                    statusBanner = feedback.message,
                    fallbackPackage = feedback.fallbackPackage
                )
            }
        }
    }
}
