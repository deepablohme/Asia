package com.example.ui.screens

import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.i18n.UiStrings
import com.example.model.AppLanguage
import com.example.model.IdDocumentType
import com.example.model.InputSanitizer
import com.example.model.PaymentMethod
import com.example.model.UserRole
import com.example.ui.components.AsiaBrandLogoRow
import com.example.ui.components.MeCFooter
import com.example.ui.components.TopBrandHeader
import com.example.ui.components.findActivity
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
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private enum class AuthFormTab {
    SIGN_IN, SIGN_UP, FORGOT
}

data class RegistrationFormData(
    val fullName: String,
    val emailOrPhone: String,
    val role: UserRole,
    val idDocType: IdDocumentType,
    val idNumber: String,
    val companyName: String,
    val customerLocation: String,
    val preferredPaymentMethod: PaymentMethod
)

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activity = context.findActivity()
            if (activity == null) {
                onAuthError("Activity unavailable for Google Sign-In")
                return@launch
            }
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credentials on device/emulator: ${e.message}", e)
            onAuthError("Hakuna akaunti ya Google kwenye kifaa hiki. Unaweza kufungua akaunti au kuendelea moja kwa moja hapa.")
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    language: AppLanguage,
    strings: UiStrings,
    onToggleLanguage: () -> Unit,
    onAuthSuccess: () -> Unit,
    onContinueAsGuest: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        TopBrandHeader(
            language = language,
            onToggleLanguage = onToggleLanguage
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ElevatedDark,
                border = BorderStroke(1.dp, GraphiteBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(CrimsonDark.copy(alpha = 0.45f), ElevatedDark)
                            )
                        )
                        .padding(18.dp)
                ) {
                    AsiaBrandLogoRow(compact = false)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = strings.authWelcomeTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = OffWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.authWelcomeSub,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OffWhite.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.authSanitizedBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess
                        )
                    }
                }
            }

            AccountAccessPanel(
                strings = strings,
                onAuthSuccess = onAuthSuccess,
                onRegistrationSubmitted = { onContinueAsGuest() }
            )

            OutlinedButton(
                onClick = onContinueAsGuest,
                border = BorderStroke(1.dp, OffWhite.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .testTag("browse_guest_button")
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = strings.authBrowseGuestBtn,
                    color = OffWhite,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            MeCFooter(strings = strings)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountAccessPanel(
    strings: UiStrings,
    onAuthSuccess: () -> Unit,
    onRegistrationSubmitted: (RegistrationFormData) -> Unit,
    initialRole: UserRole = UserRole.CUSTOMER,
    initialIdDocType: IdDocumentType = IdDocumentType.NONE,
    initialIdNumber: String = "",
    initialCompanyName: String = "",
    initialCustomerLocation: String = "",
    initialPreferredPayment: PaymentMethod = PaymentMethod.MPESA,
    showGoogleButton: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var activeTab by remember { mutableStateOf(AuthFormTab.SIGN_UP) }
    var fullName by remember { mutableStateOf("") }
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember(initialRole) { mutableStateOf(initialRole) }
    var selectedIdType by remember(initialIdDocType) {
        mutableStateOf(
            if (initialIdDocType == IdDocumentType.NONE) IdDocumentType.NIDA else initialIdDocType
        )
    }
    var idNumber by remember(initialIdNumber) { mutableStateOf(initialIdNumber) }
    var companyName by remember(initialCompanyName) { mutableStateOf(initialCompanyName) }
    var customerLocation by remember(initialCustomerLocation) { mutableStateOf(initialCustomerLocation) }
    var preferredPayment by remember(initialPreferredPayment) { mutableStateOf(initialPreferredPayment) }

    var otpCode by remember { mutableStateOf("") }
    var showOtpStep by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val validateAndBuildForm: () -> RegistrationFormData? = {
        val sanitizedContact = InputSanitizer.sanitizeText(emailOrPhone, 100)
        val sanitizedId = InputSanitizer.sanitizeIdNumber(idNumber)
        val sanitizedShop = InputSanitizer.sanitizeText(companyName, 100)
        val sanitizedLocation = InputSanitizer.sanitizeText(customerLocation, 160)

        when {
            selectedRole.requiresGovernmentId() && sanitizedId.length < 6 -> {
                errorMessage = strings.idRequiredError
                null
            }
            activeTab == AuthFormTab.SIGN_UP &&
                selectedRole == UserRole.CUSTOMER &&
                sanitizedContact.length < 5 -> {
                errorMessage = strings.passwordOrContactRequiredError
                null
            }
            activeTab == AuthFormTab.SIGN_UP &&
                selectedRole == UserRole.CUSTOMER &&
                password.length in 1..5 -> {
                errorMessage = strings.passwordOrContactRequiredError
                null
            }
            else -> {
                errorMessage = null
                val resolvedName = fullName.ifBlank {
                    sanitizedShop.ifBlank {
                        sanitizedContact.substringBefore("@").ifBlank { "Asia Driver" }
                    }
                }
                RegistrationFormData(
                    fullName = resolvedName,
                    emailOrPhone = sanitizedContact,
                    role = selectedRole,
                    idDocType = if (selectedRole.requiresGovernmentId()) selectedIdType else IdDocumentType.NONE,
                    idNumber = if (selectedRole.requiresGovernmentId()) sanitizedId else "",
                    companyName = sanitizedShop,
                    customerLocation = sanitizedLocation,
                    preferredPaymentMethod = preferredPayment
                )
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showGoogleButton) {
            Button(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = { isLoading = false }
                    )
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonRed,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .testTag("google_sign_in_button")
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = PureWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.authGoogleCta,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (errorMessage != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CrimsonDark.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, CrimsonRed)
            ) {
                Text(
                    text = errorMessage!!,
                    color = OffWhite,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CharcoalSurface,
            border = BorderStroke(1.dp, GraphiteBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Login / Sign Up / Forgot Password Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianBlack)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        AuthFormTab.SIGN_IN to strings.authTabSignIn,
                        AuthFormTab.SIGN_UP to strings.authTabSignUp,
                        AuthFormTab.FORGOT to strings.authTabForgot
                    )
                    tabs.forEach { (tab, label) ->
                        val selected = activeTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) OffWhite else ObsidianBlack)
                                .clickable {
                                    activeTab = tab
                                    showOtpStep = false
                                    statusBanner = null
                                    errorMessage = null
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (selected) ObsidianBlack else MutedSlate,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Role Selector: Mteja / Suplaya / Mfanya Kazi (Admin)
                Text(
                    text = strings.roleLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = WarmGold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        UserRole.CUSTOMER to strings.roleCustomer,
                        UserRole.SUPPLIER to strings.roleSupplier,
                        UserRole.STAFF_ADMIN to strings.roleStaffAdmin
                    ).forEach { (role, label) ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = {
                                selectedRole = role
                                errorMessage = null
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonRed,
                                selectedLabelColor = PureWhite,
                                containerColor = ElevatedDark,
                                labelColor = OffWhite
                            ),
                            modifier = Modifier.testTag("role_chip_${role.key.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (activeTab == AuthFormTab.SIGN_UP) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = InputSanitizer.sanitizeText(it, 80) },
                        label = { Text(strings.authFullNameLabel) },
                        singleLine = true,
                        colors = authTextFieldColors(),
                        modifier = Modifier
                            .testTag("auth_full_name_input")
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = emailOrPhone,
                    onValueChange = { emailOrPhone = InputSanitizer.sanitizeText(it, 100) },
                    label = { Text(strings.authEmailOrPhoneLabel) },
                    singleLine = true,
                    colors = authTextFieldColors(),
                    modifier = Modifier
                        .testTag("auth_contact_input")
                        .fillMaxWidth()
                )

                if (activeTab != AuthFormTab.FORGOT) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it.take(64) },
                        label = { Text(strings.authPasswordLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = authTextFieldColors(),
                        modifier = Modifier
                            .testTag("auth_password_input")
                            .fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (selectedRole == UserRole.CUSTOMER) {
                    // Optional Customer Shop Name & Location + Quick Account Hint + Preferred Payment Method
                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = InputSanitizer.sanitizeText(it, 100) },
                        label = { Text(strings.customerShopNameLabel) },
                        singleLine = true,
                        colors = authTextFieldColors(),
                        modifier = Modifier
                            .testTag("customer_shop_name_input")
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customerLocation,
                        onValueChange = { customerLocation = InputSanitizer.sanitizeText(it, 160) },
                        label = { Text(strings.customerLocationLabel) },
                        singleLine = true,
                        colors = authTextFieldColors(),
                        modifier = Modifier
                            .testTag("customer_location_input")
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ElevatedDark,
                        border = BorderStroke(1.dp, GraphiteBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.customerNoShopHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldSuccess,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.preferredPaymentLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = OffWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            PaymentMethod.CASH,
                            PaymentMethod.MPESA,
                            PaymentMethod.TIGOPESA,
                            PaymentMethod.AIRTEL_MONEY,
                            PaymentMethod.BANK_TRANSFER,
                            PaymentMethod.CARD
                        ).forEach { method ->
                            FilterChip(
                                selected = preferredPayment == method,
                                onClick = { preferredPayment = method },
                                label = { Text(strings.paymentLabel(method)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WarmGold,
                                    selectedLabelColor = PureBlack,
                                    containerColor = ElevatedDark,
                                    labelColor = OffWhite
                                ),
                                modifier = Modifier.testTag("pref_pay_${method.key.lowercase()}")
                            )
                        }
                    }
                } else {
                    // Mandatory NIDA or Kitambulisho cha Kura for Supplier / Staff/Admin
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBlack,
                        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Badge, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.idDocTypeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = selectedIdType == IdDocumentType.NIDA,
                                    onClick = { selectedIdType = IdDocumentType.NIDA },
                                    label = { Text(strings.idTypeNida) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = WarmGold,
                                        selectedLabelColor = PureBlack,
                                        containerColor = ElevatedDark,
                                        labelColor = OffWhite
                                    ),
                                    modifier = Modifier.testTag("id_type_nida")
                                )
                                FilterChip(
                                    selected = selectedIdType == IdDocumentType.VOTER_ID,
                                    onClick = { selectedIdType = IdDocumentType.VOTER_ID },
                                    label = { Text(strings.idTypeVoter) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = WarmGold,
                                        selectedLabelColor = PureBlack,
                                        containerColor = ElevatedDark,
                                        labelColor = OffWhite
                                    ),
                                    modifier = Modifier.testTag("id_type_voter")
                                )
                            }
                            OutlinedTextField(
                                value = idNumber,
                                onValueChange = { idNumber = InputSanitizer.sanitizeIdNumber(it) },
                                label = { Text(strings.idNumberLabel) },
                                singleLine = true,
                                colors = authTextFieldColors(),
                                modifier = Modifier
                                    .testTag("id_number_input")
                                    .fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = companyName,
                                onValueChange = { companyName = InputSanitizer.sanitizeText(it, 100) },
                                label = { Text(strings.companyNameLabel) },
                                singleLine = true,
                                colors = authTextFieldColors(),
                                modifier = Modifier
                                    .testTag("company_name_input")
                                    .fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Direct Save / Quick Account Opening Button
                Button(
                    onClick = {
                        val formData = validateAndBuildForm() ?: return@Button
                        if (activeTab == AuthFormTab.SIGN_UP &&
                            selectedRole == UserRole.CUSTOMER &&
                            password.length < 6
                        ) {
                            errorMessage = strings.passwordOrContactRequiredError
                            return@Button
                        }
                        onRegistrationSubmitted(formData)
                        statusBanner = if (selectedRole == UserRole.CUSTOMER) {
                            strings.quickAccountSavedMsg
                        } else {
                            strings.profileJoinSuccessMsg
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonRed,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .testTag("save_profile_role_button")
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(strings.saveProfileRoleBtn, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (!showOtpStep) {
                    OutlinedButton(
                        onClick = {
                            val sanitized = InputSanitizer.sanitizeText(emailOrPhone, 100)
                            if (sanitized.length >= 5) {
                                showOtpStep = true
                                statusBanner = null
                                errorMessage = null
                            } else {
                                errorMessage = strings.passwordOrContactRequiredError
                            }
                        },
                        border = BorderStroke(1.dp, WarmGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .testTag("request_otp_button")
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (activeTab == AuthFormTab.FORGOT) strings.authSendResetCta else strings.authVerifyOtpCta,
                            color = WarmGold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianBlack)
                            .border(1.dp, WarmGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = strings.authOtpTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.authOtpSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FourDigitOtpRow(
                            code = otpCode,
                            onCodeChange = { otpCode = InputSanitizer.sanitizeDigits(it, 4) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (otpCode.length == 4) {
                                    val formData = validateAndBuildForm() ?: return@Button
                                    statusBanner = strings.authOtpSuccessMsg
                                    onRegistrationSubmitted(formData)
                                    showOtpStep = false
                                    otpCode = ""
                                } else {
                                    errorMessage = strings.authOtpInvalidMsg
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold,
                                contentColor = ObsidianBlack
                            ),
                            modifier = Modifier
                                .testTag("verify_otp_button")
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = strings.authOtpVerifyBtn,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (statusBanner != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = statusBanner!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldSuccess
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.authSecurityNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
            }
        }
    }
}

@Composable
fun FourDigitOtpRow(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (i in 0 until 4) {
                val char = code.getOrNull(i)?.toString() ?: "•"
                val filled = i < code.length
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElevatedDark)
                        .border(
                            width = 1.5.dp,
                            color = if (filled) CrimsonRed else GraphiteBorder,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = char,
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (filled) OffWhite else MutedSlate,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = code,
            onValueChange = onCodeChange,
            placeholder = { Text("4-Digit OTP (e.g. 4829)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = authTextFieldColors(),
            modifier = Modifier
                .testTag("otp_input")
                .fillMaxWidth()
        )
    }
}

@Composable
fun authTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CrimsonRed,
    unfocusedBorderColor = GraphiteBorder,
    focusedTextColor = OffWhite,
    unfocusedTextColor = OffWhite,
    focusedLabelColor = WarmGold,
    unfocusedLabelColor = MutedSlate,
    cursorColor = CrimsonRed
)
