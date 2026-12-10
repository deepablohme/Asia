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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Storefront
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CatalogSeed
import com.example.i18n.UiStrings
import com.example.i18n.formatTzs
import com.example.model.AppContacts
import com.example.model.AppLanguage
import com.example.model.ChatMessage
import com.example.model.InputSanitizer
import com.example.model.NegotiationThread
import com.example.model.SpareShop
import com.example.model.UiState
import com.example.ui.components.MeCFooter
import com.example.ui.components.safeOpenWhatsApp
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
import com.example.ui.theme.WhatsAppGreen

@Composable
fun LiveChatScreen(
    language: AppLanguage,
    strings: UiStrings,
    currentUserId: String,
    threadsState: UiState<List<NegotiationThread>>,
    activeChatId: String?,
    messagesState: UiState<List<ChatMessage>>,
    soundAlertsEnabled: Boolean,
    isSubmitting: Boolean,
    onToggleSoundAlerts: () -> Unit,
    onSelectThread: (String?) -> Unit,
    onStartShopChat: (SpareShop) -> Unit,
    onSendMessage: (NegotiationThread, String, Long?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeThread = (threadsState as? UiState.Success)?.data?.firstOrNull { it.id == activeChatId }

    BackHandler {
        if (activeThread != null) {
            onSelectThread(null)
        } else {
            onBack()
        }
    }

    if (activeThread != null) {
        ActiveChatRoomView(
            strings = strings,
            currentUserId = currentUserId,
            thread = activeThread,
            messagesState = messagesState,
            soundAlertsEnabled = soundAlertsEnabled,
            onToggleSoundAlerts = onToggleSoundAlerts,
            onSendMessage = { text, offer -> onSendMessage(activeThread, text, offer) },
            onBackToThreads = { onSelectThread(null) },
            modifier = modifier
        )
    } else {
        ChatInboxView(
            language = language,
            strings = strings,
            threadsState = threadsState,
            soundAlertsEnabled = soundAlertsEnabled,
            isSubmitting = isSubmitting,
            onToggleSoundAlerts = onToggleSoundAlerts,
            onSelectThread = { onSelectThread(it) },
            onStartShopChat = onStartShopChat,
            onBack = onBack,
            modifier = modifier
        )
    }
}

@Composable
private fun ChatInboxView(
    language: AppLanguage,
    strings: UiStrings,
    threadsState: UiState<List<NegotiationThread>>,
    soundAlertsEnabled: Boolean,
    isSubmitting: Boolean,
    onToggleSoundAlerts: () -> Unit,
    onSelectThread: (String) -> Unit,
    onStartShopChat: (SpareShop) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OffWhite)
                    }
                    Column {
                        Text(
                            text = strings.liveChatTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = OffWhite
                        )
                        Text(
                            text = strings.liveChatSub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }
                SoundTogglePill(
                    enabled = soundAlertsEnabled,
                    strings = strings,
                    onClick = onToggleSoundAlerts
                )
            }
        }

        when (threadsState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CrimsonRed)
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
                            text = threadsState.message,
                            color = OffWhite,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                val threads = threadsState.data
                if (threads.isEmpty()) {
                    item {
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
                                Icon(Icons.Filled.Chat, contentDescription = null, tint = WarmGold, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = strings.noChatsYet,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = OffWhite
                                )
                            }
                        }
                    }
                } else {
                    items(threads.size) { index ->
                        val thread = threads[index]
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ElevatedDark,
                            border = BorderStroke(1.dp, GraphiteBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectThread(thread.id) }
                                .testTag("chat_thread_card_${thread.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = thread.shopName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = WarmGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (thread.listedPriceTzs > 0L) {
                                        Text(
                                            text = formatTzs(thread.listedPriceTzs),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CrimsonRed
                                        )
                                    }
                                }
                                Text(
                                    text = "${thread.partName} • ${thread.partNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OffWhite
                                )
                                Text(
                                    text = thread.lastMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick-start live negotiation with verified partner shops
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.shopsNearYouTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = OffWhite
            )
        }

        items(CatalogSeed.partnerShops.size) { index ->
            val shop = CatalogSeed.partnerShops[index]
            Surface(
                shape = RoundedCornerShape(18.dp),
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
                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(shop.name, style = MaterialTheme.typography.titleMedium, color = OffWhite)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (language == AppLanguage.SW) shop.specialtySw else shop.specialtyEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmGold
                        )
                        Text(
                            text = "${shop.area} • ${shop.phone}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onStartShopChat(shop) },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("start_shop_chat_${shop.id}")
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.startShopChatBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { MeCFooter(strings = strings) }
    }
}

