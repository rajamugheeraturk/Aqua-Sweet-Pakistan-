package com.example.ui.admin

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.InventoryTransaction
import com.example.data.model.InventoryTxType
import com.example.data.model.PricingSettings
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.ProductCost
import com.example.data.model.calculateSellingPrice
import com.example.data.model.formatPkr
import com.example.ui.components.AquaRemoteBitmapImage
import com.example.ui.components.DualImagePickerButtons
import com.example.ui.components.StatusPill
import com.example.ui.components.resolveCategoryDrawable
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProductsScreen(
    products: List<Product>,
    costs: Map<String, ProductCost>,
    pricingSettings: PricingSettings,
    loadBitmap: suspend (String) -> Bitmap?,
    onUploadImage: suspend (android.content.Context, Uri, String) -> Result<String>,
    onSaveProduct: (String?, Product, ProductCost, Boolean, () -> Unit) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var editingPair by remember { mutableStateOf<Pair<Product?, ProductCost?>?>(null) }

    val filtered = remember(products, query) {
        val q = query.trim().lowercase()
        products.filter { q.isEmpty() || it.name.lowercase().contains(q) || it.sku.lowercase().contains(q) }
    }

    Scaffold(
        topBar = { AdminSubHeader("Products & Pricing", onBack) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingPair = null to null },
                containerColor = NavyDeep,
                contentColor = Color.White
            ) { Icon(Icons.Rounded.Add, "Add product") }
        }
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner).background(MaterialTheme.colorScheme.background)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search SKU or product name...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(14.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { prod ->
                    val cost = costs[prod.id] ?: ProductCost(sku = prod.sku, profitMargin = pricingSettings.defaultMarginPercent)
                    val mediaId = prod.imageMediaIds.firstOrNull().orEmpty()
                    Surface(
                        onClick = { editingPair = prod to cost },
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            AquaRemoteBitmapImage(
                                mediaId = mediaId,
                                fallbackDrawable = resolveCategoryDrawable(prod.imageAssetKey),
                                contentDescription = prod.name,
                                loadBitmap = loadBitmap,
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prod.name, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                                Text("${prod.sku}  •  Stock: ${prod.stockQuantity} ${prod.unit}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "Cost: ${if (cost.purchasePrice > 0) formatPkr(cost.purchasePrice) else "Unset"} (${cost.profitMargin.toInt()}%) → Sell: ${if (prod.sellingPrice > 0) formatPkr(prod.sellingPrice) else "Quote"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SkyBlue
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (cost.adminReviewRequired) StatusPill("Admin Review Required", "warning")
                                    if (!prod.published) StatusPill("Draft", "error")
                                    if (prod.priceApproved) StatusPill("Approved", "success")
                                }
                            }
                            Icon(Icons.Rounded.Edit, "Edit", tint = NavyDeep)
                        }
                    }
                }
            }
        }
    }

    editingPair?.let { (prod, cost) ->
        ModalBottomSheet(
            onDismissRequest = { editingPair = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            ProductEditorSheet(
                existing = prod,
                existingCost = cost,
                pricingSettings = pricingSettings,
                loadBitmap = loadBitmap,
                onUploadImage = onUploadImage,
                onSave = { p, c, overwrite ->
                    onSaveProduct(prod?.id, p, c, overwrite) { editingPair = null }
                },
                onDelete = prod?.let { existing -> { onDeleteProduct(existing.id); editingPair = null } }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductEditorSheet(
    existing: Product?,
    existingCost: ProductCost?,
    pricingSettings: PricingSettings,
    loadBitmap: suspend (String) -> Bitmap?,
    onUploadImage: suspend (android.content.Context, Uri, String) -> Result<String>,
    onSave: (Product, ProductCost, Boolean) -> Unit,
    onDelete: (() -> Unit)?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sku by remember { mutableStateOf(existing?.sku.orEmpty()) }
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var category by remember { mutableStateOf(ProductCategory.fromKey(existing?.category ?: ProductCategory.DOMESTIC_RO.key)) }
    var catMenu by remember { mutableStateOf(false) }
    var capacity by remember { mutableStateOf(existing?.capacity.orEmpty()) }
    var unit by remember { mutableStateOf(existing?.unit ?: "Unit") }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var specs by remember { mutableStateOf(existing?.specifications.orEmpty()) }

    val defaultCatMargin = pricingSettings.categoryMargins[category.key] ?: pricingSettings.defaultMarginPercent
    var purchaseStr by remember { mutableStateOf(existingCost?.purchasePrice?.takeIf { it > 0 }?.toString().orEmpty()) }
    var marginStr by remember { mutableStateOf((existingCost?.profitMargin ?: defaultCatMargin).toString()) }
    var sellingStr by remember { mutableStateOf(existing?.sellingPrice?.takeIf { it > 0 }?.toString().orEmpty()) }
    var marketRefStr by remember { mutableStateOf(existingCost?.marketReferencePrice?.takeIf { it > 0 }?.toString().orEmpty()) }
    var marketSrc by remember { mutableStateOf(existingCost?.marketPriceSource.orEmpty()) }
    var marketDate by remember { mutableStateOf(existingCost?.marketVerificationDate.orEmpty()) }
    var stockStr by remember { mutableStateOf((existing?.stockQuantity ?: 0L).toString()) }
    var minStockStr by remember { mutableStateOf((existingCost?.minStockLevel ?: 2L).toString()) }

    var autoRecalc by remember { mutableStateOf(existingCost?.autoRecalculate ?: pricingSettings.autoRecalculateEnabled) }
    var manualOverride by remember { mutableStateOf(existingCost?.manualPriceOverride ?: false) }
    var approved by remember { mutableStateOf(existing?.priceApproved ?: false) }
    var published by remember { mutableStateOf(existing?.published ?: true) }
    var quoteOnly by remember { mutableStateOf(existing?.quoteOnly ?: false) }
    var overwriteApproved by remember { mutableStateOf(false) }

    var mediaIds by remember { mutableStateOf(existing?.imageMediaIds ?: emptyList()) }
    var uploading by remember { mutableStateOf(false) }

    val purchaseVal = purchaseStr.toDoubleOrNull() ?: 0.0
    val marginVal = marginStr.toDoubleOrNull() ?: pricingSettings.defaultMarginPercent
    val computedSelling = calculateSellingPrice(purchaseVal, marginVal)

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            Text(if (existing == null) "Add Product" else "Edit Product & Pricing", style = MaterialTheme.typography.headlineSmall, color = NavyDeep)
        }
        item {
            DualImagePickerButtons(
                label = if (uploading) "Uploading image..." else "Product Photos (${mediaIds.size}/8)",
                onUriSelected = { uri ->
                    scope.launch {
                        uploading = true
                        onUploadImage(context, uri, "PRODUCT").onSuccess { id ->
                            mediaIds = (mediaIds + id).distinct().take(8)
                        }
                        uploading = false
                    }
                }
            )
            if (mediaIds.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    mediaIds.forEach { id ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AquaRemoteBitmapImage(
                                mediaId = id,
                                fallbackDrawable = resolveCategoryDrawable(category.assetKey),
                                contentDescription = "Uploaded image",
                                loadBitmap = loadBitmap,
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))
                            )
                            TextButton(onClick = { mediaIds = mediaIds - id }) { Text("Remove", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }
        }
        item { OutlinedTextField(name, { name = it }, label = { Text("Product Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(sku, { sku = it }, label = { Text("SKU *") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit") }, modifier = Modifier.weight(0.7f), singleLine = true)
            }
        }
        item {
            ExposedDropdownMenuBox(expanded = catMenu, onExpandedChange = { catMenu = it }) {
                OutlinedTextField(
                    category.displayName, {}, readOnly = true, label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catMenu) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = catMenu, onDismissRequest = { catMenu = false }) {
                    ProductCategory.entries.forEach { c ->
                        DropdownMenuItem(text = { Text(c.displayName) }, onClick = { category = c; catMenu = false })
                    }
                }
            }
        }
        item { OutlinedTextField(capacity, { capacity = it }, label = { Text("Capacity / Size / Model") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(description, { description = it }, label = { Text("English Description") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(specs, { specs = it }, label = { Text("Technical Specifications (verified only)") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }

        item {
            Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Automatic Pricing Engine (Purchase × (1 + Margin/100))", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            purchaseStr, { purchaseStr = it; if (autoRecalc && !manualOverride) sellingStr = "" },
                            label = { Text("Purchase (PKR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f), singleLine = true
                        )
                        OutlinedTextField(
                            marginStr, { marginStr = it },
                            label = { Text("Margin %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(0.75f), singleLine = true
                        )
                    }
                    Text("Formula Result: ${formatPkr(computedSelling)}", style = MaterialTheme.typography.labelLarge, color = SkyBlue)
                    OutlinedTextField(
                        sellingStr, { sellingStr = it },
                        label = { Text(if (manualOverride) "Manual Selling Price (PKR)" else "Selling Price (auto if blank)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(marketRefStr, { marketRefStr = it }, label = { Text("Market Ref (PKR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(marketDate, { marketDate = it }, label = { Text("Verify Date") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(marketSrc, { marketSrc = it }, label = { Text("Market Price Source") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(autoRecalc, { autoRecalc = it }); Text("Auto-recalculate from cost", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(manualOverride, { manualOverride = it }); Text("Manual price override", style = MaterialTheme.typography.bodySmall)
                    }
                    if (existing?.priceApproved == true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(overwriteApproved, { overwriteApproved = it }); Text("Allow overwriting approved price", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(stockStr, { stockStr = it }, label = { Text("Stock Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(minStockStr, { minStockStr = it }, label = { Text("Min Stock") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Approve Price for Sale"); Switch(approved, { approved = it })
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Published to Customers"); Switch(published, { published = it })
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Quote Only (Hide Direct Add)"); Switch(quoteOnly, { quoteOnly = it })
            }
        }
        item {
            Button(
                onClick = {
                    val sell = sellingStr.toDoubleOrNull() ?: computedSelling
                    val prod = Product(
                        id = existing?.id.orEmpty(),
                        sku = sku, name = name, category = category.key,
                        subCategory = existing?.subCategory.orEmpty(),
                        description = description, specifications = specs,
                        brand = existing?.brand ?: "Aqua Sweet Pakistan",
                        model = existing?.model ?: sku,
                        capacity = capacity, sellingPrice = sell,
                        stockQuantity = stockStr.toLongOrNull() ?: 0L,
                        published = published, quoteOnly = quoteOnly,
                        priceApproved = approved,
                        imageAssetKey = category.assetKey,
                        imageMediaIds = mediaIds,
                        unit = unit
                    )
                    val cost = ProductCost(
                        sku = sku, purchasePrice = purchaseVal, profitMargin = marginVal,
                        marketReferencePrice = marketRefStr.toDoubleOrNull() ?: 0.0,
                        marketPriceSource = marketSrc, marketVerificationDate = marketDate,
                        manualPriceOverride = manualOverride, autoRecalculate = autoRecalc,
                        minStockLevel = minStockStr.toLongOrNull() ?: 2L
                    )
                    onSave(prod, cost, overwriteApproved)
                },
                enabled = sku.isNotBlank() && name.isNotBlank() && !uploading,
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Save Product") }
            if (onDelete != null) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Delete, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete Product", color = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminInventoryScreen(
    products: List<Product>,
    costs: Map<String, ProductCost>,
    transactions: List<InventoryTransaction>,
    onAdjustStock: (String, InventoryTxType, Long, String, Boolean, () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AdminSubHeader("Inventory & Stock", onBack)
        PrimaryTabRow(selectedTabIndex = tab, containerColor = Color.White) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Stock (${products.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Low Alerts") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Ledger (${transactions.size})") })
        }

        val list = when (tab) {
            1 -> products.filter { !it.quoteOnly && it.stockQuantity <= (costs[it.id]?.minStockLevel ?: 2L) }
            else -> products
        }

        if (tab == 2) {
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(transactions, key = { it.id }) { tx ->
                    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(tx.productName, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                                StatusPill(tx.type, if (tx.quantityChange >= 0) "success" else "warning")
                            }
                            Text("Change: ${if (tx.quantityChange >= 0) "+${tx.quantityChange}" else "${tx.quantityChange}"}  (${tx.previousStock} → ${tx.newStock})", style = MaterialTheme.typography.bodySmall, color = SkyBlue)
                            if (tx.note.isNotBlank()) Text(tx.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { prod ->
                    val min = costs[prod.id]?.minStockLevel ?: 2L
                    val low = !prod.quoteOnly && prod.stockQuantity <= min
                    Surface(
                        color = Color.White, shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prod.name, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                                Text("${prod.sku}  •  Qty: ${prod.stockQuantity} ${prod.unit} (Min: $min)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (low) StatusPill("Low Stock Alert", "warning", modifier = Modifier.padding(top = 4.dp))
                            }
                            Button(
                                onClick = { selectedProduct = prod },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(48.dp)
                            ) { Text("Adjust") }
                        }
                    }
                }
            }
        }
    }

    selectedProduct?.let { prod ->
        var txType by remember { mutableStateOf(InventoryTxType.STOCK_IN) }
        var qtyStr by remember { mutableStateOf("1") }
        var note by remember { mutableStateOf("") }
        var allowNeg by remember { mutableStateOf(false) }
        var menu by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { selectedProduct = null },
            title = { Text("Adjust Stock: ${prod.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Current stock: ${prod.stockQuantity} ${prod.unit}", style = MaterialTheme.typography.bodyMedium, color = SkyBlue)
                    ExposedDropdownMenuBox(expanded = menu, onExpandedChange = { menu = it }) {
                        OutlinedTextField(txType.label, {}, readOnly = true, label = { Text("Movement Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menu) }, modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable))
                        ExposedDropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            listOf(InventoryTxType.STOCK_IN, InventoryTxType.STOCK_OUT, InventoryTxType.RETURNED, InventoryTxType.DAMAGED).forEach {
                                DropdownMenuItem(text = { Text(it.label) }, onClick = { txType = it; menu = false })
                            }
                        }
                    }
                    OutlinedTextField(qtyStr, { qtyStr = it }, label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(note, { note = it }, label = { Text("Note / Reference") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(allowNeg, { allowNeg = it }); Text("Allow negative stock override", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val qty = qtyStr.toLongOrNull() ?: 0L
                    if (qty > 0) onAdjustStock(prod.id, txType, qty, note, allowNeg) { selectedProduct = null }
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { selectedProduct = null }) { Text("Cancel") } }
        )
    }
}
