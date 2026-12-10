package com.sondaproc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sondaproc.app.ui.screens.ProcessMirrorApp
import com.sondaproc.app.ui.theme.SondaProcTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ProcessMonitorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val systemDark = isSystemInDarkTheme()
            LaunchedEffect(systemDark) {
                viewModel.setSystemDark(systemDark)
            }
            val state by viewModel.uiState.collectAsState()

            SondaProcTheme(darkTheme = state.isDarkTheme) {
                ProcessMirrorApp(
                    state = state,
                    onToggleQuickTheme = viewModel::toggleQuickTheme,
                    onSetThemeMode = viewModel::setThemeMode,
                    onRefresh = viewModel::refresh,
                    onSelectSection = viewModel::setSection,
                    onSelectCategory = viewModel::setCategory,
                    onSelectSortOrder = viewModel::setSortOrder,
                    onSelectSubprocessState = viewModel::setSubprocessStateFilter,
                    onNavigateToCategory = viewModel::navigateToCategory,
                    onSearchChange = viewModel::setSearchQuery,
                    onToggleExpand = viewModel::toggleProcessExpanded,
                    onKillProcess = viewModel::killProcess,
                    onKillSubprocess = viewModel::killSubprocess,
                    onKillCategoryProcesses = { cat -> viewModel.killCategory(cat, "processes") },
                    onKillCategorySubprocesses = { cat -> viewModel.killCategory(cat, "subprocesses") },
                    onOpenUsageSettings = viewModel::openUsageSettings,
                    onOpenAppSettings = viewModel::openAppSettings,
                    onDismissBanner = viewModel::dismissBanner
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }
}
