package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Warehouse
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Invoice
import com.example.data.model.Order
import com.example.data.model.PlantAssembly
import com.example.data.model.Product
import com.example.data.model.ProductCost
import com.example.data.model.Quotation
import com.example.data.model.ServiceRequest
import com.example.data.model.formatPkr
import com.example.ui.components.AdminSecurityNotice
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyTint
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg

enum class AdminModule(val title: String) {
    HOME("Admin Dashboard"),
    PRODUCTS("Products & Pricing"),
    INVENTORY("Inventory & Stock"),
    ORDERS("Orders"),
    QUOTATIONS("Quotations"),
    INVOICES("Invoices & Payments"),
    BOM("Plant Assembly (BOM)"),
    SERVICES("Service & Complaints"),
    CUSTOMERS("Customers & Staff"),
    BANNERS("Storefront Banners"),
    PAYMENT_SETTINGS("Payment QR & Business"),
    REPORTS("Business Reports")
}

@Composable
fun AdminDashboardHome(
    products: List<Product>,
    costs: Map<String, ProductCost>,
    orders: List<Order>,
    invoices: List<Invoice>,
    quotes: List<Quotation>,
    serviceRequests: List<ServiceRequest>,
    assemblies: List<PlantAssembly>,
    onOpenModule: (AdminModule) -> Unit,
    onSeedCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reviewCount = costs.values.count { it.adminReviewRequired }
    val lowStockCount = products.count { prod ->
        val min = costs[prod.id]?.minStockLevel ?: 2L
        !prod.quoteOnly && prod.stockQuantity <= min
    }
    val pendingOrders = orders.count { it.status == "PENDING" }
    val openTickets = serviceRequests.count { it.status == "OPEN" }
    val totalInvoiced = invoices.sumOf { it.grandTotal }
    val totalDue = invoices.sumOf { it.balanceDue }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSecurityNotice("Private Admin & Staff Console — Protected by Firebase Security Rules. Never visible to customers.")
        }

        if (products.size < 10) {
            item {
                Surface(
                    color = SkyTint,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Initialize Aqua Sweet Catalog", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                        Text(
                            "Load all 80 distinct RO plant, membrane, filter, pump, tank, fitting, and water treatment records marked 'Admin Review Required' with no invented prices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onSeedCatalog,
                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("seed_catalog_button")
                        ) {
                            Text("Load Initial 80-Product Catalog")
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Invoiced Sales", formatPkr(totalInvoiced), "Balance due: ${formatPkr(totalDue)}", Modifier.weight(1f))
                KpiCard("Products", "${products.size}", "$reviewCount review required", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Orders", "${orders.size}", "$pendingOrders pending", Modifier.weight(1f))
                KpiCard("BOM Records", "${assemblies.size}", "$openTickets open tickets", Modifier.weight(1f))
            }
        }

        if (lowStockCount > 0 || reviewCount > 0) {
            item {
                Surface(
                    color = StatusWarningBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Attention: $lowStockCount low/out-of-stock item(s) • $reviewCount awaiting verified purchase price",
                        style = MaterialTheme.typography.labelLarge,
                        color = StatusWarning,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            Text("Management Modules", style = MaterialTheme.typography.titleMedium, color = NavyDeep, modifier = Modifier.padding(top = 4.dp))
        }

        val tiles = listOf(
            Triple(AdminModule.PRODUCTS, "Products & Pricing", Icons.Rounded.Inventory2),
            Triple(AdminModule.INVENTORY, "Inventory & Stock", Icons.Rounded.Warehouse),
            Triple(AdminModule.BOM, "Plant Assembly (BOM)", Icons.Rounded.Factory),
            Triple(AdminModule.INVOICES, "Invoices & Payments", Icons.Rounded.ReceiptLong),
            Triple(AdminModule.ORDERS, "Orders (${orders.size})", Icons.Rounded.LocalShipping),
            Triple(AdminModule.QUOTATIONS, "Quotations (${quotes.size})", Icons.Rounded.RequestQuote),
            Triple(AdminModule.SERVICES, "Service & Complaints", Icons.Rounded.Build),
            Triple(AdminModule.BANNERS, "Homepage Banners", Icons.Rounded.ViewCarousel),
            Triple(AdminModule.PAYMENT_SETTINGS, "JazzCash QR & Settings", Icons.Rounded.QrCode2),
            Triple(AdminModule.CUSTOMERS, "Customers & Staff", Icons.Rounded.Group),
            Triple(AdminModule.REPORTS, "Business Reports", Icons.Rounded.Assessment)
        )

        items(tiles.chunked(2).size) { idx ->
            val pair = tiles.chunked(2)[idx]
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { (mod, label, icon) ->
                    Surface(
                        onClick = { onOpenModule(mod) },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f).testTag("admin_tile_${mod.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (mod == AdminModule.BOM) NavyDeep else SkyTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, null, tint = if (mod == AdminModule.BOM) Color.White else NavyDeep, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(label, style = MaterialTheme.typography.titleSmall, color = NavyDeep, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = NavyDeep, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = SkyBlue)
        }
    }
}

@Composable
fun AdminSubHeader(title: String, onBack: () -> Unit, trailing: @Composable (() -> Unit)? = null) {
    Surface(color = NavyDeep) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.weight(1f))
            trailing?.invoke()
        }
    }
}
