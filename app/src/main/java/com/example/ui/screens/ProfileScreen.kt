package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.data.CatalogSeed
import com.example.i18n.UiStrings
import com.example.i18n.formatTzs
import com.example.model.IdDocumentType
import com.example.model.InputSanitizer
import com.example.model.OrderRecord
import com.example.model.PartCategory
import com.example.model.PartCondition
import com.example.model.PaymentMethod
import com.example.model.ReceiptStatus
import com.example.model.UiState
import com.example.model.UserRole
import com.example.ui.components.MeCFooter
import com.example.ui.theme.CharcoalSurface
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

@Composable
fun ProfileScreen(
    strings: UiStrings,
    isSignedIn: Boolean,
    displayName: String,
    email: String,
    activeRole: UserRole,
    idDocType: IdDocumentType,
    idNumber: String,
    companyName: String,
    customerLocation: String,
    preferredPaymentMethod: PaymentMethod,
    selectedVehicle: String,
    ordersState: UiState<List<OrderRecord>>,
    isSubmitting: Boolean,
    onOpenOrderTracking: () -> Unit,
    onOpenReceipt: (OrderRecord) -> Unit,
    onOpenAdminConsole: () -> Unit,
    onAuthSuccess: () -> Unit,
    onSaveRegistration: (RegistrationFormData) -> Unit,
    onPublishPart: (
        name: String,
        partNumber: String,
        category: PartCategory,
        brand: String,
        condition: PartCondition,
        priceInput: String,
        compatibleVehicle: String,
        sellerPhone: String,
        description: String,
        photoUri: String?,
        onReset: () -> Unit
    ) -> Unit,
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var partName by remember { mutableStateOf("") }
    var partNumber by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(PartCategory.ENGINE) }
    var selectedBrand by remember { mutableStateOf("Toyota") }
    var selectedCondition by remember { mutableStateOf(PartCondition.NEW) }
    var priceTzs by remember { mutableStateOf("") }
    var compatVehicle by remember { mutableStateOf(selectedVehicle) }
    var sellerPhone by remember { mutableStateOf("+255712345678") }
    var partDescription by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }
    var showSecurityDialog by remember { mutableStateOf(false) }

    val roleLabel = when (activeRole) {
        UserRole.CUSTOMER -> strings.roleCustomer
        UserRole.SUPPLIER -> strings.roleSupplier
        UserRole.STAFF_ADMIN -> strings.roleStaffAdmin
    }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Non-persistable URI still works for immediate session preview
            }
            pickedPhotoUri = uri.toString()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.profileTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = OffWhite
            )
        }

        // User VIP & Role Badge Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ElevatedDark,
                border = BorderStroke(1.dp, GraphiteBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(CrimsonDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = OffWhite,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = OffWhite
                            )
                            if (email.isNotBlank()) {
                                Text(
                                    text = email,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = WarmGold, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$roleLabel • ${strings.vipMemberBadge}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmGold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenOrderTracking,
                            colors = ButtonDefaults.buttonColors(containerColor = OffWhite, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.myOrdersShortcut, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showSecurityDialog = true },
                            border = BorderStroke(1.dp, WarmGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("OTP", color = WarmGold, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (activeRole.canUploadSpareParts()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onOpenAdminConsole,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = PureWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_admin_console_btn")
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.openAdminConsoleBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Private Electronic Receipts Owned Strictly by This User
        item {
            val myOrders = (ordersState as? UiState.Success)?.data.orEmpty()
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .testTag("profile_private_receipts_section")
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = WarmGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.myReceiptsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = OffWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.myReceiptsSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlate
                            )
                        }
                    }

                    if (myOrders.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedDark,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.noReceiptsYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        myOrders.forEach { order ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ElevatedDark,
                                border = BorderStroke(1.dp, GraphiteBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenReceipt(order) }
                                    .testTag("profile_receipt_${order.orderNumber}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = order.orderNumber,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = WarmGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = order.itemsSummary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OffWhite,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "${formatTzs(order.totalTzs)} • ${strings.paymentLabel(PaymentMethod.fromKey(order.paymentMethod))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSuccess
                                        )
                                    }
                                    val receiptIssued = ReceiptStatus.fromKey(order.receiptStatus) == ReceiptStatus.ISSUED
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (receiptIssued) CrimsonRed else WarmGold
                                    ) {
                                        Text(
                                            text = if (receiptIssued) strings.openElectronicReceiptBtn else strings.requestReceiptBtn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (receiptIssued) PureWhite else PureBlack,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sign In, Kujiunga (Roles, NIDA/Voter ID, Customer Shop/Location & Quick Payment), & Recovery Section
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ElevatedDark,
                border = BorderStroke(1.dp, if (isSignedIn) EmeraldSuccess.copy(alpha = 0.7f) else WarmGold),
                modifier = Modifier
                    .testTag("profile_account_section")
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CloudSync,
                            contentDescription = null,
                            tint = if (isSignedIn) EmeraldSuccess else WarmGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.accountSectionTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = OffWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSignedIn) EmeraldSuccess.copy(alpha = 0.16f) else WarmGold.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = if (isSignedIn) strings.accountConnectedBadge else strings.accountLocalBadge,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSignedIn) EmeraldSuccess else WarmGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    ProfileInfoRow(label = strings.authFullNameLabel, value = displayName)
                    if (email.isNotBlank()) {
                        ProfileInfoRow(label = strings.accountContactLabel, value = email)
                    }
                    ProfileInfoRow(label = strings.roleLabel, value = roleLabel)
                    if (companyName.isNotBlank()) {
                        ProfileInfoRow(label = strings.customerShopNameLabel, value = companyName)
                    }
                    if (customerLocation.isNotBlank()) {
                        ProfileInfoRow(label = strings.customerLocationLabel, value = customerLocation)
                    }
                    if (activeRole == UserRole.CUSTOMER) {
                        ProfileInfoRow(label = strings.preferredPaymentLabel, value = strings.paymentLabel(preferredPaymentMethod))
                    }
                    if (activeRole.requiresGovernmentId() && idNumber.isNotBlank()) {
                        ProfileInfoRow(label = idDocType.key, value = idNumber)
                    }
                    ProfileInfoRow(label = strings.myVehicleLabel, value = selectedVehicle)

                    if (!isSignedIn) {
                        Text(
                            text = strings.guestSyncSub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }

                    AccountAccessPanel(
                        strings = strings,
                        onAuthSuccess = onAuthSuccess,
                        onRegistrationSubmitted = onSaveRegistration,
                        initialRole = activeRole,
                        initialIdDocType = idDocType,
                        initialIdNumber = idNumber,
                        initialCompanyName = companyName,
                        initialCustomerLocation = customerLocation,
                        initialPreferredPayment = preferredPaymentMethod,
                        showGoogleButton = !isSignedIn
                    )
                }
            }
        }

        // Private Spare Part Upload Form (Visible strictly to Special Account: Admin / Mfanya Kazi wa Dukani)
        if (activeRole.canUploadSpareParts()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .testTag("private_staff_upload_section")
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CrimsonDark.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = strings.privateStaffOnlyBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = CrimsonRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.sellPartTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = OffWhite
                            )
                        }
                        Text(
                            text = strings.sellPartSub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedDark,
                        border = BorderStroke(1.dp, GraphiteBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (pickedPhotoUri != null) {
                                AsyncImage(
                                    model = pickedPhotoUri,
                                    contentDescription = strings.photoSelected,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = WarmGold,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (pickedPhotoUri != null) strings.photoSelected else strings.pickPartPhoto,
                                color = if (pickedPhotoUri != null) EmeraldSuccess else OffWhite,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    OutlinedTextField(
                        value = partName,
                        onValueChange = { partName = InputSanitizer.sanitizeText(it, 120) },
                        label = { Text(strings.partNameLabel) },
                        singleLine = true,
                        colors = authTextFieldColors(),
                        modifier = Modifier
                            .testTag("seller_part_name")
                            .fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = partNumber,
                            onValueChange = { partNumber = InputSanitizer.sanitizePartNumber(it) },
                            label = { Text(strings.partNumberFieldLabel) },
                            singleLine = true,
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .testTag("seller_part_number")
                                .weight(1f)
                        )
                        OutlinedTextField(
                            value = priceTzs,
                            onValueChange = { priceTzs = InputSanitizer.sanitizeDigits(it, 10) },
                            label = { Text(strings.priceTzsLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .testTag("seller_part_price")
                                .weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PartCategory.entries.filter { it != PartCategory.ALL }.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(strings.categoryLabel(cat)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonRed,
                                    selectedLabelColor = PureWhite,
                                    containerColor = ElevatedDark,
                                    labelColor = OffWhite
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CatalogSeed.oemBrands.forEach { brand ->
                            FilterChip(
                                selected = selectedBrand == brand,
                                onClick = { selectedBrand = brand },
                                label = { Text(brand) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OffWhite,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = ElevatedDark,
                                    labelColor = OffWhite
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PartCondition.entries.forEach { cond ->
                            FilterChip(
                                selected = selectedCondition == cond,
                                onClick = { selectedCondition = cond },
                                label = { Text(strings.conditionLabel(cond)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WarmGold,
                                    selectedLabelColor = PureBlack,
                                    containerColor = ElevatedDark,
                                    labelColor = OffWhite
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = compatVehicle,
                        onValueChange = { compatVehicle = InputSanitizer.sanitizeText(it, 120) },
                        label = { Text(strings.compatVehicleLabel) },
                        singleLine = true,
                        colors = authTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sellerPhone,
                        onValueChange = { sellerPhone = InputSanitizer.sanitizePhone(it) },
                        label = { Text(strings.sellerContactLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = authTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = partDescription,
                        onValueChange = { partDescription = InputSanitizer.sanitizeText(it, 500) },
                        label = { Text(strings.partDescLabel) },
                        minLines = 2,
                        maxLines = 4,
                        colors = authTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onPublishPart(
                                partName,
                                partNumber,
                                selectedCategory,
                                selectedBrand,
                                selectedCondition,
                                priceTzs,
                                compatVehicle,
                                sellerPhone,
                                partDescription,
                                pickedPhotoUri
                            ) {
                                partName = ""
                                partNumber = ""
                                priceTzs = ""
                                partDescription = ""
                                pickedPhotoUri = null
                            }
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = PureWhite),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .testTag("publish_part_button")
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        } else {
                            Text(strings.publishPartBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        }

        // About & MeC TECHNOLOGY Credit
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ElevatedDark,
                border = BorderStroke(1.dp, GraphiteBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(strings.aboutMeCTitle, style = MaterialTheme.typography.titleLarge, color = OffWhite)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.aboutMeCDesc, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(strings.designedByMec, style = MaterialTheme.typography.labelLarge, color = WarmGold)
                }
            }
        }

        if (isSignedIn) {
            item {
                OutlinedButton(
                    onClick = {
                        signOutUser(credentialManager, scope, onSignedOut)
                    },
                    border = BorderStroke(1.dp, CrimsonRed),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .testTag("sign_out_button")
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.signOutBtn, color = CrimsonRed, fontWeight = FontWeight.Bold)
                }
            }
        }

        item { MeCFooter(strings = strings) }
    }

    if (showSecurityDialog) {
        var otpCode by remember { mutableStateOf("") }
        var verified by remember { mutableStateOf<Boolean?>(null) }

        AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            containerColor = ElevatedDark,
            titleContentColor = OffWhite,
            textContentColor = OffWhite,
            title = { Text(strings.authOtpTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.authOtpSubtitle, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                    FourDigitOtpRow(
                        code = otpCode,
                        onCodeChange = { otpCode = InputSanitizer.sanitizeDigits(it, 4) }
                    )
                    if (verified == true) {
                        Text(strings.authOtpSuccessMsg, color = EmeraldSuccess, style = MaterialTheme.typography.bodyMedium)
                    } else if (verified == false) {
                        Text(strings.authOtpInvalidMsg, color = CrimsonRed, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { verified = otpCode.length == 4 },
                    colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = PureBlack)
                ) {
                    Text(strings.authOtpVerifyBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSecurityDialog = false }) {
                    Text(strings.closeBtn, color = OffWhite)
                }
            }
        )
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CharcoalSurface, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSlate,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = OffWhite,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.55f)
        )
    }
}
