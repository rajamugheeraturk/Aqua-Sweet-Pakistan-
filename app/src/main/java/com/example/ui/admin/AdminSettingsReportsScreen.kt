package com.example.ui.admin

import android.graphics.Bitmap
import android.net.Uri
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Banner
import com.example.data.model.Invoice
import com.example.data.model.Order
import com.example.data.model.PlantAssembly
import com.example.data.model.PricingSettings
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.ProductCost
import com.example.data.model.PublicSettings
import com.example.data.model.formatPkr
import com.example.ui.components.AquaRemoteBitmapImage
import com.example.ui.components.DualImagePickerButtons
import com.example.ui.components.StatusPill
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import kotlinx.coroutines.launch

@Composable
fun AdminBannersScreen(
    banners: List<Banner>,
    loadBitmap: suspend (String) -> Bitmap?,
    onUploadImage: suspend (android.content.Context, Uri, String) -> Result<String>,
    onSaveBanner: (String?, Banner, () -> Unit) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<Banner?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { AdminSubHeader("Storefront Banners", onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showDialog = true }, containerColor = NavyDeep, contentColor = Color.White) {
                Icon(Icons.Rounded.Add, "Add banner")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(banners, key = { it.id }) { b ->
                Surface(
                    onClick = { editing = b; showDialog = true },
                    color = Color.White, shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        AquaRemoteBitmapImage(
                            mediaId = b.mediaId,
                            fallbackDrawable = R.drawable.img_commercial_ro,
                            contentDescription = b.title,
                            loadBitmap = loadBitmap,
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(b.title, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                            Text("Order: ${b.displayOrder}  •  Link: ${b.destinationRoute}", style = MaterialTheme.typography.bodySmall)
                            StatusPill(if (b.enabled) "Enabled" else "Hidden", if (b.enabled) "success" else "warning", modifier = Modifier.padding(top = 4.dp))
                        }
                        IconButton(onClick = { onDeleteBanner(b.id) }) { Icon(Icons.Rounded.Delete, "Delete banner", tint = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }
    }

    if (showDialog) {
        val b = editing
        var title by remember(b) { mutableStateOf(b?.title.orEmpty()) }
        var desc by remember(b) { mutableStateOf(b?.description.orEmpty()) }
        var route by remember(b) { mutableStateOf(b?.destinationRoute ?: "catalog") }
        var orderStr by remember(b) { mutableStateOf((b?.displayOrder ?: 0L).toString()) }
        var enabled by remember(b) { mutableStateOf(b?.enabled ?: true) }
        var mediaId by remember(b) { mutableStateOf(b?.mediaId.orEmpty()) }
        var uploading by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (b == null) "Add Banner" else "Edit Banner") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DualImagePickerButtons(
                        label = if (uploading) "Uploading..." else "Banner Image",
                        onUriSelected = { uri ->
                            scope.launch {
                                uploading = true
                                onUploadImage(context, uri, "BANNER").onSuccess { mediaId = it }
                                uploading = false
                            }
                        }
                    )
                    OutlinedTextField(title, { title = it }, label = { Text("Banner Title *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(route, { route = it }, label = { Text("Destination (catalog/service/quote)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(orderStr, { orderStr = it }, label = { Text("Display Order") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Visible on Homepage"); Switch(enabled, { enabled = it })
                    }
                }
            },
            confirmButton = {
                Button(enabled = title.isNotBlank() && !uploading, onClick = {
                    onSaveBanner(b?.id, Banner(b?.id.orEmpty(), title, desc, route, mediaId, enabled, orderStr.toLongOrNull() ?: 0L)) { showDialog = false }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminPaymentBusinessSettingsScreen(
    settings: PublicSettings,
    pricingSettings: PricingSettings,
    loadBitmap: suspend (String) -> Bitmap?,
    onUploadImage: suspend (android.content.Context, Uri, String) -> Result<String>,
    onSavePublicSettings: (PublicSettings, String) -> Unit,
    onSavePricingSettings: (PricingSettings) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var companyName by remember(settings) { mutableStateOf(settings.companyName) }
    var phone1 by remember(settings) { mutableStateOf(settings.phonePrimary) }
    var phone2 by remember(settings) { mutableStateOf(settings.phoneSecondary) }
    var email by remember(settings) { mutableStateOf(settings.email) }
    var website by remember(settings) { mutableStateOf(settings.websiteUrl) }
    var logoId by remember(settings) { mutableStateOf(settings.logoMediaId) }

    var qrId by remember(settings) { mutableStateOf(settings.jazzCashQrMediaId) }
    var qrLabel by remember(settings) { mutableStateOf(settings.jazzCashQrLabel.ifBlank { "JazzCash" }) }
    var qrEnabled by remember(settings) { mutableStateOf(settings.jazzCashQrEnabled) }

    var defaultMargin by remember(pricingSettings) { mutableStateOf(pricingSettings.defaultMarginPercent.toString()) }
    var taxRate by remember(pricingSettings) { mutableStateOf(pricingSettings.taxPercent.toString()) }
    var autoRecalc by remember(pricingSettings) { mutableStateOf(pricingSettings.autoRecalculateEnabled) }

    var busyUpload by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AdminSubHeader("JazzCash QR & Business Settings", onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // SINGLE JAZZCASH QR SECTION
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Payment Settings — Single JazzCash QR", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                        Text("Upload your real JazzCash QR image. Only ONE QR image appears on invoices when enabled. Payments are manually marked received by Admin.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (qrId.isNotBlank()) {
                            AquaRemoteBitmapImage(
                                mediaId = qrId,
                                fallbackDrawable = R.drawable.img_aqua_logo_icon,
                                contentDescription = "JazzCash QR Preview",
                                loadBitmap = loadBitmap,
                                modifier = Modifier.size(160.dp).align(Alignment.CenterHorizontally).clip(RoundedCornerShape(12.dp))
                            )
                        }
                        DualImagePickerButtons(
                            label = if (busyUpload) "Uploading..." else "Upload JazzCash QR Image",
                            onUriSelected = { uri ->
                                scope.launch {
                                    busyUpload = true
                                    onUploadImage(context, uri, "JAZZCASH_QR").onSuccess { qrId = it }
                                    busyUpload = false
                                }
                            }
                        )
                        OutlinedTextField(qrLabel, { qrLabel = it }, label = { Text("QR Label") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("Show JazzCash QR on Invoices"); Switch(qrEnabled, { qrEnabled = it })
                        }
                        Button(
                            onClick = {
                                onSavePublicSettings(
                                    settings.copy(
                                        companyName = companyName, phonePrimary = phone1, phoneSecondary = phone2,
                                        email = email, websiteUrl = website, logoMediaId = logoId,
                                        jazzCashQrMediaId = qrId, jazzCashQrLabel = qrLabel, jazzCashQrEnabled = qrEnabled
                                    ),
                                    "JazzCash QR & business settings saved."
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Save QR & Company Settings") }
                    }
                }
            }

            // COMPANY BRANDING & LOGO
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Company Branding & Website", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                        AquaRemoteBitmapImage(
                            mediaId = logoId,
                            fallbackDrawable = R.drawable.img_aqua_logo_icon,
                            contentDescription = "Company Logo Preview",
                            loadBitmap = loadBitmap,
                            modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp))
                        )
                        DualImagePickerButtons(
                            label = "Upload Official Company Logo",
                            onUriSelected = { uri ->
                                scope.launch {
                                    busyUpload = true
                                    onUploadImage(context, uri, "LOGO").onSuccess { logoId = it }
                                    busyUpload = false
                                }
                            }
                        )
                        OutlinedTextField(companyName, { companyName = it }, label = { Text("Company Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(phone1, { phone1 = it }, label = { Text("Primary Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(phone2, { phone2 = it }, label = { Text("Secondary Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(website, { website = it }, label = { Text("Official Website URL") }, placeholder = { Text("https://...") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                }
            }

            // AUTOMATIC PRICING DEFAULTS
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Automatic Pricing Rules (Private)", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                        Text("Formula: Selling Price = Purchase Price × (1 + Profit Margin / 100)", style = MaterialTheme.typography.bodySmall, color = SkyBlue)
                        OutlinedTextField(defaultMargin, { defaultMargin = it }, label = { Text("Default Profit Margin (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(taxRate, { taxRate = it }, label = { Text("Default Invoice Tax (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("Enable Auto Recalculation"); Switch(autoRecalc, { autoRecalc = it })
                        }
                        Button(
                            onClick = {
                                onSavePricingSettings(
                                    pricingSettings.copy(
                                        defaultMarginPercent = defaultMargin.toDoubleOrNull() ?: 30.0,
                                        taxPercent = taxRate.toDoubleOrNull() ?: 0.0,
                                        autoRecalculateEnabled = autoRecalc
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Save Pricing Defaults") }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminReportsScreen(
    products: List<Product>,
    costs: Map<String, ProductCost>,
    orders: List<Order>,
    invoices: List<Invoice>,
    assemblies: List<PlantAssembly>,
    onBack: () -> Unit
) {
    val totalInvoiced = invoices.sumOf { it.grandTotal }
    val totalPaid = invoices.sumOf { it.amountPaid }
    val totalDue = invoices.sumOf { it.balanceDue }
    val inventoryCostValue = products.sumOf { p -> (costs[p.id]?.purchasePrice ?: 0.0) * p.stockQuantity.coerceAtLeast(0L) }
    val inventoryRetailValue = products.sumOf { p -> p.sellingPrice * p.stockQuantity.coerceAtLeast(0L) }
    val totalBomCost = assemblies.sumOf { it.totalAssemblyCost }
    val lowStock = products.count { !it.quoteOnly && it.stockQuantity <= (costs[it.id]?.minStockLevel ?: 2L) }
    val reviewReq = costs.values.count { it.adminReviewRequired }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AdminSubHeader("Business Reports", onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val rows = listOf(
                "Total Invoiced Revenue" to formatPkr(totalInvoiced),
                "Collected Payments" to formatPkr(totalPaid),
                "Pending Receivables" to formatPkr(totalDue),
                "Orders Count (Delivered)" to "${orders.size} (${orders.count { it.status == "DELIVERED" }})",
                "Inventory Purchase Value (Private)" to formatPkr(inventoryCostValue),
                "Inventory Selling Value" to formatPkr(inventoryRetailValue),
                "Total Plant Assembly Cost (BOM)" to formatPkr(totalBomCost),
                "Low / Out-of-Stock Products" to "$lowStock",
                "Items Requiring Price Review" to "$reviewReq"
            )
            items(rows) { (k, v) ->
                Surface(color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(k, style = MaterialTheme.typography.bodyMedium, color = NavyDeep, modifier = Modifier.weight(1f))
                        Text(v, style = MaterialTheme.typography.titleMedium, color = SkyBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                Text("Category Breakdown", style = MaterialTheme.typography.titleMedium, color = NavyDeep, modifier = Modifier.padding(top = 8.dp))
            }
            items(ProductCategory.entries) { cat ->
                val count = products.count { it.category == cat.key }
                Surface(color = Color.White, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(cat.displayName, style = MaterialTheme.typography.bodySmall, color = NavyDeep)
                        Text("$count items", style = MaterialTheme.typography.labelLarge, color = SkyBlue)
                    }
                }
            }
        }
    }
}
