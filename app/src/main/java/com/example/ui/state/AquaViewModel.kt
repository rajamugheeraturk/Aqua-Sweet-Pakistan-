package com.example.ui.state

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AquaRepository
import com.example.data.firebase.MediaHelper
import com.example.data.model.AdminRoleRecord
import com.example.data.model.AssemblyStatus
import com.example.data.model.Banner
import com.example.data.model.BomComponentItem
import com.example.data.model.CartItem
import com.example.data.model.InventoryTransaction
import com.example.data.model.InventoryTxType
import com.example.data.model.Invoice
import com.example.data.model.InvoiceLineItem
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PlantAssembly
import com.example.data.model.PricingSettings
import com.example.data.model.Product
import com.example.data.model.ProductCost
import com.example.data.model.PublicSettings
import com.example.data.model.Quotation
import com.example.data.model.QuoteStatus
import com.example.data.model.ServiceRequest
import com.example.data.model.ServiceRequestType
import com.example.data.model.ServiceStatus
import com.example.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AquaViewModel(
    val repository: AquaRepository,
    val currentUserId: String
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminChecked = MutableStateFlow(false)
    val adminChecked: StateFlow<Boolean> = _adminChecked.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    // Customer-visible streams
    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _publicSettings = MutableStateFlow(PublicSettings())
    val publicSettings: StateFlow<PublicSettings> = _publicSettings.asStateFlow()

    private val _publishedProducts = MutableStateFlow<List<Product>>(emptyList())
    val publishedProducts: StateFlow<List<Product>> = _publishedProducts.asStateFlow()

    private val _enabledBanners = MutableStateFlow<List<Banner>>(emptyList())
    val enabledBanners: StateFlow<List<Banner>> = _enabledBanners.asStateFlow()

    private val _myOrders = MutableStateFlow<List<Order>>(emptyList())
    val myOrders: StateFlow<List<Order>> = _myOrders.asStateFlow()

    private val _myQuotes = MutableStateFlow<List<Quotation>>(emptyList())
    val myQuotes: StateFlow<List<Quotation>> = _myQuotes.asStateFlow()

    private val _myServiceRequests = MutableStateFlow<List<ServiceRequest>>(emptyList())
    val myServiceRequests: StateFlow<List<ServiceRequest>> = _myServiceRequests.asStateFlow()

    private val _myInvoices = MutableStateFlow<List<Invoice>>(emptyList())
    val myInvoices: StateFlow<List<Invoice>> = _myInvoices.asStateFlow()

    // Cart (session-scoped)
    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    // Admin-ONLY streams (only started if isAdmin == true!)
    private val _adminProducts = MutableStateFlow<List<Product>>(emptyList())
    val adminProducts: StateFlow<List<Product>> = _adminProducts.asStateFlow()

    private val _productCosts = MutableStateFlow<Map<String, ProductCost>>(emptyMap())
    val productCosts: StateFlow<Map<String, ProductCost>> = _productCosts.asStateFlow()

    private val _pricingSettings = MutableStateFlow(PricingSettings())
    val pricingSettings: StateFlow<PricingSettings> = _pricingSettings.asStateFlow()

    private val _allBanners = MutableStateFlow<List<Banner>>(emptyList())
    val allBanners: StateFlow<List<Banner>> = _allBanners.asStateFlow()

    private val _allOrders = MutableStateFlow<List<Order>>(emptyList())
    val allOrders: StateFlow<List<Order>> = _allOrders.asStateFlow()

    private val _allQuotes = MutableStateFlow<List<Quotation>>(emptyList())
    val allQuotes: StateFlow<List<Quotation>> = _allQuotes.asStateFlow()

    private val _allServiceRequests = MutableStateFlow<List<ServiceRequest>>(emptyList())
    val allServiceRequests: StateFlow<List<ServiceRequest>> = _allServiceRequests.asStateFlow()

    private val _allInvoices = MutableStateFlow<List<Invoice>>(emptyList())
    val allInvoices: StateFlow<List<Invoice>> = _allInvoices.asStateFlow()

    private val _allUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val allUsers: StateFlow<List<UserProfile>> = _allUsers.asStateFlow()

    private val _staffList = MutableStateFlow<List<AdminRoleRecord>>(emptyList())
    val staffList: StateFlow<List<AdminRoleRecord>> = _staffList.asStateFlow()

    private val _plantAssemblies = MutableStateFlow<List<PlantAssembly>>(emptyList())
    val plantAssemblies: StateFlow<List<PlantAssembly>> = _plantAssemblies.asStateFlow()

    private val _inventoryTxs = MutableStateFlow<List<InventoryTransaction>>(emptyList())
    val inventoryTxs: StateFlow<List<InventoryTransaction>> = _inventoryTxs.asStateFlow()

    private var adminObserversStarted = false

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
            val admin = repository.checkIsAdmin()
            _isAdmin.value = admin
            _adminChecked.value = true
            startCustomerObservers()
            if (admin) {
                startAdminObservers()
            }
        }
    }

    private fun startCustomerObservers() {
        collectSafely(repository.observeProfile(currentUserId), "profile") { _profile.value = it }
        collectSafely(repository.observePublicSettings(), "publicSettings") { _publicSettings.value = it }
        collectSafely(repository.observePublishedProducts(), "publishedProducts") { _publishedProducts.value = it }
        collectSafely(repository.observeEnabledBanners(), "enabledBanners") { _enabledBanners.value = it }
        collectSafely(repository.observeMyOrders(currentUserId), "myOrders") { _myOrders.value = it }
        collectSafely(repository.observeMyQuotations(currentUserId), "myQuotes") { _myQuotes.value = it }
        collectSafely(repository.observeMyServiceRequests(currentUserId), "myServiceRequests") { _myServiceRequests.value = it }
        collectSafely(repository.observeMyInvoices(currentUserId), "myInvoices") { _myInvoices.value = it }
    }

    private fun startAdminObservers() {
        if (adminObserversStarted) return
        adminObserversStarted = true
        collectSafely(repository.observeAllProductsAdmin(), "adminProducts") { _adminProducts.value = it }
        collectSafely(repository.observeProductCostsAdmin(), "productCosts") { list ->
            _productCosts.value = list.associateBy { it.id }
        }
        collectSafely(repository.observePricingSettings(), "pricingSettings") { _pricingSettings.value = it }
        collectSafely(repository.observeAllBannersAdmin(), "allBanners") { _allBanners.value = it }
        collectSafely(repository.observeAllOrdersAdmin(), "allOrders") { _allOrders.value = it }
        collectSafely(repository.observeAllQuotationsAdmin(), "allQuotes") { _allQuotes.value = it }
        collectSafely(repository.observeAllServiceRequestsAdmin(), "allServiceRequests") { _allServiceRequests.value = it }
        collectSafely(repository.observeAllInvoicesAdmin(), "allInvoices") { _allInvoices.value = it }
        collectSafely(repository.observeAllUsers(), "allUsers") { _allUsers.value = it }
        collectSafely(repository.observeAdmins(), "staffList") { _staffList.value = it }
        collectSafely(repository.observePlantAssembliesAdmin(), "plantAssemblies") { _plantAssemblies.value = it }
        collectSafely(repository.observeInventoryTransactions(), "inventoryTxs") { _inventoryTxs.value = it }
    }

    private fun <T> collectSafely(flow: Flow<T>, label: String, onValue: (T) -> Unit) {
        viewModelScope.launch {
            flow.catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w("AquaVM", "Stream error [$label]", fsError ?: error)
            }.collect { onValue(it) }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun notify(message: String) {
        _toastMessage.value = message
    }

    // ---------- CART ----------

    fun addToCart(product: Product, qty: Int = 1) {
        if (product.quoteOnly || !product.priceApproved || product.sellingPrice <= 0.0) {
            notify("Please request a quotation for ${product.name}.")
            return
        }
        _cart.update { current ->
            val existing = current.find { it.product.id == product.id }
            if (existing != null) {
                current.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + qty) else it
                }
            } else {
                current + CartItem(product, qty)
            }
        }
        notify("Added ${product.name} to cart")
    }

    fun updateCartQty(productId: String, newQty: Int) {
        _cart.update { current ->
            if (newQty <= 0) current.filterNot { it.product.id == productId }
            else current.map { if (it.product.id == productId) it.copy(quantity = newQty) else it }
        }
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    // ---------- CUSTOMER ACTIONS ----------

    fun submitOrder(name: String, phone: String, address: String, city: String, notes: String, onDone: () -> Unit) {
        val currentCart = _cart.value
        if (currentCart.isEmpty()) {
            notify("Your cart is empty.")
            return
        }
        val items = currentCart.map {
            mapOf(
                "productId" to it.product.id,
                "sku" to it.product.sku,
                "name" to it.product.name,
                "qty" to it.quantity.toLong(),
                "unitPrice" to it.product.sellingPrice,
                "lineTotal" to it.lineTotal
            )
        }
        val subtotal = currentCart.sumOf { it.lineTotal }
        runTask {
            repository.placeOrder(name, phone, address, city, notes, items, subtotal).onSuccess { orderNo ->
                clearCart()
                notify("Order $orderNo placed successfully.")
                onDone()
            }
        }
    }

    fun cancelOrder(orderId: String) {
        runTask {
            repository.cancelMyPendingOrder(orderId).onSuccess {
                notify("Order cancelled.")
            }
        }
    }

    fun submitQuoteRequest(
        name: String,
        phone: String,
        projectTitle: String,
        waterSource: String,
        capacity: String,
        requirements: String,
        onDone: () -> Unit
    ) {
        runTask {
            repository.submitQuoteRequest(name, phone, projectTitle, waterSource, capacity, requirements)
                .onSuccess { no ->
                    notify("Quotation request $no submitted.")
                    onDone()
                }
        }
    }

    fun submitServiceRequest(
        type: ServiceRequestType,
        category: String,
        name: String,
        phone: String,
        address: String,
        preferredDate: String,
        description: String,
        onDone: () -> Unit
    ) {
        runTask {
            repository.submitServiceRequest(type, category, name, phone, address, preferredDate, description)
                .onSuccess { ticket ->
                    notify("${type.label} ticket $ticket submitted.")
                    onDone()
                }
        }
    }

    fun saveProfile(name: String, phone: String, city: String, address: String) {
        runTask {
            repository.updateProfile(name, phone, city, address).onSuccess {
                notify("Profile updated.")
            }
        }
    }

    // ---------- MEDIA UPLOAD ----------

    suspend fun uploadImageUri(context: Context, uri: Uri, purpose: String): Result<String> {
        _isBusy.value = true
        return try {
            val encoded = MediaHelper.encodeUriForUpload(context, uri).getOrElse { err ->
                notify(err.message ?: "Image encoding failed")
                return Result.failure(err)
            }
            repository.uploadMediaAsset(purpose, encoded).also { res ->
                res.onFailure { notify(it.message ?: "Upload failed") }
            }
        } finally {
            _isBusy.value = false
        }
    }

    suspend fun loadBitmap(mediaId: String): Bitmap? = repository.fetchMediaBitmap(mediaId)

    // ---------- ADMIN ACTIONS ----------

    fun seedCatalog() {
        runTask {
            repository.seedInitialCatalogIfEmpty().onSuccess { count ->
                notify(if (count > 0) "Added $count catalog products (Admin Review Required)." else "All initial catalog products are already present.")
            }
        }
    }

    fun saveProduct(
        existingId: String?,
        product: Product,
        cost: ProductCost,
        allowPriceOverwrite: Boolean,
        onDone: () -> Unit
    ) {
        runTask {
            repository.saveProductAndCost(existingId, product, cost, allowPriceOverwrite).onSuccess {
                notify("Product saved successfully.")
                onDone()
            }
        }
    }

    fun deleteProduct(productId: String) {
        runTask {
            repository.deleteProduct(productId).onSuccess { notify("Product deleted.") }
        }
    }

    fun adjustStock(productId: String, type: InventoryTxType, qty: Long, note: String, allowNegative: Boolean, onDone: () -> Unit) {
        runTask {
            repository.adjustStock(productId, type, qty, note, allowNegativeOverride = allowNegative).onSuccess {
                notify("Inventory updated (${type.label}).")
                onDone()
            }
        }
    }

    fun updateOrderStatus(order: Order, status: OrderStatus, deductStock: Boolean) {
        runTask {
            repository.updateOrderStatusAdmin(order, status, deductStock).onSuccess {
                notify("Order ${order.orderNumber} updated to ${status.label}.")
            }
        }
    }

    fun updateServiceTicket(requestId: String, status: ServiceStatus, notes: String) {
        runTask {
            repository.updateServiceRequestAdmin(requestId, status, notes).onSuccess {
                notify("Service ticket updated to ${status.label}.")
            }
        }
    }

    fun saveBanner(existingId: String?, banner: Banner, onDone: () -> Unit) {
        runTask {
            repository.saveBanner(existingId, banner).onSuccess {
                notify("Banner saved.")
                onDone()
            }
        }
    }

    fun deleteBanner(id: String) {
        runTask {
            repository.deleteBanner(id).onSuccess { notify("Banner removed.") }
        }
    }

    fun savePublicSettings(settings: PublicSettings, msg: String = "Business settings saved.") {
        runTask {
            repository.savePublicSettings(settings).onSuccess { notify(msg) }
        }
    }

    fun savePricingSettings(settings: PricingSettings) {
        runTask {
            repository.savePricingSettings(settings).onSuccess { notify("Pricing margin rules saved.") }
        }
    }

    fun saveInvoice(
        existingId: String?,
        userId: String,
        invoiceNumber: String,
        invoiceDate: String,
        dueDate: String,
        orderId: String,
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        lineItems: List<InvoiceLineItem>,
        discount: Double,
        taxAmount: Double,
        amountPaid: Double,
        notes: String,
        onDone: (String) -> Unit
    ) {
        runTask {
            repository.saveInvoiceAdmin(
                existingId, userId, invoiceNumber, invoiceDate, dueDate, orderId,
                customerName, customerPhone, customerAddress, lineItems, discount, taxAmount, amountPaid, notes
            ).onSuccess { id ->
                notify("Invoice saved successfully.")
                onDone(id)
            }
        }
    }

    fun recordPayment(invoice: Invoice, amountPaid: Double) {
        runTask {
            repository.markInvoicePayment(invoice, amountPaid).onSuccess {
                notify("Payment status updated for ${invoice.invoiceNumber}.")
            }
        }
    }

    fun saveQuotation(
        existingId: String?,
        userId: String,
        customerName: String,
        customerPhone: String,
        projectTitle: String,
        requirements: String,
        items: List<InvoiceLineItem>,
        discount: Double,
        validUntil: String,
        status: QuoteStatus,
        onDone: () -> Unit
    ) {
        runTask {
            repository.saveQuotationAdmin(
                existingId, userId, customerName, customerPhone, projectTitle, requirements, items, discount, validUntil, status
            ).onSuccess {
                notify("Quotation saved.")
                onDone()
            }
        }
    }

    fun savePlantAssembly(
        existingId: String?,
        existingDeducted: Boolean,
        plantCode: String,
        plantName: String,
        plantCategory: String,
        plantCapacity: String,
        plantModel: String,
        assemblyDate: String,
        customerName: String,
        orderNumber: String,
        technicalNotes: String,
        status: AssemblyStatus,
        components: List<BomComponentItem>,
        labourCost: Double,
        transportationCost: Double,
        otherExpenses: Double,
        deductFromInventory: Boolean,
        allowNegativeStock: Boolean,
        onDone: () -> Unit
    ) {
        runTask {
            repository.savePlantAssemblyAdmin(
                existingId, existingDeducted, plantCode, plantName, plantCategory, plantCapacity,
                plantModel, assemblyDate, customerName, orderNumber, technicalNotes, status,
                components, labourCost, transportationCost, otherExpenses, deductFromInventory, allowNegativeStock
            ).onSuccess {
                notify("Plant Assembly Record saved.")
                onDone()
            }
        }
    }

    fun deletePlantAssembly(id: String) {
        runTask {
            repository.deletePlantAssemblyAdmin(id).onSuccess { notify("Assembly record deleted.") }
        }
    }

    fun grantStaff(uid: String, email: String, name: String, role: String) {
        runTask {
            repository.grantStaffRole(uid, email, name, role).onSuccess { notify("Staff access granted.") }
        }
    }

    fun revokeStaff(uid: String) {
        runTask {
            repository.revokeStaffRole(uid).onSuccess { notify("Staff access revoked.") }
        }
    }

    private fun runTask(block: suspend () -> Result<*>) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                block().onFailure { err ->
                    notify(err.localizedMessage ?: "Operation failed.")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }
}
