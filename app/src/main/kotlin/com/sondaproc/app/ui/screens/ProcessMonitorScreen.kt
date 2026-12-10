package com.sondaproc.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sondaproc.app.AppSection
import com.sondaproc.app.CategoryFilter
import com.sondaproc.app.MonitorUiState
import com.sondaproc.app.ProcessUi
import com.sondaproc.app.ScanSummaryUi
import com.sondaproc.app.SortOrder
import com.sondaproc.app.SubprocessStateFilter
import com.sondaproc.app.SubprocessUi
import com.sondaproc.app.ThemeMode
import com.sondaproc.app.ui.icons.VectorIcons
import com.sondaproc.app.ui.theme.LocalSondaColors

@Composable
fun ProcessMirrorApp(
    state: MonitorUiState,
    onToggleQuickTheme: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onRefresh: () -> Unit,
    onSelectSection: (AppSection) -> Unit,
    onSelectCategory: (CategoryFilter) -> Unit,
    onSelectSortOrder: (SortOrder) -> Unit,
    onSelectSubprocessState: (SubprocessStateFilter) -> Unit,
    onNavigateToCategory: (AppSection, CategoryFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleExpand: (String) -> Unit,
    onKillProcess: (ProcessUi) -> Unit,
    onKillSubprocess: (SubprocessUi) -> Unit,
    onKillCategoryProcesses: (CategoryFilter) -> Unit,
    onKillCategorySubprocesses: (CategoryFilter) -> Unit,
    onOpenUsageSettings: () -> Unit,
    onOpenAppSettings: (String) -> Unit,
    onDismissBanner: () -> Unit
) {
    val colors = LocalSondaColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primarySoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = VectorIcons.ProcessMirrorLogo,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "ProcessMirror",
                        color = colors.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = state.activeSection.label,
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BorderlessIconButton(
                    icon = if (state.isDarkTheme) VectorIcons.SunSoft else VectorIcons.MoonSoft,
                    containerColor = colors.surfaceMuted,
                    iconTint = colors.textPrimary,
                    onClick = onToggleQuickTheme
                )
                BorderlessIconButton(
                    icon = VectorIcons.RefreshScan,
                    containerColor = colors.primarySoft,
                    iconTint = colors.primary,
                    onClick = onRefresh
                )
            }
        }

        // Global Action Feedback Banner
        if (state.statusBanner != null) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                FeedbackBanner(
                    message = state.statusBanner,
                    fallbackPackage = state.fallbackPackage,
                    onOpenAppSettings = onOpenAppSettings,
                    onDismiss = onDismissBanner
                )
            }
        }

        // Active Section Content
        Box(modifier = Modifier.weight(1f)) {
            when (state.activeSection) {
                AppSection.MONITOR -> MonitorOverviewScreen(
                    state = state,
                    onNavigateToCategory = onNavigateToCategory,
                    onKillCategoryProcesses = onKillCategoryProcesses,
                    onOpenUsageSettings = onOpenUsageSettings
                )
                AppSection.PROCESSES -> ProcessesListScreen(
                    state = state,
                    onSelectCategory = onSelectCategory,
                    onSelectSortOrder = onSelectSortOrder,
                    onSearchChange = onSearchChange,
                    onToggleExpand = onToggleExpand,
                    onKillProcess = onKillProcess,
                    onKillSubprocess = onKillSubprocess,
                    onKillCategoryProcesses = onKillCategoryProcesses,
                    onKillCategorySubprocesses = onKillCategorySubprocesses,
                    onOpenAppSettings = onOpenAppSettings
                )
                AppSection.SUBPROCESSES -> SubprocessesListScreen(
                    state = state,
                    onSelectCategory = onSelectCategory,
                    onSelectSubprocessState = onSelectSubprocessState,
                    onSearchChange = onSearchChange,
                    onKillSubprocess = onKillSubprocess,
                    onKillCategorySubprocesses = onKillCategorySubprocesses,
                    onOpenAppSettings = onOpenAppSettings
                )
                AppSection.SETTINGS -> SettingsScreen(
                    state = state,
                    onSetThemeMode = onSetThemeMode,
                    onOpenUsageSettings = onOpenUsageSettings,
                    onRefresh = onRefresh
                )
            }
        }

        // Borderless Bottom Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppSection.entries.forEach { section ->
                val selected = state.activeSection == section
                val icon = when (section) {
                    AppSection.MONITOR -> VectorIcons.DashboardPulse
                    AppSection.PROCESSES -> VectorIcons.CpuChip
                    AppSection.SUBPROCESSES -> VectorIcons.SubprocessTree
                    AppSection.SETTINGS -> VectorIcons.SettingsSliders
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.primarySoft else Color.Transparent)
                        .clickable { onSelectSection(section) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) colors.primary else colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = section.label,
                        color = if (selected) colors.primary else colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MonitorOverviewScreen(
    state: MonitorUiState,
    onNavigateToCategory: (AppSection, CategoryFilter) -> Unit,
    onKillCategoryProcesses: (CategoryFilter) -> Unit,
    onOpenUsageSettings: () -> Unit
) {
    val colors = LocalSondaColors.current
    val summary = state.summary

    if (state.isLoading && summary == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = colors.primary, strokeWidth = 2.5.dp)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (summary != null && (summary.isMusicPlayingGlobally || summary.audioSuspects > 0)) {
            item {
                AudioAlertCard(
                    isMusicPlaying = summary.isMusicPlayingGlobally,
                    audioSuspects = summary.audioSuspects,
                    onInspectAudio = { onNavigateToCategory(AppSection.PROCESSES, CategoryFilter.AUDIO_MEDIA) },
                    onCloseAllAudio = { onKillCategoryProcesses(CategoryFilter.AUDIO_MEDIA) }
                )
            }
        }

        if (summary != null && !summary.hasUsageStatsPermission) {
            item {
                UsageAccessCard(onOpenSettings = onOpenUsageSettings)
            }
        }

        if (summary != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        modifier = Modifier.weight(1f),
                        icon = VectorIcons.CpuChip,
                        value = summary.totalProcesses.toString(),
                        label = "Procesos",
                        bg = colors.surface,
                        tint = colors.primary
                    )
                    MetricTile(
                        modifier = Modifier.weight(1f),
                        icon = VectorIcons.SubprocessTree,
                        value = summary.totalSubprocesses.toString(),
                        label = "Subprocesos",
                        bg = colors.surface,
                        tint = colors.secondary
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        modifier = Modifier.weight(1f),
                        icon = VectorIcons.AudioWave,
                        value = summary.audioSuspects.toString(),
                        label = "Sospechosos Audio",
                        bg = if (summary.audioSuspects > 0) colors.warningSoft else colors.surface,
                        tint = if (summary.audioSuspects > 0) colors.warning else colors.textSecondary
                    )
                    MetricTile(
                        modifier = Modifier.weight(1f),
                        icon = VectorIcons.AppGrid,
                        value = "${summary.totalMemoryKb / 1024} MB",
                        label = "Memoria medida",
                        bg = colors.surface,
                        tint = colors.primary
                    )
                }
            }

            item {
                Text(
                    text = "Resumen por categoría",
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            val categories = listOf(
                CategoryFilter.AUDIO_MEDIA,
                CategoryFilter.BACKGROUND_APP,
                CategoryFilter.SERVICE_WORKER,
                CategoryFilter.SYSTEM
            )
            items(categories) { cat ->
                CategoryOverviewCard(
                    category = cat,
                    summary = summary,
                    onOpenProcesses = { onNavigateToCategory(AppSection.PROCESSES, cat) },
                    onOpenSubprocesses = { onNavigateToCategory(AppSection.SUBPROCESSES, cat) },
                    onCloseCategory = { onKillCategoryProcesses(cat) }
                )
            }
        }
    }
}

