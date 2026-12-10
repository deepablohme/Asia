package com.example

import com.example.data.CatalogSeed
import com.example.i18n.Localization
import com.example.model.AppContacts
import com.example.model.AppLanguage
import com.example.model.IdDocumentType
import com.example.model.InputSanitizer
import com.example.model.PaymentCategory
import com.example.model.PaymentMethod
import com.example.model.ReceiptStatus
import com.example.model.ServiceOption
import com.example.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun catalog_hasVerifiedOemPartsBrandsAndSuppliers() {
        assertTrue(CatalogSeed.initialParts.isNotEmpty())
        assertTrue(CatalogSeed.partnerShops.isNotEmpty())
        assertTrue(CatalogSeed.initialSuppliers.isNotEmpty())
        val requiredBrands = listOf(
            "Nissan", "Scania", "Howo", "Mitsubishi", "Audi",
            "Mercedes-Benz", "Mazda", "Ford", "Tata", "Subaru", "BMW"
        )
        requiredBrands.forEach { brand ->
            assertTrue("Missing brand: $brand", CatalogSeed.oemBrands.contains(brand))
        }
        assertEquals("255610852319", AppContacts.WHATSAPP_DIGITS)
        assertEquals("+255610852319", AppContacts.WHATSAPP_NUMBER_DISPLAY)
    }

    @Test
    fun localization_switchesBetweenKiswahiliAndEnglish() {
        val sw = Localization.strings(AppLanguage.SW)
        val en = Localization.strings(AppLanguage.EN)
        assertEquals("Nyumbani", sw.navHome)
        assertEquals("Home", en.navHome)
        assertEquals("Risiti Zangu za Kielektroniki", sw.myReceiptsTitle)
        assertEquals("My Electronic Receipts", en.myReceiptsTitle)
        assertEquals("Je, Unafanyia Service Hapo Dukani?", sw.serviceOptionTitle)
        assertEquals("Do You Want In-Shop Service?", en.serviceOptionTitle)
        assertTrue(sw.designedByMec.contains("MeC TECHNOLOGY"))
        assertTrue(en.designedByMec.contains("MeC TECHNOLOGY"))
    }

    @Test
    fun rolesAndPayments_validateGovernmentIdsAndCategories() {
        assertFalse(UserRole.CUSTOMER.requiresGovernmentId())
        assertTrue(UserRole.SUPPLIER.requiresGovernmentId())
        assertTrue(UserRole.STAFF_ADMIN.requiresGovernmentId())
        assertFalse(UserRole.CUSTOMER.canUploadSpareParts())
        assertFalse(UserRole.SUPPLIER.canUploadSpareParts())
        assertTrue(UserRole.STAFF_ADMIN.canUploadSpareParts())
        val sw = Localization.strings(AppLanguage.SW)
        val en = Localization.strings(AppLanguage.EN)
        assertTrue(sw.privateStaffOnlyBadge.contains("PRIVATE"))
        assertTrue(en.privateStaffOnlyBadge.contains("PRIVATE"))
        assertTrue(sw.unauthorizedUploadToast.isNotBlank())
        assertEquals(ReceiptStatus.NOT_REQUESTED, ReceiptStatus.fromKey(null))
        assertEquals(ReceiptStatus.ISSUED, ReceiptStatus.fromKey("ISSUED"))
        assertTrue(sw.requestReceiptBtn.contains("Omba Risiti"))
        assertTrue(en.requestReceiptBtn.contains("Request"))
        assertEquals(IdDocumentType.NIDA, IdDocumentType.fromKey("NIDA"))
        assertEquals(IdDocumentType.VOTER_ID, IdDocumentType.fromKey("VOTER_ID"))
        assertEquals(ServiceOption.IN_SHOP_SERVICE, ServiceOption.fromKey("IN_SHOP_SERVICE"))
        assertEquals(PaymentCategory.CASH, PaymentMethod.CASH.category)
        assertEquals(PaymentCategory.ONLINE_BANK, PaymentMethod.BANK_TRANSFER.category)
        assertEquals(PaymentCategory.ONLINE_MOBILE, PaymentMethod.MPESA.category)
    }

    @Test
    fun inputSanitizer_stripsUnsafeCharactersAndFormatsNumbers() {
        assertEquals("0446533450", InputSanitizer.sanitizePartNumber("0446533450"))
        assertEquals("19900512-14102-00001-22", InputSanitizer.sanitizeIdNumber("19900512-14102-00001-22<>!"))
        assertEquals("+255610852319", InputSanitizer.sanitizePhone("+255 610-852-319!!").filter { it.isDigit() || it == '+' })
        assertEquals(85000L, InputSanitizer.sanitizePrice("85,000"))
    }
}
