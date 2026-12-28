package com.example.ui.admin

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminRoleRecord
import com.example.data.model.InvoiceLineItem
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PublicSettings
import com.example.data.model.Quotation
import com.example.data.model.QuoteStatus
import com.example.data.model.ServiceRequest
import com.example.data.model.ServiceStatus
import com.example.data.model.UserProfile
import com.example.data.model.formatPkr
import com.example.data.model.mapInvoiceLines
import com.example.ui.components.StatusPill
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import com.example.util.PdfGenerator
import kotlinx.coroutines.launch

@Composable
fun AdminOrdersScreen(
    orders: List<Order>,
    onUpdateStatus: (Order, OrderStatus, Boolean) -> Unit,
    onCreateInvoiceFromOrder: (Order) -> Unit,
    onBack: () -> Unit
) {
    var selected by remember { mutableStateOf<Order?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AdminSubHeader("Orders Management", onBack)
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(orders, key = { it.id }) { ord ->
                Surface(
                    onClick = { selected = ord },
                    color = Color.White, shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(ord.orderNumber, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                            StatusPill(ord.status, if (ord.status == "DELIVERED" || ord.status == "CONFIRMED") "success" else "info")
                        }
                        Text("${ord.customerName}  •  ${ord.customerPhone}", style = MaterialTheme.typography.bodySmall)
                        Text("${formatPkr(ord.totalAmount)}  •  ${ord.items.size} item(s)" + if (ord.inventoryDeducted) " • Stock deducted" else "", style = MaterialTheme.typography.labelLarge, color = SkyBlue)
                    }
                }
            }
        }
    }

    selected?.let { ord ->
        var deductStock by remember { mutableStateOf(!ord.inventoryDeducted) }
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text("Order ${ord.orderNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${ord.customerName} (${ord.customerPhone})\n${ord.deliveryAddress} ${ord.city}", style = MaterialTheme.typography.bodySmall)
                    if (!ord.inventoryDeducted) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(deductStock, { deductStock = it })
                            Text("Deduct stock on Confirm/Dispatch", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    OrderStatus.entries.forEach { st ->
                        OutlinedButton(
                            onClick = { onUpdateStatus(ord, st, deductStock); selected = null },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Mark as ${st.label}") }
                    }
                    Button(
                        onClick = { onCreateInvoiceFromOrder(ord); selected = null },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Generate Invoice from Order") }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { selected = null }) { Text("Close") } }
        )
    }
}

@Composable
fun AdminQuotationsScreen(
    quotes: List<Quotation>,
    settings: PublicSettings,
    loadBitmap: suspend (String) -> Bitmap?,
    onSaveQuote: (String?, String, String, String, String, String, List<InvoiceLineItem>, Double, String, QuoteStatus, () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<Quotation?>(null) }
    var showNew by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { AdminSubHeader("Quotations", onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showNew = true }, containerColor = NavyDeep, contentColor = Color.White) {
                Icon(Icons.Rounded.Add, "New quotation")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(quotes, key = { it.id }) { q ->
                Surface(
                    onClick = { editing = q; showNew = true },
                    color = Color.White, shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${q.quoteNumber} • ${q.projectTitle}", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                            Text("${q.customerName}  •  ${q.customerPhone}", style = MaterialTheme.typography.bodySmall)
                            Text(if (q.totalAmount > 0) formatPkr(q.totalAmount) else "Awaiting Pricing", style = MaterialTheme.typography.labelLarge, color = SkyBlue)
                            StatusPill(q.status, if (q.status == "ISSUED" || q.status == "ACCEPTED") "success" else "info", modifier = Modifier.padding(top = 4.dp))
                        }
                        IconButton(onClick = {
                            scope.launch {
                                val logo = if (settings.logoMediaId.isNotBlank()) loadBitmap(settings.logoMediaId) else null
                                val file = PdfGenerator.generateAndShareQuotationPdf(context, q, settings, logo)
                                PdfGenerator.sharePdf(context, file, "Quotation ${q.quoteNumber}")
                            }
                        }) { Icon(Icons.Rounded.Share, "Share Quote PDF", tint = SkyBlue) }
                    }
                }
            }
        }
    }

    if (showNew) {
        val q = editing
        var custName by remember(q) { mutableStateOf(q?.customerName.orEmpty()) }
        var custPhone by remember(q) { mutableStateOf(q?.customerPhone.orEmpty()) }
        var projTitle by remember(q) { mutableStateOf(q?.projectTitle.orEmpty()) }
        var reqs by remember(q) { mutableStateOf(q?.requirements.orEmpty()) }
        var validUntil by remember(q) { mutableStateOf(q?.validUntil.orEmpty()) }
        var discountStr by remember(q) { mutableStateOf((q?.discount ?: 0.0).toString()) }
        var lineDesc by remember { mutableStateOf("") }
        var linePrice by remember { mutableStateOf("") }
        var lines by remember(q) { mutableStateOf(q?.let { mapInvoiceLines(it.items) } ?: emptyList()) }

        AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text(if (q == null) "Create Quotation" else "Edit ${q.quoteNumber}") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(380.dp)) {
                    item { OutlinedTextField(custName, { custName = it }, label = { Text("Customer Name") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(custPhone, { custPhone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(projTitle, { projTitle = it }, label = { Text("Project Title") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(validUntil, { validUntil = it }, label = { Text("Valid Until") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(reqs, { reqs = it }, label = { Text("Scope / Notes") }, modifier = Modifier.fillMaxWidth()) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(lineDesc, { lineDesc = it }, label = { Text("Item") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(linePrice, { linePrice = it }, label = { Text("PKR") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(0.6f))
                            IconButton(onClick = {
                                val pr = linePrice.toDoubleOrNull() ?: 0.0
                                if (lineDesc.isNotBlank() && pr > 0) {
                                    lines = lines + InvoiceLineItem(lineDesc, 1.0, pr)
                                    lineDesc = ""; linePrice = ""
                                }
                            }) { Icon(Icons.Rounded.Add, "Add line") }
                        }
                    }
                    items(lines.size) { i ->
                        val l = lines[i]
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("${l.description} — ${formatPkr(l.amount)}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { lines = lines.filterIndexed { idx, _ -> idx != i } }) { Icon(Icons.Rounded.Delete, "Remove") }
                        }
                    }
                    item { OutlinedTextField(discountStr, { discountStr = it }, label = { Text("Discount PKR") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth()) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveQuote(q?.id, q?.userId.orEmpty(), custName, custPhone, projTitle, reqs, lines, discountStr.toDoubleOrNull() ?: 0.0, validUntil, QuoteStatus.ISSUED) {
                        showNew = false
                    }
                }) { Text("Save & Issue") }
            },
            dismissButton = { TextButton(onClick = { showNew = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminServicesScreen(
    requests: List<ServiceRequest>,
    onUpdateTicket: (String, ServiceStatus, String) -> Unit,
    onBack: () -> Unit
) {
    var active by remember { mutableStateOf<ServiceRequest?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AdminSubHeader("Service & Complaints", onBack)
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(requests, key = { it.id }) { req ->
                Surface(
                    onClick = { active = req },
                    color = Color.White, shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("${req.ticketNumber} • ${req.requestType}", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                            StatusPill(req.status, if (req.status == "RESOLVED") "success" else "warning")
                        }
                        Text("${req.customerName} (${req.customerPhone}) — ${req.serviceCategory}", style = MaterialTheme.typography.bodySmall, color = SkyBlue)
                        Text(req.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    active?.let { req ->
        var notes by remember(req) { mutableStateOf(req.adminNotes) }
        AlertDialog(
            onDismissRequest = { active = null },
            title = { Text("Update ${req.ticketNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(notes, { notes = it }, label = { Text("Technician / Admin Notes") }, modifier = Modifier.fillMaxWidth())
                    ServiceStatus.entries.forEach { st ->
                        OutlinedButton(onClick = { onUpdateTicket(req.id, st, notes); active = null }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Text("Set ${st.label}")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { active = null }) { Text("Close") } }
        )
    }
}

@Composable
fun AdminCustomersStaffScreen(
    customers: List<UserProfile>,
    staff: List<AdminRoleRecord>,
    onGrantStaff: (String, String, String, String) -> Unit,
    onRevokeStaff: (String) -> Unit,
    onBack: () -> Unit
) {
    var uidInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AdminSubHeader("Customers & Staff Roles", onBack)
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text("Authorized Staff (${staff.size})", style = MaterialTheme.typography.titleMedium, color = NavyDeep) }
            items(staff, key = { it.id }) { s ->
                Surface(color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.displayName.ifBlank { s.email }, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                            Text("${s.email}  •  ${s.role}", style = MaterialTheme.typography.bodySmall, color = SkyBlue)
                        }
                        IconButton(onClick = { onRevokeStaff(s.uid) }) { Icon(Icons.Rounded.Delete, "Revoke access", tint = MaterialTheme.colorScheme.error) }
                    }
                }
            }
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Grant Staff Access", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                        OutlinedTextField(uidInput, { uidInput = it }, label = { Text("User Firebase UID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(emailInput, { emailInput = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(nameInput, { nameInput = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Button(onClick = {
                            onGrantStaff(uidInput, emailInput, nameInput, "STAFF")
                            uidInput = ""; emailInput = ""; nameInput = ""
                        }, enabled = uidInput.isNotBlank() && emailInput.contains("@"), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Text("Grant Staff Role")
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text("Registered Customers (${customers.size})", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
            }
            items(customers, key = { it.id }) { c ->
                Surface(color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(c.displayName, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                        Text("${c.email}  •  ${c.phone.ifBlank { "No phone" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("UID: ${c.userId}", style = MaterialTheme.typography.labelSmall, color = SkyBlue)
                    }
                }
            }
        }
    }
}
