package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String) {
    SW("SW"),
    EN("EN");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: SW
    }
}

enum class MainTab {
    HOME,
    SEARCH,
    OFFERS,
    CART,
    PROFILE
}

enum class UserRole(val key: String) {
    CUSTOMER("CUSTOMER"),
    SUPPLIER("SUPPLIER"),
    STAFF_ADMIN("STAFF_ADMIN");

    fun requiresGovernmentId(): Boolean = this == SUPPLIER || this == STAFF_ADMIN
    fun canUploadSpareParts(): Boolean = this == STAFF_ADMIN

    companion object {
        fun fromKey(raw: String?): UserRole =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: CUSTOMER
    }
}

enum class IdDocumentType(val key: String) {
    NONE("NONE"),
    NIDA("NIDA"),
    VOTER_ID("VOTER_ID");

    companion object {
        fun fromKey(raw: String?): IdDocumentType =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: NONE
    }
}

enum class ServiceOption(val key: String) {
    IN_SHOP_SERVICE("IN_SHOP_SERVICE"),
    PARTS_ONLY_DELIVERY("PARTS_ONLY_DELIVERY");

    companion object {
        fun fromKey(raw: String?): ServiceOption =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: PARTS_ONLY_DELIVERY
    }
}

enum class PaymentCategory(val key: String) {
    CASH("CASH"),
    ONLINE_BANK("ONLINE_BANK"),
    ONLINE_MOBILE("ONLINE_MOBILE");

    companion object {
        fun fromKey(raw: String?): PaymentCategory =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: ONLINE_MOBILE
    }
}

enum class PartCategory(val key: String) {
    ALL("ALL"),
    BRAKES("BRAKES"),
    ENGINE("ENGINE"),
    OIL("OIL"),
    ELECTRICAL("ELECTRICAL"),
    TIRES("TIRES"),
    BODY("BODY");

    companion object {
        fun fromKey(raw: String?): PartCategory =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: ENGINE
    }
}

enum class PartCondition(val key: String) {
    NEW("NEW"),
    USED("USED");

    companion object {
        fun fromKey(raw: String?): PartCondition =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: NEW
    }
}

enum class PaymentMethod(val key: String, val category: PaymentCategory) {
    CASH("CASH", PaymentCategory.CASH),
    BANK_TRANSFER("BANK_TRANSFER", PaymentCategory.ONLINE_BANK),
    CARD("CARD", PaymentCategory.ONLINE_BANK),
    MPESA("MPESA", PaymentCategory.ONLINE_MOBILE),
    TIGOPESA("TIGOPESA", PaymentCategory.ONLINE_MOBILE),
    AIRTEL_MONEY("AIRTEL_MONEY", PaymentCategory.ONLINE_MOBILE),
    WHATSAPP_ORDER("WHATSAPP_ORDER", PaymentCategory.ONLINE_MOBILE);

    companion object {
        fun fromKey(raw: String?): PaymentMethod =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: MPESA
    }
}

enum class OrderStatus(val key: String, val stepIndex: Int) {
    ACCEPTED("ACCEPTED", 0),
    DISPATCHED("DISPATCHED", 1),
    ON_THE_WAY("ON_THE_WAY", 2),
    RECEIVED("RECEIVED", 3);

    fun nextStage(): OrderStatus? = when (this) {
        ACCEPTED -> DISPATCHED
        DISPATCHED -> ON_THE_WAY
        ON_THE_WAY -> RECEIVED
        RECEIVED -> null
    }

    companion object {
        fun fromKey(raw: String?): OrderStatus =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: ACCEPTED
    }
}

enum class ReceiptStatus(val key: String) {
    NOT_REQUESTED("NOT_REQUESTED"),
    ISSUED("ISSUED");

    companion object {
        fun fromKey(raw: String?): ReceiptStatus =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: NOT_REQUESTED
    }
}

