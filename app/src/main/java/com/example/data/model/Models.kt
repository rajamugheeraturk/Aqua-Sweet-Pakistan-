package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

object CompanyDefaults {
    const val NAME = "AQUA SWEET PAKISTAN"
    const val TAGLINE = "WATER PURIFICATION TECHNOLOGIES"
    const val PHONE_PRIMARY = "0346-4690260"
    const val PHONE_SECONDARY = "0311-2406678"
    const val WHATSAPP_PRIMARY = "923464690260"
    const val EMAIL = "aquasweetpakistan@gmail.com"
    const val ADMIN_EMAIL = "rajamugheeraturk@gmail.com"
}

enum class ProductCategory(val key: String, val displayName: String, val shortName: String, val assetKey: String) {
    DOMESTIC_RO("DOMESTIC_RO", "Domestic RO Systems", "Domestic RO", "domestic_ro"),
    COMMERCIAL_RO("COMMERCIAL_RO", "Commercial RO Plants", "Commercial RO", "commercial_ro"),
    INDUSTRIAL_RO("INDUSTRIAL_RO", "Industrial RO Plants", "Industrial RO", "hero_ro_plant"),
    MEMBRANES("MEMBRANES", "RO Membranes", "Membranes", "filters_membranes"),
    FILTERS("FILTERS", "Filters & Cartridges", "Filters", "filters_membranes"),
    PUMPS("PUMPS", "Pumps & Motors", "Pumps", "commercial_ro"),
    TANKS_VESSELS("TANKS_VESSELS", "Tanks & Pressure Vessels", "Tanks", "commercial_ro"),
    FITTINGS("FITTINGS", "Fittings, Valves & Meters", "Fittings", "filters_membranes"),
    WATER_TREATMENT("WATER_TREATMENT", "Water Treatment Equipment", "Treatment", "hero_ro_plant");

    companion object {
        fun fromKey(key: String): ProductCategory =
            entries.firstOrNull { it.key == key } ?: DOMESTIC_RO
    }
}

enum class AvailabilityStatus(val label: String) {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock"),
    ON_ORDER("On Order"),
    QUOTE_ONLY("Request a Quote");

    companion object {
        fun fromRaw(raw: String): AvailabilityStatus =
            entries.firstOrNull { it.name == raw } ?: QUOTE_ONLY
    }
}

