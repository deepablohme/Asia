package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.model.AppLanguage
import com.example.model.ChatMessage
import com.example.model.FirestoreSparePart
import com.example.model.IdDocumentType
import com.example.model.InputSanitizer
import com.example.model.NegotiationThread
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.PartCategory
import com.example.model.PartCondition
import com.example.model.PaymentCategory
import com.example.model.PaymentMethod
import com.example.model.ReceiptStatus
import com.example.model.ServiceOption
import com.example.model.ShipmentDoc
import com.example.model.SparePart
import com.example.model.SupplierDoc
import com.example.model.UserProfileDoc
import com.example.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val Context.asiaDataStore by preferencesDataStore(name = "asia_auto_prefs")

class MarketplaceRepository(
    private val db: FirebaseFirestore,
    private val appContext: Context,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        appContext = context.applicationContext
    )

    private val keyLang = stringPreferencesKey("app_language")
    private val keyVehicle = stringPreferencesKey("selected_vehicle")

    val localLanguageFlow: Flow<AppLanguage> = appContext.asiaDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLang])
    }

    val localVehicleFlow: Flow<String> = appContext.asiaDataStore.data.map { prefs ->
        prefs[keyVehicle] ?: CatalogSeed.presetVehicles.first()
    }

    suspend fun setLocalLanguage(lang: AppLanguage) {
        appContext.asiaDataStore.edit { it[keyLang] = lang.code }
    }

    suspend fun setLocalVehicle(vehicle: String) {
        val safe = InputSanitizer.sanitizeText(vehicle, 80)
        if (safe.length >= 2) {
            appContext.asiaDataStore.edit { it[keyVehicle] = safe }
        }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeOrders(userId: String): Flow<List<OrderRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/orders"
        emitAll(
            db.collection("users").document(uid).collection("orders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePublicSpareParts(): Flow<List<SparePart>> = flow {
        val uid = requireUserId()
        val path = "spare_parts"
        emitAll(
            db.collection("spare_parts")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FirestoreSparePart::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSuppliers(): Flow<List<SupplierDoc>> = flow {
        val uid = requireUserId()
        val path = "suppliers"
        emitAll(
            db.collection("suppliers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SupplierDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeShipments(userId: String, isAdmin: Boolean): Flow<List<ShipmentDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "shipments"
        val query = if (isAdmin) {
            db.collection("shipments")
        } else {
            db.collection("shipments").whereEqualTo("customerUid", uid)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ShipmentDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(user: FirebaseUser, initialLang: AppLanguage, initialVehicle: String): Result<Unit> {
        val docPath = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            check(uid == user.uid) { "User mismatch" }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = InputSanitizer.sanitizeText(user.displayName ?: "Asia Driver", 80).ifBlank { "Asia Driver" }
                val safeVehicle = InputSanitizer.sanitizeText(initialVehicle, 80).ifBlank { "Toyota Harrier 2020" }
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to user.email?.let { InputSanitizer.sanitizeText(it, 120) },
                    "role" to UserRole.CUSTOMER.key,
                    "idDocumentType" to IdDocumentType.NONE.key,
                    "selectedVehicle" to safeVehicle,
                    "vehicles" to listOf(safeVehicle, "BMW 330i G20", "Nissan X-Trail T32").distinct().take(10),
                    "language" to initialLang.code,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveUserRegistrationRole(
        userId: String,
        displayName: String,
        contact: String,
        role: UserRole,
        idDocType: IdDocumentType,
        idNumber: String,
        companyName: String,
        customerLocation: String = "",
        preferredPaymentMethod: PaymentMethod = PaymentMethod.MPESA
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write rejected" }

            val safeName = InputSanitizer.sanitizeText(displayName, 80).ifBlank { "Asia Driver" }
            val safeContact = InputSanitizer.sanitizeText(contact, 100)
            val safeIdType = if (role.requiresGovernmentId()) {
                if (idDocType == IdDocumentType.NONE) IdDocumentType.NIDA else idDocType
            } else {
                idDocType
            }
            val safeIdNo = InputSanitizer.sanitizeIdNumber(idNumber)
            if (role.requiresGovernmentId()) {
                require(safeIdNo.length >= 6) { "NIDA or Voter ID required" }
            }
            val safeCompany = InputSanitizer.sanitizeText(companyName, 100).takeIf { it.isNotBlank() }
            val safeLocation = InputSanitizer.sanitizeText(customerLocation, 160).takeIf { it.isNotBlank() }

            val updateMap = mutableMapOf<String, Any>(
                "displayName" to safeName,
                "role" to role.key,
                "idDocumentType" to safeIdType.key,
                "preferredPaymentMethod" to preferredPaymentMethod.key,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (safeContact.contains("@")) {
                updateMap["email"] = safeContact
            } else if (safeContact.isNotBlank()) {
                updateMap["phone"] = InputSanitizer.sanitizePhone(safeContact)
            }
            if (safeIdNo.isNotBlank()) {
                updateMap["idNumber"] = safeIdNo
            }
            if (safeCompany != null) {
                updateMap["companyName"] = safeCompany
            }
            if (safeLocation != null) {
                updateMap["customerLocation"] = safeLocation
            }

            db.collection("users").document(uid).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateVehiclePreferences(userId: String, selectedVehicle: String, vehicles: List<String>): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write rejected" }
            val safeSelected = InputSanitizer.sanitizeText(selectedVehicle, 80)
            require(safeSelected.length >= 2) { "Vehicle name too short" }
            val safeList = (listOf(safeSelected) + vehicles.map { InputSanitizer.sanitizeText(it, 80) })
                .filter { it.length >= 2 }
                .distinct()
                .take(10)
            appContext.asiaDataStore.edit { it[keyVehicle] = safeSelected }
            db.collection("users").document(uid).update(
                mapOf(
                    "selectedVehicle" to safeSelected,
                    "vehicles" to safeList,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncLanguage(userId: String, lang: AppLanguage): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            appContext.asiaDataStore.edit { it[keyLang] = lang.code }
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write rejected" }
            db.collection("users").document(uid).update(
                mapOf(
                    "language" to lang.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishSparePart(
        userId: String,
        sellerName: String,
        sellerPhone: String,
        name: String,
        partNumber: String,
        category: PartCategory,
        brand: String,
        condition: PartCondition,
        priceTzs: Long,
        stockCount: Int = 10,
        supplierId: String = "",
        supplierName: String = "",
        compatibleVehicle: String,
        description: String,
        photoUri: String?,
        existingPartId: String? = null
    ): Result<Unit> {
        var docPath = "spare_parts"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write rejected" }

            val safeSeller = InputSanitizer.sanitizeText(sellerName, 80).ifBlank { "Verified Seller" }
            val safePhone = InputSanitizer.sanitizePhone(sellerPhone).ifBlank { "+255610852319" }
            val safeName = InputSanitizer.sanitizeText(name, 120)
            val safePartNo = InputSanitizer.sanitizePartNumber(partNumber)
            val safeBrand = InputSanitizer.sanitizeText(brand, 40).ifBlank { "Toyota" }
            val safeVehicle = InputSanitizer.sanitizeText(compatibleVehicle, 120).ifBlank { "Universal" }
            val safeDesc = InputSanitizer.sanitizeText(description, 600).ifBlank { "$safeName ($safePartNo)" }
            val safePhoto = photoUri?.let { InputSanitizer.sanitizeText(it, 500) }?.takeIf { it.isNotBlank() }
            val safeStock = stockCount.coerceIn(0, 100_000).toLong()
            val safeSupplierId = InputSanitizer.sanitizePartNumber(supplierId).takeIf { it.isNotBlank() }
            val safeSupplierName = InputSanitizer.sanitizeText(supplierName, 100).takeIf { it.isNotBlank() }

            require(safeName.length >= 2) { "Invalid part name" }
            require(safePartNo.length >= 2) { "Invalid part number" }
            require(safePhone.length >= 6) { "Invalid seller phone" }
            require(priceTzs in 500L..500_000_000L) { "Invalid price" }

            val docRef = if (!existingPartId.isNullOrBlank()) {
                db.collection("spare_parts").document(existingPartId)
            } else {
                db.collection("spare_parts").document()
            }
            docPath = docRef.path

            val snap = if (!existingPartId.isNullOrBlank()) docRef.get().await() else null
            if (snap != null && snap.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "sellerId" to uid,
                    "sellerName" to safeSeller,
                    "sellerPhone" to safePhone,
                    "nameEn" to safeName,
                    "nameSw" to safeName,
                    "partNumber" to safePartNo,
                    "category" to if (category == PartCategory.ALL) PartCategory.ENGINE.key else category.key,
                    "brand" to safeBrand,
                    "condition" to condition.key,
                    "priceTzs" to priceTzs,
                    "stockCount" to safeStock,
                    "compatibleVehicle" to safeVehicle,
                    "descriptionEn" to safeDesc,
                    "descriptionSw" to safeDesc,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeSupplierId != null) updateMap["supplierId"] = safeSupplierId
                if (safeSupplierName != null) updateMap["supplierName"] = safeSupplierName
                if (safePhoto != null) updateMap["photoUri"] = safePhoto
                docRef.update(updateMap).await()
            } else {
                val payload = mapOf(
                    "sellerId" to uid,
                    "sellerName" to safeSeller,
                    "sellerPhone" to safePhone,
                    "nameEn" to safeName,
                    "nameSw" to safeName,
                    "partNumber" to safePartNo,
                    "category" to if (category == PartCategory.ALL) PartCategory.ENGINE.key else category.key,
                    "brand" to safeBrand,
                    "condition" to condition.key,
                    "priceTzs" to priceTzs,
                    "stockCount" to safeStock,
                    "supplierId" to safeSupplierId,
                    "supplierName" to safeSupplierName,
                    "compatibleVehicle" to safeVehicle,
                    "descriptionEn" to safeDesc,
                    "descriptionSw" to safeDesc,
                    "photoUri" to safePhoto,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addSupplier(
        userId: String,
        name: String,
        phone: String,
        area: String,
        specialtyBrands: String,
        idDocType: IdDocumentType,
        idNumber: String
    ): Result<SupplierDoc> {
        var docPath = "suppliers"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write rejected" }
            val safeName = InputSanitizer.sanitizeText(name, 100)
            val safePhone = InputSanitizer.sanitizePhone(phone)
            val safeArea = InputSanitizer.sanitizeText(area, 120)
            val safeBrands = InputSanitizer.sanitizeText(specialtyBrands, 160).ifBlank { "Universal OEM" }
            val safeIdType = if (idDocType == IdDocumentType.NONE) IdDocumentType.NIDA else idDocType
            val safeIdNo = InputSanitizer.sanitizeIdNumber(idNumber)

            require(safeName.length >= 2) { "Supplier name required" }
            require(safePhone.length >= 6) { "Phone required" }
            require(safeArea.length >= 2) { "Area required" }
            require(safeIdNo.length >= 6) { "NIDA or Voter ID required" }

            val docRef = db.collection("suppliers").document()
            docPath = docRef.path
            val payload = mapOf(
                "createdByUid" to uid,
                "name" to safeName,
                "phone" to safePhone,
                "area" to safeArea,
                "specialtyBrands" to safeBrands,
                "idDocumentType" to safeIdType.key,
                "idNumber" to safeIdNo,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                SupplierDoc(
                    id = docRef.id,
                    createdByUid = uid,
                    name = safeName,
                    phone = safePhone,
                    area = safeArea,
                    specialtyBrands = safeBrands,
                    idDocumentType = safeIdType.key,
                    idNumber = safeIdNo
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun placeOrder(
        userId: String,
        customerName: String,
        itemsSummary: String,
        itemCount: Int,
        subtotalTzs: Long,
        discountTzs: Long,
        deliveryFeeTzs: Long,
        totalTzs: Long,
        promoCode: String?,
        serviceOption: ServiceOption,
        paymentCategory: PaymentCategory,
        paymentMethod: PaymentMethod,
        workshopBranch: String?,
        deliveryAddress: String,
        customerPhone: String,
        vehicleModel: String
    ): Result<OrderRecord> {
        var docPath = "users/$userId/orders"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write rejected" }

            val safeSummary = InputSanitizer.sanitizeText(itemsSummary, 500)
            val safeAddress = InputSanitizer.sanitizeText(deliveryAddress, 200)
            val safePhone = InputSanitizer.sanitizePhone(customerPhone)
            val safeVehicle = InputSanitizer.sanitizeText(vehicleModel, 80).ifBlank { "Toyota Harrier 2020" }
            val safePromo = promoCode?.let { InputSanitizer.sanitizePromo(it) }?.takeIf { it.isNotBlank() }
            val safeBranch = workshopBranch?.let { InputSanitizer.sanitizeText(it, 120) }?.takeIf { it.isNotBlank() }
            val safeCustomerName = InputSanitizer.sanitizeText(customerName, 80).ifBlank { "Asia Driver" }

            require(safeSummary.isNotBlank()) { "Order summary empty" }
            require(safeAddress.length >= 3) { "Delivery address too short" }
            require(safePhone.length >= 6) { "Phone number too short" }
            require(itemCount in 1..200) { "Invalid item count" }

            val docRef = db.collection("users").document(uid).collection("orders").document()
            docPath = docRef.path
            val orderNo = "ASIA-${(1000..9999).random()}"

            val payload = mapOf(
                "userId" to uid,
                "orderNumber" to orderNo,
                "itemsSummary" to safeSummary,
                "itemCount" to itemCount.toLong(),
                "subtotalTzs" to subtotalTzs,
                "discountTzs" to discountTzs,
                "deliveryFeeTzs" to deliveryFeeTzs,
                "totalTzs" to totalTzs,
                "promoCode" to safePromo,
                "serviceOption" to serviceOption.key,
                "paymentCategory" to paymentCategory.key,
                "paymentMethod" to paymentMethod.key,
                "workshopBranch" to safeBranch,
                "deliveryAddress" to safeAddress,
                "customerPhone" to safePhone,
                "vehicleModel" to safeVehicle,
                "status" to OrderStatus.ACCEPTED.key,
                "receiptStatus" to ReceiptStatus.NOT_REQUESTED.key,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()

            // Create dispatch record in /shipments/{orderId} for Admin cargo tracking
            val shipPayload = mapOf(
                "orderId" to docRef.id,
                "customerUid" to uid,
                "customerName" to safeCustomerName,
                "customerPhone" to safePhone,
                "orderNumber" to orderNo,
                "itemsSummary" to safeSummary,
                "serviceOption" to serviceOption.key,
                "deliveryAddress" to safeAddress,
                "status" to OrderStatus.ACCEPTED.key,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("shipments").document(docRef.id).set(shipPayload).await()

            Result.success(
                OrderRecord(
                    id = docRef.id,
                    userId = uid,
                    orderNumber = orderNo,
                    itemsSummary = safeSummary,
                    itemCount = itemCount.toLong(),
                    subtotalTzs = subtotalTzs,
                    discountTzs = discountTzs,
                    deliveryFeeTzs = deliveryFeeTzs,
                    totalTzs = totalTzs,
                    promoCode = safePromo,
                    serviceOption = serviceOption.key,
                    paymentCategory = paymentCategory.key,
                    paymentMethod = paymentMethod.key,
                    workshopBranch = safeBranch,
                    deliveryAddress = safeAddress,
                    customerPhone = safePhone,
                    vehicleModel = safeVehicle,
                    status = OrderStatus.ACCEPTED.key,
                    receiptStatus = ReceiptStatus.NOT_REQUESTED.key
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun requestReceipt(userId: String, orderId: String): Result<Unit> {
        val docPath = "users/$userId/orders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write rejected" }
            require(orderId.isNotBlank()) { "Order ID blank" }

            db.collection("users").document(uid)
                .collection("orders").document(orderId)
                .update(
                    mapOf(
                        "receiptStatus" to ReceiptStatus.ISSUED.key,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun advanceOrderStatus(userId: String, orderId: String, currentStatus: OrderStatus): Result<Unit> {
        val docPath = "users/$userId/orders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write rejected" }
            require(orderId.isNotBlank()) { "Order ID blank" }
            val next = currentStatus.nextStage()
                ?: return Result.failure(IllegalStateException("Order already received"))

            db.collection("users").document(uid)
                .collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to next.key,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            try {
                db.collection("shipments").document(orderId)
                    .update(
                        mapOf(
                            "status" to next.key,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            } catch (_: Exception) {
                // Shipment doc is optional for legacy orders
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateShipment(
        shipmentId: String,
        supplierId: String?,
        supplierName: String?,
        trackingNote: String?,
        nextStatus: OrderStatus
    ): Result<Unit> {
        val docPath = "shipments/$shipmentId"
        return try {
            requireUserId()
            require(shipmentId.isNotBlank()) { "Shipment ID blank" }
            val updateMap = mutableMapOf<String, Any>(
                "status" to nextStatus.key,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            supplierId?.takeIf { it.isNotBlank() }?.let { updateMap["assignedSupplierId"] = it }
            supplierName?.let { InputSanitizer.sanitizeText(it, 100) }?.takeIf { it.isNotBlank() }?.let {
                updateMap["assignedSupplierName"] = it
            }
            trackingNote?.let { InputSanitizer.sanitizeText(it, 240) }?.takeIf { it.isNotBlank() }?.let {
                updateMap["trackingNote"] = it
            }
            db.collection("shipments").document(shipmentId).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeNegotiationThreads(userId: String): Flow<List<NegotiationThread>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "negotiations"
        emitAll(
            db.collection("negotiations")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(NegotiationThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeChatMessages(chatId: String, userId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "negotiations/$chatId/messages"
        emitAll(
            db.collection("negotiations").document(chatId)
                .collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun startOrGetNegotiation(
        userId: String,
        buyerName: String,
        sellerId: String,
        shopName: String,
        shopPhone: String,
        partName: String,
        partNumber: String,
        listedPriceTzs: Long,
        initialMessage: String
    ): Result<String> {
        var docPath = "negotiations"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write rejected" }

            val safeShopName = InputSanitizer.sanitizeText(shopName, 80).ifBlank { "MeC Auto Hub" }
            val safeShopPhone = InputSanitizer.sanitizePhone(shopPhone).ifBlank { "+255610852319" }
            val safePartName = InputSanitizer.sanitizeText(partName, 120).ifBlank { "Spare Part Inquiry" }
            val safePartNo = InputSanitizer.sanitizePartNumber(partNumber).ifBlank { "OEM" }
            val safeMsg = InputSanitizer.sanitizeText(initialMessage, 500).ifBlank { "Hello, is this spare part available?" }
            val safeSellerId = sellerId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(64).ifBlank { "shop_kariakoo" }
            val participants = listOf(uid, safeSellerId).distinct().take(5)

            val docRef = db.collection("negotiations").document()
            docPath = docRef.path
            val payload = mapOf(
                "buyerId" to uid,
                "sellerId" to safeSellerId,
                "participantUids" to participants,
                "shopName" to safeShopName,
                "shopPhone" to safeShopPhone,
                "partName" to safePartName,
                "partNumber" to safePartNo,
                "listedPriceTzs" to listedPriceTzs.coerceIn(0L, 500_000_000L),
                "lastMessage" to safeMsg,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            val msgRef = docRef.collection("messages").document()
            val msgPayload = mapOf(
                "senderId" to uid,
                "senderName" to InputSanitizer.sanitizeText(buyerName, 80).ifBlank { "Buyer" },
                "senderRole" to "BUYER",
                "participantUids" to participants,
                "text" to safeMsg,
                "createdAt" to FieldValue.serverTimestamp()
            )
            msgRef.set(msgPayload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(
        chatId: String,
        userId: String,
        senderName: String,
        participantUids: List<String>,
        text: String,
        offerPriceTzs: Long? = null
    ): Result<Unit> {
        val docPath = "negotiations/$chatId/messages"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write rejected" }
            require(chatId.isNotBlank()) { "Chat ID blank" }

            val safeText = InputSanitizer.sanitizeText(text, 600)
            require(safeText.isNotBlank()) { "Empty message" }
            val validOffer = offerPriceTzs?.takeIf { it in 500L..500_000_000L }

            val chatRef = db.collection("negotiations").document(chatId)
            val msgRef = chatRef.collection("messages").document()

            val msgPayload = mapOf(
                "senderId" to uid,
                "senderName" to InputSanitizer.sanitizeText(senderName, 80).ifBlank { "Buyer" },
                "senderRole" to "BUYER",
                "participantUids" to participantUids,
                "text" to safeText,
                "offerPriceTzs" to validOffer,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            msgRef.set(msgPayload).await()
            chatRef.update(
                mapOf(
                    "lastMessage" to safeText,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
