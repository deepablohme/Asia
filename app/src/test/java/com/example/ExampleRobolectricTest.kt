package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogSeed
import com.example.data.MarketplaceRepository
import com.example.i18n.Localization
import com.example.model.AppLanguage
import com.example.model.PaymentCategory
import com.example.model.PaymentMethod
import com.example.model.ReceiptStatus
import com.example.model.ServiceOption
import com.example.model.UiState
import com.example.ui.MarketplaceViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ASIA AUTO SPARE PARTS", appName)
    }

    @Test
    fun `bilingual localization switches between Kiswahili and English`() {
        val sw = Localization.strings(AppLanguage.SW)
        val en = Localization.strings(AppLanguage.EN)
        assertEquals("Nyumbani", sw.navHome)
        assertEquals("Home", en.navHome)
        assertTrue(sw.designedByMec.contains("MeC TECHNOLOGY"))
        assertTrue(en.designedByMec.contains("MeC TECHNOLOGY"))
    }

    @Test
    fun `guest storefront mode places paid order then issues receipt when customer requests it`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = MarketplaceViewModel(
            repository = MarketplaceRepository(context),
            appContext = context,
            currentUserId = null,
            userDisplayName = "",
            userEmail = null
        )

        assertFalse(vm.isAuthenticated)
        assertTrue(vm.allCatalogParts.value.isNotEmpty())
        val firstPart = CatalogSeed.initialParts.first()
        vm.addToCart(firstPart, 2, "Added")
        assertEquals(2, vm.cartItems.value.sumOf { it.quantity })

        var callbackOrderNumber: String? = null
        vm.placeOrder(
            serviceOption = ServiceOption.PARTS_ONLY_DELIVERY,
            paymentCategory = PaymentCategory.ONLINE_MOBILE,
            paymentMethod = PaymentMethod.MPESA,
            workshopBranch = null,
            deliveryAddress = "Kariakoo, Dar es Salaam",
            customerPhone = "+255610852319",
            invalidMsg = "Invalid",
            orderPlacedToast = "Request your receipt",
            onSuccess = { summary -> callbackOrderNumber = summary.orderNumber }
        )

        assertNotNull(callbackOrderNumber)
        assertNull(vm.receiptOrder.value)
        assertTrue(vm.cartItems.value.isEmpty())
        val ordersBeforeRequest = (vm.ordersState.value as? UiState.Success)?.data.orEmpty()
        assertEquals(1, ordersBeforeRequest.size)
        assertEquals(ReceiptStatus.NOT_REQUESTED.key, ordersBeforeRequest.first().receiptStatus)
        assertEquals("Kariakoo, Dar es Salaam", ordersBeforeRequest.first().deliveryAddress)

        vm.requestAndOpenReceipt(ordersBeforeRequest.first(), "Issued")
        assertNotNull(vm.receiptOrder.value)
        assertEquals(ReceiptStatus.ISSUED.key, vm.receiptOrder.value?.receiptStatus)
    }
}
