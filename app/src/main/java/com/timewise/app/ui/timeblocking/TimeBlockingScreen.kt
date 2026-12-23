// com/timewise/app/ui/timeblocking/TimeBlockingScreen.kt

package com.timewise.app.ui.timeblocking

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.timewise.app.R
import com.timewise.app.ui.timeblocking.components.DailyTimeGrid
import com.timewise.app.ui.timeblocking.components.TimeBlockItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeBlockingScreen(
    viewModel: TimeBlockingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showForm by remember { mutableStateOf(false) }
    var editingBlock by remember { mutableStateOf<TimeBlockUiModel?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val errorText = uiState.errorMessageRes?.let { stringResource(it) }
    LaunchedEffect(errorText) {
        errorText?.let { message ->
            coroutineScope.launch { snackbarHostState.showSnackbar(message) }
            viewModel.onErrorMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.time_blocking_title)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingBlock = null
                showForm = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.time_blocking_add_block))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            DateSelector(
                selectedDate = uiState.selectedDate,
                onPreviousDay = { viewModel.onDateSelected(uiState.selectedDate.minusDays(1)) },
                onNextDay = { viewModel.onDateSelected(uiState.selectedDate.plusDays(1)) }
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                DailyTimeGrid(modifier = Modifier.fillMaxSize())

                // Ancho disponible para los bloques, descontando la columna de horas.
                val trackWidth = maxWidth - TimeGridConstants.HOUR_LABEL_WIDTH_DP.dp

                uiState.timeBlocks.forEach { block ->
                    val columnWidth = trackWidth / block.columnCount
                    val xOffset = TimeGridConstants.HOUR_LABEL_WIDTH_DP.dp + columnWidth * block.columnIndex

                    TimeBlockItem(
                        block = block,
                        xOffset = xOffset,
                        columnWidth = columnWidth,
                        onClick = {
                            editingBlock = it
                            showForm = true
                        }
                    )
                }
            }
        }
    }

    if (showForm) {
        TimeBlockFormBottomSheet(
            initialBlock = editingBlock,
            onDismiss = { showForm = false },
            onConfirm = { title, start, end, colorHex ->
                val current = editingBlock
                if (current == null) {
                    viewModel.onCreateBlock(title, start, end, colorHex)
                } else {
                    viewModel.onUpdateBlock(current.id, title, start, end, colorHex)
                }
                showForm = false
            },
            onDelete = {
                editingBlock?.let { viewModel.onDeleteBlock(it) }
                showForm = false
            }
        )
    }
}

@Composable
private fun DateSelector(
    selectedDate: java.time.LocalDate,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit
) {
    Row(modifier = Modifier.padding(8.dp)) {
        IconButton(onClick = onPreviousDay) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = null)
        }
        Text(
            text = selectedDate.toString(),
            modifier = Modifier.padding(top = 12.dp)
        )
        IconButton(onClick = onNextDay) {
            Icon(Icons.Filled.ChevronRight, contentDescription = null)
        }
    }
}