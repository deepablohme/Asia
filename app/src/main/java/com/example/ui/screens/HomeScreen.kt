package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DiscFull
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TireRepair
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogSeed
import com.example.i18n.UiStrings
import com.example.model.AppLanguage
import com.example.model.InputSanitizer
import com.example.model.PartCategory
import com.example.model.SparePart
import com.example.model.SpareShop
import com.example.ui.components.MeCFooter
import com.example.ui.components.OffWhiteProductCard
import com.example.ui.components.safeDialPhone
import com.example.ui.components.safeOpenWhatsApp
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ElevatedDark
import com.example.ui.theme.GraphiteBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WhatsAppGreen

@Composable
fun HomeScreen(
    language: AppLanguage,
    strings: UiStrings,
    selectedVehicle: String,
    savedVehicles: List<String>,
    filterByVehicleOnly: Boolean,
    selectedCategory: PartCategory,
    selectedBrand: String?,
    parts: List<SparePart>,
    onSelectVehicle: (String) -> Unit,
    onToggleVehicleFilter: () -> Unit,
    onExploreOffers: () -> Unit,
    onSelectCategory: (PartCategory) -> Unit,
    onSelectBrand: (String?) -> Unit,
    onOpenPartDetail: (SparePart) -> Unit,
    onQuickAdd: (SparePart) -> Unit,
    onSeeAllParts: () -> Unit,
    onOpenAiScanner: () -> Unit,
    onOpenLiveChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showVehiclePicker by remember { mutableStateOf(false) }
    val displayedParts = remember(parts, filterByVehicleOnly, selectedVehicle, selectedCategory, selectedBrand) {
        parts.filter { part ->
            val catOk = selectedCategory == PartCategory.ALL || part.category == selectedCategory
            val brandOk = selectedBrand == null ||
                part.brand.equals(selectedBrand, ignoreCase = true) ||
                part.brand.contains(selectedBrand.substringBefore("-"), ignoreCase = true) ||
                part.compatibleVehicles.any { it.contains(selectedBrand.substringBefore("-"), ignoreCase = true) }
            val carOk = !filterByVehicleOnly || part.matchesVehicle(selectedVehicle)
            catOk && brandOk && carOk
        }.take(8)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. My Vehicle Selector
        item {
            MyVehicleSelectorCard(
                strings = strings,
                selectedVehicle = selectedVehicle,
                filterByVehicleOnly = filterByVehicleOnly,
                onOpenPicker = { showVehiclePicker = true },
                onToggleVehicleFilter = onToggleVehicleFilter
            )
        }

        // 2. Hero Promotional Banner
        item {
            HeroPromoBanner(
                strings = strings,
                onExploreOffers = onExploreOffers
            )
        }

        // 2b. Quick Action Bar: AI Visual Part Recognition & Live Shop Chat
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedDark,
                    border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenAiScanner)
                        .testTag("home_ai_scanner_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.aiScannerQuickBtn,
                            style = MaterialTheme.typography.labelLarge,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedDark,
                    border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenLiveChat)
                        .testTag("home_live_chat_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Chat,
                            contentDescription = null,
                            tint = CrimsonRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.liveChatQuickBtn,
                            style = MaterialTheme.typography.labelLarge,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 3. Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.categoriesTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = OffWhite
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val cats = listOf(
                        PartCategory.ALL to Icons.Filled.Build,
                        PartCategory.BRAKES to Icons.Filled.DiscFull,
                        PartCategory.ENGINE to Icons.Filled.Settings,
                        PartCategory.OIL to Icons.Filled.LocalGasStation,
                        PartCategory.ELECTRICAL to Icons.Filled.ElectricBolt,
                        PartCategory.TIRES to Icons.Filled.TireRepair,
                        PartCategory.BODY to Icons.Filled.DirectionsCar
                    )
                    cats.forEach { (cat, icon) ->
                        CategoryTile(
                            label = strings.categoryLabel(cat),
                            icon = icon,
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(cat) }
                        )
                    }
                }
            }
        }

        // 4. Top OEM Brands
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.topBrandsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = OffWhite
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedBrand == null,
                        onClick = { onSelectBrand(null) },
                        label = { Text(strings.allBrands) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonRed,
                            selectedLabelColor = PureWhite,
                            containerColor = CharcoalSurface,
                            labelColor = OffWhite
                        )
                    )
                    CatalogSeed.oemBrands.forEach { brand ->
                        val active = selectedBrand.equals(brand, ignoreCase = true)
                        FilterChip(
                            selected = active,
                            onClick = { onSelectBrand(brand) },
                            label = { Text(brand, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OffWhite,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = CharcoalSurface,
                                labelColor = OffWhite
                            )
                        )
                    }
                }
            }
        }

        // 5. Featured Spare Parts Header + 2-column Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.featuredPartsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = OffWhite
                )
                TextButton(onClick = onSeeAllParts) {
                    Text(
                        text = strings.seeAll,
                        color = WarmGold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        if (displayedParts.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, GraphiteBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.searchEmptyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.searchEmptySub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }
            }
        } else {
            val rows = displayedParts.chunked(2)
            items(rows.size) { rowIndex ->
                val rowParts = rows[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OffWhiteProductCard(
                        part = rowParts[0],
                        language = language,
                        strings = strings,
                        onCardClick = { onOpenPartDetail(rowParts[0]) },
                        onQuickAdd = { onQuickAdd(rowParts[0]) },
                        modifier = Modifier.weight(1f)
                    )
                    if (rowParts.size > 1) {
                        OffWhiteProductCard(
                            part = rowParts[1],
                            language = language,
                            strings = strings,
                            onCardClick = { onOpenPartDetail(rowParts[1]) },
                            onQuickAdd = { onQuickAdd(rowParts[1]) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 6. Spares Shops Near You
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.shopsNearYouTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = OffWhite
                )
                CatalogSeed.partnerShops.forEach { shop ->
                    PartnerShopCard(
                        shop = shop,
                        language = language,
                        strings = strings
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // 7. MeC TECHNOLOGY Footer
        item {
            MeCFooter(strings = strings)
        }
    }

    if (showVehiclePicker) {
        VehiclePickerDialog(
            strings = strings,
            selectedVehicle = selectedVehicle,
            savedVehicles = savedVehicles,
            onSelectVehicle = {
                onSelectVehicle(it)
                showVehiclePicker = false
            },
            onDismiss = { showVehiclePicker = false }
        )
    }
}

@Composable
private fun MyVehicleSelectorCard(
    strings: UiStrings,
    selectedVehicle: String,
    filterByVehicleOnly: Boolean,
    onOpenPicker: () -> Unit,
    onToggleVehicleFilter: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ElevatedDark,
        border = BorderStroke(1.dp, GraphiteBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CrimsonDark.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = CrimsonRed
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = strings.myVehicleLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold
                        )
                        Text(
                            text = selectedVehicle,
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenPicker,
                    border = BorderStroke(1.dp, OffWhite.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("change_vehicle_button")
                ) {
                    Text(
                        text = strings.changeVehicle,
                        color = OffWhite,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = OffWhite,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            FilterChip(
                selected = filterByVehicleOnly,
                onClick = onToggleVehicleFilter,
                leadingIcon = if (filterByVehicleOnly) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null,
                label = { Text(strings.filterByMyCar) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CrimsonRed,
                    selectedLabelColor = PureWhite,
                    selectedLeadingIconColor = PureWhite,
                    containerColor = CharcoalSurface,
                    labelColor = MutedSlate
                )
            )
        }
    }
}

@Composable
private fun HeroPromoBanner(
    strings: UiStrings,
    onExploreOffers: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureBlack,
        border = BorderStroke(1.dp, CrimsonDark.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onExploreOffers)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner_1796934558787),
                contentDescription = strings.heroTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PureBlack.copy(alpha = 0.92f),
                                PureBlack.copy(alpha = 0.68f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .background(CrimsonRed, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = strings.heroBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.fillMaxWidth(0.84f)) {
                    Text(
                        text = strings.heroTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = OffWhite,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.heroSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OffWhite.copy(alpha = 0.8f),
                        maxLines = 2
                    )
                }
                Button(
                    onClick = onExploreOffers,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonRed,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("hero_offers_button")
                ) {
                    Text(
                        text = strings.heroCta,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) CrimsonRed else ElevatedDark,
        border = BorderStroke(1.dp, if (selected) CrimsonRed else GraphiteBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) PureWhite else WarmGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureWhite else OffWhite
            )
        }
    }
}

@Composable
private fun PartnerShopCard(
    shop: SpareShop,
    language: AppLanguage,
    strings: UiStrings
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, GraphiteBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shop.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (language == AppLanguage.SW) shop.specialtySw else shop.specialtyEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmGold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(ObsidianBlack, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = WarmGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = shop.rating.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = OffWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = CrimsonRed,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${shop.area} • ${shop.distanceKm}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        safeDialPhone(context, shop.phone, strings.noDialerAppToast)
                    },
                    border = BorderStroke(1.dp, OffWhite.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = null,
                        tint = OffWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.callShop, color = OffWhite)
                }
                Button(
                    onClick = {
                        safeOpenWhatsApp(
                            context = context,
                            digits = shop.whatsappDigits,
                            message = "Habari ${shop.name}, nahitaji vipuri kutoka ASIA AUTO SPARE PARTS.",
                            fallbackToast = strings.noWhatsappAppToast
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = PureBlack
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.whatsappShop, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun VehiclePickerDialog(
    strings: UiStrings,
    selectedVehicle: String,
    savedVehicles: List<String>,
    onSelectVehicle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var customInput by remember { mutableStateOf("") }
    val allChoices = remember(savedVehicles) {
        (savedVehicles + CatalogSeed.presetVehicles).distinct()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedDark,
        titleContentColor = OffWhite,
        textContentColor = OffWhite,
        title = {
            Text(
                text = strings.myVehicleLabel,
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { customInput = InputSanitizer.sanitizeText(it, 60) },
                    label = { Text(strings.addCustomVehicle) },
                    placeholder = { Text(strings.enterVehicleHint) },
                    singleLine = true,
                    colors = authTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (customInput.trim().length >= 3) {
                    Button(
                        onClick = { onSelectVehicle(customInput.trim()) },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.saveVehicle)
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(allChoices.size) { index ->
                        val v = allChoices[index]
                        val isCurrent = v.equals(selectedVehicle, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isCurrent) CrimsonRed else CharcoalSurface)
                                .border(
                                    1.dp,
                                    if (isCurrent) CrimsonRed else GraphiteBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectVehicle(v) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = v,
                                color = if (isCurrent) PureWhite else OffWhite,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            if (isCurrent) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.closeBtn, color = WarmGold)
            }
        }
    )
}
