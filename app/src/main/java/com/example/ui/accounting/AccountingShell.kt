package com.example.ui.accounting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.GulerGold
import com.example.ui.theme.GulerNavyDeep

@Composable
fun AccountingShell(
    onSwitchToStore: () -> Unit,
    viewModel: AccountingViewModel = viewModel(),
) {
    var currentTab by remember { mutableIntStateOf(0) }
    var entryDialogType by remember { mutableStateOf<String?>(null) }
    var showCariDialog by remember { mutableStateOf(false) }
    var showInvoiceDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val filteredEntries by viewModel.filteredEntries.collectAsStateWithLifecycle()
    val entryFilter by viewModel.entryFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val cariler by viewModel.cariler.collectAsStateWithLifecycle()
    val cariBalances by viewModel.cariBalances.collectAsStateWithLifecycle()
    val invoices by viewModel.invoices.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    val tabs = listOf(
        Triple("Özet", Icons.Outlined.Dashboard, Icons.Filled.Dashboard),
        Triple("Defter", Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong),
        Triple("Cariler", Icons.Outlined.Groups, Icons.Filled.Groups),
        Triple("Rapor", Icons.Outlined.BarChart, Icons.Filled.BarChart),
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = GulerNavyDeep,
                    contentColor = MaterialTheme.colorScheme.surface,
                    actionColor = GulerGold,
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                windowInsets = WindowInsets.navigationBars,
            ) {
                tabs.forEachIndexed { idx, (label, outlined, filled) ->
                    val selected = currentTab == idx
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = idx },
                        icon = { Icon(if (selected) filled else outlined, contentDescription = label) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        modifier = Modifier.testTag("acc_nav_$idx"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (currentTab) {
                0 -> AccountingDashboardScreen(
                    summary = summary,
                    recentEntries = entries,
                    onQuickAddIncome = { entryDialogType = "GELIR" },
                    onQuickAddExpense = { entryDialogType = "GIDER" },
                    onQuickAddInvoice = { showInvoiceDialog = true },
                    onQuickAddCari = { showCariDialog = true },
                    onOpenLedger = { currentTab = 1 },
                    onLoadDemoData = viewModel::loadDemoData,
                    onSwitchToStore = onSwitchToStore,
                    onToggleEntryStatus = viewModel::toggleEntryStatus,
                )
                1 -> AccountingLedgerScreen(
                    entries = filteredEntries,
                    filter = entryFilter,
                    searchQuery = searchQuery,
                    onFilterChange = viewModel::setEntryFilter,
                    onSearchChange = viewModel::setSearchQuery,
                    onAddIncome = { entryDialogType = "GELIR" },
                    onAddExpense = { entryDialogType = "GIDER" },
                    onToggleStatus = viewModel::toggleEntryStatus,
                    onDelete = viewModel::deleteEntry,
                )
                2 -> AccountingCarilerInvoicesScreen(
                    cariBalances = cariBalances,
                    invoices = invoices,
                    onAddCari = { showCariDialog = true },
                    onDeleteCari = viewModel::deleteCari,
                    onAddInvoice = { showInvoiceDialog = true },
                    onMarkInvoiceCollected = viewModel::markInvoiceCollected,
                    onDeleteInvoice = viewModel::deleteInvoice,
                )
                3 -> AccountingReportsScreen(
                    summary = summary,
                    onLoadDemoData = viewModel::loadDemoData,
                    onClearAll = viewModel::clearAllAccountingData,
                )
            }
        }
    }

    entryDialogType?.let { type ->
        AddEntryDialog(
            initialType = type,
            cariler = cariler,
            onDismiss = { entryDialogType = null },
            onSave = viewModel::addEntry,
        )
    }

    if (showCariDialog) {
        AddCariDialog(
            onDismiss = { showCariDialog = false },
            onSave = viewModel::addCari,
        )
    }

    if (showInvoiceDialog) {
        AddInvoiceDialog(
            cariler = cariler,
            onDismiss = { showInvoiceDialog = false },
            onSave = viewModel::addInvoice,
        )
    }
}
