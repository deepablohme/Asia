package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.i18n.UiStrings
import com.example.i18n.formatTzs
import com.example.model.AppLanguage
import com.example.model.MainTab
import com.example.model.SparePart
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ElevatedDark
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GraphiteBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftStone
import com.example.ui.theme.WarmGold
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Vector Emblem combining bold industrial ASIA mark + Wrench (Spana),
 * Screwdriver (Bisibisi), and Mechanic Hammer (Nyundo).
 */
@Composable
fun AsiaToolsVectorEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    glowIntensity: Float = 0f
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        if (glowIntensity > 0f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CrimsonRed.copy(alpha = 0.45f * glowIntensity),
                        CrimsonDark.copy(alpha = 0.2f * glowIntensity),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(cx, cy)
            )
        }

        // Hexagonal industrial crest border
        val hexPath = Path().apply {
            val r = w * 0.46f
            for (i in 0 until 6) {
                val angle = Math.toRadians((60 * i - 30).toDouble())
                val px = cx + r * cos(angle).toFloat()
                val py = cy + r * sin(angle).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(
            path = hexPath,
            color = ObsidianBlack
        )
        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(listOf(CrimsonRed, OffWhite, CrimsonDark)),
            style = Stroke(width = w * 0.055f)
        )

        // Tool 1: Mechanic Hammer (Nyundo) - vertical/slight tilt
        rotate(degrees = 18f, pivot = Offset(cx, cy)) {
            // Handle
            drawRoundRect(
                color = OffWhite,
                topLeft = Offset(cx - w * 0.038f, cy - h * 0.14f),
                size = Size(w * 0.076f, h * 0.42f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
            // Hammer head
            drawRoundRect(
                color = CrimsonRed,
                topLeft = Offset(cx - w * 0.17f, cy - h * 0.28f),
                size = Size(w * 0.34f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
        }

        // Tool 2: Open-End Wrench (Spana) - diagonal -42 deg
        rotate(degrees = -42f, pivot = Offset(cx, cy)) {
            drawLine(
                color = OffWhite,
                start = Offset(cx, cy - h * 0.24f),
                end = Offset(cx, cy + h * 0.25f),
                strokeWidth = w * 0.085f,
                cap = StrokeCap.Round
            )
            // Wrench C-jaw top
            drawArc(
                color = OffWhite,
                startAngle = -55f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.11f, cy - h * 0.34f),
                size = Size(w * 0.22f, h * 0.20f),
                style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
            )
        }

        // Tool 3: Screwdriver (Bisibisi) - diagonal +42 deg with crimson grip
        rotate(degrees = 42f, pivot = Offset(cx, cy)) {
            // Shaft
            drawLine(
                color = OffWhite,
                start = Offset(cx, cy - h * 0.31f),
                end = Offset(cx, cy + h * 0.05f),
                strokeWidth = w * 0.042f,
                cap = StrokeCap.Round
            )
            // Flat tip
            drawLine(
                color = WarmGold,
                start = Offset(cx - w * 0.035f, cy - h * 0.33f),
                end = Offset(cx + w * 0.035f, cy - h * 0.33f),
                strokeWidth = w * 0.04f,
                cap = StrokeCap.Round
            )
            // Crimson handle
            drawRoundRect(
                color = CrimsonRed,
                topLeft = Offset(cx - w * 0.065f, cy + h * 0.03f),
                size = Size(w * 0.13f, h * 0.26f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
        }
    }
}

@Composable
fun AsiaBrandLogoRow(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsiaToolsVectorEmblem(size = if (compact) 36.dp else 54.dp, glowIntensity = 0.3f)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "ASIA",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 18.sp else 26.sp,
                    letterSpacing = 2.sp,
                    color = OffWhite
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .background(CrimsonRed, RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "AUTO",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 9.sp else 11.sp,
                        color = PureWhite
                    )
                }
            }
            Text(
                text = "SPARE PARTS",
                style = MaterialTheme.typography.labelSmall,
                color = WarmGold,
                letterSpacing = 1.8.sp
            )
        }
    }
}

@Composable
fun GeminiLoadingScreen(
    strings: UiStrings,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gemini_splash")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.Center
    ) {
        // Gemini-style animated sweeping crimson & off-white radiance
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rad = size.minDimension * 0.42f * pulse

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CrimsonRed.copy(alpha = 0.34f),
                        CrimsonDark.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = rad * 1.35f
                ),
                radius = rad * 1.35f,
                center = Offset(cx, cy)
            )

            rotate(degrees = orbitAngle, pivot = Offset(cx, cy)) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            CrimsonRed,
                            OffWhite,
                            WarmGold.copy(alpha = 0.8f),
                            CrimsonDark,
                            Color.Transparent
                        )
                    ),
                    startAngle = 0f,
                    sweepAngle = 240f,
                    useCenter = false,
                    topLeft = Offset(cx - rad * 0.55f, cy - rad * 0.55f),
                    size = Size(rad * 1.1f, rad * 1.1f),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            AsiaToolsVectorEmblem(size = 98.dp, glowIntensity = 1.0f)
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "ASIA",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                letterSpacing = 5.sp,
                color = OffWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.loadingTagline,
                style = MaterialTheme.typography.bodyMedium,
                color = OffWhite.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = strings.designedByMec,
                style = MaterialTheme.typography.labelSmall,
                color = WarmGold
            )
        }
    }
}

