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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AssemblyStatus
import com.example.data.model.BomComponentItem
import com.example.data.model.ComponentCostBucket
import com.example.data.model.Invoice
import com.example.data.model.InvoiceLineItem
import com.example.data.model.Order
import com.example.data.model.PlantAssembly
import com.example.data.model.PricingSettings
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.ProductCost
import com.example.data.model.PublicSettings
import com.example.data.model.formatPkr
import com.example.data.model.mapBomComponents
import com.example.data.model.mapInvoiceLines
import com.example.data.model.mapOrderItems
import com.example.ui.components.AdminSecurityNotice
import com.example.ui.components.StatusPill
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import com.example.util.PdfGenerator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminInvoicesScreen(
    invoices: List<Invoice>,
    products: List<Product>,
    prefillOrder: Order?,
    settings: PublicSettings,
    pricingSettings: PricingSettings,
    loadBitmap: suspend (String) -> Bitmap?,
    onSaveInvoice: (String?, String, String, String, String, String, String, String, String, List<InvoiceLineItem>, Double, Double, Double, String, (String) -> Unit) -> Unit,
    onRecordPayment: (Invoice, Double) -> Unit,
    onClearPrefill: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showEditor by remember(prefillOrder) { mutableStateOf(prefillOrder != null) }
    var editing by remember { mutableStateOf<Invoice?>(null) }
    var paymentTarget by remember { mutableStateOf<Invoice?>(null) }

    Scaffold(
        topBar = { AdminSubHeader("Invoices & Payments", onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showEditor = true }, containerColor = NavyDeep, contentColor = Color.White) {
                Icon(Icons.Rounded.Add, "Create invoice")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    "Note: Customer invoices never show internal purchase prices or profit margins. JazzCash QR displays only when enabled in Payment Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(invoices, key = { it.id }) { inv ->
                Surface(
                    onClick = { paymentTarget = inv },
                    color = Color.White, shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${inv.invoiceNumber} • ${inv.customerName}", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                            Text("${inv.invoiceDate}  •  Total: ${formatPkr(inv.grandTotal)}  •  Due: ${formatPkr(inv.balanceDue)}", style = MaterialTheme.typography.bodySmall)
                            StatusPill(inv.paymentStatus, when (inv.paymentStatus) { "PAID" -> "success"; "PARTIAL" -> "warning"; else -> "error" }, modifier = Modifier.padding(top = 4.dp))
                        }
                        IconButton(onClick = {
                            scope.launch {
                                val logo = if (settings.logoMediaId.isNotBlank()) loadBitmap(settings.logoMediaId) else null
                                val qr = if (settings.jazzCashQrEnabled && settings.jazzCashQrMediaId.isNotBlank()) loadBitmap(settings.jazzCashQrMediaId) else null
                                val file = PdfGenerator.generateAndShareInvoicePdf(context, inv, settings, logo, qr)
                                PdfGenerator.sharePdf(context, file, "Invoice ${inv.invoiceNumber}")
                            }
                        }) { Icon(Icons.Rounded.Share, "Share Invoice PDF", tint = SkyBlue) }
                    }
                }
            }
        }
    }

    paymentTarget?.let { inv ->
        var paidStr by remember(inv) { mutableStateOf(inv.grandTotal.toString()) }
        AlertDialog(
            onDismissRequest = { paymentTarget = null },
            title = { Text("Payment: ${inv.invoiceNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Grand Total: ${formatPkr(inv.grandTotal)}\nCurrent Paid: ${formatPkr(inv.amountPaid)}\nBalance Due: ${formatPkr(inv.balanceDue)}", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(paidStr, { paidStr = it }, label = { Text("Total Amount Received (PKR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    OutlinedButton(onClick = {
                        editing = inv; paymentTarget = null; showEditor = true
                    }, modifier = Modifier.fillMaxWidth()) { Text("Edit Invoice Items") }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRecordPayment(inv, paidStr.toDoubleOrNull() ?: 0.0)
                    paymentTarget = null
                }) { Text("Save Payment") }
            },
            dismissButton = { TextButton(onClick = { paymentTarget = null }) { Text("Close") } }
        )
    }

    if (showEditor) {
        val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
        val inv = editing
        var custName by remember(inv, prefillOrder) { mutableStateOf(inv?.customerName ?: prefillOrder?.customerName.orEmpty()) }
        var custPhone by remember(inv, prefillOrder) { mutableStateOf(inv?.customerPhone ?: prefillOrder?.customerPhone.orEmpty()) }
        var custAddr by remember(inv, prefillOrder) { mutableStateOf(inv?.customerAddress ?: prefillOrder?.deliveryAddress.orEmpty()) }
        var invDate by remember(inv) { mutableStateOf(inv?.invoiceDate ?: today) }
        var dueDate by remember(inv) { mutableStateOf(inv?.dueDate.orEmpty()) }
        var discountStr by remember(inv) { mutableStateOf((inv?.discount ?: 0.0).toString()) }
        var paidStr by remember(inv) { mutableStateOf((inv?.amountPaid ?: 0.0).toString()) }
        var notes by remember(inv) { mutableStateOf(inv?.notes.orEmpty()) }
        var lines by remember(inv, prefillOrder) {
            mutableStateOf(
                when {
                    inv != null -> mapInvoiceLines(inv.lineItems)
                    prefillOrder != null -> mapOrderItems(prefillOrder.items).map { InvoiceLineItem(it.name, it.qty.toDouble(), it.unitPrice) }
                    else -> emptyList()
                }
            )
        }
        var addDesc by remember { mutableStateOf("") }
        var addQty by remember { mutableStateOf("1") }
        var addPrice by remember { mutableStateOf("") }
        var isService by remember { mutableStateOf(false) }
        var prodMenu by remember { mutableStateOf(false) }

        val subtotal = lines.sumOf { it.amount }
        val disc = discountStr.toDoubleOrNull() ?: 0.0
        val tax = (subtotal - disc).coerceAtLeast(0.0) * (pricingSettings.taxPercent / 100.0)
        val grand = (subtotal - disc + tax).coerceAtLeast(0.0)

        ModalBottomSheet(
            onDismissRequest = { showEditor = false; onClearPrefill() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Text(if (inv == null) "Create Branded Invoice" else "Edit ${inv.invoiceNumber}", style = MaterialTheme.typography.headlineSmall, color = NavyDeep) }
                item { OutlinedTextField(custName, { custName = it }, label = { Text("Customer Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item { OutlinedTextField(custPhone, { custPhone = it }, label = { Text("Phone *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item { OutlinedTextField(custAddr, { custAddr = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(invDate, { invDate = it }, label = { Text("Invoice Date") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(dueDate, { dueDate = it }, label = { Text("Due Date") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
                item {
                    HorizontalDivider()
                    Text("Add Product or Service Charge", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(isService, { isService = it }); Text("Service Charge (Installation/Labour/Repair/Transport)", style = MaterialTheme.typography.bodySmall)
                    }
                    if (!isService) {
                        ExposedDropdownMenuBox(expanded = prodMenu, onExpandedChange = { prodMenu = it }) {
                            OutlinedTextField(addDesc, { addDesc = it }, label = { Text("Pick Product or Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(prodMenu) }, modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryEditable))
                            ExposedDropdownMenu(expanded = prodMenu, onDismissRequest = { prodMenu = false }) {
                                products.take(25).forEach { p ->
                                    DropdownMenuItem(text = { Text("${p.name} (${formatPkr(p.sellingPrice)})") }, onClick = {
                                        addDesc = p.name; addPrice = p.sellingPrice.toString(); prodMenu = false
                                    })
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(addDesc, { addDesc = it }, label = { Text("e.g. Installation Charges, Labour, Inspection") }, modifier = Modifier.fillMaxWidth())
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(addQty, { addQty = it }, label = { Text("Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(0.5f))
                        OutlinedTextField(addPrice, { addPrice = it }, label = { Text("Unit PKR") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        Button(onClick = {
                            val q = addQty.toDoubleOrNull() ?: 1.0
                            val p = addPrice.toDoubleOrNull() ?: 0.0
                            if (addDesc.isNotBlank() && q > 0 && p >= 0) {
                                lines = lines + InvoiceLineItem(addDesc, q, p, isService)
                                addDesc = ""; addQty = "1"; addPrice = ""
                            }
                        }, modifier = Modifier.height(48.dp)) { Text("Add") }
                    }
                }
                items(lines.size) { i ->
                    val l = lines[i]
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("${if (l.isService) "[Svc] " else ""}${l.description} (${l.qty}×${formatPkr(l.unitPrice)}) = ${formatPkr(l.amount)}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { lines = lines.filterIndexed { idx, _ -> idx != i } }) { Icon(Icons.Rounded.Delete, "Remove") }
                    }
                }
                item {
                    HorizontalDivider()
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(discountStr, { discountStr = it }, label = { Text("Discount PKR") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(paidStr, { paidStr = it }, label = { Text("Amount Paid") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(notes, { notes = it }, label = { Text("Invoice Notes") }, modifier = Modifier.fillMaxWidth())
                    Text("Grand Total: ${formatPkr(grand)}  (incl. Tax ${formatPkr(tax)})", style = MaterialTheme.typography.titleMedium, color = SkyBlue, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = {
                            onSaveInvoice(
                                inv?.id, inv?.userId ?: prefillOrder?.userId.orEmpty(),
                                inv?.invoiceNumber.orEmpty(), invDate, dueDate,
                                inv?.orderId ?: prefillOrder?.id.orEmpty(),
                                custName, custPhone, custAddr, lines, disc, tax, paidStr.toDoubleOrNull() ?: 0.0, notes
                            ) {
                                showEditor = false; onClearPrefill()
                            }
                        },
                        enabled = custName.isNotBlank() && lines.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) { Text("Save Invoice") }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBomScreen(
    assemblies: List<PlantAssembly>,
    products: List<Product>,
    costs: Map<String, ProductCost>,
    settings: PublicSettings,
    loadBitmap: suspend (String) -> Bitmap?,
    onSaveAssembly: (String?, Boolean, String, String, String, String, String, String, String, String, String, AssemblyStatus, List<BomComponentItem>, Double, Double, Double, Boolean, Boolean, () -> Unit) -> Unit,
    onDeleteAssembly: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<PlantAssembly?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { AdminSubHeader("Plant Assembly Records (BOM)", onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showEditor = true }, containerColor = NavyDeep, contentColor = Color.White) {
                Icon(Icons.Rounded.Add, "New BOM record")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { AdminSecurityNotice("Confidential Internal Module — Plant BOM, component purchase costs, and assembly totals are strictly Admin-only.") }
            items(assemblies, key = { it.id }) { bom ->
                Surface(
                    onClick = { editing = bom; showEditor = true },
                    color = Color.White, shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${bom.plantCode} • ${bom.plantName}", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                            Text("${bom.plantCapacity}  •  ${bom.components.size} component(s)", style = MaterialTheme.typography.bodySmall)
                            Text("Total Cost: ${formatPkr(bom.totalAssemblyCost)}", style = MaterialTheme.typography.titleSmall, color = SkyBlue, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(bom.status, if (bom.status == "COMPLETED" || bom.status == "DELIVERED") "success" else "info")
                                if (bom.inventoryDeducted) StatusPill("Stock Deducted", "warning")
                            }
                        }
                        IconButton(onClick = {
                            scope.launch {
                                val logo = if (settings.logoMediaId.isNotBlank()) loadBitmap(settings.logoMediaId) else null
                                val file = PdfGenerator.generateAndShareBomPdf(context, bom, settings, logo)
                                PdfGenerator.sharePdf(context, file, "BOM ${bom.plantCode}")
                            }
                        }) { Icon(Icons.Rounded.Share, "Export BOM PDF", tint = SkyBlue) }
                    }
                }
            }
        }
    }

    if (showEditor) {
        val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
        val b = editing
        var code by remember(b) { mutableStateOf(b?.plantCode.orEmpty()) }
        var name by remember(b) { mutableStateOf(b?.plantName.orEmpty()) }
        var category by remember(b) { mutableStateOf(ProductCategory.fromKey(b?.plantCategory ?: ProductCategory.COMMERCIAL_RO.key)) }
        var capacity by remember(b) { mutableStateOf(b?.plantCapacity.orEmpty()) }
        var model by remember(b) { mutableStateOf(b?.plantModel.orEmpty()) }
        var customer by remember(b) { mutableStateOf(b?.customerName.orEmpty()) }
        var orderNo by remember(b) { mutableStateOf(b?.orderNumber.orEmpty()) }
        var notes by remember(b) { mutableStateOf(b?.technicalNotes.orEmpty()) }
        var status by remember(b) { mutableStateOf(AssemblyStatus.fromRaw(b?.status ?: AssemblyStatus.DRAFT.name)) }
        var statusMenu by remember { mutableStateOf(false) }

        var labourStr by remember(b) { mutableStateOf((b?.labourCost ?: 0.0).toString()) }
        var transportStr by remember(b) { mutableStateOf((b?.transportationCost ?: 0.0).toString()) }
        var otherStr by remember(b) { mutableStateOf((b?.otherExpenses ?: 0.0).toString()) }
        var deductToggle by remember(b) { mutableStateOf(b?.deductFromInventory ?: true) }
        var allowNeg by remember { mutableStateOf(false) }
        var comps by remember(b) { mutableStateOf(b?.let { mapBomComponents(it.components) } ?: emptyList()) }

        var cProdId by remember { mutableStateOf("") }
        var cName by remember { mutableStateOf("") }
        var cCode by remember { mutableStateOf("") }
        var cQty by remember { mutableStateOf("1") }
        var cCost by remember { mutableStateOf("") }
        var cBucket by remember { mutableStateOf(ComponentCostBucket.OTHER) }
        var compMenu by remember { mutableStateOf(false) }
        var bucketMenu by remember { mutableStateOf(false) }

        val matTotal = comps.sumOf { it.total }
        val grandCost = matTotal + (labourStr.toDoubleOrNull() ?: 0.0) + (transportStr.toDoubleOrNull() ?: 0.0) + (otherStr.toDoubleOrNull() ?: 0.0)

        ModalBottomSheet(
            onDismissRequest = { showEditor = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Text(if (b == null) "New Plant Assembly (BOM)" else "Edit ${b.plantCode}", style = MaterialTheme.typography.headlineSmall, color = NavyDeep) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(code, { code = it }, label = { Text("Plant Code") }, modifier = Modifier.weight(0.7f), singleLine = true)
                        OutlinedTextField(capacity, { capacity = it }, label = { Text("Capacity") }, modifier = Modifier.weight(0.7f), singleLine = true)
                    }
                }
                item { OutlinedTextField(name, { name = it }, label = { Text("Plant Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item {
                    ExposedDropdownMenuBox(expanded = statusMenu, onExpandedChange = { statusMenu = it }) {
                        OutlinedTextField(status.label, {}, readOnly = true, label = { Text("Assembly Status") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(statusMenu) }, modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable))
                        ExposedDropdownMenu(expanded = statusMenu, onDismissRequest = { statusMenu = false }) {
                            AssemblyStatus.entries.forEach { st -> DropdownMenuItem(text = { Text(st.label) }, onClick = { status = st; statusMenu = false }) }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(customer, { customer = it }, label = { Text("Customer (opt)") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(orderNo, { orderNo = it }, label = { Text("Order No (opt)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
                item {
                    HorizontalDivider()
                    Text("Components & Materials Used", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                    ExposedDropdownMenuBox(expanded = compMenu, onExpandedChange = { compMenu = it }) {
                        OutlinedTextField(cName, { cName = it; cProdId = "" }, label = { Text("Select Catalog Part or Custom") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(compMenu) }, modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryEditable))
                        ExposedDropdownMenu(expanded = compMenu, onDismissRequest = { compMenu = false }) {
                            products.take(30).forEach { p ->
                                DropdownMenuItem(text = { Text("${p.name} (Stock: ${p.stockQuantity})") }, onClick = {
                                    cProdId = p.id; cName = p.name; cCode = p.sku
                                    cCost = (costs[p.id]?.purchasePrice ?: 0.0).toString()
                                    cBucket = when (ProductCategory.fromKey(p.category)) {
                                        ProductCategory.MEMBRANES -> ComponentCostBucket.MEMBRANE
                                        ProductCategory.PUMPS -> ComponentCostBucket.PUMP
                                        ProductCategory.FILTERS -> ComponentCostBucket.FILTER
                                        ProductCategory.TANKS_VESSELS -> ComponentCostBucket.TANK
                                        ProductCategory.FITTINGS -> ComponentCostBucket.FITTINGS
                                        else -> ComponentCostBucket.OTHER
                                    }
                                    compMenu = false
                                })
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(cQty, { cQty = it }, label = { Text("Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(0.5f))
                        OutlinedTextField(cCost, { cCost = it }, label = { Text("Unit Cost") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(0.8f))
                        ExposedDropdownMenuBox(expanded = bucketMenu, onExpandedChange = { bucketMenu = it }, modifier = Modifier.weight(1f)) {
                            OutlinedTextField(cBucket.label, {}, readOnly = true, label = { Text("Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(bucketMenu) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable))
                            ExposedDropdownMenu(expanded = bucketMenu, onDismissRequest = { bucketMenu = false }) {
                                ComponentCostBucket.entries.forEach { bk -> DropdownMenuItem(text = { Text(bk.label) }, onClick = { cBucket = bk; bucketMenu = false }) }
                            }
                        }
                    }
                    OutlinedButton(onClick = {
                        val q = cQty.toDoubleOrNull() ?: 1.0
                        val u = cCost.toDoubleOrNull() ?: 0.0
                        if (cName.isNotBlank() && q > 0) {
                            comps = comps + BomComponentItem(cProdId, cName, cCode, q, "Pcs", u, "", "", cBucket)
                            cProdId = ""; cName = ""; cCode = ""; cQty = "1"; cCost = ""
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("+ Add Component Line") }
                }
                items(comps.size) { i ->
                    val cp = comps[i]
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("[${cp.bucket.label}] ${cp.name} ×${cp.qty} = ${formatPkr(cp.total)}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { comps = comps.filterIndexed { idx, _ -> idx != i } }) { Icon(Icons.Rounded.Delete, "Remove") }
                    }
                }
                item {
                    HorizontalDivider()
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(labourStr, { labourStr = it }, label = { Text("Labour") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(transportStr, { transportStr = it }, label = { Text("Transport") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(otherStr, { otherStr = it }, label = { Text("Other") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(notes, { notes = it }, label = { Text("Technical Notes") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Deduct Components from Inventory"); Switch(deductToggle, { deductToggle = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(allowNeg, { allowNeg = it }); Text("Override insufficient stock warning", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Total Assembly Cost: ${formatPkr(grandCost)}", style = MaterialTheme.typography.titleLarge, color = SkyBlue, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = {
                            onSaveAssembly(
                                b?.id, b?.inventoryDeducted ?: false, code, name, category.key, capacity, model,
                                b?.assemblyDate ?: today, customer, orderNo, notes, status, comps,
                                labourStr.toDoubleOrNull() ?: 0.0, transportStr.toDoubleOrNull() ?: 0.0,
                                otherStr.toDoubleOrNull() ?: 0.0, deductToggle, allowNeg
                            ) { showEditor = false }
                        },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) { Text("Save Assembly Record") }
                    if (b != null) {
                        OutlinedButton(onClick = { onDeleteAssembly(b.id); showEditor = false }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Text("Delete Record", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
