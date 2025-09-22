package com.example.animeworld.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.animeworld.data.local.SettingsRepository
import com.example.animeworld.ui.theme.ThemeStyle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: SettingsRepository,
    onBack: () -> Unit
) {
    val showImages by settings.showImagesFlow.collectAsState(initial = true)
    val themeStyle by settings.themeStyleFlow.collectAsState(initial = ThemeStyle.System.name)
    val scope = rememberCoroutineScope()

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Settings") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
        )
    }) { inner ->
        Column(Modifier.fillMaxSize().padding(inner).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Appearance", style = MaterialTheme.typography.titleMedium)
            ThemeDropdown(themeStyle = themeStyle, onSelect = { selected -> scope.launch { settings.setThemeStyle(selected) } })
            RowWithSwitch(
                title = "Show images",
                checked = showImages,
                onCheckedChange = { checked -> scope.launch { settings.setShowImages(checked) } }
            )
        }
    }
}

@Composable
private fun RowWithSwitch(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        trailingContent = { Switch(checked = checked, onCheckedChange = onCheckedChange) },
    )
    Divider()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeDropdown(themeStyle: String, onSelect: (String) -> Unit) {
    val options = ThemeStyle.entries.map { it.name }
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            readOnly = true,
            value = themeStyle,
            onValueChange = {},
            label = { Text("Theme style") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(text = { Text(opt) }, onClick = { onSelect(opt); expanded = false })
            }
        }
    }
}
