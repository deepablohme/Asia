package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.CatalogSeed
import com.example.i18n.UiStrings
import com.example.i18n.formatTzs
import com.example.model.AppContacts
import com.example.model.AppLanguage
import com.example.model.CartItem
import com.example.model.InputSanitizer
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.PaymentCategory
import com.example.model.PaymentMethod
import com.example.model.ReceiptStatus
import com.example.model.ServiceOption
import com.example.model.UiState
import com.example.ui.OrderSummaryForWhatsapp
import com.example.ui.components.MeCFooter
import com.example.ui.components.PartImage
import com.example.ui.components.safeOpenWhatsApp
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ElevatedDark
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GraphiteBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WhatsAppGreen
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartScreen(
    language: AppLanguage,
    strings: UiStrings,
    cartItems: List<CartItem>,
    appliedPromo: String?,
    subtotalTzs: Long,
    discountTzs: Long,
    defaultAddress: String,
    defaultPaymentMethod: PaymentMethod,
    deliveryFeeForOption: (ServiceOption) -> Long,
    isSubmitting: Boolean,
    onUpdateQty: (String, Int) -> Unit,
    onApplyPromo: (String) -> Unit,
    onBrowseParts: () -> Unit,
    onPlaceOrder: (
        serviceOption: ServiceOption,
        paymentCategory: PaymentCategory,
        method: PaymentMethod,
        workshopBranch: String?,
        address: String,
        phone: String,
        onSuccess: (OrderSummaryForWhatsapp) -> Unit
    ) -> Unit,
    onOpenTracking: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var promoInput by remember(appliedPromo) { mutableStateOf(appliedPromo ?: "") }
    var serviceOption by remember { mutableStateOf(ServiceOption.PARTS_ONLY_DELIVERY) }
    var selectedWorkshop by remember { mutableStateOf(CatalogSeed.partnerShops.first().name) }
    var addressInput by remember(defaultAddress) {
        mutableStateOf(defaultAddress.ifBlank { "Kariakoo, Msimbazi St, Dar es Salaam" })
    }
    var phoneInput by remember { mutableStateOf("+255610852319") }
    var selectedMethod by remember(defaultPaymentMethod) { mutableStateOf(defaultPaymentMethod) }
    var paymentCategory by remember(defaultPaymentMethod) { mutableStateOf(defaultPaymentMethod.category) }
    var isDetectingGps by remember { mutableStateOf(false) }

    val detectAndFillLocation: () -> Unit = {
        scope.launch {
            isDetectingGps = true
            val resolved = fetchReadableCurrentLocation(context)
            isDetectingGps = false
            if (resolved != null) {
                addressInput = InputSanitizer.sanitizeText(resolved, 200)
                onNotify(strings.gpsDetectedToast)
            } else {
                onNotify(strings.gpsUnavailableToast)
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            detectAndFillLocation()
        } else {
            onNotify(strings.gpsUnavailableToast)
        }
    }

    val deliveryFeeTzs = deliveryFeeForOption(serviceOption)
    val totalTzs = (subtotalTzs - discountTzs + deliveryFeeTzs).coerceAtLeast(0L)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.cartTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = OffWhite
                )
                OutlinedButton(
                    onClick = onOpenTracking,
                    border = BorderStroke(1.dp, WarmGold),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.myOrdersShortcut, color = WarmGold, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (cartItems.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, GraphiteBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = CrimsonRed,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = strings.cartEmptyTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = OffWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.cartEmptySub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onBrowseParts,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(strings.browsePartsBtn, color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(cartItems.size) { index ->
                val item = cartItems[index]
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = OffWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PartImage(
                            part = item.part,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.part.localizedName(language),
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalText,
                                maxLines = 2
                            )
                            Text(
                                text = "OEM: ${item.part.partNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CharcoalText.copy(alpha = 0.65f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatTzs(item.part.priceTzs * item.quantity),
                                style = MaterialTheme.typography.titleMedium,
                                color = CrimsonDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianBlack)
                        ) {
                            IconButton(
                                onClick = { onUpdateQty(item.part.id, -1) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = OffWhite, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = item.quantity.toString(),
                                color = OffWhite,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { onUpdateQty(item.part.id, 1) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase", tint = OffWhite, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Promo Code Box
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, GraphiteBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = promoInput,
                            onValueChange = { promoInput = InputSanitizer.sanitizePromo(it) },
                            placeholder = { Text(strings.promoPlaceholder) },
                            singleLine = true,
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .testTag("promo_code_input")
                                .weight(1f)
                        )
                        Button(
                            onClick = { onApplyPromo(promoInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = PureBlack),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text(strings.applyPromoBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Step 1: In-Shop Service Choice OR Delivery & Location
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, GraphiteBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.serviceOptionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val inShopSelected = serviceOption == ServiceOption.IN_SHOP_SERVICE
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (inShopSelected) CrimsonRed else ElevatedDark,
                                border = BorderStroke(1.dp, if (inShopSelected) CrimsonRed else GraphiteBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { serviceOption = ServiceOption.IN_SHOP_SERVICE }
                                    .testTag("service_in_shop_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Build, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.serviceInShopBtn,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            val deliverySelected = serviceOption == ServiceOption.PARTS_ONLY_DELIVERY
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (deliverySelected) CrimsonRed else ElevatedDark,
                                border = BorderStroke(1.dp, if (deliverySelected) CrimsonRed else GraphiteBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { serviceOption = ServiceOption.PARTS_ONLY_DELIVERY }
                                    .testTag("service_delivery_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.serviceDeliveryBtn,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (serviceOption == ServiceOption.IN_SHOP_SERVICE) {
                            Text(
                                text = strings.workshopBranchLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = OffWhite
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CatalogSeed.partnerShops.forEach { shop ->
                                    FilterChip(
                                        selected = selectedWorkshop == shop.name,
                                        onClick = { selectedWorkshop = shop.name },
                                        label = { Text(shop.name) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = WarmGold,
                                            selectedLabelColor = PureBlack,
                                            containerColor = ElevatedDark,
                                            labelColor = OffWhite
                                        )
                                    )
                                }
                            }
                        } else {
                            // One-tap GPS location detection button
                            OutlinedButton(
                                onClick = {
                                    val hasPermission = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPermission) {
                                        detectAndFillLocation()
                                    } else {
                                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                    }
                                },
                                enabled = !isDetectingGps,
                                border = BorderStroke(1.dp, WarmGold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("detect_gps_location_btn")
                            ) {
                                if (isDetectingGps) {
                                    CircularProgressIndicator(color = WarmGold, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.gpsLocatingMsg, color = WarmGold, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.Filled.MyLocation, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.detectGpsLocationBtn, color = WarmGold, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "Kariakoo, Msimbazi St",
                                    "Sinza Mori, Dar es Salaam",
                                    "Msasani / Masaki",
                                    "Posta City Centre",
                                    "Arusha Town"
                                ).forEach { area ->
                                    FilterChip(
                                        selected = addressInput.equals(area, ignoreCase = true),
                                        onClick = { addressInput = area },
                                        label = { Text(area) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CrimsonRed,
                                            selectedLabelColor = PureWhite,
                                            containerColor = ElevatedDark,
                                            labelColor = OffWhite
                                        )
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = addressInput,
                                onValueChange = { addressInput = InputSanitizer.sanitizeText(it, 200) },
                                label = { Text(strings.deliveryAddressLabel) },
                                singleLine = false,
                                maxLines = 2,
                                colors = authTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("delivery_address_input")
                            )
                        }

                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = InputSanitizer.sanitizePhone(it) },
                            label = { Text(strings.phoneLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_phone_input")
                        )
                    }
                }
            }

            // Step 2: Cash vs Online (Bank or Mitandao ya Simu)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, GraphiteBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.paymentMethodLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val cashSelected = paymentCategory == PaymentCategory.CASH
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (cashSelected) WarmGold else ElevatedDark,
                                border = BorderStroke(1.dp, if (cashSelected) WarmGold else GraphiteBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        paymentCategory = PaymentCategory.CASH
                                        selectedMethod = PaymentMethod.CASH
                                    }
                                    .testTag("pay_cat_cash")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.Payments,
                                        contentDescription = null,
                                        tint = if (cashSelected) PureBlack else OffWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.paymentCategoryCash,
                                        color = if (cashSelected) PureBlack else OffWhite,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            val onlineSelected = paymentCategory != PaymentCategory.CASH
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (onlineSelected) CrimsonRed else ElevatedDark,
                                border = BorderStroke(1.dp, if (onlineSelected) CrimsonRed else GraphiteBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (paymentCategory == PaymentCategory.CASH) {
                                            paymentCategory = PaymentCategory.ONLINE_MOBILE
                                            selectedMethod = PaymentMethod.MPESA
                                        }
                                    }
                                    .testTag("pay_cat_online")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.paymentCategoryOnline,
                                        color = PureWhite,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (paymentCategory != PaymentCategory.CASH) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = paymentCategory == PaymentCategory.ONLINE_BANK,
                                    onClick = {
                                        paymentCategory = PaymentCategory.ONLINE_BANK
                                        if (selectedMethod.category != PaymentCategory.ONLINE_BANK) {
                                            selectedMethod = PaymentMethod.BANK_TRANSFER
                                        }
                                    },
                                    leadingIcon = { Icon(Icons.Filled.AccountBalance, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(strings.paymentSubBank) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OffWhite,
                                        selectedLabelColor = ObsidianBlack,
                                        containerColor = ElevatedDark,
                                        labelColor = OffWhite
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = paymentCategory == PaymentCategory.ONLINE_MOBILE,
                                    onClick = {
                                        paymentCategory = PaymentCategory.ONLINE_MOBILE
                                        if (selectedMethod.category != PaymentCategory.ONLINE_MOBILE) {
                                            selectedMethod = PaymentMethod.MPESA
                                        }
                                    },
                                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(strings.paymentSubMobile) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OffWhite,
                                        selectedLabelColor = ObsidianBlack,
                                        containerColor = ElevatedDark,
                                        labelColor = OffWhite
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            val subMethods = PaymentMethod.entries.filter { it.category == paymentCategory }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                subMethods.forEach { method ->
                                    val selected = selectedMethod == method
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) CrimsonRed else ElevatedDark,
                                        border = BorderStroke(1.dp, if (selected) CrimsonRed else GraphiteBorder),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { selectedMethod = method }
                                    ) {
                                        Text(
                                            text = strings.paymentLabel(method),
                                            color = if (selected) PureWhite else OffWhite,
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (selectedMethod == PaymentMethod.WHATSAPP_ORDER) {
                            Text(
                                text = strings.whatsappOrderNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmGold
                            )
                        }
                    }
                }
            }

            // Totals & Complete Order CTA
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedDark,
                    border = BorderStroke(1.dp, GraphiteBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryRow(strings.subtotalLabel, formatTzs(subtotalTzs), OffWhite)
                        if (discountTzs > 0L) {
                            SummaryRow("${strings.discountLabel} (${appliedPromo ?: ""})", "-${formatTzs(discountTzs)}", EmeraldSuccess)
                        }
                        SummaryRow(
                            strings.deliveryFeeLabel,
                            if (deliveryFeeTzs == 0L) strings.freeDeliveryLabel else formatTzs(deliveryFeeTzs),
                            if (deliveryFeeTzs == 0L) EmeraldSuccess else OffWhite
                        )
                        HorizontalDivider(color = GraphiteBorder)
                        SummaryRow(strings.totalLabel, formatTzs(totalTzs), WarmGold, bold = true)

                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                onPlaceOrder(
                                    serviceOption,
                                    paymentCategory,
                                    selectedMethod,
                                    if (serviceOption == ServiceOption.IN_SHOP_SERVICE) selectedWorkshop else null,
                                    addressInput,
                                    phoneInput
                                ) { summary ->
                                    if (selectedMethod == PaymentMethod.WHATSAPP_ORDER) {
                                        safeOpenWhatsApp(
                                            context = context,
                                            digits = AppContacts.WHATSAPP_DIGITS,
                                            message = "ASIA AUTO SPARE PARTS Order ${summary.orderNumber}\nVehicle: ${summary.vehicle}\nItems: ${summary.itemsSummary}\nTotal: ${formatTzs(summary.totalTzs)}\nLocation: ${summary.deliveryAddress}",
                                            fallbackToast = strings.noWhatsappAppToast
                                        )
                                    }
                                }
                            },
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonRed,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .testTag("place_order_button")
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            } else {
                                Text(
                                    text = "${strings.placeOrderBtn} • ${formatTzs(totalTzs)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item { MeCFooter(strings = strings) }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (bold) OffWhite else MutedSlate
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            color = valueColor,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold
        )
    }
}

@Composable
fun OfficialReceiptDialog(
    order: OrderRecord,
    strings: UiStrings,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val paymentLabel = strings.paymentLabel(PaymentMethod.fromKey(order.paymentMethod))
    val serviceOpt = ServiceOption.fromKey(order.serviceOption)
    val serviceDisplay = if (serviceOpt == ServiceOption.IN_SHOP_SERVICE) {
        "${strings.serviceInShopBtn}${order.workshopBranch?.let { " ($it)" } ?: ""}"
    } else {
        strings.serviceDeliveryBtn
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OffWhite,
        titleContentColor = ObsidianBlack,
        textContentColor = CharcoalText,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = CrimsonRed)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.receiptTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianBlack,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldSuccess
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = PureWhite, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.receiptPaidBadge,
                                color = PureWhite,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = "${strings.appTitle} • ${order.orderNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonDark
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ObsidianBlack
                ) {
                    Text(
                        text = strings.eReceiptVerifiedStamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Electronic QR + Barcode Verification Block
                ElectronicVerificationMatrix(
                    seed = "${order.orderNumber}-${order.userId}-${order.totalTzs}",
                    orderNumber = order.orderNumber
                )
                HorizontalDivider(color = CharcoalText.copy(alpha = 0.2f))
                ReceiptLine(strings.myVehicleLabel, order.vehicleModel)
                ReceiptLine(strings.serviceModeLabel, serviceDisplay)
                ReceiptLine(strings.deliveryAddressLabel, order.deliveryAddress)
                ReceiptLine(strings.phoneLabel, order.customerPhone)
                ReceiptLine(strings.paymentMethodLabel, paymentLabel)
                if (!order.assignedSupplierName.isNullOrBlank()) {
                    ReceiptLine(strings.assignedSupplierLabel, order.assignedSupplierName)
                }
                HorizontalDivider(color = CharcoalText.copy(alpha = 0.2f))
                Text(
                    text = order.itemsSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ObsidianBlack,
                    fontWeight = FontWeight.SemiBold
                )
                HorizontalDivider(color = CharcoalText.copy(alpha = 0.2f))
                ReceiptLine(strings.subtotalLabel, formatTzs(order.subtotalTzs))
                if (order.discountTzs > 0L) {
                    ReceiptLine("${strings.discountLabel} (${order.promoCode ?: ""})", "-${formatTzs(order.discountTzs)}")
                }
                ReceiptLine(
                    strings.deliveryFeeLabel,
                    if (order.deliveryFeeTzs == 0L) strings.freeDeliveryLabel else formatTzs(order.deliveryFeeTzs)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.totalLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = ObsidianBlack)
                    Text(formatTzs(order.totalTzs), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = CrimsonRed)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.designedByMec,
                    style = MaterialTheme.typography.labelSmall,
                    color = CharcoalText.copy(alpha = 0.65f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        val receiptBody = buildString {
                            append("*${strings.receiptTitle} — ${strings.appTitle}*\n")
                            append("Order No: ${order.orderNumber}\n")
                            append("Status: ${strings.receiptPaidBadge}\n")
                            append("${strings.serviceModeLabel}: $serviceDisplay\n")
                            append("Vehicle: ${order.vehicleModel}\n")
                            append("Items: ${order.itemsSummary}\n")
                            append("Payment: $paymentLabel\n")
                            append("Location: ${order.deliveryAddress}\n")
                            append("Phone: ${order.customerPhone}\n")
                            append("Total Paid: ${formatTzs(order.totalTzs)}\n")
                            append(strings.designedByMec)
                        }
                        safeOpenWhatsApp(
                            context = context,
                            digits = AppContacts.WHATSAPP_DIGITS,
                            message = receiptBody,
                            fallbackToast = strings.noWhatsappAppToast
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("send_receipt_whatsapp_btn")
                ) {
                    Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.receiptSendWhatsappBtn, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.receiptTrackOrderBtn, color = CrimsonRed, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun ElectronicVerificationMatrix(
    seed: String,
    orderNumber: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PureWhite)
            .border(1.dp, CharcoalText.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(modifier = Modifier.size(56.dp)) {
            val cols = 7
            val cell = size.width / cols
            val hash = seed.hashCode()
            for (r in 0 until cols) {
                for (c in 0 until cols) {
                    val isCornerFinder = (r < 2 && c < 2) || (r < 2 && c >= cols - 2) || (r >= cols - 2 && c < 2)
                    val bit = ((hash ushr ((r * cols + c) % 31)) and 1) == 1
                    if (isCornerFinder || bit) {
                        drawRect(
                            color = ObsidianBlack,
                            topLeft = Offset(c * cell + 1f, r * cell + 1f),
                            size = Size(cell - 2f, cell - 2f)
                        )
                    }
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "E-RECEIPT AUTHENTICATION",
                style = MaterialTheme.typography.labelSmall,
                color = CrimsonDark,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = orderNumber,
                style = MaterialTheme.typography.titleMedium,
                color = ObsidianBlack,
                fontWeight = FontWeight.Bold
            )
            Canvas(modifier = Modifier.fillMaxWidth().height(16.dp).padding(top = 4.dp)) {
                var x = 0f
                var i = 0
                while (x < size.width) {
                    val barW = if ((seed.hashCode() + i) % 3 == 0) 3.dp.toPx() else 1.5.dp.toPx()
                    drawRect(
                        color = ObsidianBlack,
                        topLeft = Offset(x, 0f),
                        size = Size(barW, size.height)
                    )
                    x += barW + 2.dp.toPx()
                    i++
                }
            }
        }
    }
}

@Composable
private fun ReceiptLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = CharcoalText.copy(alpha = 0.72f),
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = ObsidianBlack,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
fun OrderTrackingScreen(
    strings: UiStrings,
    ordersState: UiState<List<OrderRecord>>,
    activeOrderId: String?,
    onSelectOrder: (String) -> Unit,
    onAdvanceStage: (OrderRecord) -> Unit,
    onViewReceipt: (OrderRecord) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backToCart, tint = OffWhite)
                }
                Text(
                    text = strings.trackingTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = OffWhite
                )
            }
        }

        when (ordersState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CrimsonRed)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CrimsonDark.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, CrimsonRed)
                    ) {
                        Text(
                            text = ordersState.message,
                            color = OffWhite,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                val orders = ordersState.data
                if (orders.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CharcoalSurface,
                            border = BorderStroke(1.dp, GraphiteBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = WarmGold, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(strings.trackingNoOrders, color = OffWhite, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                } else {
                    val activeOrder = orders.firstOrNull { it.id == activeOrderId } ?: orders.first()

                    if (orders.size > 1) {
                        item {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                orders.take(6).forEach { ord ->
                                    val selected = ord.id == activeOrder.id
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) OffWhite else CharcoalSurface,
                                        border = BorderStroke(1.dp, if (selected) OffWhite else GraphiteBorder),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onSelectOrder(ord.id) }
                                    ) {
                                        Text(
                                            text = ord.orderNumber,
                                            color = if (selected) ObsidianBlack else OffWhite,
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        val currentStatus = OrderStatus.fromKey(activeOrder.status)
                        val serviceOpt = ServiceOption.fromKey(activeOrder.serviceOption)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = CharcoalSurface,
                            border = BorderStroke(1.dp, GraphiteBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(strings.trackingOrderNo, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                        Text(activeOrder.orderNumber, style = MaterialTheme.typography.headlineMedium, color = WarmGold)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (currentStatus == OrderStatus.RECEIVED) EmeraldSuccess else CrimsonRed
                                    ) {
                                        Text(
                                            text = strings.orderStageLabel(currentStatus),
                                            color = PureWhite,
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "${activeOrder.vehicleModel} • ${activeOrder.itemsSummary}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OffWhite
                                )
                                Text(
                                    text = "${strings.serviceModeLabel}: ${if (serviceOpt == ServiceOption.IN_SHOP_SERVICE) strings.serviceInShopBtn else strings.serviceDeliveryBtn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmGold
                                )
                                Text(
                                    text = "${strings.deliveryAddressLabel}: ${activeOrder.deliveryAddress}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                                if (!activeOrder.assignedSupplierName.isNullOrBlank()) {
                                    Text(
                                        text = "${strings.assignedSupplierLabel}: ${activeOrder.assignedSupplierName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldSuccess
                                    )
                                }
                                if (!activeOrder.trackingNote.isNullOrBlank()) {
                                    Text(
                                        text = activeOrder.trackingNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OffWhite
                                    )
                                }
                                Text(
                                    text = "${formatTzs(activeOrder.totalTzs)} • ${strings.paymentLabel(PaymentMethod.fromKey(activeOrder.paymentMethod))}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmGold
                                )

                                val receiptIssued = ReceiptStatus.fromKey(activeOrder.receiptStatus) == ReceiptStatus.ISSUED
                                if (!receiptIssued) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ObsidianBlack,
                                        border = BorderStroke(1.dp, WarmGold),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("request_receipt_prompt_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = strings.receiptPromptTitle,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = WarmGold,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = strings.receiptPromptSub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OffWhite.copy(alpha = 0.85f)
                                            )
                                            Button(
                                                onClick = { onViewReceipt(activeOrder) },
                                                colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = PureBlack),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("request_receipt_button")
                                            ) {
                                                Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(strings.requestReceiptBtn, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onViewReceipt(activeOrder) },
                                        border = BorderStroke(1.dp, WarmGold),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("view_order_receipt_btn")
                                    ) {
                                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(strings.viewReceiptBtn, color = WarmGold, fontWeight = FontWeight.Bold)
                                    }
                                }

                                HorizontalDivider(color = GraphiteBorder)

                                // 4-Stage Stepper
                                OrderStatus.entries.forEachIndexed { idx, stage ->
                                    val done = idx <= currentStatus.stepIndex
                                    val active = idx == currentStatus.stepIndex
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(if (done) CrimsonRed else ElevatedDark)
                                                .border(
                                                    1.5.dp,
                                                    if (active) WarmGold else if (done) CrimsonRed else GraphiteBorder,
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (done) {
                                                Icon(Icons.Filled.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                            } else {
                                                Text("${idx + 1}", color = MutedSlate, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = strings.orderStageLabel(stage),
                                            style = if (active) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                                            color = if (done) OffWhite else MutedSlate,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }

                                if (currentStatus.nextStage() != null) {
                                    Button(
                                        onClick = { onAdvanceStage(activeOrder) },
                                        colors = ButtonDefaults.buttonColors(containerColor = OffWhite, contentColor = ObsidianBlack),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .testTag("advance_order_stage")
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Text(strings.advanceStageBtn, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmeraldSuccess.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, EmeraldSuccess),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "${strings.stageReceived} ✓",
                                            color = EmeraldSuccess,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { MeCFooter(strings = strings) }
    }
}

@SuppressLint("MissingPermission")
@Suppress("DEPRECATION")
private suspend fun fetchReadableCurrentLocation(context: Context): String? {
    val hasCoarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasCoarse) return null

    return try {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        val loc = try {
            fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await()
        } catch (_: Exception) {
            null
        } ?: fused.lastLocation.await()

        if (loc == null) return null
        val lat = loc.latitude
        val lon = loc.longitude

        val geoAddress = withContext(Dispatchers.IO) {
            try {
                if (Geocoder.isPresent()) {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val list = geocoder.getFromLocation(lat, lon, 1)
                    val first = list?.firstOrNull()
                    if (first != null) {
                        listOfNotNull(
                            first.thoroughfare,
                            first.subLocality,
                            first.locality,
                            first.countryName
                        ).filter { it.isNotBlank() }.distinct().joinToString(", ")
                    } else null
                } else null
            } catch (_: Exception) {
                null
            }
        }

        if (!geoAddress.isNullOrBlank()) {
            "$geoAddress (${String.format(Locale.US, "%.4f, %.4f", lat, lon)})"
        } else {
            "GPS: ${String.format(Locale.US, "%.5f, %.5f", lat, lon)}"
        }
    } catch (_: Exception) {
        null
    }
}
