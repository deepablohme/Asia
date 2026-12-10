package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CatalogSeed
import com.example.data.MarketplaceRepository
import com.example.i18n.Localization
import com.example.model.AppLanguage
import com.example.model.MainTab
import com.example.model.UiState
import com.example.ui.MarketplaceViewModel
import com.example.ui.components.GeminiLoadingScreen
import com.example.ui.components.MorphingFloatingPillNavBar
import com.example.ui.components.TopBrandHeader
import com.example.ui.screens.AdminConsoleScreen
import com.example.ui.screens.AiScannerScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveChatScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.OfficialReceiptDialog
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.attemptAutoSignIn
import com.example.ui.theme.AsiaAutoSparesTheme
import com.example.ui.theme.ObsidianBlack
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check BEFORE any Firebase AI Logic / Firestore calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            AsiaAutoSparesTheme {
                AsiaAutoSparesRoot()
            }
        }
    }
}

@Composable
fun AsiaAutoSparesRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // 1.5-second Gemini-style loading screen + silent auto sign-in
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            },
            onUnauthenticated = {},
            scope = scope
        )
        delay(1500L)
        showSplash = false
    }

    val splashStrings = Localization.strings(AppLanguage.SW)

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(260),
        label = "splash_crossfade"
    ) { loading ->
        if (loading) {
            GeminiLoadingScreen(strings = splashStrings)
        } else {
            val shellKey = currentUser?.uid ?: "guest"
            key(shellKey) {
                MarketplaceShell(
                    firebaseUser = currentUser,
                    onAuthRefreshed = {
                        currentUser = Firebase.auth.currentUser
                    },
                    onSignedOut = {
                        currentUser = Firebase.auth.currentUser
                    }
                )
            }
        }
    }
}

