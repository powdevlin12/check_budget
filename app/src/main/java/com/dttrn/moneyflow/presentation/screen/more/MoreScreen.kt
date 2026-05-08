package com.dttrn.moneyflow.presentation.screen.more

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MoreMenuItem(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val badge: String? = null,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    onNavigateToWallets: () -> Unit,
    onNavigateToSubscriptions: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToRecurring: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val menuItems = listOf(
        MoreMenuItem(Icons.Outlined.AccountBalanceWallet, "Quản lý ví", "Tiền mặt, ngân hàng, ví điện tử", onClick = onNavigateToWallets),
        MoreMenuItem(Icons.Outlined.Refresh, "Subscription", "Theo dõi các dịch vụ định kỳ", onClick = onNavigateToSubscriptions),
        MoreMenuItem(Icons.Outlined.CalendarMonth, "Lịch chi tiêu", "Xem giao dịch theo ngày", onClick = onNavigateToCalendar),
        MoreMenuItem(Icons.Outlined.Loop, "Giao dịch định kỳ", "Tự động ghi lại định kỳ", onClick = onNavigateToRecurring),
        MoreMenuItem(Icons.Outlined.Category, "Danh mục", "Tùy chỉnh danh mục chi tiêu", onClick = onNavigateToCategories),
        MoreMenuItem(Icons.Outlined.Settings, "Cài đặt", "Ngôn ngữ, tiền tệ, thông báo", onClick = onNavigateToSettings),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Thêm", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Công cụ & Cài đặt", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        ) {
            item { AppInfoCard() }
            item { Spacer(Modifier.height(20.dp)) }
            item { MenuSection("Tài chính", menuItems.take(2)) }
            item { Spacer(Modifier.height(12.dp)) }
            item { MenuSection("Công cụ", menuItems.drop(2).take(2)) }
            item { Spacer(Modifier.height(12.dp)) }
            item { MenuSection("Tùy chỉnh", menuItems.drop(4)) }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun AppInfoCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF004F4F), Color(0xFF00325A), Color(0xFF1A0050))))
    ) {
        Row(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("MoneyFlow", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text("Quản lý ngân sách thông minh", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.65f))
                Spacer(Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(alpha = 0.15f)) {
                    Text("v1.0.0 · Phiên bản mới nhất", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
            Text("🚀", fontSize = 44.sp)
        }
    }
}

@Composable
private fun MenuSection(title: String, items: List<MoreMenuItem>) {
    Column {
        Text(
            title.uppercase(), style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp, modifier = Modifier.padding(start = 4.dp).padding(bottom = 6.dp)
        )
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Column {
                items.forEachIndexed { index, item ->
                    MenuRow(item = item)
                    if (index < items.size - 1) {
                        HorizontalDivider(modifier = Modifier.padding(start = 70.dp, end = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuRow(item: MoreMenuItem) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { item.onClick() }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (item.badge != null) { Badge { Text(item.badge) }; Spacer(Modifier.width(6.dp)) }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(20.dp))
    }
}
