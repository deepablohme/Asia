package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Warehouse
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CatalogSeed
import com.example.i18n.UiStrings
import com.example.i18n.formatTzs
import com.example.model.AppLanguage
import com.example.model.IdDocumentType
import com.example.model.InputSanitizer
import com.example.model.OrderStatus
import com.example.model.PartCategory
import com.example.model.PartCondition
import com.example.model.ShipmentDoc
import com.example.model.SparePart
import com.example.model.SupplierDoc
import com.example.model.UiState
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
fun AdminConsoleScreen(
    language: AppLanguage,
    strings: UiStrings,
    parts: List<SparePart>,
    suppliersState: UiState<List<SupplierDoc>>,
    shipmentsState: UiState<List<ShipmentDoc>>,
    isSubmitting: Boolean,
    onRestockPart: (part: SparePart, newStock: Int, supplier: SupplierDoc?) -> Unit,
    onAddNewPart: (
        name: String,
        partNumber: String,
        category: PartCategory,
        brand: String,
        condition: PartCondition,
        priceInput: String,
        stockInput: String,
        supplier: SupplierDoc?,
        compatVehicle: String,
        phone: String,
        desc: String,
        onReset: () -> Unit
    ) -> Unit,
    onAddSupplier: (
        name: String,
        phone: String,
        area: String,
        brands: String,
        idDocType: IdDocumentType,
        idNumber: String,
        onReset: () -> Unit
    ) -> Unit,
    onUpdateShipment: (
        shipment: ShipmentDoc,
        supplier: SupplierDoc?,
        trackingNote: String,
        advanceStage: Boolean
    ) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableIntStateOf(0) }
    val suppliers = (suppliersState as? UiState.Success)?.data.orEmpty()
    var selectedSupplier by remember(suppliers) { mutableStateOf(suppliers.firstOrNull()) }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.closeBtn, tint = OffWhite)
                }
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = WarmGold, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.adminConsoleTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = OffWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 3-Tab Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CharcoalSurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    Triple(0, strings.adminTabParts, Icons.Filled.Inventory2),
                    Triple(1, strings.adminTabSuppliers, Icons.Filled.Warehouse),
                    Triple(2, strings.adminTabShipments, Icons.Filled.LocalShipping)
                ).forEach { (idx, label, icon) ->
                    val selected = activeTab == idx
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) OffWhite else CharcoalSurface)
                            .clickable { activeTab = idx }
                            .padding(vertical = 10.dp, horizontal = 6.dp)
                            .testTag("admin_tab_$idx"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = null, tint = if (selected) ObsidianBlack else WarmGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = label,
                            color = if (selected) ObsidianBlack else OffWhite,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        when (activeTab) {
            0 -> {
                // Active Supplier Selector + Add New Part Form
                item {
                    AdminAddNewPartCard(
                        strings = strings,
                        suppliers = suppliers,
                        selectedSupplier = selectedSupplier,
                        onSelectSupplier = { selectedSupplier = it },
                        isSubmitting = isSubmitting,
                        onAddNewPart = onAddNewPart
                    )
                }

                items(parts, key = { it.id }) { part ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CharcoalSurface,
                        border = BorderStroke(1.dp, if (part.isInStock()) GraphiteBorder else CrimsonRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = part.localizedName(language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OffWhite,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${part.partNumber} • ${part.brand} • ${formatTzs(part.priceTzs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSlate
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (part.isInStock()) EmeraldSuccess.copy(alpha = 0.2f) else CrimsonRed.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = if (part.isInStock()) "${strings.inStockLabel}: ${part.stockCount}" else strings.outOfStockLabel,
                                        color = if (part.isInStock()) EmeraldSuccess else CrimsonRed,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (part.supplierName.isNotBlank()) {
                                Text(
                                    text = "${strings.assignedSupplierLabel}: ${part.supplierName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmGold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onRestockPart(part, part.stockCount + 5, selectedSupplier) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = PureWhite),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("restock_${part.id}")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.restockQuickBtn, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onRestockPart(part, 0, selectedSupplier) },
                                    border = BorderStroke(1.dp, CrimsonRed),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("out_stock_${part.id}")
                                ) {
                                    Text(strings.markOutStockBtn, color = CrimsonRed, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    AdminAddSupplierCard(
                        strings = strings,
                        isSubmitting = isSubmitting,
                        onAddSupplier = onAddSupplier
                    )
                }
                items(suppliers, key = { it.id }) { sup ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedDark,
                        border = BorderStroke(1.dp, GraphiteBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(sup.name, style = MaterialTheme.typography.titleMedium, color = WarmGold, fontWeight = FontWeight.Bold)
                            Text("${sup.area} • ${sup.phone}", style = MaterialTheme.typography.bodySmall, color = OffWhite)
                            Text(sup.specialtyBrands, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                            Text("${sup.idDocumentType}: ${sup.idNumber}", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                        }
                    }
                }
            }

            else -> {
                when (shipmentsState) {
                    is UiState.Loading -> {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = CrimsonRed)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Text(shipmentsState.message, color = CrimsonRed, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    is UiState.Success -> {
                        val shipments = shipmentsState.data
                        if (shipments.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = CharcoalSurface,
                                    border = BorderStroke(1.dp, GraphiteBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = strings.noShipmentsAdmin,
                                        color = MutedSlate,
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            }
                        } else {
                            items(shipments, key = { it.id }) { ship ->
                                AdminShipmentCard(
                                    strings = strings,
                                    shipment = ship,
                                    suppliers = suppliers,
                                    isSubmitting = isSubmitting,
                                    onUpdateShipment = onUpdateShipment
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
private fun AdminAddNewPartCard(
    strings: UiStrings,
    suppliers: List<SupplierDoc>,
    selectedSupplier: SupplierDoc?,
    onSelectSupplier: (SupplierDoc) -> Unit,
    isSubmitting: Boolean,
    onAddNewPart: (
        name: String,
        partNumber: String,
        category: PartCategory,
        brand: String,
        condition: PartCondition,
        priceInput: String,
        stockInput: String,
        supplier: SupplierDoc?,
        compatVehicle: String,
        phone: String,
        desc: String,
        onReset: () -> Unit
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var partNo by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var stockQty by remember { mutableStateOf("10") }
    var compatVehicle by remember { mutableStateOf("Toyota Harrier 2020") }
    var phone by remember { mutableStateOf("+255610852319") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PartCategory.ENGINE) }
    var brand by remember { mutableStateOf("Toyota") }
    var condition by remember { mutableStateOf(PartCondition.NEW) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ElevatedDark,
        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(strings.addNewPartAdminTitle, style = MaterialTheme.typography.titleMedium, color = WarmGold, fontWeight = FontWeight.Bold)
            Text(strings.selectSupplierLabel, style = MaterialTheme.typography.labelLarge, color = OffWhite)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suppliers.forEach { sup ->
                    FilterChip(
                        selected = selectedSupplier?.id == sup.id,
                        onClick = { onSelectSupplier(sup) },
                        label = { Text(sup.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarmGold,
                            selectedLabelColor = PureBlack,
                            containerColor = CharcoalSurface,
                            labelColor = OffWhite
                        )
                    )
                }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = InputSanitizer.sanitizeText(it, 120) },
                label = { Text(strings.partNameLabel) },
                singleLine = true,
                colors = authTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("admin_part_name")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = partNo,
                    onValueChange = { partNo = InputSanitizer.sanitizePartNumber(it) },
                    label = { Text(strings.partNumberFieldLabel) },
                    singleLine = true,
                    colors = authTextFieldColors(),
                    modifier = Modifier.weight(1f).testTag("admin_part_number")
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = InputSanitizer.sanitizeDigits(it, 10) },
                    label = { Text(strings.priceTzsLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = authTextFieldColors(),
                    modifier = Modifier.weight(1f).testTag("admin_part_price")
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = stockQty,
                    onValueChange = { stockQty = InputSanitizer.sanitizeDigits(it, 5) },
                    label = { Text(strings.stockQtyLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = authTextFieldColors(),
                    modifier = Modifier.weight(0.6f)
                )
                OutlinedTextField(
                    value = compatVehicle,
                    onValueChange = { compatVehicle = InputSanitizer.sanitizeText(it, 120) },
                    label = { Text(strings.compatVehicleLabel) },
                    singleLine = true,
                    colors = authTextFieldColors(),
                    modifier = Modifier.weight(1.4f)
                )
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PartCategory.entries.filter { it != PartCategory.ALL }.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(strings.categoryLabel(cat)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonRed,
                            selectedLabelColor = PureWhite,
                            containerColor = CharcoalSurface,
                            labelColor = OffWhite
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CatalogSeed.oemBrands.forEach { b ->
                    FilterChip(
                        selected = brand == b,
                        onClick = { brand = b },
                        label = { Text(b) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OffWhite,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = CharcoalSurface,
                            labelColor = OffWhite
                        )
                    )
                }
            }
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = InputSanitizer.sanitizeText(it, 400) },
                label = { Text(strings.partDescLabel) },
                singleLine = true,
                colors = authTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onAddNewPart(name, partNo, category, brand, condition, price, stockQty, selectedSupplier, compatVehicle, phone, desc) {
                        name = ""
                        partNo = ""
                        price = ""
                        desc = ""
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_part_btn")
            ) {
                Text(strings.publishPartBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AdminAddSupplierCard(
    strings: UiStrings,
    isSubmitting: Boolean,
    onAddSupplier: (
        name: String,
        phone: String,
        area: String,
        brands: String,
        idDocType: IdDocumentType,
        idNumber: String,
        onReset: () -> Unit
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+255") }
    var area by remember { mutableStateOf("") }
    var brands by remember { mutableStateOf("Toyota, BMW, Nissan") }
    var idType by remember { mutableStateOf(IdDocumentType.NIDA) }
    var idNo by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(strings.addSupplierTitle, style = MaterialTheme.typography.titleMedium, color = WarmGold, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = InputSanitizer.sanitizeText(it, 100) },
                label = { Text(strings.supplierNameLabel) },
                singleLine = true,
                colors = authTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("supplier_name_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = InputSanitizer.sanitizePhone(it) },
                    label = { Text(strings.phoneLabel) },
                    singleLine = true,
                    colors = authTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = InputSanitizer.sanitizeText(it, 120) },
                    label = { Text(strings.supplierAreaLabel) },
                    singleLine = true,
                    colors = authTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = brands,
                onValueChange = { brands = InputSanitizer.sanitizeText(it, 160) },
                label = { Text(strings.supplierBrandsLabel) },
                singleLine = true,
                colors = authTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = idType == IdDocumentType.NIDA,
                    onClick = { idType = IdDocumentType.NIDA },
                    label = { Text(strings.idTypeNida) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WarmGold,
                        selectedLabelColor = PureBlack,
                        containerColor = ElevatedDark,
                        labelColor = OffWhite
                    )
                )
                FilterChip(
                    selected = idType == IdDocumentType.VOTER_ID,
                    onClick = { idType = IdDocumentType.VOTER_ID },
                    label = { Text(strings.idTypeVoter) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WarmGold,
                        selectedLabelColor = PureBlack,
                        containerColor = ElevatedDark,
                        labelColor = OffWhite
                    )
                )
            }
            OutlinedTextField(
                value = idNo,
                onValueChange = { idNo = InputSanitizer.sanitizeIdNumber(it) },
                label = { Text(strings.idNumberLabel) },
                singleLine = true,
                colors = authTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("supplier_id_input")
            )
            Button(
                onClick = {
                    onAddSupplier(name, phone, area, brands, idType, idNo) {
                        name = ""
                        area = ""
                        idNo = ""
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_supplier_btn")
            ) {
                Text(strings.addSupplierBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AdminShipmentCard(
    strings: UiStrings,
    shipment: ShipmentDoc,
    suppliers: List<SupplierDoc>,
    isSubmitting: Boolean,
    onUpdateShipment: (
        shipment: ShipmentDoc,
        supplier: SupplierDoc?,
        trackingNote: String,
        advanceStage: Boolean
    ) -> Unit
) {
    val currentStatus = OrderStatus.fromKey(shipment.status)
    var chosenSupplier by remember(shipment.assignedSupplierId, suppliers) {
        mutableStateOf(suppliers.firstOrNull { it.id == shipment.assignedSupplierId } ?: suppliers.firstOrNull())
    }
    var note by remember(shipment.trackingNote) { mutableStateOf(shipment.trackingNote ?: "") }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ElevatedDark,
        border = BorderStroke(1.dp, GraphiteBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(shipment.orderNumber, style = MaterialTheme.typography.titleLarge, color = WarmGold, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (currentStatus == OrderStatus.RECEIVED) EmeraldSuccess else CrimsonRed
                ) {
                    Text(
                        text = strings.orderStageLabel(currentStatus),
                        color = PureWhite,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text("${shipment.customerName} (${shipment.customerPhone})", style = MaterialTheme.typography.bodyMedium, color = OffWhite)
            Text(shipment.itemsSummary, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
            Text("${strings.deliveryAddressLabel}: ${shipment.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = OffWhite)
            HorizontalDivider(color = GraphiteBorder)
            Text(strings.selectSupplierLabel, style = MaterialTheme.typography.labelMedium, color = WarmGold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                suppliers.forEach { sup ->
                    FilterChip(
                        selected = chosenSupplier?.id == sup.id,
                        onClick = { chosenSupplier = sup },
                        label = { Text(sup.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarmGold,
                            selectedLabelColor = PureBlack,
                            containerColor = CharcoalSurface,
                            labelColor = OffWhite
                        )
                    )
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = InputSanitizer.sanitizeText(it, 240) },
                label = { Text(strings.trackingNoteLabel) },
                singleLine = true,
                colors = authTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onUpdateShipment(shipment, chosenSupplier, note, currentStatus.nextStage() != null) },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("update_shipment_${shipment.id}")
            ) {
                Text(strings.updateShipmentBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}