data class SparePart(
    val id: String,
    val nameEn: String,
    val nameSw: String,
    val partNumber: String,
    val category: PartCategory,
    val brand: String,
    val condition: PartCondition,
    val priceTzs: Long,
    val originalPriceTzs: Long? = null,
    val discountPercent: Int = 0,
    val rating: Double = 4.8,
    val reviewCount: Int = 42,
    val compatibleVehicles: List<String> = emptyList(),
    val descriptionEn: String,
    val descriptionSw: String,
    val specs: Map<String, String> = emptyMap(),
    val sellerName: String = "ASIA AUTO HUB",
    val sellerPhone: String = "+255712345678",
    val imageResName: String = "brakes",
    val photoUri: String? = null,
    val vipVerified: Boolean = true,
    val sellerUploaded: Boolean = false,
    val stockCount: Int = 10,
    val supplierId: String = "sup_asia_hq",
    val supplierName: String = "Asia Auto OEM Hub"
) {
    fun isInStock(): Boolean = stockCount > 0
    fun localizedName(lang: AppLanguage): String = if (lang == AppLanguage.SW) nameSw else nameEn
    fun localizedDesc(lang: AppLanguage): String = if (lang == AppLanguage.SW) descriptionSw else descriptionEn

    fun matchesVehicle(vehicle: String): Boolean {
        if (vehicle.isBlank()) return true
        val tokens = vehicle.lowercase().split(" ").filter { it.length >= 3 }
        return compatibleVehicles.any { compat ->
            val lc = compat.lowercase()
            lc.contains("universal") || lc.contains("all") ||
                tokens.any { token -> lc.contains(token) }
        } || brand.lowercase().let { b -> vehicle.lowercase().contains(b) }
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreSparePart(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerPhone: String = "",
    val nameEn: String = "",
    val nameSw: String = "",
    val partNumber: String = "",
    val category: String = "ENGINE",
    val brand: String = "Toyota",
    val condition: String = "NEW",
    val priceTzs: Long = 0L,
    val stockCount: Long = 10L,
    val supplierId: String = "",
    val supplierName: String = "",
    val compatibleVehicle: String = "",
    val descriptionEn: String = "",
    val descriptionSw: String = "",
    val photoUri: String? = null,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): SparePart {
        val cat = PartCategory.fromKey(category)
        val cond = PartCondition.fromKey(condition)
        return SparePart(
            id = id,
            nameEn = nameEn,
            nameSw = nameSw,
            partNumber = partNumber,
            category = cat,
            brand = brand,
            condition = cond,
            priceTzs = priceTzs,
            originalPriceTzs = null,
            discountPercent = 0,
            rating = 4.9,
            reviewCount = 1,
            compatibleVehicles = compatibleVehicle.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            descriptionEn = descriptionEn,
            descriptionSw = descriptionSw,
            specs = buildMap {
                put("OEM / Part No.", partNumber)
                put("Brand", brand)
                put("Condition", cond.key)
                put("Fitment", compatibleVehicle)
                put("Seller", sellerName)
                if (supplierName.isNotBlank()) put("Supplier", supplierName)
            },
            sellerName = sellerName,
            sellerPhone = sellerPhone,
            imageResName = when (cat) {
                PartCategory.BRAKES -> "brakes"
                PartCategory.ENGINE, PartCategory.OIL -> "engine"
                PartCategory.ELECTRICAL, PartCategory.TIRES, PartCategory.BODY -> "wheels"
                PartCategory.ALL -> "brakes"
            },
            photoUri = photoUri,
            vipVerified = supplierName.isNotBlank(),
            sellerUploaded = true,
            stockCount = stockCount.toInt().coerceAtLeast(0),
            supplierId = supplierId,
            supplierName = supplierName.ifBlank { sellerName }
        )
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val phone: String? = null,
    val role: String = "CUSTOMER",
    val idDocumentType: String = "NONE",
    val idNumber: String? = null,
    val companyName: String? = null,
    val customerLocation: String? = null,
    val preferredPaymentMethod: String = "MPESA",
    val selectedVehicle: String = "Toyota Harrier 2020",
    val vehicles: List<String> = listOf("Toyota Harrier 2020", "BMW 330i G20", "Nissan X-Trail T32"),
    val language: String = "SW",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val itemsSummary: String = "",
    val itemCount: Long = 1L,
    val subtotalTzs: Long = 0L,
    val discountTzs: Long = 0L,
    val deliveryFeeTzs: Long = 0L,
    val totalTzs: Long = 0L,
    val promoCode: String? = null,
    val serviceOption: String = "PARTS_ONLY_DELIVERY",
    val paymentCategory: String = "ONLINE_MOBILE",
    val paymentMethod: String = "MPESA",
    val workshopBranch: String? = null,
    val deliveryAddress: String = "",
    val customerPhone: String = "",
    val vehicleModel: String = "",
    val status: String = "ACCEPTED",
    val receiptStatus: String = "NOT_REQUESTED",
    val assignedSupplierName: String? = null,
    val trackingNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupplierDoc(
    @DocumentId val id: String = "",
    val createdByUid: String = "",
    val name: String = "",
    val phone: String = "",
    val area: String = "",
    val specialtyBrands: String = "",
    val idDocumentType: String = "NIDA",
    val idNumber: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ShipmentDoc(
    @DocumentId val id: String = "",
    val orderId: String = "",
    val customerUid: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val orderNumber: String = "",
    val itemsSummary: String = "",
    val serviceOption: String = "PARTS_ONLY_DELIVERY",
    val deliveryAddress: String = "",
    val assignedSupplierId: String? = null,
    val assignedSupplierName: String? = null,
    val trackingNote: String? = null,
    val status: String = "ACCEPTED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class SpareShop(
    val id: String,
    val name: String,
    val area: String,
    val distanceKm: String,
    val rating: Double,
    val specialtyEn: String,
    val specialtySw: String,
    val phone: String,
    val whatsappDigits: String
)

data class CartItem(
    val part: SparePart,
    val quantity: Int = 1
)

@Keep
@IgnoreExtraProperties
data class NegotiationThread(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val sellerId: String = "",
    val participantUids: List<String> = emptyList(),
    val shopName: String = "",
    val shopPhone: String = "+255610852319",
    val partName: String = "",
    val partNumber: String = "",
    val listedPriceTzs: Long = 0L,
    val lastMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: String = "BUYER",
    val participantUids: List<String> = emptyList(),
    val text: String = "",
    val offerPriceTzs: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AiPartRecognitionResult(
    val partNameEn: String,
    val partNameSw: String,
    val likelyPartNumber: String,
    val category: PartCategory,
    val compatibleBrand: String,
    val estimatedCondition: PartCondition,
    val diagnosticSummaryEn: String,
    val diagnosticSummarySw: String,
    val estimatedPriceTzs: Long
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

object AppContacts {
    const val WHATSAPP_NUMBER_DISPLAY = "+255610852319"
    const val WHATSAPP_DIGITS = "255610852319"
}

object InputSanitizer {
    private val dangerousPattern = Regex("[<>\"'`;{}\\[\\]\\\\]")
    private val multiSpacePattern = Regex("\\s+")

    fun sanitizeText(input: String, maxLen: Int = 120): String {
        val cleaned = input
            .replace(dangerousPattern, "")
            .replace(Regex("[\\p{Cntrl}&&[^\n\t]]"), "")
            .replace(multiSpacePattern, " ")
            .trim()
        return if (cleaned.length > maxLen) cleaned.substring(0, maxLen) else cleaned
    }

    fun sanitizePhone(input: String): String {
        val cleaned = input.filter { it.isDigit() || it == '+' }.trim()
        return if (cleaned.length > 16) cleaned.substring(0, 16) else cleaned
    }

    fun sanitizePartNumber(input: String): String {
        val cleaned = input.uppercase().filter { it.isLetterOrDigit() || it == '-' || it == '_' }.trim()
        return if (cleaned.length > 32) cleaned.substring(0, 32) else cleaned
    }

    fun sanitizeIdNumber(input: String): String {
        val cleaned = input.uppercase().filter { it.isLetterOrDigit() || it == '-' }.trim()
        return if (cleaned.length > 32) cleaned.substring(0, 32) else cleaned
    }

    fun sanitizePromo(input: String): String =
        input.uppercase().filter { it.isLetterOrDigit() }.take(16)

    fun sanitizeDigits(input: String, maxLen: Int = 4): String =
        input.filter { it.isDigit() }.take(maxLen)

    fun sanitizePrice(input: String): Long =
        input.filter { it.isDigit() }.take(10).toLongOrNull() ?: 0L
}
