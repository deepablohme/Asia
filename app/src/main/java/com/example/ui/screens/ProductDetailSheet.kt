package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.i18n.UiStrings
import com.example.i18n.formatTzs
import com.example.model.AppContacts
import com.example.model.AppLanguage
import com.example.model.SparePart
import com.example.ui.components.PartImage
import com.example.ui.components.safeOpenWhatsApp
import com.example.ui.theme.CharcoalSurface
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    part: SparePart,
    language: AppLanguage,
    strings: UiStrings,
    onBack: () -> Unit,
    onAddToCart: (Int) -> Unit,
    onOpenLiveChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var quantity by remember { mutableIntStateOf(1) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Top image + back button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(PureWhite)
        ) {
            PartImage(
                part = part,
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(12.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack.copy(alpha = 0.78f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = OffWhite
                )
            }
            if (part.discountPercent > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                        .background(CrimsonRed, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "-${part.discountPercent}% OFF",
                        color = PureWhite,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
                    .background(ObsidianBlack.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = strings.conditionLabel(part.condition),
                    color = WarmGold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${part.brand.uppercase()} • ${strings.categoryLabel(part.category)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = WarmGold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = WarmGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${part.rating} (${part.reviewCount})",
                        style = MaterialTheme.typography.labelLarge,
                        color = OffWhite
                    )
                    if (part.vipVerified) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = strings.oemVerified,
                            tint = WarmGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = part.localizedName(language),
                style = MaterialTheme.typography.headlineLarge,
                color = OffWhite
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GraphiteBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.partNumberLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                    Text(
                        text = part.partNumber,
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatTzs(part.priceTzs),
                        style = MaterialTheme.typography.displayMedium,
                        color = CrimsonRed
                    )
                    if (part.originalPriceTzs != null && part.originalPriceTzs > part.priceTzs) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = formatTzs(part.originalPriceTzs),
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = TextDecoration.LineThrough,
                            color = MutedSlate
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (part.isInStock()) EmeraldSuccess.copy(alpha = 0.16f) else CrimsonRed.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, if (part.isInStock()) EmeraldSuccess else CrimsonRed)
                ) {
                    Text(
                        text = if (part.isInStock()) "${strings.inStockLabel}: ${part.stockCount}" else strings.outOfStockLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (part.isInStock()) EmeraldSuccess else CrimsonRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Description / Specification Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElevatedDark)
                    .padding(4.dp)
            ) {
                listOf(strings.tabDescription, strings.tabSpecification).forEachIndexed { idx, title ->
                    val active = selectedTabIndex == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) OffWhite else ElevatedDark)
                            .clickable { selectedTabIndex = idx }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) ObsidianBlack else MutedSlate
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GraphiteBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (selectedTabIndex == 0) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = part.localizedDesc(language),
                            style = MaterialTheme.typography.bodyLarge,
                            color = OffWhite
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${strings.sellerListed}: ${part.sellerName} (${part.sellerPhone})",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmGold
                        )
                    }
                } else {
                    Column(modifier = Modifier.padding(14.dp)) {
                        part.specs.entries.forEachIndexed { idx, (k, v) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(k, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                                Text(v, style = MaterialTheme.typography.bodyMedium, color = OffWhite, fontWeight = FontWeight.SemiBold)
                            }
                            if (idx < part.specs.size - 1) {
                                HorizontalDivider(color = GraphiteBorder)
                            }
                        }
                    }
                }
            }

            if (part.compatibleVehicles.isNotEmpty()) {
                Text(
                    text = strings.compatibleCarsLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = OffWhite
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    part.compatibleVehicles.forEach { car ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedDark,
                            border = BorderStroke(1.dp, GraphiteBorder)
                        ) {
                            Text(
                                text = car,
                                style = MaterialTheme.typography.labelSmall,
                                color = OffWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onOpenLiveChat,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElevatedDark,
                    contentColor = WarmGold
                ),
                border = BorderStroke(1.dp, WarmGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .testTag("detail_live_chat_button")
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.Chat, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.chatNegotiateBtn, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    val digits = part.sellerPhone.takeIf { part.sellerUploaded }
                        ?.filter { it.isDigit() }
                        ?.ifEmpty { AppContacts.WHATSAPP_DIGITS }
                        ?: AppContacts.WHATSAPP_DIGITS
                    safeOpenWhatsApp(
                        context = context,
                        digits = digits,
                        message = "Habari, naulizia kipuri ${part.nameEn} (${part.partNumber}) kwenye ASIA AUTO SPARE PARTS.",
                        fallbackToast = strings.noWhatsappAppToast
                    )
                },
                border = BorderStroke(1.dp, WhatsAppGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.askOnWhatsapp, color = WhatsAppGreen, fontWeight = FontWeight.Bold)
            }
        }

        // Bottom Add to Cart bar
        Surface(
            color = PureBlack,
            border = BorderStroke(1.dp, GraphiteBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(CharcoalSurface)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = OffWhite)
                    }
                    Text(
                        text = quantity.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    IconButton(onClick = { if (quantity < 20) quantity++ }) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase", tint = OffWhite)
                    }
                }

                Button(
                    onClick = {
                        if (part.isInStock()) {
                            onAddToCart(quantity)
                        } else {
                            onOpenLiveChat()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (part.isInStock()) CrimsonRed else WarmGold,
                        contentColor = if (part.isInStock()) PureWhite else PureBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .testTag("detail_add_to_cart")
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = if (part.isInStock()) Icons.Filled.ShoppingCart else Icons.Filled.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (part.isInStock()) strings.addToCart else strings.aiStartSourcingChatBtn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
