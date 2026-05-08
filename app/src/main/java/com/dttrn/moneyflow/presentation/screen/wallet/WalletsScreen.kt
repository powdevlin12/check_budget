package com.dttrn.moneyflow.presentation.screen.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dttrn.moneyflow.domain.model.Wallet
import com.dttrn.moneyflow.domain.model.WalletType
import com.dttrn.moneyflow.presentation.component.AmountInputField
import com.dttrn.moneyflow.presentation.component.MoneyText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletsScreen(
    onBack: () -> Unit,
    viewModel: WalletsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Quản lý ví",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            "${uiState.wallets.size} ví đang hoạt động",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddDialog() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm ví")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total balance hero
            item {
                TotalBalanceCard(totalBalance = uiState.totalBalance)
            }

            if (uiState.wallets.isNotEmpty()) {
                item {
                    Text(
                        "Danh sách ví",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )
                }
            }

            items(uiState.wallets, key = { it.id }) { wallet ->
                WalletCard(
                    wallet = wallet,
                    onDelete = { viewModel.deleteWallet(wallet.id) }
                )
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    // Add wallet dialog
    if (uiState.showAddDialog) {
        AddWalletDialog(
            state = formState,
            onNameChange = { viewModel.updateName(it) },
            onIconChange = { viewModel.updateIcon(it) },
            onTypeChange = { viewModel.updateType(it) },
            onBalanceChange = { viewModel.updateBalance(it) },
            onSave = { viewModel.saveWallet() },
            onDismiss = { viewModel.hideAddDialog() }
        )
    }
}

@Composable
private fun TotalBalanceCard(totalBalance: Long) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF004F4F),
                        Color(0xFF003060),
                        Color(0xFF1A0050)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "🏦 Tổng tài sản",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.65f),
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            )
            Spacer(Modifier.height(10.dp))
            MoneyText(
                amount = totalBalance,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "trên tất cả ví",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.45f)
            )
        }
    }
}

@Composable
private fun WalletCard(wallet: Wallet, onDelete: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val (gradientColors, contentColor) = walletGradient(wallet.type)

    Surface(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Colored left accent bar
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(72.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                    .background(Brush.verticalGradient(gradientColors))
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(gradientColors.first().copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(wallet.icon, fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            wallet.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = gradientColors.first().copy(alpha = 0.1f)
                        ) {
                            Text(
                                walletTypeLabel(wallet.type),
                                style = MaterialTheme.typography.labelSmall,
                                color = gradientColors.last(),
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MoneyText(
                        amount = wallet.balance,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (wallet.balance >= 0) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
                    )
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Xóa",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Xóa ví?", fontWeight = FontWeight.Bold) },
            text = { Text("Ví \"${wallet.name}\" sẽ bị ẩn. Giao dịch vẫn được giữ.") },
            confirmButton = {
                Button(
                    onClick = { onDelete(); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Xóa", fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Hủy") } },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun AddWalletDialog(
    state: AddWalletFormState,
    onNameChange: (String) -> Unit,
    onIconChange: (String) -> Unit,
    onTypeChange: (WalletType) -> Unit,
    onBalanceChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val walletIcons = listOf("💵", "🏦", "💳", "💴", "💎", "🏧", "👛", "💼")
    val walletTypes = listOf(
        WalletType.CASH to "Tiền mặt",
        WalletType.BANK to "Ngân hàng",
        WalletType.E_WALLET to "Ví điện tử",
        WalletType.SAVINGS to "Tiết kiệm"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Thêm ví mới",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Icon row
                Column {
                    Text(
                        "Chọn biểu tượng",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(walletIcons.size) { i ->
                            FilterChip(
                                selected = state.icon == walletIcons[i],
                                onClick = { onIconChange(walletIcons[i]) },
                                label = { Text(walletIcons[i], fontSize = 20.sp) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text("Tên ví") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                // Wallet type chips
                Column {
                    Text(
                        "Loại ví",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(walletTypes.size) { i ->
                            FilterChip(
                                selected = state.type == walletTypes[i].first,
                                onClick = { onTypeChange(walletTypes[i].first) },
                                label = { Text(walletTypes[i].second, style = MaterialTheme.typography.labelMedium) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }

                AmountInputField(
                    value = state.initialBalance,
                    onValueChange = onBalanceChange,
                    label = "Số dư ban đầu"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = state.isValid,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Tạo ví", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

private fun walletGradient(type: WalletType): Pair<List<Color>, Color> = when (type) {
    WalletType.CASH -> listOf(Color(0xFF2E7D32), Color(0xFF43A047)) to Color(0xFF2E7D32)
    WalletType.BANK -> listOf(Color(0xFF1565C0), Color(0xFF1976D2)) to Color(0xFF1565C0)
    WalletType.E_WALLET -> listOf(Color(0xFF6A1B9A), Color(0xFF8E24AA)) to Color(0xFF6A1B9A)
    WalletType.SAVINGS -> listOf(Color(0xFFE65100), Color(0xFFF57C00)) to Color(0xFFE65100)
    WalletType.INVESTMENT -> listOf(Color(0xFF00695C), Color(0xFF00897B)) to Color(0xFF00695C)
}

private fun walletTypeLabel(type: WalletType) = when (type) {
    WalletType.CASH -> "Tiền mặt"
    WalletType.BANK -> "Ngân hàng"
    WalletType.E_WALLET -> "Ví điện tử"
    WalletType.SAVINGS -> "Tiết kiệm"
    WalletType.INVESTMENT -> "Đầu tư"
}