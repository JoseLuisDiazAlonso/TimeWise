package com.timewise.app.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.timewise.app.R
import com.timewise.app.domain.model.AppLanguage

import com.timewise.app.ui.common.ResponsiveScrollableScreen
import kotlinx.coroutines.launch

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCategories: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? android.app.Activity
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        ResponsiveScrollableScreen(modifier = Modifier.padding(padding)) {
            Column {
                SettingsSectionHeader(stringResource(R.string.settings_section_language))
                AppLanguage.entries.forEach { language ->
                    LanguageOptionRow(
                        language = language,
                        selected = uiState.language == language,
                        onClick = {
                            scope.launch {
                                viewModel.selectLanguage(language)
                                // Mismo motivo que en el onboarding: en este dispositivo
                                // el sistema no recompone solo tras cambiar el locale.
                                // Forzamos recreate() solo cuando ya terminó de persistirse.
                                activity?.recreate()
                            }
                        }
                    )
                }

                HorizontalDivider()
                SettingsSectionHeader(stringResource(R.string.settings_section_notifications))
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_notifications_enabled),
                    checked = uiState.notificationsEnabled,
                    onCheckedChange = viewModel::onNotificationsToggled
                )
                if (uiState.systemNotificationsBlocked) {
                    TextButton(onClick = {
                        context.startActivity(viewModel.openSystemNotificationSettings(context))
                    }) {
                        Text(stringResource(R.string.settings_notifications_blocked_action))
                    }
                }
                HorizontalDivider()
                SettingsSectionHeader(stringResource(R.string.settings_section_categories))
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_edit_categories),
                    onClick = onNavigateToCategories
                )
            }
        }
    }
}

@Composable
private fun SettingsNavigationRow(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null
        )
    }
}