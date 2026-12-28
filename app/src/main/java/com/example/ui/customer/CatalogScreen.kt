package com.example.ui.customer

import android.graphics.Bitmap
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AvailabilityStatus
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.formatPkr
import com.example.ui.components.AquaRemoteBitmapImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.resolveCategoryDrawable
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    products: List<Product>,
    initialCategory: ProductCategory?,
    loadBitmap: suspend (String) -> Bitmap?,
    onAddToCart: (Product) -> Unit,
    onRequestQuoteFor: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }
    var activeProduct by remember { mutableStateOf<Product?>(null) }

    val filtered = remember(products, selectedCategory, searchQuery) {
        products.filter { p ->
            val matchCat = selectedCategory == null || p.category == selectedCategory!!.key
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.sku.lowercase().contains(q) ||
                p.capacity.lowercase().contains(q) ||
                p.subCategory.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    Column(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = Color.White, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(top = 14.dp, bottom = 10.dp)) {
                Text(
                    "Product Catalog",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyDeep,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search RO plants, membranes, pumps, SKUs...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = SkyBlue) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("catalog_search_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All (${products.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyDeep,
                            selectedLabelColor = Color.White
                        )
                    )
                    ProductCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.shortName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyDeep,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.Inventory2,
                title = "No products found",
                subtitle = if (products.isEmpty()) "The catalog has not been populated yet. Sign in as Admin to initialize the catalog." else "Try clearing your search or choosing another category.",
                modifier = Modifier.padding(20.dp)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { product ->
                    ProductCatalogCard(
                        product = product,
                        loadBitmap = loadBitmap,
                        onClick = { activeProduct = product },
                        onAddToCart = { onAddToCart(product) },
                        onRequestQuote = { onRequestQuoteFor(product) }
                    )
                }
            }
        }
    }

    activeProduct?.let { prod ->
        ModalBottomSheet(
            onDismissRequest = { activeProduct = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            ProductDetailSheet(
                product = prod,
                loadBitmap = loadBitmap,
                onAddToCart = {
                    onAddToCart(prod)
                    activeProduct = null
                },
                onRequestQuote = {
                    onRequestQuoteFor(prod)
                    activeProduct = null
                }
            )
        }
    }
}

@Composable
private fun ProductCatalogCard(
    product: Product,
    loadBitmap: suspend (String) -> Bitmap?,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    onRequestQuote: () -> Unit
) {
    val canOrderDirect = !product.quoteOnly && product.priceApproved && product.sellingPrice > 0.0
    val mediaId = product.imageMediaIds.firstOrNull().orEmpty()
    val status = AvailabilityStatus.fromRaw(product.availabilityStatus)
    val tone = when (status) {
        AvailabilityStatus.IN_STOCK -> "success"
        AvailabilityStatus.LOW_STOCK -> "warning"
        AvailabilityStatus.OUT_OF_STOCK -> "error"
        else -> "info"
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("product_card_${product.sku}")
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            AquaRemoteBitmapImage(
                mediaId = mediaId,
                fallbackDrawable = resolveCategoryDrawable(product.imageAssetKey),
                contentDescription = product.name,
                loadBitmap = loadBitmap,
                showIllustrativeTag = mediaId.isBlank(),
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = product.sku,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StatusPill(text = status.label, tone = tone)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyDeep,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (product.capacity.isNotBlank()) {
                    Text(
                        text = product.capacity,
                        style = MaterialTheme.typography.bodySmall,
                        color = SkyBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (canOrderDirect) formatPkr(product.sellingPrice) else "Request a Quote",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (canOrderDirect) NavyDeep else SkyBlue,
                        fontWeight = FontWeight.Bold
                    )
                    if (canOrderDirect) {
                        Button(
                            onClick = onAddToCart,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.AddShoppingCart, "Add to cart", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", style = MaterialTheme.typography.labelMedium)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onRequestQuote,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.RequestQuote, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Quote", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductDetailSheet(
    product: Product,
    loadBitmap: suspend (String) -> Bitmap?,
    onAddToCart: () -> Unit,
    onRequestQuote: () -> Unit
) {
    val canOrderDirect = !product.quoteOnly && product.priceApproved && product.sellingPrice > 0.0
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        val mediaId = product.imageMediaIds.firstOrNull().orEmpty()
        AquaRemoteBitmapImage(
            mediaId = mediaId,
            fallbackDrawable = resolveCategoryDrawable(product.imageAssetKey),
            contentDescription = product.name,
            loadBitmap = loadBitmap,
            showIllustrativeTag = mediaId.isBlank(),
            modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp))
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            StatusPill(ProductCategory.fromKey(product.category).shortName, tone = "navy")
            StatusPill(AvailabilityStatus.fromRaw(product.availabilityStatus).label, tone = "info")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(product.name, style = MaterialTheme.typography.headlineSmall, color = NavyDeep)
        Text("SKU: ${product.sku}  •  Unit: ${product.unit}" + if (product.capacity.isNotBlank()) "  •  ${product.capacity}" else "",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (canOrderDirect) formatPkr(product.sellingPrice) else "Price on Quotation",
            style = MaterialTheme.typography.headlineSmall,
            color = SkyBlue,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(product.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
        if (product.specifications.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("Technical Specifications", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
            Text(product.specifications, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(18.dp))
        if (canOrderDirect) {
            Button(
                onClick = onAddToCart,
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.AddShoppingCart, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add to Cart — ${formatPkr(product.sellingPrice)}")
            }
        } else {
            Button(
                onClick = onRequestQuote,
                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.RequestQuote, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Request Official Quotation")
            }
        }
    }
}