@Composable
private fun ActiveChatRoomView(
    strings: UiStrings,
    currentUserId: String,
    thread: NegotiationThread,
    messagesState: UiState<List<ChatMessage>>,
    soundAlertsEnabled: Boolean,
    onToggleSoundAlerts: () -> Unit,
    onSendMessage: (String, Long?) -> Unit,
    onBackToThreads: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var messageInput by remember { mutableStateOf("") }
    var offerInput by remember { mutableStateOf("") }
    var showOfferBox by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .imePadding()
    ) {
        // Header bar
        Surface(
            color = PureBlack,
            border = BorderStroke(1.dp, GraphiteBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBackToThreads, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OffWhite)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = thread.shopName,
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${thread.partName} (${thread.partNumber})",
                                style = MaterialTheme.typography.labelSmall,
                                color = OffWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    SoundTogglePill(
                        enabled = soundAlertsEnabled,
                        strings = strings,
                        onClick = onToggleSoundAlerts
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (thread.listedPriceTzs > 0L) {
                        val offer10 = ((thread.listedPriceTzs * 0.90).toLong() / 1000L) * 1000L
                        val offer15 = ((thread.listedPriceTzs * 0.85).toLong() / 1000L) * 1000L
                        FilterChip(
                            selected = false,
                            onClick = {
                                onSendMessage(
                                    "${strings.proposeOfferBtn}: ${formatTzs(offer10)} (-10%)",
                                    offer10
                                )
                            },
                            label = { Text("-10% (${formatTzs(offer10)})") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ElevatedDark,
                                labelColor = WarmGold
                            )
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                onSendMessage(
                                    "${strings.proposeOfferBtn}: ${formatTzs(offer15)} (-15%)",
                                    offer15
                                )
                            },
                            label = { Text("-15% (${formatTzs(offer15)})") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ElevatedDark,
                                labelColor = OffWhite
                            )
                        )
                    }
                    FilterChip(
                        selected = showOfferBox,
                        onClick = { showOfferBox = !showOfferBox },
                        leadingIcon = { Icon(Icons.Filled.LocalOffer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.proposeOfferBtn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonRed,
                            selectedLabelColor = PureWhite,
                            containerColor = CharcoalSurface,
                            labelColor = OffWhite
                        )
                    )
                    FilterChip(
                        selected = false,
                        onClick = {
                            val digits = thread.shopPhone.filter { it.isDigit() }.ifEmpty { AppContacts.WHATSAPP_DIGITS }
                            safeOpenWhatsApp(
                                context = context,
                                digits = digits,
                                message = "Habari ${thread.shopName}, tunaendelea na mazungumzo kuhusu ${thread.partName} (${thread.partNumber}) kwenye ASIA AUTO SPARE PARTS.",
                                fallbackToast = strings.noWhatsappAppToast
                            )
                        },
                        label = { Text(strings.escalateWhatsappBtn) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = WhatsAppGreen.copy(alpha = 0.2f),
                            labelColor = WhatsAppGreen
                        )
                    )
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messagesState is UiState.Loading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CrimsonRed)
                    }
                }
            } else {
                items(messages.size) { idx ->
                    val msg = messages[idx]
                    val isMine = msg.senderId == currentUserId
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isMine) 16.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 16.dp
                            ),
                            color = if (isMine) CrimsonRed else ElevatedDark,
                            border = BorderStroke(1.dp, if (isMine) CrimsonRed else GraphiteBorder),
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = msg.senderName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMine) OffWhite.copy(alpha = 0.85f) else WarmGold
                                )
                                if (msg.offerPriceTzs != null && msg.offerPriceTzs > 0L) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = WarmGold,
                                    ) {
                                        Text(
                                            text = "${strings.proposeOfferBtn}: ${formatTzs(msg.offerPriceTzs)}",
                                            color = PureBlack,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        // Custom Offer Bar (optional)
        if (showOfferBox) {
            Surface(
                color = CharcoalSurface,
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = offerInput,
                        onValueChange = { offerInput = InputSanitizer.sanitizeDigits(it, 9) },
                        placeholder = { Text(strings.customOfferHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = authTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val price = InputSanitizer.sanitizePrice(offerInput)
                            if (price >= 500L) {
                                onSendMessage("${strings.proposeOfferBtn}: ${formatTzs(price)}", price)
                                offerInput = ""
                                showOfferBox = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = PureBlack),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text(strings.sendOfferBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Composer Bar
        HorizontalDivider(color = GraphiteBorder)
        Surface(
            color = PureBlack,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = InputSanitizer.sanitizeText(it, 600) },
                    placeholder = { Text(strings.chatMessagePlaceholder) },
                    singleLine = false,
                    maxLines = 3,
                    colors = authTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .testTag("chat_message_input")
                        .weight(1f)
                )
                IconButton(
                    onClick = {
                        val safe = messageInput.trim()
                        if (safe.isNotEmpty()) {
                            onSendMessage(safe, null)
                            messageInput = ""
                        }
                    },
                    modifier = Modifier
                        .testTag("send_chat_message_button")
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(CrimsonRed)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = strings.sendOfferBtn,
                        tint = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun SoundTogglePill(
    enabled: Boolean,
    strings: UiStrings,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (enabled) EmeraldSuccess.copy(alpha = 0.2f) else CharcoalSurface,
        border = BorderStroke(1.dp, if (enabled) EmeraldSuccess else GraphiteBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .testTag("toggle_sound_alerts")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (enabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                contentDescription = null,
                tint = if (enabled) EmeraldSuccess else MutedSlate,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (enabled) strings.soundAlertsOn else strings.soundAlertsOff,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) EmeraldSuccess else MutedSlate,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
