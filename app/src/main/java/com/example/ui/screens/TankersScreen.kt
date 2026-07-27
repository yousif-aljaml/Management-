package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TankerEntity
import com.example.ui.components.ArabicFormatters
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.viewmodel.WellViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TankersScreen(
    viewModel: WellViewModel,
    onOpenAddDelivery: () -> Unit,
    onOpenAddTanker: () -> Unit
) {
    val tankers by viewModel.tankers.collectAsState()
    val deliveries by viewModel.deliveries.collectAsState()

    var selectedTankerForDetail by remember { mutableStateOf<TankerEntity?>(null) }
    var editingTanker by remember { mutableStateOf<TankerEntity?>(null) }
    var tankerToDelete by remember { mutableStateOf<TankerEntity?>(null) }

    val context = LocalContext.current

    Scaffold(
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = onOpenAddTanker,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.testTag("add_tanker_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "إضافة وايت جديد")
                }
                Spacer(modifier = Modifier.height(8.dp))
                ExtendedFloatingActionButton(
                    onClick = onOpenAddDelivery,
                    icon = { Icon(Icons.Default.LocalShipping, contentDescription = "تسجيل نقلة") },
                    text = { Text("تسجيل نقلة مياه") },
                    containerColor = Color(0xFF0D9488),
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_delivery_fab")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Tanker Fleet Header Summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFCCFBF1)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = Color(0xFF0D9488),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "أسطول صهاريج وايتات البئر",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF0F766E)
                        )
                        Text(
                            text = "إجمالي الوايتات: ${tankers.size} | نقلات منفذة: ${deliveries.size}",
                            fontSize = 12.sp,
                            color = Color(0xFF115E59)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (tankers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "لا توجد صهاريج مضافة حالياً",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(tankers, key = { it.id }) { tanker ->
                        TankerCard(
                            tanker = tanker,
                            onCardClick = { selectedTankerForDetail = tanker },
                            onCallDriver = {
                                if (tanker.phone.isNotBlank()) {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${tanker.phone}"))
                                    context.startActivity(intent)
                                }
                            },
                            onStatusChange = { newStatus ->
                                viewModel.updateTanker(tanker.copy(status = newStatus))
                            },
                            onEditClick = { editingTanker = tanker },
                            onDeleteClick = { tankerToDelete = tanker }
                        )
                    }
                }
            }
        }
    }

    // Tanker Detail & Trips Dialog
    selectedTankerForDetail?.let { tanker ->
        val tankerDeliveries = deliveries.filter { it.tankerId == tanker.id }
        val totalVolumeDelivered = tankerDeliveries.sumOf { it.volumeLiters }
        val totalRevenueGenerated = tankerDeliveries.sumOf { it.price }

        AlertDialog(
            onDismissRequest = { selectedTankerForDetail = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = Color(0xFF0D9488),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "سجل الوايت: ${tanker.plateNumber}", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(text = "👤 اسم السائق: ${tanker.driverName}")
                    Text(text = "📱 رقم الهاتف: ${tanker.phone.ifBlank { "غير محدد" }}")
                    Text(text = "💧 سعة الخزان: ${ArabicFormatters.formatVolume(tanker.capacityLiters)}")
                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "إجمالي الردود المنفذة: ${tankerDeliveries.size} نقلة",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "إجمالي كميات المياه: ${ArabicFormatters.formatVolume(totalVolumeDelivered)}",
                                fontSize = 12.sp
                            )
                            Text(
                                text = "إجمالي الإيرادات: ${ArabicFormatters.formatCurrency(totalRevenueGenerated)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "آخر رحلات هذا الوايت:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))

                    if (tankerDeliveries.isEmpty()) {
                        Text(
                            text = "لم يتم تسجيل رحلات لهذا الوايت بعد",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.heightIn(max = 180.dp)
                        ) {
                            tankerDeliveries.take(5).forEach { del ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "📍 ${del.clientName} (${ArabicFormatters.formatVolume(del.volumeLiters)})",
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = ArabicFormatters.formatCurrency(del.price),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTankerForDetail = null }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Edit Tanker Dialog
    editingTanker?.let { tanker ->
        var driverName by remember { mutableStateOf(tanker.driverName) }
        var plateNumber by remember { mutableStateOf(tanker.plateNumber) }
        var phone by remember { mutableStateOf(tanker.phone) }
        var capacityText by remember { mutableStateOf(tanker.capacityLiters.toString()) }

        AlertDialog(
            onDismissRequest = { editingTanker = null },
            title = { Text("تعديل بيانات الوايت") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = driverName,
                        onValueChange = { driverName = it },
                        label = { Text("اسم السائق") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = plateNumber,
                        onValueChange = { plateNumber = it },
                        label = { Text("رقم اللوحة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("رقم جوال السائق") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = capacityText,
                        onValueChange = { capacityText = it },
                        label = { Text("سعة الوايت باللتر") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cap = capacityText.toIntOrNull() ?: tanker.capacityLiters
                        if (driverName.isNotBlank() && plateNumber.isNotBlank()) {
                            viewModel.updateTanker(
                                tanker.copy(
                                    driverName = driverName,
                                    plateNumber = plateNumber,
                                    phone = phone,
                                    capacityLiters = cap
                                )
                            )
                            editingTanker = null
                        }
                    }
                ) {
                    Text("حفظ التعديلات")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTanker = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Delete Tanker Confirmation Dialog
    tankerToDelete?.let { tanker ->
        AlertDialog(
            onDismissRequest = { tankerToDelete = null },
            title = { Text("حذف الوايت") },
            text = { Text("هل أنت تأكد من رغبتك في حذف الوايت \"${tanker.plateNumber}\"؟") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTanker(tanker)
                        tankerToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRed)
                ) {
                    Text("تأكيد الحذف", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { tankerToDelete = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
fun TankerCard(
    tanker: TankerEntity,
    onCardClick: () -> Unit,
    onCallDriver: () -> Unit,
    onStatusChange: (String) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val statusColor = when (tanker.status) {
        "AVAILABLE" -> EmeraldGreen
        "BUSY" -> Color(0xFFD97706)
        else -> CoralRed
    }

    val statusText = when (tanker.status) {
        "AVAILABLE" -> "متاح للتعبئة"
        "BUSY" -> "في مهمة توصيل"
        else -> "تحت الصيانة"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .testTag("tanker_item_${tanker.id}"),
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
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFCCFBF1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = Color(0xFF0D9488)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "وايت رقم: ${tanker.plateNumber}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "السائق: ${tanker.driverName}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "السعة: ${ArabicFormatters.formatVolume(tanker.capacityLiters)}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "إجمالي النقلات: ${tanker.totalTrips} رد",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row {
                    if (tanker.phone.isNotBlank()) {
                        IconButton(onClick = onCallDriver) {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = "اتصال بالسائق",
                                tint = EmeraldGreen
                            )
                        }
                    }
                    IconButton(onClick = onEditClick) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "تعديل",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "حذف",
                            tint = CoralRed.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Status Switch Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = tanker.status == "AVAILABLE",
                    onClick = { onStatusChange("AVAILABLE") },
                    label = { Text("متاح", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = tanker.status == "BUSY",
                    onClick = { onStatusChange("BUSY") },
                    label = { Text("في مهمة", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = tanker.status == "MAINTENANCE",
                    onClick = { onStatusChange("MAINTENANCE") },
                    label = { Text("صيانة", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
