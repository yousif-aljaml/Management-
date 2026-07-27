package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VoucherEntity
import com.example.ui.components.ArabicFormatters
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.viewmodel.WellViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VouchersScreen(
    viewModel: WellViewModel,
    onOpenAddVoucher: () -> Unit
) {
    val vouchers by viewModel.vouchers.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: الكل, 1: سندات قبض, 2: سندات صرف
    var voucherForPreview by remember { mutableStateOf<VoucherEntity?>(null) }
    var voucherToDelete by remember { mutableStateOf<VoucherEntity?>(null) }

    val filteredVouchers = remember(vouchers, selectedTab) {
        when (selectedTab) {
            1 -> vouchers.filter { it.type == "RECEIPT" }
            2 -> vouchers.filter { it.type == "PAYMENT" }
            else -> vouchers
        }
    }

    val context = LocalContext.current

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenAddVoucher,
                icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "إصدار سند جديد") },
                text = { Text("إصدار سند جديد") },
                containerColor = Color(0xFFD97706),
                contentColor = Color.White,
                modifier = Modifier.testTag("add_voucher_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Tab Row
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("جميع السندات (${vouchers.size})", fontSize = 13.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("سندات قبض", fontSize = 13.sp, color = EmeraldGreen) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("سندات صرف", fontSize = 13.sp, color = CoralRed) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredVouchers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد سندات مسجلة في هذا القائمة",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredVouchers, key = { it.id }) { voucher ->
                        VoucherCard(
                            voucher = voucher,
                            onClick = { voucherForPreview = voucher },
                            onDelete = { voucherToDelete = voucher }
                        )
                    }
                }
            }
        }
    }

    // Voucher Official Document Preview Dialog
    voucherForPreview?.let { voucher ->
        val isReceipt = voucher.type == "RECEIPT"
        val headerColor = if (isReceipt) EmeraldGreen else CoralRed
        val typeTitle = if (isReceipt) "سند قبض رسمي" else "سند صرف رسمي"

        AlertDialog(
            onDismissRequest = { voucherForPreview = null },
            title = null,
            text = {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Official Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "إدارة مشروع آبار المياه",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = typeTitle,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headerColor
                                )
                            }
                            Surface(
                                color = headerColor.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "رقم: ${voucher.voucherNumber}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headerColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = "📅 التاريخ: ${ArabicFormatters.formatDate(voucher.date)}", fontSize = 12.sp)
                        if (voucher.clientName.isNotBlank()) {
                            Text(text = "👤 اسم العميل / الجهة: ${voucher.clientName}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(text = "🏷️ التصنيف: ${voucher.category}", fontSize = 12.sp)
                        Text(
                            text = "💳 طريقة الدفع: " + when (voucher.paymentMethod) {
                                "CASH" -> "نقداً"
                                "BANK" -> "تحويل بانكي"
                                else -> "شيك بانكي"
                            },
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Amount Container Box
                        Surface(
                            color = headerColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "المبلغ الإجمالي المدفوع", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = ArabicFormatters.formatCurrency(voucher.amount),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headerColor
                                )
                            }
                        }

                        if (voucher.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = "📝 البيان / السبب: ${voucher.notes}", fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "توقيع المستقبل / إدارة البئر: ....................",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val shareText = """
                            📄 $typeTitle
                            رقم السند: ${voucher.voucherNumber}
                            التاريخ: ${ArabicFormatters.formatDate(voucher.date)}
                            العميل: ${voucher.clientName.ifBlank { "عام" }}
                            المبلغ: ${ArabicFormatters.formatCurrency(voucher.amount)}
                            طريقة الدفع: ${voucher.paymentMethod}
                            البيان: ${voucher.notes}
                        """.trimIndent()
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "مشاركة السند عبر"))
                    }
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة السند")
                }
            },
            dismissButton = {
                TextButton(onClick = { voucherForPreview = null }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Delete Voucher Dialog
    voucherToDelete?.let { voucher ->
        AlertDialog(
            onDismissRequest = { voucherToDelete = null },
            title = { Text("حذف السند") },
            text = { Text("هل أنت تأكد من رغبتك في إلغاء وحذف السند رقم \"${voucher.voucherNumber}\"؟") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteVoucher(voucher)
                        voucherToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRed)
                ) {
                    Text("تأكيد الحذف", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { voucherToDelete = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
fun VoucherCard(
    voucher: VoucherEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val isReceipt = voucher.type == "RECEIPT"
    val color = if (isReceipt) EmeraldGreen else CoralRed
    val badgeTitle = if (isReceipt) "سند قبض" else "سند صرف"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("voucher_item_${voucher.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = color.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = badgeTitle,
                            color = color,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "#${voucher.voucherNumber}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = ArabicFormatters.formatCurrency(voucher.amount),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (voucher.clientName.isNotBlank()) {
                Text(
                    text = "العميل: ${voucher.clientName}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "التصنيف: ${voucher.category} | ${ArabicFormatters.formatShortDate(voucher.date)}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (voucher.notes.isNotBlank()) {
                Text(
                    text = "البيان: ${voucher.notes}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "اضغط لمعاينة وتصدير السند",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "حذف",
                        tint = CoralRed.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
