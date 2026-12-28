package com.example.data.firebase

import android.content.Context
import android.graphics.Bitmap
import com.example.R
import com.example.data.model.AdminRoleRecord
import com.example.data.model.AssemblyStatus
import com.example.data.model.AvailabilityStatus
import com.example.data.model.Banner
import com.example.data.model.BomComponentItem
import com.example.data.model.CompanyDefaults
import com.example.data.model.ComponentCostBucket
import com.example.data.model.InventoryTransaction
import com.example.data.model.InventoryTxType
import com.example.data.model.Invoice
import com.example.data.model.InvoiceLineItem
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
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
import com.example.data.model.calculateSellingPrice
import com.example.data.seed.InitialCatalogSeed
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AquaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before continuing.")

    private fun todayDate(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun shortId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(10)}"

    // ---------- ROLE & PROFILE ----------

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals(CompanyDefaults.ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    suspend fun ensureUserProfile(): Result<Unit> = runSafeWrite(OperationType.WRITE, "users") {
        val user = auth.currentUser ?: error("Not signed in")
        val docRef = db.collection("users").document(user.uid)
        val existing = docRef.get().await()
        if (!existing.exists()) {
            docRef.set(
                mapOf(
                    "userId" to user.uid,
                    "displayName" to (user.displayName?.take(120)?.ifBlank { "Customer" } ?: "Customer"),
                    "email" to (user.email ?: "unknown@example.com").take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId).snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logErrors(OperationType.GET, path, userId)
        )
    }

    suspend fun updateProfile(
        displayName: String,
        phone: String,
        city: String,
        address: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "users") {
        val uid = requireUserId()
        db.collection("users").document(uid).update(
            mapOf(
                "displayName" to displayName.trim().take(120).ifBlank { "Customer" },
                "phone" to phone.trim().take(40),
                "city" to city.trim().take(80),
                "address" to address.trim().take(400),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    fun observeAllUsers(): Flow<List<UserProfile>> =
        observeCollection("users", isAdminOnly = true) {
            db.collection("users").snapshots().map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayName.lowercase() }
            }
        }

    fun observeAdmins(): Flow<List<AdminRoleRecord>> =
        observeCollection("admins", isAdminOnly = true) {
            db.collection("admins").snapshots().map { snap ->
                snap.toObjects(AdminRoleRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    suspend fun grantStaffRole(uid: String, email: String, displayName: String, role: String): Result<Unit> =
        runSafeWrite(OperationType.WRITE, "admins/$uid") {
            requireUserId()
            require(uid.isNotBlank() && uid.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) { "Enter a valid Firebase UID." }
            require(email.contains("@")) { "Enter a valid email address." }
            db.collection("admins").document(uid.trim()).set(
                mapOf(
                    "uid" to uid.trim(),
                    "email" to email.trim().take(160),
                    "displayName" to displayName.trim().take(120),
                    "role" to if (role == "ADMIN") "ADMIN" else "STAFF",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun revokeStaffRole(uid: String): Result<Unit> =
        runSafeWrite(OperationType.DELETE, "admins/$uid") {
            requireUserId()
            db.collection("admins").document(uid).delete().await()
        }

    // ---------- PUBLIC & PRICING SETTINGS ----------

    fun observePublicSettings(): Flow<PublicSettings> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("public_settings").document("general").snapshots()
                .map {
                    it.toObject(PublicSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: PublicSettings()
                }
                .logErrors(OperationType.GET, "public_settings/general", uid)
        )
    }

    suspend fun savePublicSettings(settings: PublicSettings): Result<Unit> =
        runSafeWrite(OperationType.WRITE, "public_settings/general") {
            requireUserId()
            db.collection("public_settings").document("general").set(
                mapOf(
                    "companyName" to settings.companyName.trim().ifBlank { CompanyDefaults.NAME }.take(120),
                    "tagline" to settings.tagline.trim().take(160),
                    "phonePrimary" to settings.phonePrimary.trim().take(40),
                    "phoneSecondary" to settings.phoneSecondary.trim().take(40),
                    "email" to settings.email.trim().take(160),
                    "websiteUrl" to settings.websiteUrl.trim().take(300),
                    "logoMediaId" to settings.logoMediaId.trim().take(128),
                    "jazzCashQrMediaId" to settings.jazzCashQrMediaId.trim().take(128),
                    "jazzCashQrLabel" to settings.jazzCashQrLabel.trim().ifBlank { "JazzCash" }.take(40),
                    "jazzCashQrEnabled" to settings.jazzCashQrEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    fun observePricingSettings(): Flow<PricingSettings> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("pricing_settings").document("default").snapshots()
                .map {
                    it.toObject(PricingSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: PricingSettings()
                }
                .logErrors(OperationType.GET, "pricing_settings/default", uid)
        )
    }

    suspend fun savePricingSettings(settings: PricingSettings): Result<Unit> =
        runSafeWrite(OperationType.WRITE, "pricing_settings/default") {
            requireUserId()
            require(settings.defaultMarginPercent in 0.0..500.0) { "Margin must be 0%–500%." }
            require(settings.taxPercent in 0.0..50.0) { "Tax must be 0%–50%." }
            db.collection("pricing_settings").document("default").set(
                mapOf(
                    "defaultMarginPercent" to settings.defaultMarginPercent,
                    "autoRecalculateEnabled" to settings.autoRecalculateEnabled,
                    "taxPercent" to settings.taxPercent,
                    "categoryMargins" to settings.categoryMargins,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    // ---------- PERSISTENT MEDIA ASSETS ----------

    suspend fun uploadMediaAsset(purpose: String, encoded: EncodedMedia): Result<String> {
        val mediaId = shortId("img")
        val path = "media_assets/$mediaId"
        return try {
            val uid = requireUserId()
            db.collection("media_assets").document(mediaId).set(
                mapOf(
                    "purpose" to purpose,
                    "mimeType" to encoded.mimeType,
                    "base64Data" to encoded.base64Data,
                    "fileName" to encoded.fileName,
                    "uploadedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            MediaHelper.decodeBase64(mediaId, encoded.base64Data)
            Result.success(mediaId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchMediaBitmap(mediaId: String): Bitmap? {
        if (mediaId.isBlank()) return null
        MediaHelper.getCachedBitmap(mediaId)?.let { return it }
        return try {
            val doc = db.collection("media_assets").document(mediaId).get().await()
            val base64 = doc.getString("base64Data") ?: return null
            MediaHelper.decodeBase64(mediaId, base64)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "media_assets/$mediaId")
            null
        }
    }

    // ---------- PRODUCTS & PRIVATE COSTS ----------

    fun observePublishedProducts(): Flow<List<Product>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("products")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy({ it.category }, { it.name }))
                }
                .logErrors(OperationType.LIST, "products", uid)
        )
    }

    fun observeAllProductsAdmin(): Flow<List<Product>> =
        observeCollection("products", isAdminOnly = true) {
            db.collection("products").snapshots().map { snap ->
                snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy({ it.category }, { it.name }))
            }
        }

    fun observeProductCostsAdmin(): Flow<List<ProductCost>> =
        observeCollection("product_costs", isAdminOnly = true) {
            db.collection("product_costs").snapshots().map { snap ->
                snap.toObjects(ProductCost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    suspend fun seedInitialCatalogIfEmpty(): Result<Int> {
        return try {
            requireUserId()
            val existingDocs = db.collection("products").get().await().documents.map { it.id }.toSet()
            var created = 0
            val batches = InitialCatalogSeed.products
                .filter { it.docId !in existingDocs }
                .chunked(20) // Each item writes 2 docs (product + cost) = 40 ops/batch

            for (chunk in batches) {
                val batch = db.batch()
                for (seed in chunk) {
                    val prodRef = db.collection("products").document(seed.docId)
                    batch.set(
                        prodRef,
                        mapOf(
                            "sku" to seed.sku,
                            "name" to seed.name,
                            "category" to seed.category.key,
                            "subCategory" to seed.subCategory,
                            "description" to seed.description,
                            "specifications" to "",
                            "brand" to "Aqua Sweet Pakistan",
                            "model" to seed.sku,
                            "capacity" to seed.capacity,
                            "sellingPrice" to 0.0,
                            "stockQuantity" to 0L,
                            "availabilityStatus" to AvailabilityStatus.QUOTE_ONLY.name,
                            "published" to true,
                            "quoteOnly" to seed.quoteOnly,
                            "priceApproved" to false,
                            "imageAssetKey" to seed.category.assetKey,
                            "imageMediaIds" to emptyList<String>(),
                            "unit" to seed.unit,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val costRef = db.collection("product_costs").document(seed.docId)
                    batch.set(
                        costRef,
                        mapOf(
                            "sku" to seed.sku,
                            "purchasePrice" to 0.0,
                            "profitMargin" to 30.0,
                            "marketReferencePrice" to 0.0,
                            "marketPriceSource" to "",
                            "marketVerificationDate" to "",
                            "manualPriceOverride" to false,
                            "autoRecalculate" to true,
                            "adminReviewRequired" to true,
                            "minStockLevel" to 2L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    created++
                }
                batch.commit().await()
            }
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products_seed")
            Result.failure(e)
        }
    }

    suspend fun saveProductAndCost(
        existingId: String?,
        product: Product,
        cost: ProductCost,
        allowPriceOverwrite: Boolean = false
    ): Result<String> {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: shortId("prd")
        val prodRef = db.collection("products").document(docId)
        val costRef = db.collection("product_costs").document(docId)
        return try {
            requireUserId()
            require(product.name.isNotBlank()) { "Product name is required." }
            require(product.sku.isNotBlank()) { "SKU / product code is required." }
            require(cost.purchasePrice >= 0.0) { "Purchase price cannot be negative." }
            require(cost.profitMargin in 0.0..500.0) { "Margin must be 0%–500%." }

            val finalSellingPrice = when {
                cost.manualPriceOverride -> product.sellingPrice.coerceAtLeast(0.0)
                cost.autoRecalculate && cost.purchasePrice > 0.0 && (allowPriceOverwrite || !product.priceApproved) ->
                    calculateSellingPrice(cost.purchasePrice, cost.profitMargin)
                else -> product.sellingPrice.coerceAtLeast(0.0)
            }

            val reviewRequired = cost.purchasePrice <= 0.0 && !product.quoteOnly
            val availability = when {
                product.quoteOnly -> AvailabilityStatus.QUOTE_ONLY.name
                product.stockQuantity <= 0L -> AvailabilityStatus.OUT_OF_STOCK.name
                product.stockQuantity <= cost.minStockLevel -> AvailabilityStatus.LOW_STOCK.name
                else -> AvailabilityStatus.IN_STOCK.name
            }

            val batch = db.batch()
            val prodMap = mutableMapOf<String, Any>(
                "sku" to product.sku.trim().take(64),
                "name" to product.name.trim().take(180),
                "category" to product.category,
                "subCategory" to product.subCategory.trim().take(80),
                "description" to product.description.trim().take(2000),
                "specifications" to product.specifications.trim().take(2000),
                "brand" to product.brand.trim().take(80),
                "model" to product.model.trim().take(80),
                "capacity" to product.capacity.trim().take(80),
                "sellingPrice" to finalSellingPrice,
                "stockQuantity" to product.stockQuantity,
                "availabilityStatus" to availability,
                "published" to product.published,
                "quoteOnly" to product.quoteOnly,
                "priceApproved" to (product.priceApproved && !reviewRequired),
                "imageAssetKey" to product.imageAssetKey.ifBlank { "domestic_ro" },
                "imageMediaIds" to product.imageMediaIds.take(8),
                "unit" to product.unit.ifBlank { "Unit" }.take(32),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingId.isNullOrBlank()) {
                prodMap["createdAt"] = FieldValue.serverTimestamp()
                batch.set(prodRef, prodMap)
            } else {
                batch.update(prodRef, prodMap)
            }

            val costMap = mapOf(
                "sku" to product.sku.trim().take(64),
                "purchasePrice" to cost.purchasePrice,
                "profitMargin" to cost.profitMargin,
                "marketReferencePrice" to cost.marketReferencePrice.coerceAtLeast(0.0),
                "marketPriceSource" to cost.marketPriceSource.trim().take(200),
                "marketVerificationDate" to cost.marketVerificationDate.trim().take(40),
                "manualPriceOverride" to cost.manualPriceOverride,
                "autoRecalculate" to cost.autoRecalculate,
                "adminReviewRequired" to reviewRequired,
                "minStockLevel" to cost.minStockLevel.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(costRef, costMap, SetOptions.merge())
            batch.commit().await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, prodRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> =
        runSafeWrite(OperationType.DELETE, "products/$productId") {
            requireUserId()
            val batch = db.batch()
            batch.delete(db.collection("products").document(productId))
            batch.delete(db.collection("product_costs").document(productId))
            batch.commit().await()
        }

    // ---------- BANNERS ----------

    fun observeEnabledBanners(): Flow<List<Banner>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("banners")
                .whereEqualTo("enabled", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Banner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayOrder }
                }
                .logErrors(OperationType.LIST, "banners", uid)
        )
    }

    fun observeAllBannersAdmin(): Flow<List<Banner>> =
        observeCollection("banners", isAdminOnly = true) {
            db.collection("banners").snapshots().map { snap ->
                snap.toObjects(Banner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayOrder }
            }
        }

    suspend fun saveBanner(existingId: String?, banner: Banner): Result<Unit> =
        runSafeWrite(OperationType.WRITE, "banners") {
            requireUserId()
            require(banner.title.isNotBlank()) { "Banner title is required." }
            val id = existingId?.takeIf { it.isNotBlank() } ?: shortId("bnr")
            val ref = db.collection("banners").document(id)
            val data = mutableMapOf<String, Any>(
                "title" to banner.title.trim().take(140),
                "description" to banner.description.trim().take(400),
                "destinationRoute" to banner.destinationRoute.ifBlank { "catalog" }.take(120),
                "mediaId" to banner.mediaId.take(128),
                "enabled" to banner.enabled,
                "displayOrder" to banner.displayOrder.coerceIn(0L, 1000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingId.isNullOrBlank()) {
                data["createdAt"] = FieldValue.serverTimestamp()
                ref.set(data).await()
            } else {
                ref.update(data).await()
            }
        }

    suspend fun deleteBanner(bannerId: String): Result<Unit> =
        runSafeWrite(OperationType.DELETE, "banners/$bannerId") {
            requireUserId()
            db.collection("banners").document(bannerId).delete().await()
        }

    // ---------- INVENTORY TRANSACTIONS ----------

    fun observeInventoryTransactions(): Flow<List<InventoryTransaction>> =
        observeCollection("inventory_transactions", isAdminOnly = true) {
            db.collection("inventory_transactions").snapshots().map { snap ->
                snap.toObjects(InventoryTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
        }

    suspend fun adjustStock(
        productId: String,
        txType: InventoryTxType,
        qty: Long,
        note: String,
        referenceId: String = "",
        allowNegativeOverride: Boolean = false
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "products/$productId") {
        val uid = requireUserId()
        require(qty > 0L) { "Quantity must be greater than zero." }
        val delta = if (txType.isAddition) qty else -qty

        db.runTransaction { tx ->
            val prodRef = db.collection("products").document(productId)
            val costRef = db.collection("product_costs").document(productId)
            val snap = tx.get(prodRef)
            check(snap.exists()) { "Product not found." }
            val costSnap = tx.get(costRef)
            val currentStock = snap.getLong("stockQuantity") ?: 0L
            val newStock = currentStock + delta
            if (newStock < 0L && !allowNegativeOverride) {
                throw IllegalStateException("Insufficient stock ($currentStock available). Enable override to allow negative stock.")
            }
            val quoteOnly = snap.getBoolean("quoteOnly") ?: false
            val minStock = costSnap.getLong("minStockLevel") ?: 2L
            val newAvail = when {
                quoteOnly -> AvailabilityStatus.QUOTE_ONLY.name
                newStock <= 0L -> AvailabilityStatus.OUT_OF_STOCK.name
                newStock <= minStock -> AvailabilityStatus.LOW_STOCK.name
                else -> AvailabilityStatus.IN_STOCK.name
            }
            tx.update(
                prodRef,
                mapOf(
                    "stockQuantity" to newStock,
                    "availabilityStatus" to newAvail,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txRef = db.collection("inventory_transactions").document(shortId("tx"))
            tx.set(
                txRef,
                mapOf(
                    "productId" to productId,
                    "productName" to (snap.getString("name") ?: ""),
                    "sku" to (snap.getString("sku") ?: ""),
                    "type" to txType.name,
                    "quantityChange" to delta,
                    "previousStock" to currentStock,
                    "newStock" to newStock,
                    "referenceId" to referenceId.take(128),
                    "note" to note.trim().take(400),
                    "performedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()
    }

    // ---------- ORDERS ----------

    fun observeMyOrders(userId: String): Flow<List<Order>> = flow {
        emitAll(
            db.collection("orders")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logErrors(OperationType.LIST, "orders", userId)
        )
    }

    fun observeAllOrdersAdmin(): Flow<List<Order>> =
        observeCollection("orders", isAdminOnly = true) {
            db.collection("orders").snapshots().map { snap ->
                snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
        }

    suspend fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        city: String,
        notes: String,
        items: List<Map<String, Any>>,
        subtotal: Double
    ): Result<String> {
        val orderId = shortId("ord")
        return try {
            val uid = requireUserId()
            require(customerName.isNotBlank()) { "Customer name is required." }
            require(customerPhone.trim().length >= 5) { "Valid phone number is required." }
            require(deliveryAddress.trim().length >= 3) { "Delivery address is required." }
            require(items.isNotEmpty()) { "Cart is empty." }
            val orderNo = "ORD-${SimpleDateFormat("yyMMdd", Locale.US).format(Date())}-${orderId.takeLast(4).uppercase()}"
            db.collection("orders").document(orderId).set(
                mapOf(
                    "userId" to uid,
                    "orderNumber" to orderNo,
                    "customerName" to customerName.trim().take(120),
                    "customerPhone" to customerPhone.trim().take(40),
                    "customerEmail" to (auth.currentUser?.email ?: "").take(160),
                    "deliveryAddress" to deliveryAddress.trim().take(400),
                    "city" to city.trim().take(80),
                    "notes" to notes.trim().take(600),
                    "items" to items,
                    "subtotal" to subtotal,
                    "totalAmount" to subtotal,
                    "status" to OrderStatus.PENDING.name,
                    "inventoryDeducted" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(orderNo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "orders/$orderId")
            Result.failure(e)
        }
    }

    suspend fun cancelMyPendingOrder(orderId: String): Result<Unit> =
        runSafeWrite(OperationType.UPDATE, "orders/$orderId") {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to OrderStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun updateOrderStatusAdmin(order: Order, newStatus: OrderStatus, deductStockOnConfirm: Boolean): Result<Unit> =
        runSafeWrite(OperationType.UPDATE, "orders/${order.id}") {
            val uid = requireUserId()
            db.collection("orders").document(order.id).update(
                mapOf(
                    "status" to newStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Safe one-time stock deduction when moving to CONFIRMED/DISPATCHED/DELIVERED
            if (deductStockOnConfirm && !order.inventoryDeducted &&
                newStatus in listOf(OrderStatus.CONFIRMED, OrderStatus.DISPATCHED, OrderStatus.DELIVERED)
            ) {
                for (item in order.items) {
                    val prodId = item["productId"] as? String ?: continue
                    val qty = (item["qty"] as? Number)?.toLong() ?: continue
                    if (prodId.isNotBlank() && qty > 0L) {
                        adjustStock(
                            productId = prodId,
                            txType = InventoryTxType.SOLD,
                            qty = qty,
                            note = "Order ${order.orderNumber}",
                            referenceId = order.id,
                            allowNegativeOverride = true
                        )
                    }
                }
                db.collection("orders").document(order.id).update(
                    mapOf(
                        "inventoryDeducted" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (uid.isBlank()) error("No auth user")
        }

    // ---------- QUOTATIONS ----------

    fun observeMyQuotations(userId: String): Flow<List<Quotation>> = flow {
        emitAll(
            db.collection("quotations")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Quotation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logErrors(OperationType.LIST, "quotations", userId)
        )
    }

    fun observeAllQuotationsAdmin(): Flow<List<Quotation>> =
        observeCollection("quotations", isAdminOnly = true) {
            db.collection("quotations").snapshots().map { snap ->
                snap.toObjects(Quotation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
        }

    suspend fun submitQuoteRequest(
        customerName: String,
        customerPhone: String,
        projectTitle: String,
        waterSource: String,
        requiredCapacity: String,
        requirements: String
    ): Result<String> {
        val quoteId = shortId("qt")
        return try {
            val uid = requireUserId()
            require(customerName.isNotBlank() && customerPhone.length >= 5) { "Name and valid phone are required." }
            require(projectTitle.isNotBlank()) { "Please enter a project or product title." }
            val quoteNo = "QT-${SimpleDateFormat("yyMMdd", Locale.US).format(Date())}-${quoteId.takeLast(4).uppercase()}"
            db.collection("quotations").document(quoteId).set(
                mapOf(
                    "userId" to uid,
                    "quoteNumber" to quoteNo,
                    "customerName" to customerName.trim().take(120),
                    "customerPhone" to customerPhone.trim().take(40),
                    "customerEmail" to (auth.currentUser?.email ?: "").take(160),
                    "projectTitle" to projectTitle.trim().take(180),
                    "waterSource" to waterSource.trim().take(120),
                    "requiredCapacity" to requiredCapacity.trim().take(80),
                    "requirements" to requirements.trim().take(1500),
                    "items" to emptyList<Map<String, Any>>(),
                    "subtotal" to 0.0,
                    "discount" to 0.0,
                    "totalAmount" to 0.0,
                    "status" to QuoteStatus.REQUESTED.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(quoteNo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "quotations/$quoteId")
            Result.failure(e)
        }
    }

    suspend fun saveQuotationAdmin(
        existingId: String?,
        userId: String,
        customerName: String,
        customerPhone: String,
        projectTitle: String,
        requirements: String,
        items: List<InvoiceLineItem>,
        discount: Double,
        validUntil: String,
        status: QuoteStatus
    ): Result<String> {
        val quoteId = existingId?.takeIf { it.isNotBlank() } ?: shortId("qt")
        return try {
            val uid = requireUserId()
            val subtotal = items.sumOf { it.amount }
            val total = (subtotal - discount).coerceAtLeast(0.0)
            val quoteNo = "QT-${SimpleDateFormat("yyMMdd", Locale.US).format(Date())}-${quoteId.takeLast(4).uppercase()}"
            val map = mutableMapOf<String, Any>(
                "userId" to userId.ifBlank { uid },
                "customerName" to customerName.trim().take(120),
                "customerPhone" to customerPhone.trim().take(40),
                "projectTitle" to projectTitle.trim().ifBlank { "Water Purification Quote" }.take(180),
                "requirements" to requirements.trim().take(1500),
                "items" to items.map { it.toMap() },
                "subtotal" to subtotal,
                "discount" to discount.coerceAtLeast(0.0),
                "totalAmount" to total,
                "validUntil" to validUntil.trim().take(40),
                "status" to status.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingId.isNullOrBlank()) {
                map["quoteNumber"] = quoteNo
                map["createdAt"] = FieldValue.serverTimestamp()
                db.collection("quotations").document(quoteId).set(map).await()
            } else {
                db.collection("quotations").document(quoteId).update(map).await()
            }
            Result.success(quoteId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "quotations/$quoteId")
            Result.failure(e)
        }
    }

    // ---------- SERVICE REQUESTS & COMPLAINTS ----------

    fun observeMyServiceRequests(userId: String): Flow<List<ServiceRequest>> = flow {
        emitAll(
            db.collection("service_requests")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServiceRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logErrors(OperationType.LIST, "service_requests", userId)
        )
    }

    fun observeAllServiceRequestsAdmin(): Flow<List<ServiceRequest>> =
        observeCollection("service_requests", isAdminOnly = true) {
            db.collection("service_requests").snapshots().map { snap ->
                snap.toObjects(ServiceRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
        }

    suspend fun submitServiceRequest(
        type: ServiceRequestType,
        serviceCategory: String,
        customerName: String,
        customerPhone: String,
        address: String,
        preferredDate: String,
        description: String
    ): Result<String> {
        val reqId = shortId("srv")
        return try {
            val uid = requireUserId()
            require(customerName.isNotBlank() && customerPhone.length >= 5) { "Name and valid phone are required." }
            require(description.trim().length >= 3) { "Please describe your service request or issue." }
            val ticket = "SR-${SimpleDateFormat("yyMMdd", Locale.US).format(Date())}-${reqId.takeLast(4).uppercase()}"
            db.collection("service_requests").document(reqId).set(
                mapOf(
                    "userId" to uid,
                    "ticketNumber" to ticket,
                    "requestType" to type.name,
                    "serviceCategory" to serviceCategory.trim().ifBlank { type.label }.take(120),
                    "customerName" to customerName.trim().take(120),
                    "customerPhone" to customerPhone.trim().take(40),
                    "address" to address.trim().take(400),
                    "preferredDate" to preferredDate.trim().take(40),
                    "description" to description.trim().take(1500),
                    "status" to ServiceStatus.OPEN.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ticket)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "service_requests/$reqId")
            Result.failure(e)
        }
    }

    suspend fun updateServiceRequestAdmin(requestId: String, status: ServiceStatus, adminNotes: String): Result<Unit> =
        runSafeWrite(OperationType.UPDATE, "service_requests/$requestId") {
            requireUserId()
            db.collection("service_requests").document(requestId).update(
                mapOf(
                    "status" to status.name,
                    "adminNotes" to adminNotes.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    // ---------- INVOICES ----------

    fun observeMyInvoices(userId: String): Flow<List<Invoice>> = flow {
        emitAll(
            db.collection("invoices")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Invoice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logErrors(OperationType.LIST, "invoices", userId)
        )
    }

    fun observeAllInvoicesAdmin(): Flow<List<Invoice>> =
        observeCollection("invoices", isAdminOnly = true) {
            db.collection("invoices").snapshots().map { snap ->
                snap.toObjects(Invoice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
        }

    suspend fun saveInvoiceAdmin(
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
        notes: String
    ): Result<String> {
        val invId = existingId?.takeIf { it.isNotBlank() } ?: shortId("inv")
        return try {
            val uid = requireUserId()
            require(customerName.isNotBlank()) { "Customer name is required." }
            require(lineItems.isNotEmpty()) { "Add at least one line item." }
            val subtotal = lineItems.sumOf { it.amount }
            val grandTotal = (subtotal - discount + taxAmount).coerceAtLeast(0.0)
            val paid = amountPaid.coerceAtLeast(0.0)
            val balance = (grandTotal - paid).coerceAtLeast(0.0)
            val payStatus = when {
                paid <= 0.0 && grandTotal > 0.0 -> PaymentStatus.UNPAID
                balance <= 0.0 -> PaymentStatus.PAID
                else -> PaymentStatus.PARTIAL
            }
            val finalNo = invoiceNumber.ifBlank {
                "INV-${SimpleDateFormat("yyMMdd", Locale.US).format(Date())}-${invId.takeLast(4).uppercase()}"
            }

            val data = mutableMapOf<String, Any>(
                "userId" to userId.ifBlank { uid },
                "invoiceNumber" to finalNo.take(60),
                "invoiceDate" to invoiceDate.ifBlank { todayDate() }.take(40),
                "dueDate" to dueDate.take(40),
                "orderId" to orderId.take(128),
                "customerName" to customerName.trim().take(120),
                "customerPhone" to customerPhone.trim().ifBlank { "N/A" }.take(40),
                "customerAddress" to customerAddress.trim().take(400),
                "lineItems" to lineItems.map { it.toMap() },
                "subtotal" to subtotal,
                "discount" to discount.coerceAtLeast(0.0),
                "taxAmount" to taxAmount.coerceAtLeast(0.0),
                "grandTotal" to grandTotal,
                "amountPaid" to paid,
                "balanceDue" to balance,
                "paymentStatus" to payStatus.name,
                "notes" to notes.trim().take(1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingId.isNullOrBlank()) {
                data["createdAt"] = FieldValue.serverTimestamp()
                db.collection("invoices").document(invId).set(data).await()
            } else {
                db.collection("invoices").document(invId).update(data).await()
            }
            if (orderId.isNotBlank()) {
                try {
                    db.collection("orders").document(orderId).update(
                        mapOf("invoiceId" to invId, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                } catch (_: Exception) { /* optional back-link */ }
            }
            Result.success(invId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "invoices/$invId")
            Result.failure(e)
        }
    }

    suspend fun markInvoicePayment(invoice: Invoice, amountPaid: Double): Result<Unit> =
        runSafeWrite(OperationType.UPDATE, "invoices/${invoice.id}") {
            requireUserId()
            val paid = amountPaid.coerceAtLeast(0.0)
            val balance = (invoice.grandTotal - paid).coerceAtLeast(0.0)
            val status = when {
                paid <= 0.0 && invoice.grandTotal > 0.0 -> PaymentStatus.UNPAID
                balance <= 0.0 -> PaymentStatus.PAID
                else -> PaymentStatus.PARTIAL
            }
            db.collection("invoices").document(invoice.id).update(
                mapOf(
                    "amountPaid" to paid,
                    "balanceDue" to balance,
                    "paymentStatus" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    // ---------- PRIVATE ADMIN-ONLY: PLANT ASSEMBLY RECORDS (BOM) ----------

    fun observePlantAssembliesAdmin(): Flow<List<PlantAssembly>> =
        observeCollection("plant_assemblies", isAdminOnly = true) {
            db.collection("plant_assemblies").snapshots().map { snap ->
                snap.toObjects(PlantAssembly::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
        }

    suspend fun savePlantAssemblyAdmin(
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
        allowNegativeStock: Boolean = false
    ): Result<String> {
        val bomId = existingId?.takeIf { it.isNotBlank() } ?: shortId("bom")
        return try {
            val uid = requireUserId()
            require(plantName.isNotBlank()) { "Plant name is required." }
            val code = plantCode.ifBlank { "BOM-${bomId.takeLast(5).uppercase()}" }

            val membraneCost = components.filter { it.bucket == ComponentCostBucket.MEMBRANE }.sumOf { it.total }
            val pumpCost = components.filter { it.bucket == ComponentCostBucket.PUMP }.sumOf { it.total }
            val filterCost = components.filter { it.bucket == ComponentCostBucket.FILTER }.sumOf { it.total }
            val fittingsCost = components.filter { it.bucket == ComponentCostBucket.FITTINGS }.sumOf { it.total }
            val tankCost = components.filter { it.bucket == ComponentCostBucket.TANK }.sumOf { it.total }
            val electricalCost = components.filter { it.bucket == ComponentCostBucket.ELECTRICAL }.sumOf { it.total }
            val otherMatCost = components.filter { it.bucket == ComponentCostBucket.OTHER }.sumOf { it.total }
            val totalCost = membraneCost + pumpCost + filterCost + fittingsCost +
                tankCost + electricalCost + otherMatCost +
                labourCost.coerceAtLeast(0.0) + transportationCost.coerceAtLeast(0.0) + otherExpenses.coerceAtLeast(0.0)

            var deductedFlag = existingDeducted
            // Deduct only once when assembly is confirmed/in-progress/completed/delivered
            val shouldDeduct = deductFromInventory && !existingDeducted &&
                status in listOf(AssemblyStatus.IN_PROGRESS, AssemblyStatus.COMPLETED, AssemblyStatus.DELIVERED)
            val shouldRestore = existingDeducted && status == AssemblyStatus.CANCELLED

            if (shouldDeduct) {
                for (comp in components.filter { it.productId.isNotBlank() && it.qty > 0.0 }) {
                    val qtyLong = Math.ceil(comp.qty).toLong()
                    adjustStock(
                        productId = comp.productId,
                        txType = InventoryTxType.ASSEMBLY_USED,
                        qty = qtyLong,
                        note = "Assembly $code: $plantName",
                        referenceId = bomId,
                        allowNegativeOverride = allowNegativeStock
                    ).getOrThrow()
                }
                deductedFlag = true
            } else if (shouldRestore) {
                for (comp in components.filter { it.productId.isNotBlank() && it.qty > 0.0 }) {
                    val qtyLong = Math.ceil(comp.qty).toLong()
                    adjustStock(
                        productId = comp.productId,
                        txType = InventoryTxType.ASSEMBLY_RESTORED,
                        qty = qtyLong,
                        note = "Cancelled Assembly $code",
                        referenceId = bomId,
                        allowNegativeOverride = true
                    ).getOrThrow()
                }
                deductedFlag = false
            }

            val payload = mutableMapOf<String, Any>(
                "plantCode" to code.take(60),
                "plantName" to plantName.trim().take(180),
                "plantCategory" to plantCategory.take(80),
                "plantCapacity" to plantCapacity.trim().take(80),
                "plantModel" to plantModel.trim().take(80),
                "assemblyDate" to assemblyDate.ifBlank { todayDate() }.take(40),
                "customerName" to customerName.trim().take(120),
                "orderNumber" to orderNumber.trim().take(60),
                "technicalNotes" to technicalNotes.trim().take(2000),
                "status" to status.name,
                "components" to components.map { it.toMap() },
                "membraneCost" to membraneCost,
                "pumpCost" to pumpCost,
                "filterCost" to filterCost,
                "fittingsCost" to fittingsCost,
                "tankCost" to tankCost,
                "electricalCost" to electricalCost,
                "otherMaterialCost" to otherMatCost,
                "labourCost" to labourCost.coerceAtLeast(0.0),
                "transportationCost" to transportationCost.coerceAtLeast(0.0),
                "otherExpenses" to otherExpenses.coerceAtLeast(0.0),
                "totalAssemblyCost" to totalCost,
                "deductFromInventory" to deductFromInventory,
                "inventoryDeducted" to deductedFlag,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (existingId.isNullOrBlank()) {
                payload["createdBy"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                db.collection("plant_assemblies").document(bomId).set(payload).await()
            } else {
                db.collection("plant_assemblies").document(bomId).update(payload).await()
            }
            Result.success(bomId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "plant_assemblies/$bomId")
            Result.failure(e)
        }
    }

    suspend fun deletePlantAssemblyAdmin(id: String): Result<Unit> =
        runSafeWrite(OperationType.DELETE, "plant_assemblies/$id") {
            requireUserId()
            db.collection("plant_assemblies").document(id).delete().await()
        }

    // ---------- HELPERS ----------

    private fun <T> observeCollection(
        path: String,
        isAdminOnly: Boolean,
        block: () -> Flow<T>
    ): Flow<T> = flow {
        val uid = requireUserId()
        if (isAdminOnly) {
            emitAll(block().logErrors(OperationType.LIST, path, uid))
        } else {
            emitAll(block().logErrors(OperationType.LIST, path, uid))
        }
    }

    private fun <T> Flow<T>.logErrors(
        opType: OperationType,
        path: String,
        uid: String
    ): Flow<T> = this.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, opType, path)
        }
        throw error
    }

    private suspend fun runSafeWrite(
        op: OperationType,
        path: String,
        block: suspend () -> Unit
    ): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }
}
