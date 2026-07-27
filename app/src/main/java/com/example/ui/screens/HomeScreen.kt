package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ArabicFormatters
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.CoralRed
import com.example.ui.viewmodel.WellViewModel

data class MainMenuItem(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val badgeValue: String,
    val primaryColor: Color,
    val containerColor: Color
)

@Composable
fun HomeScreen(
    viewModel: WellViewModel,
    onNavigateToSection: (String) -> Unit,
    onOpenNewDelivery: () -> Unit,
    onOpenNewVoucher: () -> Unit,
    onOpenNewClient: () -> Unit
) {
    val totalCashBalance by viewModel.totalCashBalance.collectAsState()
    val totalWaterLiters by viewModel.totalWaterLiters.collectAsState()
    val totalClientDebts by viewModel.totalClientDebts.collectAsState()
    val clients by viewModel.clients.collectAsState()
    val tankers by viewModel.tankers.collectAsState()
    val vouchers by viewModel.vouchers.collectAsState()

    val menuItems = listOf(
        MainMenuItem(
            id = "clients",
            title = "العملاء",
            description = "إدارة بيانات العملاء والديون",
            icon = Icons.Default.People,
            badgeValue = "${clients.size} عميل",
            primaryColor = Color(0xFF0284C7),
            containerColor = Color(0xFFE0F2FE)
        ),
        MainMenuItem(
            id = "tankers",
            title = "الوايتات",
            description = "أسطول صهاريج المياه والرحلات",
            icon = Icons.Default.LocalShipping,
            badgeValue = "${tankers.size} وايت",
            primaryColor = Color(0xFF0D9488),
            containerColor = Color(0xFFCCFBF1)
        ),
        MainMenuItem(
            id = "reports",
            title = "تقارير",
            description = "تقارير المبيعات والمؤشرات",
            icon = Icons.Default.Assessment,
            badgeValue = "شاملة",
            primaryColor = Color(0xFF7C3AED),
            containerColor = Color(0xFFEDE9FE)
        ),
        MainMenuItem(
            id = "vault",
            title = "الصندوق",
            description = "سيولة البئر وحركة المقبوضات",
            icon = Icons.Default.AccountBalanceWallet,
            badgeValue = ArabicFormatters.formatCurrency(totalCashBalance),
            primaryColor = Color(0xFF059669),
            containerColor = Color(0xFFD1FAE5)
        ),
        MainMenuItem(
            id = "vouchers",
            title = "سند",
            description = "سندات القبض والصرف الرسمية",
            icon = Icons.Default.ReceiptLong,
            badgeValue = "${vouchers.size} سند",
            primaryColor = Color(0xFFD97706),
            containerColor = Color(0xFFFEF3C7)
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        // Hero Header Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_banner_card"),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_well_1785182714900),
                        contentDescription = "صورة مشروع البئر",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.2f),
                                        Color.Black.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Surface(
                            color = Color(0xFF0284C7).copy(alpha = 0.85f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "نظام إدارة آبار المياه الحديث",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "مرحباً بك في تطبيق إدارة الآبار",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "متابعة دقيقة للمبيعات، المقبوضات، الصندوق، والعملاء",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Quick Stats Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Vault Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToSection("vault") },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = EmeraldGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "رصيد الصندوق",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = ArabicFormatters.formatCurrency(totalCashBalance),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    }
                }

                // Total Water Volume
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToSection("reports") },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = Color(0xFF0284C7),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "إجمالي التوريد",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = ArabicFormatters.formatVolume(totalWaterLiters),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Quick Operations Row
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "عمليات سريعة",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        QuickActionButton(
                            icon = Icons.Default.LocalShipping,
                            label = "نقلة مياه",
                            badgeColor = Color(0xFF0284C7),
                            onClick = onOpenNewDelivery
                        )
                        QuickActionButton(
                            icon = Icons.Default.ReceiptLong,
                            label = "سند جديد",
                            badgeColor = Color(0xFFD97706),
                            onClick = onOpenNewVoucher
                        )
                        QuickActionButton(
                            icon = Icons.Default.PersonAdd,
                            label = "إضافة عميل",
                            badgeColor = Color(0xFF059669),
                            onClick = onOpenNewClient
                        )
                    }
                }
            }
        }

        // 5 Core Sections Header
        item {
            Text(
                text = "الأقسام الرئيسية للتطبيق",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Grid of 5 Sections
        items(items = menuItems.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (item in pair) {
                    Box(modifier = Modifier.weight(1f)) {
                        MainSectionCard(
                            item = item,
                            onClick = { onNavigateToSection(item.id) }
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Debts Notice Card if client debts > 0
        if (totalClientDebts > 0) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToSection("clients") },
                    colors = CardDefaults.cardColors(containerColor = CoralRed.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CoralRed.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingDown,
                                contentDescription = null,
                                tint = CoralRed
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مستحقات وذمم العملاء",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoralRed
                            )
                            Text(
                                text = "إجمالي ديون العملاء المتبقية: ${ArabicFormatters.formatCurrency(totalClientDebts)}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = CoralRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainSectionCard(
    item: MainMenuItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable { onClick() }
            .testTag("menu_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(item.containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.primaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Surface(
                    color = item.containerColor,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = item.badgeValue,
                        color = item.primaryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column {
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(badgeColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = badgeColor,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