@Composable
fun TopBrandHeader(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PureBlack,
        tonalElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AsiaBrandLogoRow(compact = true)
                LanguageSwitchPill(
                    language = language,
                    onToggle = onToggleLanguage
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(CrimsonDark, CrimsonRed, WarmGold.copy(alpha = 0.6f), Color.Transparent)
                        )
                    )
            )
        }
    }
}

@Composable
fun LanguageSwitchPill(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = ElevatedDark,
        border = BorderStroke(1.dp, GraphiteBorder),
        modifier = modifier
            .testTag("language_toggle")
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(AppLanguage.SW, AppLanguage.EN).forEach { lang ->
                val selected = language == lang
                val bg by animateColorAsState(
                    targetValue = if (selected) CrimsonRed else Color.Transparent,
                    animationSpec = tween(200),
                    label = "lang_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) PureWhite else MutedSlate,
                    animationSpec = tween(200),
                    label = "lang_fg"
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(bg)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lang.code,
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun MorphingFloatingPillNavBar(
    selectedTab: MainTab,
    cartCount: Int,
    strings: UiStrings,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = ObsidianBlack,
            border = BorderStroke(1.dp, GraphiteBorder),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(36.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val items = listOf(
                    Triple(MainTab.HOME, strings.navHome, Pair(Icons.Filled.Home, Icons.Outlined.Home)),
                    Triple(MainTab.SEARCH, strings.navSearch, Pair(Icons.Filled.Search, Icons.Outlined.Search)),
                    Triple(MainTab.OFFERS, strings.navOffers, Pair(Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer)),
                    Triple(MainTab.CART, strings.navCart, Pair(Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart)),
                    Triple(MainTab.PROFILE, strings.navProfile, Pair(Icons.Filled.Person, Icons.Outlined.Person))
                )

                items.forEach { (tab, label, icons) ->
                    val isSelected = tab == selectedTab
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) OffWhite else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "pill_color"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) ObsidianBlack else OffWhite,
                        animationSpec = tween(220),
                        label = "pill_content"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.02f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "pill_scale"
                    )

                    Box(
                        modifier = Modifier
                            .testTag("nav_${tab.name.lowercase()}")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(28.dp))
                            .background(pillColor)
                            .clickable { onSelectTab(tab) }
                            .padding(
                                horizontal = if (isSelected) 14.dp else 11.dp,
                                vertical = 9.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box {
                                Icon(
                                    imageVector = if (isSelected) icons.first else icons.second,
                                    contentDescription = label,
                                    tint = contentColor,
                                    modifier = Modifier.size((21 * scale).dp)
                                )
                                if (tab == MainTab.CART && cartCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(CrimsonRed),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (cartCount > 9) "9+" else cartCount.toString(),
                                            color = PureWhite,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            AnimatedVisibility(
                                visible = isSelected,
                                enter = fadeIn(tween(180)) + expandHorizontally(tween(220)),
                                exit = fadeOut(tween(120)) + shrinkHorizontally(tween(180))
                            ) {
                                Row {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = label,
                                        color = ObsidianBlack,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PartImage(
    part: SparePart,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (!part.photoUri.isNullOrBlank()) {
        AsyncImage(
            model = part.photoUri,
            contentDescription = part.nameEn,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        val drawableRes = when (part.imageResName) {
            "brakes" -> R.drawable.img_part_brakes_1796934558805
            "engine" -> R.drawable.img_part_engine_1796934558714
            "wheels" -> R.drawable.img_part_wheels_1796934557826
            else -> R.drawable.img_hero_banner_1796934558787
        }
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = part.nameEn,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun OffWhiteProductCard(
    part: SparePart,
    language: AppLanguage,
    strings: UiStrings,
    onCardClick: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = OffWhite,
        shadowElevation = 6.dp,
        modifier = modifier
            .testTag("part_card_${part.id}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .background(PureWhite)
            ) {
                PartImage(
                    part = part,
                    modifier = Modifier.fillMaxSize()
                )
                if (part.discountPercent > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(CrimsonRed, RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "-${part.discountPercent}%",
                            color = PureWhite,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(ObsidianBlack.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = strings.conditionLabel(part.condition),
                        color = OffWhite,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = part.brand.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonDark,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = WarmGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = part.rating.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CharcoalText,
                            fontWeight = FontWeight.Bold
                        )
                        if (part.vipVerified) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = strings.oemVerified,
                                tint = WarmGold,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = part.localizedName(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "OEM: ${part.partNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CharcoalText.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (part.isInStock()) EmeraldSuccess.copy(alpha = 0.14f) else CrimsonRed.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (part.isInStock()) "${strings.inStockLabel}: ${part.stockCount}" else strings.outOfStockLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (part.isInStock()) EmeraldSuccess else CrimsonRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        if (part.originalPriceTzs != null && part.originalPriceTzs > part.priceTzs) {
                            Text(
                                text = formatTzs(part.originalPriceTzs),
                                style = MaterialTheme.typography.labelSmall,
                                textDecoration = TextDecoration.LineThrough,
                                color = CharcoalText.copy(alpha = 0.5f)
                            )
                        }
                        Text(
                            text = formatTzs(part.priceTzs),
                            style = MaterialTheme.typography.titleMedium,
                            color = CrimsonDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .testTag("quick_add_${part.id}")
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (part.isInStock()) CrimsonRed else MutedSlate)
                            .clickable(onClick = onQuickAdd),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = strings.addToCart,
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MeCFooter(
    strings: UiStrings,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, GraphiteBorder),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsiaToolsVectorEmblem(size = 28.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.designedByMec,
                style = MaterialTheme.typography.labelLarge,
                color = WarmGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "ASIA AUTO SPARE PARTS • v1.0",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate
            )
        }
    }
}
