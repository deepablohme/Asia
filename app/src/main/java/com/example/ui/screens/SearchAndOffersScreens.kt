package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogSeed
import com.example.i18n.UiStrings
import com.example.model.AppContacts
import com.example.model.AppLanguage
import com.example.model.PartCategory
import com.example.model.PartCondition
import com.example.model.SparePart
import com.example.ui.components.MeCFooter
import com.example.ui.components.OffWhiteProductCard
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

@Composable
fun SearchScreen(
    language: AppLanguage,
    strings: UiStrings,
    searchQuery: String,
    selectedCategory: PartCategory,
    selectedBrand: String?,
    selectedCondition: PartCondition?,
    results: List<SparePart>,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (PartCategory) -> Unit,
    onSelectBrand: (String?) -> Unit,
    onSelectCondition: (PartCondition?) -> Unit,
    onOpenPartDetail: (SparePart) -> Unit,
    onQuickAdd: (SparePart) -> Unit,
    onOpenAiScanner: () -> Unit,
    onRequestSourcingChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Multi-field search bar: part number, car brand, or part name + brand
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = CrimsonRed
                    )
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Clear",
                                    tint = MutedSlate
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenAiScanner,
                            modifier = Modifier.testTag("search_ai_scan_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = strings.aiScannerQuickBtn,
                                tint = WarmGold
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = authTextFieldColors(),
                modifier = Modifier
                    .testTag("search_parts_input")
                    .fillMaxWidth()
            )
        }

        // Quick smart query suggestions (Part No / Brand / Part Name + Brand)
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("BMW", "Toyota Brake", "Scania", "Howo", "Mitsubishi", "Mazda", "Tata", "Subaru", "Mercedes", "04465-42190").forEach { hint ->
                    FilterChip(
                        selected = searchQuery.equals(hint, ignoreCase = true),
                        onClick = { onQueryChange(hint) },
                        label = { Text(hint) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonRed,
                            selectedLabelColor = PureWhite,
                            containerColor = ElevatedDark,
                            labelColor = WarmGold
                        )
                    )
                }
            }
        }

        // Category + Condition filter row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PartCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(strings.categoryLabel(cat)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OffWhite,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = CharcoalSurface,
                                labelColor = OffWhite
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCondition == null,
                        onClick = { onSelectCondition(null) },
                        label = { Text(strings.filterConditionAll) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarmGold,
                            selectedLabelColor = PureBlack,
                            containerColor = CharcoalSurface,
                            labelColor = OffWhite
                        )
                    )
                    PartCondition.entries.forEach { cond ->
                        FilterChip(
                            selected = selectedCondition == cond,
                            onClick = { onSelectCondition(cond) },
                            label = { Text(strings.conditionLabel(cond)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmGold,
                                selectedLabelColor = PureBlack,
                                containerColor = CharcoalSurface,
                                labelColor = OffWhite
                            )
                        )
                    }
                    CatalogSeed.oemBrands.forEach { brand ->
                        FilterChip(
                            selected = selectedBrand.equals(brand, ignoreCase = true),
                            onClick = { onSelectBrand(brand) },
                            label = { Text(brand) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonRed,
                                selectedLabelColor = PureWhite,
                                containerColor = CharcoalSurface,
                                labelColor = MutedSlate
                            )
                        )
                    }
                }
            }
        }

        if (results.isEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CharcoalSurface,
                        border = BorderStroke(1.dp, GraphiteBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = CrimsonRed,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = strings.searchEmptyTitle,
                                style = MaterialTheme.typography.titleLarge,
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

                    OutOfStockSourcingCard(
                        strings = strings,
                        partSummary = searchQuery.trim(),
                        onWhatsappOrder = {
                            val term = searchQuery.trim().ifBlank { "Special Auto Spare Part" }
                            safeOpenWhatsApp(
                                context = context,
                                digits = AppContacts.WHATSAPP_DIGITS,
                                message = "Habari ASIA AUTO SPARE PARTS, nimetafuta kipuri '$term' hakipo dukani kwa sasa. Naomba mniagizie.",
                                fallbackToast = strings.noWhatsappAppToast
                            )
                        },
                        onLiveChatRequest = {
                            onRequestSourcingChat(searchQuery.trim())
                        }
                    )
                }
            }
        } else {
            val rows = results.chunked(2)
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

        item { MeCFooter(strings = strings) }
    }
}

@Composable
fun OffersScreen(
    language: AppLanguage,
    strings: UiStrings,
    allParts: List<SparePart>,
    onApplyPromoAndGoCart: (String) -> Unit,
    onOpenPartDetail: (SparePart) -> Unit,
    onQuickAdd: (SparePart) -> Unit,
    modifier: Modifier = Modifier
) {
    val dealParts = allParts.filter { it.discountPercent > 0 }.sortedByDescending { it.discountPercent }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = strings.offersTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = OffWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.offersSub,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CrimsonDark,
                border = BorderStroke(1.dp, CrimsonRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(CrimsonRed, CrimsonDark, PureBlack)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalOffer,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.promoBannerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.promoBannerCodes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OffWhite
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onApplyPromoAndGoCart("ASIA30") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OffWhite,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("${strings.applyCode} ASIA30", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onApplyPromoAndGoCart("MEC10") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold,
                                contentColor = PureBlack
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("${strings.applyCode} MEC10", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        val rows = dealParts.chunked(2)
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

        item { MeCFooter(strings = strings) }
    }
}
