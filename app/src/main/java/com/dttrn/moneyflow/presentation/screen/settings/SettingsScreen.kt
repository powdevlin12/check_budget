package com.dttrn.moneyflow.presentation.screen.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // CSV export launcher
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) viewModel.exportCsv(uri)
    }

    // Show snackbar on messages
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cài đặt ⚙️", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // ── Appearance ──────────────────────────────────
            item { SectionHeader("🎨 Giao diện") }

            item {
                SettingsCard {
                    SwitchRow(
                        icon = Icons.Outlined.DarkMode,
                        title = "Giao diện tối",
                        subtitle = "Sử dụng Dark Theme",
                        checked = uiState.useDarkTheme,
                        onCheckedChange = { viewModel.setDarkTheme(it) }
                    )
                }
            }

            // ── Currency ──────────────────────────────────────
            item { SectionHeader("💱 Tiền tệ") }

            item {
                SettingsCard {
                    val currencies = listOf("VND", "USD", "EUR", "JPY", "SGD")
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = uiState.currency,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Đơn vị tiền tệ") },
                            leadingIcon = { Icon(Icons.Outlined.CurrencyExchange, null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            currencies.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c) },
                                    onClick = { viewModel.setCurrency(c); expanded = false }
                                )
                            }
                        }
                    }
                }
            }

            // ── Notifications ─────────────────────────────────
            item { SectionHeader("🔔 Thông báo") }

            item {
                SettingsCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Nhắc nhở trước khi gia hạn (ngày)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1, 3, 5, 7).forEach { days ->
                                FilterChip(
                                    selected = uiState.notifyDaysBefore == days,
                                    onClick = { viewModel.setNotifyDays(days) },
                                    label = { Text("$days ngày") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // ── Monthly reset ────────────────────────────────
            item { SectionHeader("📅 Chu kỳ tháng") }

            item {
                SettingsCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ngày reset quỹ hàng tháng", style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1, 5, 10, 15, 20, 25).forEach { day ->
                                FilterChip(
                                    selected = uiState.monthlyResetDay == day,
                                    onClick = { viewModel.setResetDay(day) },
                                    label = { Text(day.toString()) }
                                )
                            }
                        }
                    }
                }
            }

            // ── Data management ────────────────────────────────
            item { SectionHeader("💾 Dữ liệu") }

            item {
                SettingsCard {
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        // Export CSV
                        ClickableRow(
                            icon = Icons.Outlined.FileUpload,
                            title = "Xuất dữ liệu (CSV)",
                            subtitle = "Tải xuống toàn bộ giao dịch tháng này",
                            onClick = {
                                val date = SimpleDateFormat("yyyyMM", Locale.getDefault()).format(Date())
                                exportLauncher.launch("moneyflow_$date.csv")
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                        ClickableRow(
                            icon = Icons.Outlined.Share,
                            title = "Chia sẻ ứng dụng",
                            subtitle = "Giới thiệu MoneyFlow với bạn bè",
                            onClick = { /* share intent */ }
                        )
                    }
                }
            }

            // ── About ─────────────────────────────────────────
            item { SectionHeader("ℹ️ Thông tin") }

            item {
                SettingsCard {
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        InfoRow("Phiên bản", "1.0.0")
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                        InfoRow("Nền tảng", "Android (Jetpack Compose)")
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                        InfoRow("Tác giả", "MoneyFlow Team")
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

// ─────────────────────────────────────────
//  Shared UI components
// ─────────────────────────────────────────
@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), content = content)
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ClickableRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
