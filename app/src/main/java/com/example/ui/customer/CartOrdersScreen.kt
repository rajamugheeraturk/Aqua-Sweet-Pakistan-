package com.example.ui.customer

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CartItem
import com.example.data.model.Invoice
import com.example.data.model.Order
import com.example.data.model.PublicSettings
import com.example.data.model.UserProfile
import com.example.data.model.formatPkr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import com.example.util.PdfGenerator
import kotlinx.coroutines.launch

@Composable
fun CartOrdersScreen(
    cart: List<CartItem>,
    myOrders: List<Order>,
    myInvoices: List<Invoice>,
    profile: UserProfile?,
    settings: PublicSettings,
    loadBitmap: suspend (String) -> Bitmap?,
    onUpdateCartQty: (String, Int) -> Unit,
    onPlaceOrder: (String, String, String, String, String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onSaveProfile: (String, String, String, String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = Color.White, tonalElevation = 1.dp) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Orders & Account", style = MaterialTheme.typography.headlineSmall, color = NavyDeep)
                    IconButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_button")) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out", tint = NavyDeep)
                    }
                }
                PrimaryTabRow(selectedTabIndex = tab, containerColor = Color.White) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Cart (${cart.sumOf { it.quantity }})") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Orders") })
                    Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Invoices") })
                    Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Profile") })
                }
            }
        }

        when (tab) {
            0 -> CartCheckoutTab(cart, profile, onUpdateCartQty) { name, phone, addr, city, notes ->
                onPlaceOrder(name, phone, addr, city, notes)
                tab = 1
            }
            1 -> OrdersHistoryTab(myOrders, onCancelOrder)
            2 -> InvoicesTab(myInvoices) { inv ->
                scope.launch {
                    val logo = if (settings.logoMediaId.isNotBlank()) loadBitmap(settings.logoMediaId) else null
                    val qr = if (settings.jazzCashQrEnabled && settings.jazzCashQrMediaId.isNotBlank()) loadBitmap(settings.jazzCashQrMediaId) else null
                    val file = PdfGenerator.generateAndShareInvoicePdf(context, inv, settings, logo, qr)
                    PdfGenerator.sharePdf(context, file, "Invoice ${inv.invoiceNumber}")
                }
            }
            else -> ProfileTab(profile, onSaveProfile, onSignOut)
        }
    }
}

@Composable
private fun CartCheckoutTab(
    cart: List<CartItem>,
    profile: UserProfile?,
    onUpdateQty: (String, Int) -> Unit,
    onPlaceOrder: (String, String, String, String, String) -> Unit
) {
    if (cart.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Rounded.ShoppingCart,
            title = "Your cart is empty",
            subtitle = "Add approved-price products from the Catalog to place an order.",
            modifier = Modifier.padding(20.dp)
        )
        return
    }
    var name by remember(profile) { mutableStateOf(profile?.displayName.orEmpty()) }
    var phone by remember(profile) { mutableStateOf(profile?.phone.orEmpty()) }
    var city by remember(profile) { mutableStateOf(profile?.city.orEmpty()) }
    var address by remember(profile) { mutableStateOf(profile?.address.orEmpty()) }
    var notes by remember { mutableStateOf("") }
    val total = cart.sumOf { it.lineTotal }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(cart, key = { it.product.id }) { item ->
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.product.name, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                        Text("${formatPkr(item.product.sellingPrice)} × ${item.quantity} = ${formatPkr(item.lineTotal)}",
                            style = MaterialTheme.typography.bodySmall, color = SkyBlue, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = { onUpdateQty(item.product.id, item.quantity - 1) }) {
                        Icon(if (item.quantity <= 1) Icons.Rounded.Delete else Icons.Rounded.Remove, "Decrease quantity")
                    }
                    Text("${item.quantity}", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                    IconButton(onClick = { onUpdateQty(item.product.id, item.quantity + 1) }) {
                        Icon(Icons.Rounded.Add, "Increase quantity")
                    }
                }
            }
        }
        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Order Total", style = MaterialTheme.typography.titleLarge, color = NavyDeep)
                Text(formatPkr(total), style = MaterialTheme.typography.titleLarge, color = SkyBlue, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(name, { name = it }, label = { Text("Recipient Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(phone, { phone = it }, label = { Text("Phone Number *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(city, { city = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(address, { address = it }, label = { Text("Delivery Address *") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(notes, { notes = it }, label = { Text("Order Notes (optional)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = { onPlaceOrder(name, phone, address, city, notes) },
                enabled = name.isNotBlank() && phone.length >= 5 && address.trim().length >= 3,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("place_order_button")
            ) {
                Text("Submit Order — ${formatPkr(total)}")
            }
        }
    }
}

@Composable
private fun OrdersHistoryTab(orders: List<Order>, onCancel: (String) -> Unit) {
    if (orders.isEmpty()) {
        EmptyStateCard(Icons.Rounded.ShoppingCart, "No orders yet", "Orders you place will appear here for tracking.", Modifier.padding(20.dp))
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(orders, key = { it.id }) { order ->
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(order.orderNumber, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                        StatusPill(
                            order.status,
                            tone = when (order.status) {
                                "DELIVERED", "CONFIRMED" -> "success"
                                "CANCELLED" -> "error"
                                else -> "info"
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${order.items.size} item(s)  •  ${formatPkr(order.totalAmount)}", style = MaterialTheme.typography.titleSmall, color = SkyBlue)
                    Text("${order.deliveryAddress} ${order.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (order.status == "PENDING") {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(onClick = { onCancel(order.id) }, shape = RoundedCornerShape(8.dp)) {
                            Text("Cancel Pending Order", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoicesTab(invoices: List<Invoice>, onSharePdf: (Invoice) -> Unit) {
    if (invoices.isEmpty()) {
        EmptyStateCard(Icons.Rounded.ReceiptLong, "No invoices yet", "Official Aqua Sweet Pakistan invoices issued to your account will appear here.", Modifier.padding(20.dp))
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(invoices, key = { it.id }) { inv ->
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(inv.invoiceNumber, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                        Text("${inv.invoiceDate}  •  ${formatPkr(inv.grandTotal)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        StatusPill(inv.paymentStatus, tone = if (inv.paymentStatus == "PAID") "success" else "warning")
                    }
                    IconButton(onClick = { onSharePdf(inv) }) {
                        Icon(Icons.Rounded.Share, "Share Invoice PDF", tint = SkyBlue)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTab(
    profile: UserProfile?,
    onSave: (String, String, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    var name by remember(profile) { mutableStateOf(profile?.displayName.orEmpty()) }
    var phone by remember(profile) { mutableStateOf(profile?.phone.orEmpty()) }
    var city by remember(profile) { mutableStateOf(profile?.city.orEmpty()) }
    var address by remember(profile) { mutableStateOf(profile?.address.orEmpty()) }

    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(profile?.email.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = SkyBlue)
        }
        item { OutlinedTextField(name, { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(phone, { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(city, { city = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(address, { address = it }, label = { Text("Default Delivery Address") }, modifier = Modifier.fillMaxWidth()) }
        item {
            Button(
                onClick = { onSave(name, phone, city, address) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Save Profile") }
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }
        }
    }
}
