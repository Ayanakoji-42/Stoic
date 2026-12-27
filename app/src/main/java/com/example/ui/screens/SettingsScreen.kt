package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ThemeMode
import com.example.domain.model.VoiceProfile
import com.example.ui.components.EditorialDivider
import com.example.ui.components.HairlineCard
import com.example.ui.components.SectionHeader
import com.example.ui.viewmodel.StoicUiState

private val PLAYBACK_SPEEDS = listOf(0.85f, 1.0f, 1.15f, 1.25f)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: StoicUiState,
    onSetPreferredName: (String) -> Unit,
    onSetNarrationEnabled: (Boolean) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onSetVoiceProfile: (VoiceProfile) -> Unit,
    onSetAmbientBedEnabled: (Boolean) -> Unit,
    onSetMorningSchedule: (Int, Int, Boolean) -> Unit,
    onSetEveningSchedule: (Int, Int, Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetPrivacyLocalOnly: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    var showNameDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(settings.preferredName) { mutableStateOf(settings.preferredName) }
    var editingMorningTime by remember { mutableStateOf(false) }
    var editingEveningTime by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("settings_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Identity & Narration
            item(key = "identity") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.settings_identity))
                    HairlineCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        nameDraft = settings.preferredName
                                        showNameDialog = true
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("settings_preferred_name_row"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_preferred_name),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = settings.preferredName.ifBlank { "Not set" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit preferred name",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            EditorialDivider()
                            SettingsSwitchRow(
                                title = stringResource(R.string.settings_narration_enabled),
                                subtitle = "Tailor spoken greetings once audio narration is connected in Stage 2.",
                                checked = settings.narrationEnabled,
                                onCheckedChange = onSetNarrationEnabled,
                                testTag = "settings_narration_switch"
                            )
                        }
                    }
                }
            }

            // Audio Preferences
            item(key = "audio") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.settings_audio))
                    HairlineCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_voice_profile),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    VoiceProfile.entries.forEach { profile ->
                                        val selected = settings.voiceProfile == profile
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSetVoiceProfile(profile) },
                                            label = { Text(profile.label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier.testTag("voice_chip_${profile.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                            EditorialDivider()
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_playback_speed),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    PLAYBACK_SPEEDS.forEach { speed ->
                                        val selected = kotlin.math.abs(settings.playbackSpeed - speed) < 0.01f
                                        val label = if (speed == 1.0f) "1.0×" else "${speed}×"
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSetPlaybackSpeed(speed) },
                                            label = { Text(label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier.testTag("speed_chip_$speed")
                                        )
                                    }
                                }
                            }
                            EditorialDivider()
                            SettingsSwitchRow(
                                title = stringResource(R.string.settings_ambient_bed),
                                subtitle = "Subtle room tone reserved for Stage 2 audio playback.",
                                checked = settings.ambientBedEnabled,
                                onCheckedChange = onSetAmbientBedEnabled,
                                testTag = "settings_ambient_switch"
                            )
                        }
                    }
                }
            }

            // Daily Schedules
            item(key = "schedules") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.settings_schedules))
                    HairlineCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ScheduleRow(
                                title = stringResource(R.string.settings_morning_ritual),
                                formattedTime = settings.formattedMorningTime,
                                enabled = settings.morningReminderEnabled,
                                onToggle = {
                                    onSetMorningSchedule(
                                        settings.morningHour,
                                        settings.morningMinute,
                                        it
                                    )
                                },
                                onEditTime = { editingMorningTime = true },
                                tagPrefix = "morning"
                            )
                            EditorialDivider()
                            ScheduleRow(
                                title = stringResource(R.string.settings_evening_review),
                                formattedTime = settings.formattedEveningTime,
                                enabled = settings.eveningReminderEnabled,
                                onToggle = {
                                    onSetEveningSchedule(
                                        settings.eveningHour,
                                        settings.eveningMinute,
                                        it
                                    )
                                },
                                onEditTime = { editingEveningTime = true },
                                tagPrefix = "evening"
                            )
                            EditorialDivider()
                            Text(
                                text = "Stage 1 saves your preferred times locally. System alarm delivery activates in Stage 2.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            // Appearance
            item(key = "appearance") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.settings_appearance))
                    HairlineCard(modifier = Modifier.fillMaxWidth()) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = settings.themeMode == mode
                                val label = when (mode) {
                                    ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
                                    ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
                                    ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSetThemeMode(mode) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Notifications & Privacy
            item(key = "notifications_privacy") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.settings_notifications))
                    HairlineCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Practice reminders",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Preference saved now; notification scheduling will be wired in Stage 2.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.notificationsEnabled,
                                onCheckedChange = onSetNotificationsEnabled,
                                modifier = Modifier.testTag("settings_notifications_switch")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    SectionHeader(title = stringResource(R.string.settings_privacy))
                    HairlineCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Keep journal local-only",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Reflections, saved lessons, and practice history remain on this device inside Room and DataStore.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.privacyLocalOnly,
                                onCheckedChange = onSetPrivacyLocalOnly,
                                modifier = Modifier.testTag("settings_privacy_switch")
                            )
                        }
                    }
                }
            }

            item(key = "stage_note") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "STOIC · Foundation (Stage 1)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Less consumption. More contemplation. More action.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text(stringResource(R.string.settings_preferred_name)) },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("Preferred name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preferred_name_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetPreferredName(nameDraft.trim())
                        showNameDialog = false
                    },
                    modifier = Modifier.testTag("preferred_name_save_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (editingMorningTime) {
        val pickerState = rememberTimePickerState(
            initialHour = settings.morningHour,
            initialMinute = settings.morningMinute
        )
        AlertDialog(
            onDismissRequest = { editingMorningTime = false },
            title = { Text(stringResource(R.string.settings_morning_ritual)) },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetMorningSchedule(
                            pickerState.hour,
                            pickerState.minute,
                            settings.morningReminderEnabled
                        )
                        editingMorningTime = false
                    },
                    modifier = Modifier.testTag("morning_time_confirm_button")
                ) {
                    Text("Set Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingMorningTime = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (editingEveningTime) {
        val pickerState = rememberTimePickerState(
            initialHour = settings.eveningHour,
            initialMinute = settings.eveningMinute
        )
        AlertDialog(
            onDismissRequest = { editingEveningTime = false },
            title = { Text(stringResource(R.string.settings_evening_review)) },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetEveningSchedule(
                            pickerState.hour,
                            pickerState.minute,
                            settings.eveningReminderEnabled
                        )
                        editingEveningTime = false
                    },
                    modifier = Modifier.testTag("evening_time_confirm_button")
                ) {
                    Text("Set Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingEveningTime = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun ScheduleRow(
    title: String,
    formattedTime: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onEditTime: () -> Unit,
    tagPrefix: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(
                onClick = onEditTime,
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                modifier = Modifier.testTag("${tagPrefix}_time_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = "Change $title time",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            modifier = Modifier.testTag("${tagPrefix}_schedule_switch")
        )
    }
}
