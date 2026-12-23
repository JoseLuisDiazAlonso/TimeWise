package com.timewise.app.ui.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.timewise.app.R
import com.timewise.app.domain.model.CategoryTimeStats
import com.timewise.app.domain.model.DailyHours
import com.timewise.app.domain.model.TimeStatsPeriod
import com.timewise.app.ui.common.ResponsiveScrollableScreen

import com.timewise.app.ui.category.categoryOptionForHexOrNull
import com.timewise.app.ui.category.displayName
import com.timewise.app.ui.category.resolveCategoryColor

@Composable
fun StatisticsScreen(
    onExportClick: () -> Unit = {},
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StatisticsContent(
        uiState = uiState,
        onPeriodSelected = viewModel::onPeriodSelected,
        onExportClick = onExportClick
    )
}

@Composable
private fun StatisticsContent(
    uiState: StatisticsUiState,
    onPeriodSelected: (TimeStatsPeriod) -> Unit,
    onExportClick: () -> Unit
) {
    ResponsiveScrollableScreen {
        Column(modifier = Modifier.padding(16.dp)) {
            val selectedIndex = if (uiState.period == TimeStatsPeriod.SEMANAL) 0 else 1
            TabRow(selectedTabIndex = selectedIndex) {
                Tab(
                    selected = selectedIndex == 0,
                    onClick = { onPeriodSelected(TimeStatsPeriod.SEMANAL) },
                    text = { Text(stringResource(R.string.stats_tab_weekly)) }
                )
                Tab(
                    selected = selectedIndex == 1,
                    onClick = { onPeriodSelected(TimeStatsPeriod.MENSUAL) },
                    text = { Text(stringResource(R.string.stats_tab_monthly)) }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (uiState.isEmpty) {
                Text(
                    stringResource(R.string.stats_no_data),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            } else {
                if (uiState.period == TimeStatsPeriod.SEMANAL && uiState.dailyHours.isNotEmpty()) {
                    Text(
                        stringResource(R.string.stats_hours_by_day_title),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card {
                        Column(modifier = Modifier.padding(16.dp)) {
                            WeeklyBarChart(dailyHours = uiState.dailyHours)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                Text(
                    stringResource(R.string.stats_category_breakdown_title),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(8.dp))

                uiState.categoryStats.forEach { stat ->
                    CategoryRow(stat = stat)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onExportClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.stats_export_pdf_button))
                }
            }
        }
    }
}

@Composable
private fun WeeklyBarChart(dailyHours: List<DailyHours>) {
    val dayLabels = listOf(
        R.string.mon, R.string.tue, R.string.wed,
        R.string.thu, R.string.fri, R.string.sat, R.string.sun
    )
    val maxHours = (dailyHours.maxOfOrNull { it.hours } ?: 1f).coerceAtLeast(1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        dailyHours.forEachIndexed { index, day ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val barHeightFraction = (day.hours / maxHours).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height((100 * barHeightFraction).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    stringResource(dayLabels[index]).take(1),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun CategoryRow(stat: CategoryTimeStats) {
    val category = categoryOptionForHexOrNull(stat.categoryColorHex)
    val name = category?.displayName() ?: stringResource(R.string.category_other)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.width(12.dp).height(12.dp),
                shape = RoundedCornerShape(3.dp),
                color = resolveCategoryColor(stat.categoryColorHex)
            ) {}
            Spacer(modifier = Modifier.width(8.dp))
            Text(name, style = MaterialTheme.typography.bodyMedium)
        }
        Text("${(stat.percentage * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
    }
}