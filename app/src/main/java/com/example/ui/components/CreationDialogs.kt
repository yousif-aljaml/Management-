package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClientEntity
import com.example.data.model.TankerEntity
import com.example.data.model.VoucherType
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen

@Composable
fun AddClientDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, phone: String, address: String, notes: String, initialBalance: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var initialBalanceText by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("إضافة عميل جديد", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم العميل أو الجهة *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_client_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف / الجوال") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("العنوان / الموقع (مثال: المزرعة الشمالية)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = initialBalanceText,
                    onValueChange = { initialBalanceText = it },
                    label = { Text("الرصيد/الديون السابقة إن وجدت (ر.س)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات خاصة بالتوصيل") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bal = initialBalanceText.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank()) {
                        onConfirm(name, phone, address, notes, bal)
                    }
                },
                modifier = Modifier.testTag("dialog_save_client_button")
            ) {
                Text("حفظ العميل")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun AddTankerDialog(
    onDismiss: () -> Unit,
    onConfirm: (driverName: String, plateNumber: String, phone: String, capacity: Int) -> Unit
) {
    var driverName by remember { mutableStateOf("") }
    var plateNumber by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var capacityText by remember { mutableStateOf("12000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color(0xFF0D9488))
                Spacer(modifier = Modifier.width(8.dp))
                Text("إضافة صهريج وايت جديد", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = driverName,
                    onValueChange = { driverName = it },
                    label = { Text("اسم السائق *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = plateNumber,
                    onValueChange = { plateNumber = it },
                    label = { Text("رقم اللوحة * (مثال: أ ب ج 1234)") },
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
                    label = { Text("سعة الوايت باللتر (مثال: 12000)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cap = capacityText.toIntOrNull() ?: 10000
                    if (driverName.isNotBlank() && plateNumber.isNotBlank()) {
                        onConfirm(driverName, plateNumber, phone, cap)
                    }
                }
            ) {
                Text("إضافة الوايت")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDeliveryDialog(
    clients: List<ClientEntity>,
    tankers: List<TankerEntity>,
    onDismiss: () -> Unit,
    onConfirm: (clientId: Long, clientName: String, tankerId: Long, tankerDriverName: String, volume: Int, price: Double, isPaid: Boolean, notes: String) -> Unit
) {
    var selectedClient by remember { mutableStateOf(clients.firstOrNull()) }
    var selectedTanker by remember { mutableStateOf(tankers.firstOrNull()) }
    var volumeText by remember { mutableStateOf(selectedTanker?.capacityLiters?.toString() ?: "12000") }
    var priceText by remember { mutableStateOf("450") }
    var isPaid by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf("") }

    var clientExpanded by remember { mutableStateOf(false) }
    var tankerExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFF0284C7))
                Spacer(modifier = Modifier.width(8.dp))
                Text("تسجيل نقلة مياه وايت جديد", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Client Selector
                ExposedDropdownMenuBox(
                    expanded = clientExpanded,
                    onExpandedChange = { clientExpanded = !clientExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedClient?.name ?: "اختر العميل...",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("العميل المستلم *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = clientExpanded,
                        onDismissRequest = { clientExpanded = false }
                    ) {
                        clients.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c.name) },
                                onClick = {
                                    selectedClient = c
                                    clientExpanded = false
                                }
                            )
                        }
                    }
                }

                // Tanker Selector
                ExposedDropdownMenuBox(
                    expanded = tankerExpanded,
                    onExpandedChange = { tankerExpanded = !tankerExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedTanker?.let { "${it.driverName} (${it.plateNumber})" } ?: "اختر الوايت...",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("الوايت والناقل *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tankerExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = tankerExpanded,
                        onDismissRequest = { tankerExpanded = false }
                    ) {
                        tankers.forEach { t ->
                            DropdownMenuItem(
                                text = { Text("${t.driverName} - ${t.plateNumber}") },
                                onClick = {
                                    selectedTanker = t
                                    volumeText = t.capacityLiters.toString()
                                    tankerExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = volumeText,
                    onValueChange = { volumeText = it },
                    label = { Text("كمية المياه باللتر") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("السعر الإجمالي للنقلة (ر.س)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isPaid,
                        onCheckedChange = { isPaid = it }
                    )
                    Text(
                        text = if (isPaid) "تم التسديد نقداً (تضاف للصندوق)" else "آجل / دين على العميل",
                        fontWeight = FontWeight.Medium,
                        color = if (isPaid) EmeraldGreen else CoralRed
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات الرد أو المكان") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val client = selectedClient
                    val tanker = selectedTanker
                    val vol = volumeText.toIntOrNull() ?: 12000
                    val prc = priceText.toDoubleOrNull() ?: 0.0

                    if (client != null && tanker != null && prc > 0) {
                        onConfirm(client.id, client.name, tanker.id, tanker.driverName, vol, prc, isPaid, notes)
                    }
                }
            ) {
                Text("تسجيل النقلة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVoucherDialog(
    clients: List<ClientEntity>,
    onDismiss: () -> Unit,
    onConfirm: (type: VoucherType, clientId: Long?, clientName: String, amount: Double, category: String, paymentMethod: String, notes: String) -> Unit
) {
    var selectedType by remember { mutableStateOf(VoucherType.RECEIPT) }
    var selectedClient by remember { mutableStateOf<ClientEntity?>(null) }
    var clientNameCustom by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("توريد مياه") }
    var paymentMethod by remember { mutableStateOf("CASH") } // CASH, BANK, CHECK
    var notes by remember { mutableStateOf("") }

    var clientExpanded by remember { mutableStateOf(false) }

    val categories = if (selectedType == VoucherType.RECEIPT) {
        listOf("توريد مياه", "تسديد ديون", "تأمين خزان", "أخرى")
    } else {
        listOf("صيانة بئر", "وقود وديزل", "رواتب واجور", "كهرباء ومرافق", "قطع غيار", "أخرى")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = Color(0xFFD97706))
                Spacer(modifier = Modifier.width(8.dp))
                Text("إصدار سند جديد", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Type Selector (سند قبض vs سند صرف)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedType == VoucherType.RECEIPT,
                        onClick = {
                            selectedType = VoucherType.RECEIPT
                            category = "توريد مياه"
                        },
                        label = { Text("سند قبض (قبض مبلغ)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldGreen.copy(alpha = 0.2f)),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedType == VoucherType.PAYMENT,
                        onClick = {
                            selectedType = VoucherType.PAYMENT
                            category = "صيانة بئر"
                        },
                        label = { Text("سند صرف (صرف مبلغ)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoralRed.copy(alpha = 0.2f)),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Client Selector
                ExposedDropdownMenuBox(
                    expanded = clientExpanded,
                    onExpandedChange = { clientExpanded = !clientExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedClient?.name ?: clientNameCustom.ifBlank { "اختر العميل (اختياري)..." },
                        onValueChange = { clientNameCustom = it },
                        label = { Text("اسم العميل / الجهة") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = clientExpanded,
                        onDismissRequest = { clientExpanded = false }
                    ) {
                        clients.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c.name) },
                                onClick = {
                                    selectedClient = c
                                    clientNameCustom = c.name
                                    clientExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("المبلغ (ر.س) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "طريقة الدفع:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("CASH" to "نقداً", "BANK" to "تحويل بانكي", "CHECK" to "شيك").forEach { (method, label) ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }

                Text(text = "التصنيف:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("البيان / السبب بالتفصيل") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val finalClientName = selectedClient?.name ?: clientNameCustom
                    if (amt > 0) {
                        onConfirm(
                            selectedType,
                            selectedClient?.id,
                            finalClientName,
                            amt,
                            category,
                            paymentMethod,
                            notes
                        )
                    }
                }
            ) {
                Text("إصدار السند")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
