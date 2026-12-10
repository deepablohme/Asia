package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiPartRecognitionService
import com.example.data.CatalogSeed
import com.example.data.MarketplaceRepository
import com.example.data.SoundAlertHelper
import com.example.model.AiPartRecognitionResult
import com.example.model.AppLanguage
import com.example.model.CartItem
import com.example.model.ChatMessage
import com.example.model.IdDocumentType
import com.example.model.InputSanitizer
import com.example.model.MainTab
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
import com.example.model.SpareShop
import com.example.model.SupplierDoc
import com.example.model.UiState
import com.example.model.UserProfileDoc
import com.example.model.UserRole
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MarketplaceViewModel(
    private val repository: MarketplaceRepository,
    private val appContext: Context,
    private val currentUserId: String?,
    private val userDisplayName: String,
    private val userEmail: String?,
    private val aiService: AiPartRecognitionService = AiPartRecognitionService()
) : ViewModel() {

    val isAuthenticated: Boolean = !currentUserId.isNullOrBlank()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.SW)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _selectedVehicle = MutableStateFlow(CatalogSeed.presetVehicles.first())
    val selectedVehicle: StateFlow<String> = _selectedVehicle.asStateFlow()

    private val _savedVehicles = MutableStateFlow(CatalogSeed.presetVehicles.take(3))
    val savedVehicles: StateFlow<List<String>> = _savedVehicles.asStateFlow()

    private val _filterByVehicleOnly = MutableStateFlow(false)
    val filterByVehicleOnly: StateFlow<Boolean> = _filterByVehicleOnly.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(PartCategory.ALL)
    val selectedCategory: StateFlow<PartCategory> = _selectedCategory.asStateFlow()

    private val _selectedBrand = MutableStateFlow<String?>(null)
    val selectedBrand: StateFlow<String?> = _selectedBrand.asStateFlow()

    private val _selectedCondition = MutableStateFlow<PartCondition?>(null)
    val selectedCondition: StateFlow<PartCondition?> = _selectedCondition.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _appliedPromo = MutableStateFlow<String?>(null)
    val appliedPromo: StateFlow<String?> = _appliedPromo.asStateFlow()

    private val _selectedPartForDetail = MutableStateFlow<SparePart?>(null)
    val selectedPartForDetail: StateFlow<SparePart?> = _selectedPartForDetail.asStateFlow()

    private val _showOrderTracking = MutableStateFlow(false)
    val showOrderTracking: StateFlow<Boolean> = _showOrderTracking.asStateFlow()

    private val _activeOrderId = MutableStateFlow<String?>(null)
    val activeOrderId: StateFlow<String?> = _activeOrderId.asStateFlow()

    private val _receiptOrder = MutableStateFlow<OrderRecord?>(null)
    val receiptOrder: StateFlow<OrderRecord?> = _receiptOrder.asStateFlow()

    private val _showLiveChat = MutableStateFlow(false)
    val showLiveChat: StateFlow<Boolean> = _showLiveChat.asStateFlow()

    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    private val _soundAlertsEnabled = MutableStateFlow(true)
    val soundAlertsEnabled: StateFlow<Boolean> = _soundAlertsEnabled.asStateFlow()

    private val _showAiScanner = MutableStateFlow(false)
    val showAiScanner: StateFlow<Boolean> = _showAiScanner.asStateFlow()

    private val _showAdminConsole = MutableStateFlow(false)
    val showAdminConsole: StateFlow<Boolean> = _showAdminConsole.asStateFlow()

    private val _aiScanState = MutableStateFlow<UiState<AiPartRecognitionResult>?>(null)
    val aiScanState: StateFlow<UiState<AiPartRecognitionResult>?> = _aiScanState.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // In-memory session stores used ONLY when unauthenticated (zero unauthenticated Firestore calls)
    private val _localGuestOrders = MutableStateFlow<List<OrderRecord>>(emptyList())
    private val _localGuestParts = MutableStateFlow<List<SparePart>>(emptyList())
    private val _localGuestSuppliers = MutableStateFlow(CatalogSeed.initialSuppliers)
    private val _localGuestShipments = MutableStateFlow<List<ShipmentDoc>>(emptyList())
    private val _localGuestThreads = MutableStateFlow<List<NegotiationThread>>(emptyList())
    private val _localGuestMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())

    private val _localMemberName = MutableStateFlow("")
    val localMemberName: StateFlow<String> = _localMemberName.asStateFlow()
    private val _localMemberContact = MutableStateFlow("")
    val localMemberContact: StateFlow<String> = _localMemberContact.asStateFlow()
    private val _localRole = MutableStateFlow(UserRole.CUSTOMER)
    private val _localIdDocType = MutableStateFlow(IdDocumentType.NONE)
    private val _localIdNumber = MutableStateFlow("")
    private val _localCompanyName = MutableStateFlow("")
    private val _localCustomerLocation = MutableStateFlow("")
    private val _localPreferredPayment = MutableStateFlow(PaymentMethod.MPESA)

    private var lastObservedThreadIdForSound: String? = null
    private var lastObservedMsgCount: Int = -1

    val userProfileState: StateFlow<UiState<UserProfileDoc?>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow<UiState<UserProfileDoc?>>(UiState.Success(null)).asStateFlow()
        } else {
            repository.observeUserProfile(currentUserId)
                .map<UserProfileDoc?, UiState<UserProfileDoc?>> { doc ->
                    if (doc != null) {
                        _language.value = AppLanguage.fromCode(doc.language)
                        if (doc.selectedVehicle.isNotBlank()) {
                            _selectedVehicle.value = doc.selectedVehicle
                        }
                        if (doc.vehicles.isNotEmpty()) {
                            _savedVehicles.value = doc.vehicles
                        }
                    }
                    UiState.Success(doc)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Error observing user profile", root)
                    emit(UiState.Error(root.message ?: "Failed to load profile"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = UiState.Loading
                )
        }

    val activeRole: StateFlow<UserRole> = combine(userProfileState, _localRole) { state, local ->
        val doc = (state as? UiState.Success)?.data
        if (doc != null) UserRole.fromKey(doc.role) else local
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UserRole.CUSTOMER)

    val activeIdDocType: StateFlow<IdDocumentType> = combine(userProfileState, _localIdDocType) { state, local ->
        val doc = (state as? UiState.Success)?.data
        if (doc != null) IdDocumentType.fromKey(doc.idDocumentType) else local
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), IdDocumentType.NONE)

    val activeIdNumber: StateFlow<String> = combine(userProfileState, _localIdNumber) { state, local ->
        val doc = (state as? UiState.Success)?.data
        doc?.idNumber ?: local
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "")

    val activeCompanyName: StateFlow<String> = combine(userProfileState, _localCompanyName) { state, local ->
        val doc = (state as? UiState.Success)?.data
        doc?.companyName ?: local
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "")

    val activeCustomerLocation: StateFlow<String> = combine(userProfileState, _localCustomerLocation) { state, local ->
        val doc = (state as? UiState.Success)?.data
        doc?.customerLocation ?: local
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "")

    val activePreferredPayment: StateFlow<PaymentMethod> = combine(userProfileState, _localPreferredPayment) { state, local ->
        val doc = (state as? UiState.Success)?.data
        if (doc != null) PaymentMethod.fromKey(doc.preferredPaymentMethod) else local
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), PaymentMethod.MPESA)

    val sellerPartsState: StateFlow<UiState<List<SparePart>>> =
        if (currentUserId.isNullOrBlank()) {
            _localGuestParts.map { UiState.Success(it) }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Success(emptyList())
            )
        } else {
            repository.observePublicSpareParts()
                .map<List<SparePart>, UiState<List<SparePart>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Error observing marketplace parts", root)
                    emit(UiState.Error(root.message ?: "Failed to sync marketplace parts"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = UiState.Loading
                )
        }

    // Dynamic updates (including Admin restocks) override seeded catalog items by matching ID
    val allCatalogParts: StateFlow<List<SparePart>> =
        sellerPartsState.map { state ->
            val dynamicParts = (state as? UiState.Success)?.data.orEmpty()
            val overrideIds = dynamicParts.map { it.id }.toSet()
            dynamicParts + CatalogSeed.initialParts.filterNot { it.id in overrideIds }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = CatalogSeed.initialParts
        )

    val suppliersState: StateFlow<UiState<List<SupplierDoc>>> =
        if (currentUserId.isNullOrBlank()) {
            _localGuestSuppliers.map { UiState.Success(it) }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Success(CatalogSeed.initialSuppliers)
            )
        } else {
            repository.observeSuppliers()
                .map<List<SupplierDoc>, UiState<List<SupplierDoc>>> { remote ->
                    val remoteIds = remote.map { it.id }.toSet()
                    UiState.Success(remote + CatalogSeed.initialSuppliers.filterNot { it.id in remoteIds })
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Success(CatalogSeed.initialSuppliers))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = UiState.Success(CatalogSeed.initialSuppliers)
                )
        }

    val shipmentsState: StateFlow<UiState<List<ShipmentDoc>>> =
        if (currentUserId.isNullOrBlank()) {
            _localGuestShipments.map { UiState.Success(it) }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Success(emptyList())
            )
        } else {
            activeRole.flatMapLatest { role ->
                repository.observeShipments(currentUserId, isAdmin = role == UserRole.STAFF_ADMIN)
                    .map<List<ShipmentDoc>, UiState<List<ShipmentDoc>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        Log.w(TAG, "Error observing shipments", root)
                        emit(UiState.Error(root.message ?: "Failed to load shipments"))
                    }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )
        }

    // Smart multi-token search supporting part number, car brand (with Swahili/colloquial spelling aliases), and combined queries
    val filteredParts: StateFlow<List<SparePart>> = combine(
        allCatalogParts,
        _searchQuery,
        _selectedCategory,
        _selectedBrand,
        _selectedCondition
    ) { parts, query, category, brand, condition ->
        fun normalizeAlias(token: String): String = when (token.lowercase()) {
            "nisani" -> "nissan"
            "marcedes", "mercedes", "benz", "mercedes-benz" -> "mercedes"
            "mitsubish", "mitsubushi" -> "mitsubishi"
            else -> token.lowercase()
        }

        val tokens = InputSanitizer.sanitizeText(query, 80)
            .lowercase()
            .split(" ")
            .filter { it.isNotBlank() }
            .map { normalizeAlias(it) }

        val normalizedSelectedBrand = brand?.let { normalizeAlias(it) }

        parts.filter { part ->
            val matchesCategory = category == PartCategory.ALL || part.category == category
            val partBrandNorm = normalizeAlias(part.brand)
            val matchesBrand = normalizedSelectedBrand == null ||
                partBrandNorm.contains(normalizedSelectedBrand) ||
                part.compatibleVehicles.any { normalizeAlias(it).contains(normalizedSelectedBrand) }
            val matchesCondition = condition == null || part.condition == condition

            val matchesQuery = if (tokens.isEmpty()) {
                true
            } else {
                val searchableCorpus = buildString {
                    append(part.nameEn.lowercase()).append(' ')
                    append(part.nameSw.lowercase()).append(' ')
                    append(part.partNumber.lowercase()).append(' ')
                    append(part.brand.lowercase()).append(' ')
                    append(partBrandNorm).append(' ')
                    append(part.category.key.lowercase()).append(' ')
                    append(part.compatibleVehicles.joinToString(" ").lowercase()).append(' ')
                    append(part.descriptionEn.lowercase()).append(' ')
                    append(part.descriptionSw.lowercase())
                }
                tokens.all { token -> searchableCorpus.contains(token) }
            }
            matchesCategory && matchesBrand && matchesCondition && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = CatalogSeed.initialParts
    )

    val ordersState: StateFlow<UiState<List<OrderRecord>>> =
        if (currentUserId.isNullOrBlank()) {
            _localGuestOrders.map { UiState.Success(it) }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Success(emptyList())
            )
        } else {
            repository.observeOrders(currentUserId)
                .map<List<OrderRecord>, UiState<List<OrderRecord>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Error observing orders", root)
                    emit(UiState.Error(root.message ?: "Failed to load orders"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = UiState.Loading
                )
        }

    val negotiationThreadsState: StateFlow<UiState<List<NegotiationThread>>> =
        if (currentUserId.isNullOrBlank()) {
            _localGuestThreads.map { UiState.Success(it) }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Success(emptyList())
            )
        } else {
            repository.observeNegotiationThreads(currentUserId)
                .map<List<NegotiationThread>, UiState<List<NegotiationThread>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Error observing negotiation threads", root)
                    emit(UiState.Error(root.message ?: "Failed to load chats"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = UiState.Loading
                )
        }

    val activeChatMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        _activeChatId.flatMapLatest { chatId ->
            if (chatId.isNullOrBlank()) {
                lastObservedThreadIdForSound = null
                lastObservedMsgCount = -1
                flowOf<UiState<List<ChatMessage>>>(UiState.Success(emptyList()))
            } else if (currentUserId.isNullOrBlank()) {
                _localGuestMessages.map { map ->
                    val msgs = map[chatId].orEmpty()
                    UiState.Success(msgs)
                }
            } else {
                repository.observeChatMessages(chatId, currentUserId)
                    .map<List<ChatMessage>, UiState<List<ChatMessage>>> { messages ->
                        if (lastObservedThreadIdForSound != chatId) {
                            lastObservedThreadIdForSound = chatId
                            lastObservedMsgCount = messages.size
                        } else if (messages.size > lastObservedMsgCount) {
                            lastObservedMsgCount = messages.size
                            if (_soundAlertsEnabled.value) {
                                viewModelScope.launch {
                                    SoundAlertHelper.playChatAlert(appContext)
                                }
                            }
                        } else {
                            lastObservedMsgCount = messages.size
                        }
                        UiState.Success(messages)
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        Log.w(TAG, "Error observing chat messages", root)
                        emit(UiState.Error(root.message ?: "Failed to load chat messages"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Success(emptyList())
        )

    init {
        viewModelScope.launch {
            repository.localLanguageFlow.collect { localLang ->
                _language.value = localLang
            }
        }
        viewModelScope.launch {
            repository.localVehicleFlow.collect { localVehicle ->
                _selectedVehicle.value = localVehicle
            }
        }
    }

    fun bootstrapProfile(user: FirebaseUser) {
        viewModelScope.launch {
            repository.ensureUserProfile(user, _language.value, _selectedVehicle.value)
        }
    }

    fun selectTab(tab: MainTab) {
        _showOrderTracking.value = false
        _showLiveChat.value = false
        _showAiScanner.value = false
        _showAdminConsole.value = false
        _selectedTab.value = tab
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.SW) AppLanguage.EN else AppLanguage.SW
        _language.value = next
        viewModelScope.launch {
            val uid = currentUserId
            if (uid.isNullOrBlank()) {
                repository.setLocalLanguage(next)
            } else {
                repository.syncLanguage(uid, next)
            }
        }
    }

    fun selectVehicle(vehicle: String) {
        val safe = InputSanitizer.sanitizeText(vehicle, 80)
        if (safe.length < 2) return
        _selectedVehicle.value = safe
        val updatedList = (listOf(safe) + _savedVehicles.value).distinct().take(10)
        _savedVehicles.value = updatedList
        viewModelScope.launch {
            val uid = currentUserId
            if (uid.isNullOrBlank()) {
                repository.setLocalVehicle(safe)
            } else {
                repository.updateVehiclePreferences(uid, safe, updatedList)
            }
        }
    }

    fun toggleFilterByVehicleOnly() {
        _filterByVehicleOnly.value = !_filterByVehicleOnly.value
    }

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun selectCategory(cat: PartCategory) {
        _selectedCategory.value = cat
    }

    fun selectBrand(brand: String?) {
        _selectedBrand.value = if (_selectedBrand.value == brand) null else brand
    }

    fun selectCondition(condition: PartCondition?) {
        _selectedCondition.value = condition
    }

    fun openPartDetail(part: SparePart) {
        _selectedPartForDetail.value = part
    }

    fun closePartDetail() {
        _selectedPartForDetail.value = null
    }

    fun addToCart(part: SparePart, qty: Int = 1, addedMsg: String, outOfStockMsg: String? = null) {
        if (!part.isInStock()) {
            _toastMessage.value = outOfStockMsg ?: addedMsg
            return
        }
        val current = _cartItems.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.part.id == part.id }
        val maxAllowed = part.stockCount.coerceIn(1, 50)
        if (existingIdx >= 0) {
            val prev = current[existingIdx]
            current[existingIdx] = prev.copy(quantity = (prev.quantity + qty).coerceAtMost(maxAllowed))
        } else {
            current.add(CartItem(part = part, quantity = qty.coerceIn(1, maxAllowed)))
        }
        _cartItems.value = current
        _toastMessage.value = addedMsg
    }

    fun updateCartQuantity(partId: String, delta: Int) {
        val updated = _cartItems.value.mapNotNull { item ->
            if (item.part.id != partId) item
            else {
                val maxAllowed = item.part.stockCount.coerceIn(1, 50)
                val nextQty = item.quantity + delta
                if (nextQty <= 0) null else item.copy(quantity = nextQty.coerceAtMost(maxAllowed))
            }
        }
        _cartItems.value = updated
    }

    fun applyPromoCode(rawCode: String, validMsg: String, invalidMsg: String) {
        val code = InputSanitizer.sanitizePromo(rawCode)
        if (code == "ASIA30" || code == "MEC10") {
            _appliedPromo.value = code
            _toastMessage.value = validMsg
        } else {
            _toastMessage.value = invalidMsg
        }
    }

    fun clearPromoCode() {
        _appliedPromo.value = null
    }

    fun computeSubtotal(): Long = _cartItems.value.sumOf { it.part.priceTzs * it.quantity }

    fun computeDiscount(): Long {
        val subtotal = computeSubtotal()
        return when (_appliedPromo.value) {
            "ASIA30" -> ((subtotal * 0.30).toLong()).coerceAtMost(75_000L)
            "MEC10" -> (subtotal * 0.10).toLong()
            else -> 0L
        }
    }

    fun computeDeliveryFee(serviceOption: ServiceOption = ServiceOption.PARTS_ONLY_DELIVERY): Long {
        if (serviceOption == ServiceOption.IN_SHOP_SERVICE) return 0L
        val subtotal = computeSubtotal()
        if (subtotal == 0L) return 0L
        return if (subtotal >= 250_000L) 0L else 8_500L
    }

    fun placeOrder(
        serviceOption: ServiceOption,
        paymentCategory: PaymentCategory,
        paymentMethod: PaymentMethod,
        workshopBranch: String?,
        deliveryAddress: String,
        customerPhone: String,
        invalidMsg: String,
        orderPlacedToast: String? = null,
        onSuccess: (OrderSummaryForWhatsapp) -> Unit
    ) {
        val items = _cartItems.value
        if (items.isEmpty()) return

        val resolvedAddress = if (serviceOption == ServiceOption.IN_SHOP_SERVICE) {
            InputSanitizer.sanitizeText(workshopBranch ?: CatalogSeed.partnerShops.first().name, 160)
        } else {
            InputSanitizer.sanitizeText(
                deliveryAddress.ifBlank { activeCustomerLocation.value }.ifBlank { "Dar es Salaam Delivery" },
                200
            )
        }
        val safePhone = InputSanitizer.sanitizePhone(customerPhone)
        if (resolvedAddress.length < 3 || safePhone.length < 6) {
            _toastMessage.value = invalidMsg
            return
        }

        val subtotal = computeSubtotal()
        val discount = computeDiscount()
        val delivery = computeDeliveryFee(serviceOption)
        val total = (subtotal - discount + delivery).coerceAtLeast(0L)
        val summary = items.joinToString(", ") { "${it.quantity}x ${it.part.nameEn}" }
        val totalCount = items.sumOf { it.quantity }
        val safeBranch = workshopBranch?.let { InputSanitizer.sanitizeText(it, 120) }?.takeIf { it.isNotBlank() }

        val uid = currentUserId
        if (uid.isNullOrBlank()) {
            val orderNo = "ASIA-${(1000..9999).random()}"
            val localId = "local_${System.currentTimeMillis()}"
            val record = OrderRecord(
                id = localId,
                userId = "guest",
                orderNumber = orderNo,
                itemsSummary = summary,
                itemCount = totalCount.toLong(),
                subtotalTzs = subtotal,
                discountTzs = discount,
                deliveryFeeTzs = delivery,
                totalTzs = total,
                promoCode = _appliedPromo.value,
                serviceOption = serviceOption.key,
                paymentCategory = paymentCategory.key,
                paymentMethod = paymentMethod.key,
                workshopBranch = safeBranch,
                deliveryAddress = resolvedAddress,
                customerPhone = safePhone,
                vehicleModel = _selectedVehicle.value,
                status = OrderStatus.ACCEPTED.key,
                receiptStatus = ReceiptStatus.NOT_REQUESTED.key,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            val shipment = ShipmentDoc(
                id = localId,
                orderId = localId,
                customerUid = "guest",
                customerName = displayName(),
                customerPhone = safePhone,
                orderNumber = orderNo,
                itemsSummary = summary,
                serviceOption = serviceOption.key,
                deliveryAddress = resolvedAddress,
                status = OrderStatus.ACCEPTED.key,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            _localGuestOrders.value = listOf(record) + _localGuestOrders.value
            _localGuestShipments.value = listOf(shipment) + _localGuestShipments.value
            _cartItems.value = emptyList()
            _appliedPromo.value = null
            _activeOrderId.value = localId
            _receiptOrder.value = null
            _showOrderTracking.value = true
            if (!orderPlacedToast.isNullOrBlank()) {
                _toastMessage.value = orderPlacedToast
            }
            onSuccess(
                OrderSummaryForWhatsapp(
                    orderId = localId,
                    orderNumber = orderNo,
                    itemsSummary = summary,
                    totalTzs = total,
                    deliveryAddress = resolvedAddress,
                    vehicle = _selectedVehicle.value
                )
            )
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.placeOrder(
                userId = uid,
                customerName = displayName(),
                itemsSummary = summary,
                itemCount = totalCount,
                subtotalTzs = subtotal,
                discountTzs = discount,
                deliveryFeeTzs = delivery,
                totalTzs = total,
                promoCode = _appliedPromo.value,
                serviceOption = serviceOption,
                paymentCategory = paymentCategory,
                paymentMethod = paymentMethod,
                workshopBranch = safeBranch,
                deliveryAddress = resolvedAddress,
                customerPhone = safePhone,
                vehicleModel = _selectedVehicle.value
            )
            _isSubmitting.value = false
            result.onSuccess { orderRecord ->
                _cartItems.value = emptyList()
                _appliedPromo.value = null
                _activeOrderId.value = orderRecord.id
                _receiptOrder.value = null
                _showOrderTracking.value = true
                if (!orderPlacedToast.isNullOrBlank()) {
                    _toastMessage.value = orderPlacedToast
                }
                onSuccess(
                    OrderSummaryForWhatsapp(
                        orderId = orderRecord.id,
                        orderNumber = orderRecord.orderNumber,
                        itemsSummary = summary,
                        totalTzs = total,
                        deliveryAddress = resolvedAddress,
                        vehicle = _selectedVehicle.value
                    )
                )
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Order failed"
            }
        }
    }

    fun requestAndOpenReceipt(order: OrderRecord, issuedToast: String? = null) {
        if (ReceiptStatus.fromKey(order.receiptStatus) == ReceiptStatus.ISSUED) {
            _receiptOrder.value = order
            return
        }
        val uid = currentUserId
        if (uid.isNullOrBlank()) {
            val issuedOrder = order.copy(
                receiptStatus = ReceiptStatus.ISSUED.key,
                updatedAt = Timestamp.now()
            )
            _localGuestOrders.value = _localGuestOrders.value.map {
                if (it.id == order.id) issuedOrder else it
            }
            _receiptOrder.value = issuedOrder
            if (!issuedToast.isNullOrBlank()) _toastMessage.value = issuedToast
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.requestReceipt(uid, order.id)
            _isSubmitting.value = false
            res.onSuccess {
                _receiptOrder.value = order.copy(receiptStatus = ReceiptStatus.ISSUED.key)
                if (!issuedToast.isNullOrBlank()) _toastMessage.value = issuedToast
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Failed to issue receipt"
            }
        }
    }

    fun openReceipt(order: OrderRecord) {
        requestAndOpenReceipt(order)
    }

    fun dismissReceipt() {
        _receiptOrder.value = null
    }

    fun openOrderTracking(orderId: String? = null) {
        _activeOrderId.value = orderId
        _showOrderTracking.value = true
    }

    fun closeOrderTracking() {
        _showOrderTracking.value = false
    }

    fun advanceOrderStage(order: OrderRecord) {
        val current = OrderStatus.fromKey(order.status)
        val next = current.nextStage() ?: return
        val uid = currentUserId
        if (uid.isNullOrBlank()) {
            _localGuestOrders.value = _localGuestOrders.value.map {
                if (it.id == order.id) it.copy(status = next.key, updatedAt = Timestamp.now()) else it
            }
            _localGuestShipments.value = _localGuestShipments.value.map {
                if (it.id == order.id) it.copy(status = next.key, updatedAt = Timestamp.now()) else it
            }
            return
        }
        viewModelScope.launch {
            val res = repository.advanceOrderStatus(uid, order.id, current)
            res.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Unable to update order status"
            }
        }
    }

    // Admin Console (Restock, Add Spares, Suppliers & Cargo Tracking)
    fun openAdminConsole(unauthorizedMsg: String? = null) {
        if (!activeRole.value.canUploadSpareParts()) {
            if (!unauthorizedMsg.isNullOrBlank()) _toastMessage.value = unauthorizedMsg
            return
        }
        _showLiveChat.value = false
        _showAiScanner.value = false
        _showOrderTracking.value = false
        _showAdminConsole.value = true
    }

    fun closeAdminConsole() {
        _showAdminConsole.value = false
    }

    fun adminRestockOrUpdatePart(
        part: SparePart,
        newStock: Int,
        supplier: SupplierDoc?,
        successMsg: String,
        unauthorizedMsg: String? = null
    ) {
        if (!activeRole.value.canUploadSpareParts()) {
            if (!unauthorizedMsg.isNullOrBlank()) _toastMessage.value = unauthorizedMsg
            return
        }
        val safeStock = newStock.coerceIn(0, 100_000)
        val supId = supplier?.id ?: part.supplierId
        val supName = supplier?.name ?: part.supplierName
        val uid = currentUserId

        if (uid.isNullOrBlank()) {
            val updated = part.copy(
                stockCount = safeStock,
                supplierId = supId,
                supplierName = supName
            )
            val rest = _localGuestParts.value.filterNot { it.id == part.id }
            _localGuestParts.value = listOf(updated) + rest
            _toastMessage.value = successMsg
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.publishSparePart(
                userId = uid,
                sellerName = displayName(),
                sellerPhone = part.sellerPhone.ifBlank { "+255610852319" },
                name = part.localizedName(_language.value),
                partNumber = part.partNumber,
                category = part.category,
                brand = part.brand,
                condition = part.condition,
                priceTzs = part.priceTzs,
                stockCount = safeStock,
                supplierId = supId,
                supplierName = supName,
                compatibleVehicle = part.compatibleVehicles.joinToString(", ").ifBlank { "Universal" },
                description = part.localizedDesc(_language.value),
                photoUri = part.photoUri,
                existingPartId = part.id
            )
            _isSubmitting.value = false
            res.onSuccess {
                _toastMessage.value = successMsg
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Failed to update stock"
            }
        }
    }

    fun adminAddSupplier(
        name: String,
        phone: String,
        area: String,
        specialtyBrands: String,
        idDocType: IdDocumentType,
        idNumber: String,
        successMsg: String,
        invalidMsg: String,
        onComplete: () -> Unit
    ) {
        if (!activeRole.value.canUploadSpareParts()) {
            _toastMessage.value = invalidMsg
            return
        }
        val safeName = InputSanitizer.sanitizeText(name, 100)
        val safePhone = InputSanitizer.sanitizePhone(phone)
        val safeArea = InputSanitizer.sanitizeText(area, 120)
        val safeBrands = InputSanitizer.sanitizeText(specialtyBrands, 160).ifBlank { "Universal OEM" }
        val safeIdNo = InputSanitizer.sanitizeIdNumber(idNumber)
        val resolvedIdType = if (idDocType == IdDocumentType.NONE) IdDocumentType.NIDA else idDocType

        if (safeName.length < 2 || safePhone.length < 6 || safeArea.length < 2 || safeIdNo.length < 6) {
            _toastMessage.value = invalidMsg
            return
        }

        val uid = currentUserId
        if (uid.isNullOrBlank()) {
            val newSup = SupplierDoc(
                id = "sup_local_${System.currentTimeMillis()}",
                createdByUid = "guest_admin",
                name = safeName,
                phone = safePhone,
                area = safeArea,
                specialtyBrands = safeBrands,
                idDocumentType = resolvedIdType.key,
                idNumber = safeIdNo
            )
            _localGuestSuppliers.value = listOf(newSup) + _localGuestSuppliers.value
            _toastMessage.value = successMsg
            onComplete()
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.addSupplier(
                userId = uid,
                name = safeName,
                phone = safePhone,
                area = safeArea,
                specialtyBrands = safeBrands,
                idDocType = resolvedIdType,
                idNumber = safeIdNo
            )
            _isSubmitting.value = false
            res.onSuccess {
                _toastMessage.value = successMsg
                onComplete()
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Failed to save supplier"
            }
        }
    }

    fun adminUpdateShipment(
        shipment: ShipmentDoc,
        supplier: SupplierDoc?,
        trackingNote: String,
        advanceStage: Boolean,
        successMsg: String
    ) {
        if (!activeRole.value.canUploadSpareParts()) return
        val currentStatus = OrderStatus.fromKey(shipment.status)
        val nextStatus = if (advanceStage) currentStatus.nextStage() ?: currentStatus else currentStatus
        val safeNote = InputSanitizer.sanitizeText(trackingNote, 240).ifBlank { shipment.trackingNote ?: "" }
        val supId = supplier?.id ?: shipment.assignedSupplierId
        val supName = supplier?.name ?: shipment.assignedSupplierName

        val uid = currentUserId
        if (uid.isNullOrBlank()) {
            _localGuestShipments.value = _localGuestShipments.value.map {
                if (it.id == shipment.id) {
                    it.copy(
                        assignedSupplierId = supId,
                        assignedSupplierName = supName,
                        trackingNote = safeNote.ifBlank { null },
                        status = nextStatus.key,
                        updatedAt = Timestamp.now()
                    )
                } else it
            }
            _localGuestOrders.value = _localGuestOrders.value.map {
                if (it.id == shipment.orderId) {
                    it.copy(
                        assignedSupplierName = supName,
                        trackingNote = safeNote.ifBlank { null },
                        status = nextStatus.key,
                        updatedAt = Timestamp.now()
                    )
                } else it
            }
            _toastMessage.value = successMsg
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.adminUpdateShipment(
                shipmentId = shipment.id,
                supplierId = supId,
                supplierName = supName,
                trackingNote = safeNote,
                nextStatus = nextStatus
            )
            _isSubmitting.value = false
            res.onSuccess {
                _toastMessage.value = successMsg
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Failed to update shipment"
            }
        }
    }

    // Live Chat & Negotiation
    fun openLiveChat() {
        _showAiScanner.value = false
        _showOrderTracking.value = false
        _showAdminConsole.value = false
        _showLiveChat.value = true
    }

    fun closeLiveChat() {
        _activeChatId.value = null
        _showLiveChat.value = false
    }

    fun selectChatThread(chatId: String?) {
        _activeChatId.value = chatId
    }

    fun toggleSoundAlerts() {
        _soundAlertsEnabled.value = !_soundAlertsEnabled.value
    }

    fun startNegotiationWithShop(
        shop: SpareShop,
        partName: String,
        partNumber: String,
        listedPriceTzs: Long,
        initialMessage: String
    ) {
        val uid = currentUserId
        if (uid.isNullOrBlank()) {
            val chatId = "local_chat_${System.currentTimeMillis()}"
            val thread = NegotiationThread(
                id = chatId,
                buyerId = "guest",
                sellerId = shop.id,
                participantUids = listOf("guest", shop.id),
                shopName = shop.name,
                shopPhone = shop.phone,
                partName = partName,
                partNumber = partNumber,
                listedPriceTzs = listedPriceTzs,
                lastMessage = initialMessage,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            val buyerMsg = ChatMessage(
                id = "msg_${System.currentTimeMillis()}",
                senderId = "guest",
                senderName = displayName(),
                senderRole = "BUYER",
                participantUids = thread.participantUids,
                text = initialMessage,
                createdAt = Timestamp.now()
            )
            _localGuestThreads.value = listOf(thread) + _localGuestThreads.value
            _localGuestMessages.value = _localGuestMessages.value + (chatId to listOf(buyerMsg))
            _selectedPartForDetail.value = null
            _showAiScanner.value = false
            _showOrderTracking.value = false
            _showAdminConsole.value = false
            _activeChatId.value = chatId
            _showLiveChat.value = true
            if (_soundAlertsEnabled.value) {
                viewModelScope.launch { SoundAlertHelper.playChatAlert(appContext) }
            }
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.startOrGetNegotiation(
                userId = uid,
                buyerName = displayName(),
                sellerId = shop.id,
                shopName = shop.name,
                shopPhone = shop.phone,
                partName = partName,
                partNumber = partNumber,
                listedPriceTzs = listedPriceTzs,
                initialMessage = initialMessage
            )
            _isSubmitting.value = false
            res.onSuccess { chatId ->
                _selectedPartForDetail.value = null
                _showAiScanner.value = false
                _showOrderTracking.value = false
                _showAdminConsole.value = false
                _activeChatId.value = chatId
                _showLiveChat.value = true
                if (_soundAlertsEnabled.value) {
                    SoundAlertHelper.playChatAlert(appContext)
                }
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Unable to open live chat"
            }
        }
    }

    fun startNegotiationForPart(part: SparePart, initialMessage: String) {
        val shop = CatalogSeed.partnerShops.firstOrNull {
            part.brand.equals("BMW", true) || part.brand.equals("Mercedes", true) || part.brand.equals("Audi", true)
        }?.let { CatalogSeed.partnerShops.getOrNull(1) } ?: CatalogSeed.partnerShops.first()

        startNegotiationWithShop(
            shop = shop,
            partName = part.localizedName(_language.value),
            partNumber = part.partNumber,
            listedPriceTzs = part.priceTzs,
            initialMessage = initialMessage
        )
    }

    fun sendNegotiationMessage(
        thread: NegotiationThread,
        text: String,
        offerPriceTzs: Long? = null
    ) {
        val safeText = InputSanitizer.sanitizeText(text, 600)
        if (safeText.isBlank()) return
        val uid = currentUserId
        if (uid.isNullOrBlank()) {
            val msg = ChatMessage(
                id = "msg_${System.currentTimeMillis()}",
                senderId = "guest",
                senderName = displayName(),
                senderRole = "BUYER",
                participantUids = thread.participantUids,
                text = safeText,
                offerPriceTzs = offerPriceTzs,
                createdAt = Timestamp.now()
            )
            val prev = _localGuestMessages.value[thread.id].orEmpty()
            _localGuestMessages.value = _localGuestMessages.value + (thread.id to (prev + msg))
            _localGuestThreads.value = _localGuestThreads.value.map {
                if (it.id == thread.id) it.copy(lastMessage = safeText, updatedAt = Timestamp.now()) else it
            }
            if (_soundAlertsEnabled.value) {
                viewModelScope.launch { SoundAlertHelper.playChatAlert(appContext) }
            }
            return
        }

        viewModelScope.launch {
            val participants = (thread.participantUids + uid).distinct()
            val res = repository.sendChatMessage(
                chatId = thread.id,
                userId = uid,
                senderName = displayName(),
                participantUids = participants,
                text = safeText,
                offerPriceTzs = offerPriceTzs
            )
            res.onSuccess {
                if (_soundAlertsEnabled.value) {
                    SoundAlertHelper.playChatAlert(appContext)
                }
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Message failed"
            }
        }
    }

    // AI Visual Spare Part Recognition
    fun openAiScanner() {
        _showLiveChat.value = false
        _showOrderTracking.value = false
        _showAdminConsole.value = false
        _showAiScanner.value = true
    }

    fun closeAiScanner() {
        _showAiScanner.value = false
    }

    fun resetAiScan() {
        _aiScanState.value = null
    }

    fun scanSparePartBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _aiScanState.value = UiState.Loading
            try {
                val result = aiService.recognizeSparePart(bitmap, _selectedVehicle.value)
                _aiScanState.value = UiState.Success(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI part recognition failed", e)
                _aiScanState.value = UiState.Error(e.localizedMessage ?: "AI analysis failed. Please try again.")
            }
        }
    }

    fun publishNewSparePart(
        name: String,
        partNumber: String,
        category: PartCategory,
        brand: String,
        condition: PartCondition,
        priceInput: String,
        stockQtyInput: String = "10",
        supplierId: String = "",
        supplierName: String = "",
        compatibleVehicle: String,
        sellerPhone: String,
        description: String,
        photoUri: String?,
        successMsg: String,
        invalidMsg: String,
        unauthorizedMsg: String? = null,
        onComplete: () -> Unit
    ) {
        if (!activeRole.value.canUploadSpareParts()) {
            _toastMessage.value = unauthorizedMsg ?: invalidMsg
            return
        }
        val safeName = InputSanitizer.sanitizeText(name, 120)
        val safePartNo = InputSanitizer.sanitizePartNumber(partNumber)
        val safePhone = InputSanitizer.sanitizePhone(sellerPhone)
        val priceTzs = InputSanitizer.sanitizePrice(priceInput)
        val stockQty = InputSanitizer.sanitizeDigits(stockQtyInput, 5).toIntOrNull()?.coerceIn(0, 100_000) ?: 10

        if (safeName.length < 2 || safePartNo.length < 2 || safePhone.length < 6 || priceTzs < 500L) {
            _toastMessage.value = invalidMsg
            return
        }

        val uid = currentUserId
        if (uid.isNullOrBlank()) {
            val localPart = SparePart(
                id = "local_part_${System.currentTimeMillis()}",
                nameEn = safeName,
                nameSw = safeName,
                partNumber = safePartNo,
                category = if (category == PartCategory.ALL) PartCategory.ENGINE else category,
                brand = brand,
                condition = condition,
                priceTzs = priceTzs,
                compatibleVehicles = compatibleVehicle.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                descriptionEn = description.ifBlank { safeName },
                descriptionSw = description.ifBlank { safeName },
                sellerName = displayName(),
                sellerPhone = safePhone,
                photoUri = photoUri,
                vipVerified = false,
                sellerUploaded = true,
                stockCount = stockQty,
                supplierId = supplierId,
                supplierName = supplierName.ifBlank { displayName() }
            )
            _localGuestParts.value = listOf(localPart) + _localGuestParts.value
            _toastMessage.value = successMsg
            onComplete()
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.publishSparePart(
                userId = uid,
                sellerName = displayName(),
                sellerPhone = safePhone,
                name = safeName,
                partNumber = safePartNo,
                category = category,
                brand = brand,
                condition = condition,
                priceTzs = priceTzs,
                stockCount = stockQty,
                supplierId = supplierId,
                supplierName = supplierName,
                compatibleVehicle = compatibleVehicle,
                description = description,
                photoUri = photoUri
            )
            _isSubmitting.value = false
            res.onSuccess {
                _toastMessage.value = successMsg
                onComplete()
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Upload failed"
            }
        }
    }

    fun registerMemberProfile(
        displayName: String,
        contact: String,
        role: UserRole,
        idDocType: IdDocumentType,
        idNumber: String,
        companyName: String,
        customerLocation: String,
        preferredPaymentMethod: PaymentMethod,
        successMsg: String,
        idErrorMsg: String
    ) {
        val safeName = InputSanitizer.sanitizeText(displayName, 80)
        val safeContact = InputSanitizer.sanitizeText(contact, 100)
        val safeIdNo = InputSanitizer.sanitizeIdNumber(idNumber)
        val resolvedIdType = if (role.requiresGovernmentId()) {
            if (idDocType == IdDocumentType.NONE) IdDocumentType.NIDA else idDocType
        } else {
            idDocType
        }

        if (role.requiresGovernmentId() && safeIdNo.length < 6) {
            _toastMessage.value = idErrorMsg
            return
        }

        val safeShop = InputSanitizer.sanitizeText(companyName, 100)
        val safeLoc = InputSanitizer.sanitizeText(customerLocation, 160)

        if (!role.canUploadSpareParts()) {
            _showAdminConsole.value = false
        }

        val uid = currentUserId
        if (uid.isNullOrBlank()) {
            if (safeName.isNotBlank()) _localMemberName.value = safeName
            if (safeContact.isNotBlank()) _localMemberContact.value = safeContact
            _localRole.value = role
            _localIdDocType.value = resolvedIdType
            _localIdNumber.value = safeIdNo
            _localCompanyName.value = safeShop
            _localCustomerLocation.value = safeLoc
            _localPreferredPayment.value = preferredPaymentMethod
            _toastMessage.value = successMsg
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.saveUserRegistrationRole(
                userId = uid,
                displayName = safeName.ifBlank { displayName() },
                contact = safeContact.ifBlank { email() },
                role = role,
                idDocType = resolvedIdType,
                idNumber = safeIdNo,
                companyName = safeShop,
                customerLocation = safeLoc,
                preferredPaymentMethod = preferredPaymentMethod
            )
            _isSubmitting.value = false
            res.onSuccess {
                _toastMessage.value = successMsg
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Unable to save registration"
            }
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun displayName(): String =
        userDisplayName.ifBlank { _localMemberName.value }.ifBlank { userEmail ?: "Asia Driver" }

    fun email(): String = userEmail ?: _localMemberContact.value
    fun activeActorId(): String = currentUserId ?: "guest"

    private companion object {
        const val TAG = "MarketplaceVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}

data class OrderSummaryForWhatsapp(
    val orderId: String,
    val orderNumber: String,
    val itemsSummary: String,
    val totalTzs: Long,
    val deliveryAddress: String,
    val vehicle: String
)