@Composable
fun MarketplaceShell(
    firebaseUser: FirebaseUser?,
    onAuthRefreshed: () -> Unit,
    onSignedOut: () -> Unit
) {
    val uid = firebaseUser?.uid
    val shellKey = uid ?: "guest"
    val viewModel: MarketplaceViewModel = viewModel(
        key = shellKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo = MarketplaceRepository(app)
                MarketplaceViewModel(
                    repository = repo,
                    appContext = app.applicationContext,
                    currentUserId = uid,
                    userDisplayName = firebaseUser?.displayName ?: "",
                    userEmail = firebaseUser?.email
                )
            }
        }
    )

    LaunchedEffect(uid) {
        firebaseUser?.let { viewModel.bootstrapProfile(it) }
    }

    val language by viewModel.language.collectAsStateWithLifecycle()
    val strings = remember(language) { Localization.strings(language) }
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedVehicle by viewModel.selectedVehicle.collectAsStateWithLifecycle()
    val savedVehicles by viewModel.savedVehicles.collectAsStateWithLifecycle()
    val filterByVehicleOnly by viewModel.filterByVehicleOnly.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedBrand by viewModel.selectedBrand.collectAsStateWithLifecycle()
    val selectedCondition by viewModel.selectedCondition.collectAsStateWithLifecycle()
    val allParts by viewModel.allCatalogParts.collectAsStateWithLifecycle()
    val filteredParts by viewModel.filteredParts.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val appliedPromo by viewModel.appliedPromo.collectAsStateWithLifecycle()
    val selectedPartForDetail by viewModel.selectedPartForDetail.collectAsStateWithLifecycle()
    val showOrderTracking by viewModel.showOrderTracking.collectAsStateWithLifecycle()
    val activeOrderId by viewModel.activeOrderId.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val receiptOrder by viewModel.receiptOrder.collectAsStateWithLifecycle()
    val showLiveChat by viewModel.showLiveChat.collectAsStateWithLifecycle()
    val negotiationThreadsState by viewModel.negotiationThreadsState.collectAsStateWithLifecycle()
    val activeChatId by viewModel.activeChatId.collectAsStateWithLifecycle()
    val activeChatMessagesState by viewModel.activeChatMessagesState.collectAsStateWithLifecycle()
    val soundAlertsEnabled by viewModel.soundAlertsEnabled.collectAsStateWithLifecycle()
    val showAiScanner by viewModel.showAiScanner.collectAsStateWithLifecycle()
    val showAdminConsole by viewModel.showAdminConsole.collectAsStateWithLifecycle()
    val aiScanState by viewModel.aiScanState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val localMemberName by viewModel.localMemberName.collectAsStateWithLifecycle()
    val localMemberContact by viewModel.localMemberContact.collectAsStateWithLifecycle()

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val activeIdDocType by viewModel.activeIdDocType.collectAsStateWithLifecycle()
    val activeIdNumber by viewModel.activeIdNumber.collectAsStateWithLifecycle()
    val activeCompanyName by viewModel.activeCompanyName.collectAsStateWithLifecycle()
    val activeCustomerLocation by viewModel.activeCustomerLocation.collectAsStateWithLifecycle()
    val activePreferredPayment by viewModel.activePreferredPayment.collectAsStateWithLifecycle()
    val suppliersState by viewModel.suppliersState.collectAsStateWithLifecycle()
    val shipmentsState by viewModel.shipmentsState.collectAsStateWithLifecycle()

    val profileDoc = (profileState as? UiState.Success)?.data
    val resolvedDisplayName = profileDoc?.displayName?.ifBlank { null }
        ?: firebaseUser?.displayName?.ifBlank { null }
        ?: localMemberName.ifBlank { null }
        ?: firebaseUser?.email
        ?: "Asia Driver"
    val resolvedContact = profileDoc?.email?.ifBlank { null }
        ?: profileDoc?.phone?.ifBlank { null }
        ?: firebaseUser?.email
        ?: localMemberContact

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val activeReceipt = receiptOrder
    if (activeReceipt != null) {
        OfficialReceiptDialog(
            order = activeReceipt,
            strings = strings,
            onDismiss = { viewModel.dismissReceipt() }
        )
    }

    val detailPart = selectedPartForDetail

    Scaffold(
        containerColor = ObsidianBlack,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding().coerceAtMost(0.dp))
            ) {
                TopBrandHeader(
                    language = language,
                    onToggleLanguage = { viewModel.toggleLanguage() }
                )

                Box(modifier = Modifier.weight(1f)) {
                    when {
                        showAdminConsole && activeRole.canUploadSpareParts() -> {
                            AdminConsoleScreen(
                                language = language,
                                strings = strings,
                                parts = allParts,
                                suppliersState = suppliersState,
                                shipmentsState = shipmentsState,
                                isSubmitting = isSubmitting,
                                onRestockPart = { part, newStock, supplier ->
                                    viewModel.adminRestockOrUpdatePart(
                                        part = part,
                                        newStock = newStock,
                                        supplier = supplier,
                                        successMsg = strings.partPublishedToast,
                                        unauthorizedMsg = strings.unauthorizedUploadToast
                                    )
                                },
                                onAddNewPart = { name, partNo, cat, brand, cond, price, stockQty, supplier, compat, phone, desc, onReset ->
                                    viewModel.publishNewSparePart(
                                        name = name,
                                        partNumber = partNo,
                                        category = cat,
                                        brand = brand,
                                        condition = cond,
                                        priceInput = price,
                                        stockQtyInput = stockQty,
                                        supplierId = supplier?.id.orEmpty(),
                                        supplierName = supplier?.name.orEmpty(),
                                        compatibleVehicle = compat,
                                        sellerPhone = phone,
                                        description = desc,
                                        photoUri = null,
                                        successMsg = strings.partPublishedToast,
                                        invalidMsg = strings.invalidPartFormToast,
                                        unauthorizedMsg = strings.unauthorizedUploadToast,
                                        onComplete = onReset
                                    )
                                },
                                onAddSupplier = { name, phone, area, brands, idType, idNo, onReset ->
                                    viewModel.adminAddSupplier(
                                        name = name,
                                        phone = phone,
                                        area = area,
                                        specialtyBrands = brands,
                                        idDocType = idType,
                                        idNumber = idNo,
                                        successMsg = strings.profileJoinSuccessMsg,
                                        invalidMsg = strings.idRequiredError,
                                        onComplete = onReset
                                    )
                                },
                                onUpdateShipment = { shipment, supplier, note, advance ->
                                    viewModel.adminUpdateShipment(
                                        shipment = shipment,
                                        supplier = supplier,
                                        trackingNote = note,
                                        advanceStage = advance,
                                        successMsg = strings.updateShipmentBtn
                                    )
                                },
                                onBack = { viewModel.closeAdminConsole() }
                            )
                        }
                        showAiScanner -> {
                            AiScannerScreen(
                                language = language,
                                strings = strings,
                                allParts = allParts,
                                scanState = aiScanState,
                                onAnalyzeBitmap = { bmp -> viewModel.scanSparePartBitmap(bmp) },
                                onOpenPartDetail = { viewModel.openPartDetail(it) },
                                onQuickAdd = { viewModel.addToCart(it, 1, strings.addedToCartToast, strings.outOfStockLabel) },
                                onRequestSourcingChat = { shop, partName, partNo, estPrice ->
                                    viewModel.startNegotiationWithShop(
                                        shop = shop,
                                        partName = partName,
                                        partNumber = partNo,
                                        listedPriceTzs = estPrice,
                                        initialMessage = "Habari ${shop.name}, nimepima kipuri '$partName' ($partNo) kwa AI. Je, mnacho dukani?"
                                    )
                                },
                                onBack = { viewModel.closeAiScanner() }
                            )
                        }
                        showLiveChat -> {
                            LiveChatScreen(
                                language = language,
                                strings = strings,
                                currentUserId = viewModel.activeActorId(),
                                threadsState = negotiationThreadsState,
                                activeChatId = activeChatId,
                                messagesState = activeChatMessagesState,
                                soundAlertsEnabled = soundAlertsEnabled,
                                isSubmitting = isSubmitting,
                                onToggleSoundAlerts = { viewModel.toggleSoundAlerts() },
                                onSelectThread = { viewModel.selectChatThread(it) },
                                onStartShopChat = { shop ->
                                    viewModel.startNegotiationWithShop(
                                        shop = shop,
                                        partName = selectedVehicle,
                                        partNumber = "INQUIRY",
                                        listedPriceTzs = 0L,
                                        initialMessage = "Habari ${shop.name}, nahitaji msaada wa kipuri cha $selectedVehicle."
                                    )
                                },
                                onSendMessage = { thread, text, offer ->
                                    viewModel.sendNegotiationMessage(thread, text, offer)
                                },
                                onBack = { viewModel.closeLiveChat() }
                            )
                        }
                        showOrderTracking -> {
                            OrderTrackingScreen(
                                strings = strings,
                                ordersState = ordersState,
                                activeOrderId = activeOrderId,
                                onSelectOrder = { viewModel.openOrderTracking(it) },
                                onAdvanceStage = { viewModel.advanceOrderStage(it) },
                                onViewReceipt = { viewModel.requestAndOpenReceipt(it, strings.receiptIssuedToast) },
                                onBack = { viewModel.closeOrderTracking() }
                            )
                        }
                        else -> {
                            when (selectedTab) {
                                MainTab.HOME -> HomeScreen(
                                    language = language,
                                    strings = strings,
                                    selectedVehicle = selectedVehicle,
                                    savedVehicles = savedVehicles,
                                    filterByVehicleOnly = filterByVehicleOnly,
                                    selectedCategory = selectedCategory,
                                    selectedBrand = selectedBrand,
                                    parts = allParts,
                                    onSelectVehicle = { viewModel.selectVehicle(it) },
                                    onToggleVehicleFilter = { viewModel.toggleFilterByVehicleOnly() },
                                    onExploreOffers = { viewModel.selectTab(MainTab.OFFERS) },
                                    onSelectCategory = { viewModel.selectCategory(it) },
                                    onSelectBrand = { viewModel.selectBrand(it) },
                                    onOpenPartDetail = { viewModel.openPartDetail(it) },
                                    onQuickAdd = { viewModel.addToCart(it, 1, strings.addedToCartToast, strings.outOfStockLabel) },
                                    onSeeAllParts = { viewModel.selectTab(MainTab.SEARCH) },
                                    onOpenAiScanner = { viewModel.openAiScanner() },
                                    onOpenLiveChat = { viewModel.openLiveChat() }
                                )
                                MainTab.SEARCH -> SearchScreen(
                                    language = language,
                                    strings = strings,
                                    searchQuery = searchQuery,
                                    selectedCategory = selectedCategory,
                                    selectedBrand = selectedBrand,
                                    selectedCondition = selectedCondition,
                                    results = filteredParts,
                                    onQueryChange = { viewModel.updateSearchQuery(it) },
                                    onSelectCategory = { viewModel.selectCategory(it) },
                                    onSelectBrand = { viewModel.selectBrand(it) },
                                    onSelectCondition = { viewModel.selectCondition(it) },
                                    onOpenPartDetail = { viewModel.openPartDetail(it) },
                                    onQuickAdd = { viewModel.addToCart(it, 1, strings.addedToCartToast, strings.outOfStockLabel) },
                                    onOpenAiScanner = { viewModel.openAiScanner() },
                                    onRequestSourcingChat = { queryTerm ->
                                        val term = queryTerm.ifBlank { selectedVehicle }
                                        viewModel.startNegotiationWithShop(
                                            shop = CatalogSeed.partnerShops.first(),
                                            partName = term,
                                            partNumber = "SPECIAL-ORDER",
                                            listedPriceTzs = 0L,
                                            initialMessage = "Habari! Nimetafuta '$term' hakipo dukani kwa sasa. Naomba mniagizie."
                                        )
                                    }
                                )
                                MainTab.OFFERS -> OffersScreen(
                                    language = language,
                                    strings = strings,
                                    allParts = allParts,
                                    onApplyPromoAndGoCart = { code ->
                                        viewModel.applyPromoCode(code, strings.promoAppliedMsg, strings.promoInvalidMsg)
                                        viewModel.selectTab(MainTab.CART)
                                    },
                                    onOpenPartDetail = { viewModel.openPartDetail(it) },
                                    onQuickAdd = { viewModel.addToCart(it, 1, strings.addedToCartToast, strings.outOfStockLabel) }
                                )
                                MainTab.CART -> CartScreen(
                                    language = language,
                                    strings = strings,
                                    cartItems = cartItems,
                                    appliedPromo = appliedPromo,
                                    subtotalTzs = viewModel.computeSubtotal(),
                                    discountTzs = viewModel.computeDiscount(),
                                    defaultAddress = activeCustomerLocation,
                                    defaultPaymentMethod = activePreferredPayment,
                                    deliveryFeeForOption = { opt -> viewModel.computeDeliveryFee(opt) },
                                    isSubmitting = isSubmitting,
                                    onUpdateQty = { id, delta -> viewModel.updateCartQuantity(id, delta) },
                                    onApplyPromo = { code ->
                                        viewModel.applyPromoCode(code, strings.promoAppliedMsg, strings.promoInvalidMsg)
                                    },
                                    onBrowseParts = { viewModel.selectTab(MainTab.SEARCH) },
                                    onPlaceOrder = { serviceOpt, payCat, method, branch, addr, phone, onOk ->
                                        viewModel.placeOrder(
                                            serviceOption = serviceOpt,
                                            paymentCategory = payCat,
                                            paymentMethod = method,
                                            workshopBranch = branch,
                                            deliveryAddress = addr,
                                            customerPhone = phone,
                                            invalidMsg = strings.invalidCheckoutInput,
                                            orderPlacedToast = strings.orderPaidRequestReceiptToast,
                                            onSuccess = onOk
                                        )
                                    },
                                    onOpenTracking = { viewModel.openOrderTracking(null) },
                                    onNotify = { viewModel.showToast(it) }
                                )
                                MainTab.PROFILE -> ProfileScreen(
                                    strings = strings,
                                    isSignedIn = viewModel.isAuthenticated,
                                    displayName = resolvedDisplayName,
                                    email = resolvedContact,
                                    activeRole = activeRole,
                                    idDocType = activeIdDocType,
                                    idNumber = activeIdNumber,
                                    companyName = activeCompanyName,
                                    customerLocation = activeCustomerLocation,
                                    preferredPaymentMethod = activePreferredPayment,
                                    selectedVehicle = selectedVehicle,
                                    ordersState = ordersState,
                                    isSubmitting = isSubmitting,
                                    onOpenOrderTracking = { viewModel.openOrderTracking(null) },
                                    onOpenReceipt = { viewModel.requestAndOpenReceipt(it, strings.receiptIssuedToast) },
                                    onOpenAdminConsole = { viewModel.openAdminConsole(strings.unauthorizedUploadToast) },
                                    onAuthSuccess = onAuthRefreshed,
                                    onSaveRegistration = { form ->
                                        viewModel.registerMemberProfile(
                                            displayName = form.fullName,
                                            contact = form.emailOrPhone,
                                            role = form.role,
                                            idDocType = form.idDocType,
                                            idNumber = form.idNumber,
                                            companyName = form.companyName,
                                            customerLocation = form.customerLocation,
                                            preferredPaymentMethod = form.preferredPaymentMethod,
                                            successMsg = strings.profileJoinSuccessMsg,
                                            idErrorMsg = strings.idRequiredError
                                        )
                                    },
                                    onPublishPart = { name, partNo, cat, brand, cond, price, compat, phone, desc, photo, onReset ->
                                        viewModel.publishNewSparePart(
                                            name = name,
                                            partNumber = partNo,
                                            category = cat,
                                            brand = brand,
                                            condition = cond,
                                            priceInput = price,
                                            compatibleVehicle = compat,
                                            sellerPhone = phone,
                                            description = desc,
                                            photoUri = photo,
                                            successMsg = strings.partPublishedToast,
                                            invalidMsg = strings.invalidPartFormToast,
                                            unauthorizedMsg = strings.unauthorizedUploadToast,
                                            onComplete = onReset
                                        )
                                    },
                                    onSignedOut = onSignedOut
                                )
                            }
                        }
                    }
                }
            }

            if (detailPart == null && !showOrderTracking && !showLiveChat && !showAiScanner && !showAdminConsole) {
                MorphingFloatingPillNavBar(
                    selectedTab = selectedTab,
                    cartCount = cartItems.sumOf { it.quantity },
                    strings = strings,
                    onSelectTab = { viewModel.selectTab(it) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            if (detailPart != null) {
                ProductDetailScreen(
                    part = detailPart,
                    language = language,
                    strings = strings,
                    onBack = { viewModel.closePartDetail() },
                    onAddToCart = { qty ->
                        viewModel.addToCart(detailPart, qty, strings.addedToCartToast, strings.outOfStockLabel)
                        viewModel.closePartDetail()
                    },
                    onOpenLiveChat = {
                        viewModel.startNegotiationForPart(
                            part = detailPart,
                            initialMessage = "Habari! Naulizia na kujadiliana bei ya ${detailPart.localizedName(language)} (${detailPart.partNumber})."
                        )
                    }
                )
            }
        }
    }
}