enum class OrderStatus(val label: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    PROCESSING("Processing"),
    DISPATCHED("Dispatched"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class QuoteStatus(val label: String) {
    REQUESTED("Requested"),
    ISSUED("Issued"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    CONVERTED("Converted");

    companion object {
        fun fromRaw(raw: String): QuoteStatus =
            entries.firstOrNull { it.name == raw } ?: REQUESTED
    }
}

enum class ServiceRequestType(val label: String) {
    INSTALLATION("Installation"),
    MAINTENANCE("Maintenance"),
    COMPLAINT("Complaint");

    companion object {
        fun fromRaw(raw: String): ServiceRequestType =
            entries.firstOrNull { it.name == raw } ?: MAINTENANCE
    }
}

enum class ServiceStatus(val label: String) {
    OPEN("Open"),
    SCHEDULED("Scheduled"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String): ServiceStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

enum class PaymentStatus(val label: String) {
    UNPAID("Unpaid"),
    PARTIAL("Partial"),
    PAID("Paid");

    companion object {
        fun fromRaw(raw: String): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: UNPAID
    }
}

enum class AssemblyStatus(val label: String) {
    DRAFT("Draft"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String): AssemblyStatus =
            entries.firstOrNull { it.name == raw } ?: DRAFT
    }
}

enum class InventoryTxType(val label: String, val isAddition: Boolean) {
    STOCK_IN("Stock In", true),
    STOCK_OUT("Stock Out", false),
    SOLD("Sold", false),
    ASSEMBLY_USED("Assembly Used", false),
    ASSEMBLY_RESTORED("Assembly Restored", true),
    RETURNED("Returned", true),
    DAMAGED("Damaged", false),
    ADJUSTMENT("Adjustment", true);

    companion object {
        fun fromRaw(raw: String): InventoryTxType =
            entries.firstOrNull { it.name == raw } ?: ADJUSTMENT
    }
}

enum class ComponentCostBucket(val label: String) {
    MEMBRANE("Membrane"),
    PUMP("Pump"),
    FILTER("Filter"),
    FITTINGS("Fittings"),
    TANK("Tank / Vessel"),
    ELECTRICAL("Electrical"),
    OTHER("Other Material");

    companion object {
        fun fromRaw(raw: String): ComponentCostBucket =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val address: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val sku: String = "",
    val name: String = "",
    val category: String = ProductCategory.DOMESTIC_RO.key,
    val subCategory: String = "",
    val description: String = "",
    val specifications: String = "",
    val brand: String = "",
    val model: String = "",
    val capacity: String = "",
    val sellingPrice: Double = 0.0,
    val stockQuantity: Long = 0L,
    val availabilityStatus: String = AvailabilityStatus.QUOTE_ONLY.name,
    val published: Boolean = true,
    val quoteOnly: Boolean = false,
    val priceApproved: Boolean = false,
    val imageAssetKey: String = "domestic_ro",
    val imageMediaIds: List<String> = emptyList(),
    val unit: String = "Unit",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProductCost(
    @DocumentId val id: String = "",
    val sku: String = "",
    val purchasePrice: Double = 0.0,
    val profitMargin: Double = 30.0,
    val marketReferencePrice: Double = 0.0,
    val marketPriceSource: String = "",
    val marketVerificationDate: String = "",
    val manualPriceOverride: Boolean = false,
    val autoRecalculate: Boolean = true,
    val adminReviewRequired: Boolean = true,
    val minStockLevel: Long = 2L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Banner(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val destinationRoute: String = "catalog",
    val mediaId: String = "",
    val enabled: Boolean = true,
    val displayOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicSettings(
    @DocumentId val id: String = "",
    val companyName: String = CompanyDefaults.NAME,
    val tagline: String = CompanyDefaults.TAGLINE,
    val phonePrimary: String = CompanyDefaults.PHONE_PRIMARY,
    val phoneSecondary: String = CompanyDefaults.PHONE_SECONDARY,
    val email: String = CompanyDefaults.EMAIL,
    val websiteUrl: String = "",
    val logoMediaId: String = "",
    val jazzCashQrMediaId: String = "",
    val jazzCashQrLabel: String = "JazzCash",
    val jazzCashQrEnabled: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PricingSettings(
    @DocumentId val id: String = "",
    val defaultMarginPercent: Double = 30.0,
    val autoRecalculateEnabled: Boolean = true,
    val taxPercent: Double = 0.0,
    val categoryMargins: Map<String, Double> = emptyMap(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderItem(
    val productId: String = "",
    val sku: String = "",
    val name: String = "",
    val qty: Long = 1L,
    val unitPrice: Double = 0.0,
    val lineTotal: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val deliveryAddress: String = "",
    val city: String = "",
    val notes: String = "",
    val items: List<Map<String, Any>> = emptyList(),
    val subtotal: Double = 0.0,
    val totalAmount: Double = 0.0,
    val status: String = OrderStatus.PENDING.name,
    val inventoryDeducted: Boolean = false,
    val invoiceId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Quotation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val quoteNumber: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val projectTitle: String = "",
    val waterSource: String = "",
    val requiredCapacity: String = "",
    val requirements: String = "",
    val items: List<Map<String, Any>> = emptyList(),
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val validUntil: String = "",
    val status: String = QuoteStatus.REQUESTED.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ticketNumber: String = "",
    val requestType: String = ServiceRequestType.INSTALLATION.name,
    val serviceCategory: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val address: String = "",
    val preferredDate: String = "",
    val description: String = "",
    val adminNotes: String = "",
    val status: String = ServiceStatus.OPEN.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Invoice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val invoiceNumber: String = "",
    val invoiceDate: String = "",
    val dueDate: String = "",
    val orderId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerAddress: String = "",
    val lineItems: List<Map<String, Any>> = emptyList(),
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val taxAmount: Double = 0.0,
    val grandTotal: Double = 0.0,
    val amountPaid: Double = 0.0,
    val balanceDue: Double = 0.0,
    val paymentStatus: String = PaymentStatus.UNPAID.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlantAssembly(
    @DocumentId val id: String = "",
    val plantCode: String = "",
    val plantName: String = "",
    val plantCategory: String = ProductCategory.COMMERCIAL_RO.key,
    val plantCapacity: String = "",
    val plantModel: String = "",
    val assemblyDate: String = "",
    val customerName: String = "",
    val orderNumber: String = "",
    val technicalNotes: String = "",
    val status: String = AssemblyStatus.DRAFT.name,
    val components: List<Map<String, Any>> = emptyList(),
    val membraneCost: Double = 0.0,
    val pumpCost: Double = 0.0,
    val filterCost: Double = 0.0,
    val fittingsCost: Double = 0.0,
    val tankCost: Double = 0.0,
    val electricalCost: Double = 0.0,
    val otherMaterialCost: Double = 0.0,
    val labourCost: Double = 0.0,
    val transportationCost: Double = 0.0,
    val otherExpenses: Double = 0.0,
    val totalAssemblyCost: Double = 0.0,
    val deductFromInventory: Boolean = true,
    val inventoryDeducted: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InventoryTransaction(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val sku: String = "",
    val type: String = InventoryTxType.STOCK_IN.name,
    val quantityChange: Long = 0L,
    val previousStock: Long = 0L,
    val newStock: Long = 0L,
    val referenceId: String = "",
    val note: String = "",
    val performedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRoleRecord(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val role: String = "STAFF",
    val displayName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val lineTotal: Double get() = product.sellingPrice * quantity
}

data class InvoiceLineItem(
    val description: String,
    val qty: Double,
    val unitPrice: Double,
    val isService: Boolean = false
) {
    val amount: Double get() = qty * unitPrice
    fun toMap(): Map<String, Any> = mapOf(
        "description" to description,
        "qty" to qty,
        "unitPrice" to unitPrice,
        "amount" to amount,
        "kind" to if (isService) "SERVICE" else "PRODUCT"
    )
}

data class BomComponentItem(
    val productId: String = "",
    val name: String,
    val productCode: String,
    val qty: Double,
    val unit: String,
    val unitCost: Double,
    val brandModel: String = "",
    val notes: String = "",
    val bucket: ComponentCostBucket = ComponentCostBucket.OTHER
) {
    val total: Double get() = qty * unitCost
    fun toMap(): Map<String, Any> = mapOf(
        "productId" to productId,
        "name" to name,
        "productCode" to productCode,
        "qty" to qty,
        "unit" to unit,
        "unitCost" to unitCost,
        "total" to total,
        "brandModel" to brandModel,
        "notes" to notes,
        "bucket" to bucket.name
    )
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

fun formatPkr(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
        minimumFractionDigits = 0
    }
    return "Rs. ${nf.format(amount)}"
}

fun calculateSellingPrice(purchasePrice: Double, marginPercent: Double): Double {
    if (purchasePrice <= 0.0) return 0.0
    return Math.round(purchasePrice * (1.0 + marginPercent / 100.0)).toDouble()
}

fun mapOrderItems(raw: List<Map<String, Any>>): List<OrderItem> = raw.map { m ->
    OrderItem(
        productId = m["productId"] as? String ?: "",
        sku = m["sku"] as? String ?: "",
        name = m["name"] as? String ?: "",
        qty = (m["qty"] as? Number)?.toLong() ?: 1L,
        unitPrice = (m["unitPrice"] as? Number)?.toDouble() ?: 0.0,
        lineTotal = (m["lineTotal"] as? Number)?.toDouble() ?: 0.0
    )
}

fun mapInvoiceLines(raw: List<Map<String, Any>>): List<InvoiceLineItem> = raw.map { m ->
    InvoiceLineItem(
        description = m["description"] as? String ?: "",
        qty = (m["qty"] as? Number)?.toDouble() ?: 1.0,
        unitPrice = (m["unitPrice"] as? Number)?.toDouble() ?: 0.0,
        isService = (m["kind"] as? String) == "SERVICE"
    )
}

fun mapBomComponents(raw: List<Map<String, Any>>): List<BomComponentItem> = raw.map { m ->
    BomComponentItem(
        productId = m["productId"] as? String ?: "",
        name = m["name"] as? String ?: "",
        productCode = m["productCode"] as? String ?: "",
        qty = (m["qty"] as? Number)?.toDouble() ?: 1.0,
        unit = m["unit"] as? String ?: "Pcs",
        unitCost = (m["unitCost"] as? Number)?.toDouble() ?: 0.0,
        brandModel = m["brandModel"] as? String ?: "",
        notes = m["notes"] as? String ?: "",
        bucket = ComponentCostBucket.fromRaw(m["bucket"] as? String ?: "OTHER")
    )
}
