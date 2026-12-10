package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogSeed
import com.example.i18n.UiStrings
import com.example.i18n.formatTzs
import com.example.model.AiPartRecognitionResult
import com.example.model.AppContacts
import com.example.model.AppLanguage
import com.example.model.SparePart
import com.example.model.SpareShop
import com.example.model.UiState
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
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AiScannerScreen(
    language: AppLanguage,
    strings: UiStrings,
    allParts: List<SparePart>,
    scanState: UiState<AiPartRecognitionResult>?,
    onAnalyzeBitmap: (Bitmap) -> Unit,
    onOpenPartDetail: (SparePart) -> Unit,
    onQuickAdd: (SparePart) -> Unit,
    onRequestSourcingChat: (SpareShop, String, String, Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            previewBitmap = bitmap
            onAnalyzeBitmap(bitmap)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) { decodeBitmapFromUri(context, uri) }
                if (decoded != null) {
                    previewBitmap = decoded
                    onAnalyzeBitmap(decoded)
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OffWhite)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.aiScannerTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = OffWhite
                    )
                    Text(
                        text = strings.aiScannerSub,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                }
            }
        }

        // Camera & Gallery Capture Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GraphiteBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val bmp = previewBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = strings.aiScannerTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ElevatedDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = WarmGold,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = strings.aiTakePhotoBtn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OffWhite
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { cameraLauncher.launch(null) },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = PureWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_take_photo_btn")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.aiTakePhotoBtn, maxLines = 1, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, WarmGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_upload_photo_btn")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.aiUploadPhotoBtn, color = WarmGold, maxLines = 1, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        when (scanState) {
            null -> Unit
            is UiState.Loading -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ElevatedDark,
                        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(color = CrimsonRed, modifier = Modifier.size(28.dp))
                            Text(
                                text = strings.aiAnalyzingText,
                                style = MaterialTheme.typography.titleMedium,
                                color = OffWhite
                            )
                        }
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CrimsonDark.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, CrimsonRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = scanState.message,
                            color = OffWhite,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                val ai = scanState.data
                val matchedParts = allParts.filter { part ->
                    part.category == ai.category ||
                        part.brand.equals(ai.compatibleBrand, ignoreCase = true) ||
                        part.partNumber.equals(ai.likelyPartNumber, ignoreCase = true) ||
                        part.nameEn.contains(ai.partNameEn.split(" ").firstOrNull() ?: "", ignoreCase = true)
                }.sortedBy { it.priceTzs }.take(4)

                // Identified Part Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ElevatedDark,
                        border = BorderStroke(1.5.dp, WarmGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = WarmGold, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.aiDetectedTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmGold
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.SW) ai.partNameSw else ai.partNameEn,
                                style = MaterialTheme.typography.headlineMedium,
                                color = OffWhite
                            )
                            Text(
                                text = "${strings.partNumberLabel}: ${ai.likelyPartNumber} • ${ai.compatibleBrand} • ${strings.conditionLabel(ai.estimatedCondition)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = CrimsonRed
                            )
                            Text(
                                text = "${strings.aiEstPriceLabel}: ${formatTzs(ai.estimatedPriceTzs)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = WarmGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (language == AppLanguage.SW) ai.diagnosticSummarySw else ai.diagnosticSummaryEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OffWhite.copy(alpha = 0.88f)
                            )
                        }
                    }
                }

                // Best-priced shop recommendations + matching stock
                item {
                    Text(
                        text = strings.aiRecommendedShopsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = OffWhite
                    )
                }

                if (matchedParts.isNotEmpty()) {
                    val rows = matchedParts.chunked(2)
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

                // Affordable Partner Shops sorted for this part
                items(CatalogSeed.partnerShops.take(2).size) { idx ->
                    val shop = CatalogSeed.partnerShops[idx]
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CharcoalSurface,
                        border = BorderStroke(1.dp, GraphiteBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Storefront, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(shop.name, style = MaterialTheme.typography.titleMedium, color = OffWhite)
                                }
                                Text(
                                    text = "${shop.area} • ${shop.distanceKm}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate
                                )
                            }
                            Button(
                                onClick = {
                                    val pName = if (language == AppLanguage.SW) ai.partNameSw else ai.partNameEn
                                    onRequestSourcingChat(shop, pName, ai.likelyPartNumber, ai.estimatedPriceTzs)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = PureWhite),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(strings.startShopChatBtn, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Out-of-Stock / Warehouse Special Order Sourcing Fallback ("Kama ikitokea hapo dukani hakuna")
                item {
                    val detectedName = if (language == AppLanguage.SW) ai.partNameSw else ai.partNameEn
                    OutOfStockSourcingCard(
                        strings = strings,
                        partSummary = "$detectedName (${ai.likelyPartNumber})",
                        onWhatsappOrder = {
                            safeOpenWhatsApp(
                                context = context,
                                digits = AppContacts.WHATSAPP_DIGITS,
                                message = "Habari ASIA AUTO SPARE PARTS, nimepima kipuri kwa AI (${ai.partNameEn}, Part No: ${ai.likelyPartNumber}, Brand: ${ai.compatibleBrand}). Kama hakipo dukani kwa sasa naomba mniagizie haraka.",
                                fallbackToast = strings.noWhatsappAppToast
                            )
                        },
                        onLiveChatRequest = {
                            onRequestSourcingChat(
                                CatalogSeed.partnerShops.first(),
                                detectedName,
                                ai.likelyPartNumber,
                                ai.estimatedPriceTzs
                            )
                        }
                    )
                }
            }
        }

        item { MeCFooter(strings = strings) }
    }
}

@Composable
fun OutOfStockSourcingCard(
    strings: UiStrings,
    partSummary: String,
    onWhatsappOrder: () -> Unit,
    onLiveChatRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CrimsonDark.copy(alpha = 0.25f),
        border = BorderStroke(1.dp, CrimsonRed),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.aiOutOfStockTitle,
                style = MaterialTheme.typography.titleMedium,
                color = WarmGold,
                fontWeight = FontWeight.Bold
            )
            if (partSummary.isNotBlank()) {
                Text(
                    text = partSummary,
                    style = MaterialTheme.typography.labelLarge,
                    color = OffWhite
                )
            }
            Text(
                text = strings.aiOutOfStockSub,
                style = MaterialTheme.typography.bodyMedium,
                color = OffWhite.copy(alpha = 0.85f)
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onWhatsappOrder,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("out_of_stock_whatsapp_btn")
                ) {
                    Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.aiRequestWhatsappSourcingBtn, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onLiveChatRequest,
                    border = BorderStroke(1.dp, OffWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("out_of_stock_chat_btn")
                ) {
                    Text(strings.aiStartSourcingChatBtn, color = OffWhite, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun decodeBitmapFromUri(context: android.content.Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxSide = maxOf(info.size.width, info.size.height)
                if (maxSide > 1024) {
                    val sample = (maxSide / 1024).coerceAtLeast(1)
                    decoder.setTargetSampleSize(sample)
                }
                decoder.isMutableRequired = false
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }
    } catch (_: Exception) {
        null
    }
}