@Composable
private fun CategoryOverviewCard(
    category: CategoryFilter,
    summary: ScanSummaryUi,
    onOpenProcesses: () -> Unit,
    onOpenSubprocesses: () -> Unit,
    onCloseCategory: () -> Unit
) {
    val colors = LocalSondaColors.current
    val procCount = summary.processes.count { it.category == category.key }
    val subCount = summary.processes.sumOf { p -> p.subprocesses.count { it.category == category.key } }

    val (icon, tint, softBg) = when (category) {
        CategoryFilter.AUDIO_MEDIA -> Triple(VectorIcons.AudioWave, colors.warning, colors.warningSoft)
        CategoryFilter.BACKGROUND_APP -> Triple(VectorIcons.CpuChip, colors.primary, colors.primarySoft)
        CategoryFilter.SERVICE_WORKER -> Triple(VectorIcons.ServiceGear, colors.secondary, colors.secondarySoft)
        CategoryFilter.SYSTEM -> Triple(VectorIcons.ShieldSystem, colors.textSecondary, colors.surfaceMuted)
        CategoryFilter.ALL -> Triple(VectorIcons.AppGrid, colors.primary, colors.primarySoft)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(softBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = category.label,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$procCount procesos · $subCount subprocesos",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            if (category != CategoryFilter.SYSTEM && procCount > 0) {
                BorderlessActionButton(
                    text = "Cerrar",
                    icon = VectorIcons.SweepCategory,
                    bg = colors.dangerSoft,
                    fg = colors.danger,
                    onClick = onCloseCategory
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BorderlessActionButton(
                modifier = Modifier.weight(1f),
                text = "Ver procesos",
                icon = VectorIcons.CpuChip,
                bg = colors.surfaceMuted,
                fg = colors.textPrimary,
                onClick = onOpenProcesses
            )
            BorderlessActionButton(
                modifier = Modifier.weight(1f),
                text = "Ver subprocesos",
                icon = VectorIcons.SubprocessTree,
                bg = colors.surfaceMuted,
                fg = colors.textPrimary,
                onClick = onOpenSubprocesses
            )
        }
    }
}

@Composable
private fun ProcessesListScreen(
    state: MonitorUiState,
    onSelectCategory: (CategoryFilter) -> Unit,
    onSelectSortOrder: (SortOrder) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleExpand: (String) -> Unit,
    onKillProcess: (ProcessUi) -> Unit,
    onKillSubprocess: (SubprocessUi) -> Unit,
    onKillCategoryProcesses: (CategoryFilter) -> Unit,
    onKillCategorySubprocesses: (CategoryFilter) -> Unit,
    onOpenAppSettings: (String) -> Unit
) {
    val colors = LocalSondaColors.current
    val baseList = state.summary?.processes.orEmpty().filter { proc ->
        val matchesCategory = state.categoryFilter == CategoryFilter.ALL ||
            proc.category == state.categoryFilter.key
        val q = state.searchQuery.trim().lowercase()
        val matchesQuery = q.isEmpty() ||
            proc.name.lowercase().contains(q) ||
            proc.packageName.lowercase().contains(q) ||
            proc.pid.toString().contains(q) ||
            proc.subprocesses.any { it.name.lowercase().contains(q) }
        matchesCategory && matchesQuery
    }

    val sortedProcesses = when (state.sortOrder) {
        SortOrder.AUDIO_FIRST -> baseList
        SortOrder.MEMORY_DESC -> baseList.sortedByDescending { it.memoryKb }
        SortOrder.CPU_DESC -> baseList.sortedByDescending { it.cpuTicks }
        SortOrder.NAME_ASC -> baseList.sortedBy { it.name.lowercase() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Controls Bar: Search + Dropdown Menus
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BorderlessSearchBox(
                query = state.searchQuery,
                placeholder = "Buscar proceso, paquete o PID...",
                onQueryChange = onSearchChange
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BorderlessDropdownButton(
                    modifier = Modifier.weight(1f),
                    label = state.categoryFilter.label,
                    icon = VectorIcons.AppGrid,
                    options = CategoryFilter.entries.map { it to it.label },
                    selectedOption = state.categoryFilter,
                    onSelect = onSelectCategory
                )
                BorderlessDropdownButton(
                    modifier = Modifier.weight(1f),
                    label = state.sortOrder.label,
                    icon = VectorIcons.SortBars,
                    options = SortOrder.entries.map { it to it.label },
                    selectedOption = state.sortOrder,
                    onSelect = onSelectSortOrder
                )
                if (state.categoryFilter != CategoryFilter.ALL) {
                    BatchActionDropdown(
                        category = state.categoryFilter,
                        onKillProcesses = { onKillCategoryProcesses(state.categoryFilter) },
                        onKillSubprocesses = { onKillCategorySubprocesses(state.categoryFilter) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (sortedProcesses.isEmpty()) {
                item { EmptyListBox("No hay procesos que coincidan con el filtro.") }
            } else {
                items(
                    items = sortedProcesses,
                    key = { "${it.pid}:${it.packageName}" }
                ) { proc ->
                    val expandKey = "${proc.pid}:${proc.packageName}"
                    ProcessCard(
                        process = proc,
                        expanded = state.expandedProcessPids.contains(expandKey),
                        onToggleExpand = { onToggleExpand(expandKey) },
                        onKillProcess = { onKillProcess(proc) },
                        onKillSubprocess = onKillSubprocess,
                        onOpenSettings = { onOpenAppSettings(proc.packageName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubprocessesListScreen(
    state: MonitorUiState,
    onSelectCategory: (CategoryFilter) -> Unit,
    onSelectSubprocessState: (SubprocessStateFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onKillSubprocess: (SubprocessUi) -> Unit,
    onKillCategorySubprocesses: (CategoryFilter) -> Unit,
    onOpenAppSettings: (String) -> Unit
) {
    val colors = LocalSondaColors.current
    val filteredSubprocesses = state.summary?.processes.orEmpty()
        .flatMap { it.subprocesses }
        .filter { sub ->
            val matchesCategory = state.categoryFilter == CategoryFilter.ALL ||
                sub.category == state.categoryFilter.key
            val matchesState = when (state.subprocessStateFilter) {
                SubprocessStateFilter.ALL -> true
                SubprocessStateFilter.RUNNING -> sub.state.equals("Ejecutando", ignoreCase = true)
                SubprocessStateFilter.SLEEPING -> sub.state.contains("espera", ignoreCase = true)
            }
            val q = state.searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                sub.name.lowercase().contains(q) ||
                sub.parentName.lowercase().contains(q) ||
                sub.parentPackage.lowercase().contains(q) ||
                sub.tid.toString().contains(q)
            matchesCategory && matchesState && matchesQuery
        }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BorderlessSearchBox(
                query = state.searchQuery,
                placeholder = "Buscar subproceso, hilo o TID...",
                onQueryChange = onSearchChange
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BorderlessDropdownButton(
                    modifier = Modifier.weight(1f),
                    label = state.categoryFilter.label,
                    icon = VectorIcons.AppGrid,
                    options = CategoryFilter.entries.map { it to it.label },
                    selectedOption = state.categoryFilter,
                    onSelect = onSelectCategory
                )
                BorderlessDropdownButton(
                    modifier = Modifier.weight(1f),
                    label = state.subprocessStateFilter.label,
                    icon = VectorIcons.SubprocessTree,
                    options = SubprocessStateFilter.entries.map { it to it.label },
                    selectedOption = state.subprocessStateFilter,
                    onSelect = onSelectSubprocessState
                )
                if (state.categoryFilter != CategoryFilter.ALL) {
                    BorderlessActionButton(
                        text = "Cerrar cat.",
                        icon = VectorIcons.SweepCategory,
                        bg = colors.dangerSoft,
                        fg = colors.danger,
                        onClick = { onKillCategorySubprocesses(state.categoryFilter) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredSubprocesses.isEmpty()) {
                item { EmptyListBox("No hay subprocesos que coincidan con el filtro.") }
            } else {
                items(
                    items = filteredSubprocesses,
                    key = { "${it.parentPid}:${it.tid}:${it.name}" }
                ) { sub ->
                    SubprocessCard(
                        sub = sub,
                        onKill = { onKillSubprocess(sub) },
                        onOpenParentSettings = { onOpenAppSettings(sub.parentPackage) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    state: MonitorUiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onOpenUsageSettings: () -> Unit,
    onRefresh: () -> Unit
) {
    val colors = LocalSondaColors.current
    val summary = state.summary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .padding(14.dp)
            ) {
                Text(
                    text = "Apariencia y Tema",
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Paleta suave sin bordes, sin degradados ni tonos morados o neón.",
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = state.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) colors.primarySoft else colors.surfaceMuted)
                                .clickable { onSetThemeMode(mode) }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                color = if (selected) colors.primary else colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Diagnóstico y Permisos",
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                DiagnosticRow(
                    label = "Acceso de uso (UsageStats)",
                    value = if (summary?.hasUsageStatsPermission == true) "Concedido" else "Pendiente",
                    valueColor = if (summary?.hasUsageStatsPermission == true) colors.primary else colors.warning
                )
                DiagnosticRow(
                    label = "Entradas visibles en /proc",
                    value = "${summary?.procReadableCount ?: 0}",
                    valueColor = colors.textPrimary
                )
                DiagnosticRow(
                    label = "Motor nativo",
                    value = "Rust proc_guard (JNI)",
                    valueColor = colors.primary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BorderlessActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Ajustes de acceso",
                        icon = VectorIcons.InfoOpen,
                        bg = colors.secondarySoft,
                        fg = colors.secondary,
                        onClick = onOpenUsageSettings
                    )
                    BorderlessActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Reescanear ahora",
                        icon = VectorIcons.RefreshScan,
                        bg = colors.primarySoft,
                        fg = colors.primary,
                        onClick = onRefresh
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.primarySoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = VectorIcons.ProcessMirrorLogo,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "ProcessMirror v1.0.0",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Inspector de procesos, subprocesos y audio en segundo plano",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticRow(
    label: String,
    value: String,
    valueColor: Color
) {
    val colors = LocalSondaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surfaceMuted)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = colors.textSecondary, fontSize = 12.sp)
        Text(text = value, color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun <T> BorderlessDropdownButton(
    modifier: Modifier = Modifier,
    label: String,
    icon: ImageVector,
    options: List<Pair<T, String>>,
    selectedOption: T,
    onSelect: (T) -> Unit
) {
    val colors = LocalSondaColors.current
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceMuted)
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = VectorIcons.ChevronDown,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(15.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surface
        ) {
            options.forEach { (option, title) ->
                val isSelected = option == selectedOption
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = title,
                                color = if (isSelected) colors.primary else colors.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = VectorIcons.CheckMark,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun BatchActionDropdown(
    category: CategoryFilter,
    onKillProcesses: () -> Unit,
    onKillSubprocesses: () -> Unit
) {
    val colors = LocalSondaColors.current
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(colors.dangerSoft)
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = VectorIcons.SweepCategory,
                contentDescription = null,
                tint = colors.danger,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = VectorIcons.ChevronDown,
                contentDescription = null,
                tint = colors.danger,
                modifier = Modifier.size(14.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surface
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = "Cerrar procesos (${category.label})",
                        color = colors.danger,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                },
                onClick = {
                    expanded = false
                    onKillProcesses()
                }
            )
            DropdownMenuItem(
                text = {
                    Text(
                        text = "Cerrar subprocesos (${category.label})",
                        color = colors.danger,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                },
                onClick = {
                    expanded = false
                    onKillSubprocesses()
                }
            )
        }
    }
}

@Composable
private fun BorderlessIconButton(
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun MetricTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    bg: Color,
    tint: Color
) {
    val colors = LocalSondaColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            color = colors.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun BorderlessSearchBox(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit
) {
    val colors = LocalSondaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceMuted)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = VectorIcons.SearchLens,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = colors.textSecondary,
                    fontSize = 14.sp
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = colors.textPrimary,
                    fontSize = 14.sp
                ),
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AudioAlertCard(
    isMusicPlaying: Boolean,
    audioSuspects: Int,
    onInspectAudio: () -> Unit,
    onCloseAllAudio: () -> Unit
) {
    val colors = LocalSondaColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.warningSoft)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = VectorIcons.AudioWave,
                contentDescription = null,
                tint = colors.warning,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMusicPlaying) "Audio activo en segundo plano" else "Posibles procesos de audio",
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "$audioSuspects proceso(s) multimedia o reproductores detectados",
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BorderlessActionButton(
                modifier = Modifier.weight(1f),
                text = "Inspeccionar",
                icon = VectorIcons.AudioWave,
                bg = colors.surface,
                fg = colors.textPrimary,
                onClick = onInspectAudio
            )
            BorderlessActionButton(
                modifier = Modifier.weight(1f),
                text = "Cerrar audio",
                icon = VectorIcons.PowerTerminate,
                bg = colors.dangerSoft,
                fg = colors.danger,
                onClick = onCloseAllAudio
            )
        }
    }
}

@Composable
private fun UsageAccessCard(onOpenSettings: () -> Unit) {
    val colors = LocalSondaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.secondarySoft)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Permiso de acceso de uso recomendado",
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Permite detectar apps ocultas en segundo plano.",
                color = colors.textSecondary,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        BorderlessActionButton(
            text = "Activar",
            icon = VectorIcons.InfoOpen,
            bg = colors.surface,
            fg = colors.secondary,
            onClick = onOpenSettings
        )
    }
}

@Composable
private fun FeedbackBanner(
    message: String,
    fallbackPackage: String?,
    onOpenAppSettings: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSondaColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.primarySoft)
            .padding(12.dp)
    ) {
        Text(
            text = message,
            color = colors.textPrimary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!fallbackPackage.isNullOrBlank()) {
                BorderlessActionButton(
                    text = "Forzar cierre en Ajustes",
                    icon = VectorIcons.InfoOpen,
                    bg = colors.surface,
                    fg = colors.primary,
                    onClick = { onOpenAppSettings(fallbackPackage) }
                )
            }
            BorderlessActionButton(
                text = "Ocultar",
                icon = VectorIcons.PowerTerminate,
                bg = colors.surfaceMuted,
                fg = colors.textSecondary,
                onClick = onDismiss
            )
        }
    }
}

@Composable
private fun ProcessCard(
    process: ProcessUi,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onKillProcess: () -> Unit,
    onKillSubprocess: (SubprocessUi) -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalSondaColors.current
    val catTint = when (process.category) {
        "audio_media" -> colors.warning
        "system" -> colors.textSecondary
        "service_worker" -> colors.secondary
        else -> colors.primary
    }
    val catSoft = when (process.category) {
        "audio_media" -> colors.warningSoft
        "system" -> colors.surfaceMuted
        "service_worker" -> colors.secondarySoft
        else -> colors.primarySoft
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .clickable(onClick = onToggleExpand)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(catSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (process.category) {
                        "audio_media" -> VectorIcons.AudioWave
                        "system" -> VectorIcons.ShieldSystem
                        "service_worker" -> VectorIcons.ServiceGear
                        else -> VectorIcons.CpuChip
                    },
                    contentDescription = null,
                    tint = catTint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = process.name,
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${process.packageName} · PID ${if (process.pid > 0) process.pid else "N/A"}",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (process.killable) {
                Spacer(modifier = Modifier.width(8.dp))
                BorderlessActionButton(
                    text = "Cerrar",
                    icon = VectorIcons.PowerTerminate,
                    bg = colors.dangerSoft,
                    fg = colors.danger,
                    onClick = onKillProcess
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InfoChip(
                text = "${process.subprocesses.size} subprocesos",
                bg = colors.surfaceMuted,
                fg = colors.textSecondary
            )
            if (process.memoryKb > 0) {
                InfoChip(
                    text = "${process.memoryKb / 1024} MB",
                    bg = colors.surfaceMuted,
                    fg = colors.textSecondary
                )
            }
            InfoChip(
                text = process.state,
                bg = colors.surfaceMuted,
                fg = colors.textSecondary
            )
        }

        if (!process.audioReason.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = process.audioReason,
                color = colors.warning,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Subprocesos (${process.subprocesses.size}) · Fuente: ${process.source}",
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
                if (!process.packageName.startsWith("/")) {
                    BorderlessActionButton(
                        text = "Ajustes",
                        icon = VectorIcons.InfoOpen,
                        bg = colors.surfaceMuted,
                        fg = colors.textPrimary,
                        onClick = onOpenSettings
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            process.subprocesses.take(20).forEach { sub ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceMuted)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = sub.name,
                            color = colors.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "TID ${sub.tid} · ${sub.state} · CPU ${sub.cpuTicks}",
                            color = colors.textSecondary,
                            fontSize = 10.sp
                        )
                    }
                    if (sub.killable) {
                        BorderlessActionButton(
                            text = "Cerrar",
                            icon = VectorIcons.PowerTerminate,
                            bg = colors.dangerSoft,
                            fg = colors.danger,
                            onClick = { onKillSubprocess(sub) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubprocessCard(
    sub: SubprocessUi,
    onKill: () -> Unit,
    onOpenParentSettings: () -> Unit
) {
    val colors = LocalSondaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sub.isAudioRelated) colors.warningSoft else colors.secondarySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (sub.isAudioRelated) VectorIcons.AudioWave else VectorIcons.SubprocessTree,
                    contentDescription = null,
                    tint = if (sub.isAudioRelated) colors.warning else colors.secondary,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sub.name,
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Padre: ${sub.parentName} · TID ${sub.tid} · ${sub.state}",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))
        if (sub.killable) {
            BorderlessActionButton(
                text = "Cerrar",
                icon = VectorIcons.PowerTerminate,
                bg = colors.dangerSoft,
                fg = colors.danger,
                onClick = onKill
            )
        } else if (!sub.parentPackage.startsWith("/")) {
            BorderlessActionButton(
                text = "Ajustes",
                icon = VectorIcons.InfoOpen,
                bg = colors.surfaceMuted,
                fg = colors.textSecondary,
                onClick = onOpenParentSettings
            )
        }
    }
}

@Composable
private fun BorderlessActionButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: ImageVector,
    bg: Color,
    fg: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun InfoChip(
    text: String,
    bg: Color,
    fg: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun EmptyListBox(text: String) {
    val colors = LocalSondaColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = colors.textSecondary,
            fontSize = 13.sp
        )
    }
}
