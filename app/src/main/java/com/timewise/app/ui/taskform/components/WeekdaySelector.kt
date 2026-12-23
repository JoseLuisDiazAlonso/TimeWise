package com.timewise.app.ui.taskform.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.timewise.app.R
import java.time.DayOfWeek

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeekdaySelector(
    selectedDays: Set<DayOfWeek>,
    onDayToggled: (DayOfWeek) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.task_repeat_days_label),
            style = MaterialTheme.typography.labelLarge
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DayOfWeek.entries.forEach { day ->
                FilterChip(
                    modifier = Modifier.testTag("weekday_option_${day.name}"),
                    selected = day in selectedDays,
                    onClick = { onDayToggled(day) },
                    label = { Text(stringResource(day.shortLabelRes())) }
                )
            }
        }
        Text(
            text = stringResource(R.string.task_repeat_days_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@StringRes
private fun DayOfWeek.shortLabelRes(): Int = when (this) {
    DayOfWeek.MONDAY -> R.string.mon
    DayOfWeek.TUESDAY -> R.string.tue
    DayOfWeek.WEDNESDAY -> R.string.wed
    DayOfWeek.THURSDAY -> R.string.thu
    DayOfWeek.FRIDAY -> R.string.fri
    DayOfWeek.SATURDAY -> R.string.sat
    DayOfWeek.SUNDAY -> R.string.sun
}