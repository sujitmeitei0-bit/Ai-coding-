package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Order
import com.example.model.OrderStage
import com.example.model.Product
import com.example.model.ProductStatus
import com.example.model.Shop
import com.example.model.ShopCategory
import com.example.model.TimeSlot
import com.example.ui.components.ProductArtCardHeader
import com.example.ui.components.ShopfrontMiniBadge
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SaffronAccent
import com.example.ui.theme.SaffronSoft
import com.example.viewmodel.MarketplaceUiState
import com.example.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(
    uiState: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ShopCategory?>(null) }
    var activeShopId by remember { mutableStateOf<String?>(null) }
    var showCheckoutSheet by remember { mutableStateOf(false) }
    var trackedOrderId by remember { mutableStateOf<String?>(null) }
    var deliveryAddress by remember { mutableStateOf("Ghar · Sector 14, H.No 218") }
    var paymentMethod by remember { mutableStateOf("UPI") }

    val isLateNight = uiState.isLateNight
    val liveProducts = remember(uiState.products) {
        uiState.products.filter { it.status == ProductStatus.LIVE }
    }

    val filteredProducts = remember(liveProducts, activeShopId, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        liveProducts.filter { p ->
            val shop = uiState.shops.find { it.id == p.shopId }
            val matchesShop = activeShopId == null || p.shopId == activeShopId
            val matchesCat = selectedCategory == null || p.category == selectedCategory
            val matchesQuery = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.subtitle.lowercase().contains(q) ||
                (shop?.name?.lowercase()?.contains(q) == true)
            matchesShop && matchesCat && matchesQuery
        }
    }

    val activeShop = activeShopId?.let { id -> uiState.shops.find { it.id == id } }
    val liveBannerAds = uiState.bannerAds.filter { it.isLive }

    fun isShopEffectivelyOpen(shop: Shop): Boolean =
        if (isLateNight) shop.isOpen && shop.is24x7 else shop.isOpen

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (uiState.cartItemCount > 0) 100.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Shehar Clock Time-of-Day Simulator
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "SHEHAR CLOCK",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TimeSlot.entries.forEach { slot ->
                                val active = uiState.timeSlot == slot
                                val icon = when (slot) {
                                    TimeSlot.MORNING -> Icons.Rounded.WbTwilight
                                    TimeSlot.AFTERNOON -> Icons.Rounded.WbSunny
                                    TimeSlot.LATE_NIGHT -> Icons.Rounded.NightsStay
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) {
                                        if (slot == TimeSlot.LATE_NIGHT) Color(0xFF1E1B4B) else SaffronAccent
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier
                                        .testTag("time_slot_${slot.name.lowercase()}")
                                        .clickable { viewModel.setTimeSlot(slot) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = slot.label,
                                            tint = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = slot.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Branded Storefront Header Card + Search
            item {
                val headerBrush = if (isLateNight) {
                    Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B)))
                } else {
                    Brush.linearGradient(
                        listOf(uiState.activeTheme.headerStart, uiState.activeTheme.headerEnd),
                    )
                }

                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(headerBrush)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = uiState.brandConfig.appName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = Color.White.copy(alpha = 0.2f),
                                ) {
                                    Text(
                                        text = "10 MIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = "Delivery Location",
                                    tint = AmberHighlight,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = deliveryAddress,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        if (uiState.orders.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier
                                    .testTag("track_latest_order_button")
                                    .clickable { trackedOrderId = uiState.orders.first().id },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalShipping,
                                        contentDescription = "Track Order",
                                        tint = AmberHighlight,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "Track",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search doodh, dawai, charger, fridge…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF94A3B8),
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = Color(0xFF64748B),
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = Color(0xFF64748B),
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedBorderColor = AmberHighlight,
                            unfocusedBorderColor = Color.Transparent,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_search_input"),
                    )
                }
            }

            // Active Shop Filter Header (if a specific shop is selected)
            if (activeShop != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, SaffronAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                ShopfrontMiniBadge(category = activeShop.category, size = 44.dp)
                                Column {
                                    Text(
                                        text = activeShop.name,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = "${activeShop.distanceMeters}m · ${activeShop.etaMinutes} min · ★ ${activeShop.rating}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Button(
                                onClick = { activeShopId = null },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("show_all_shops_button"),
                            ) {
                                Text("All Shops", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Hero Promise Banner + Sponsored Banner Ads
            if (activeShop == null) {
                item {
                    val heroBg = if (isLateNight) Color(0xFF1E1B4B) else SaffronSoft
                    val heroTitleColor = if (isLateNight) Color.White else Color(0xFF0F172A)
                    val heroSubColor = if (isLateNight) Color(0xFFCBD5E1) else Color(0xFF475569)

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = heroBg,
                        border = BorderStroke(
                            1.dp,
                            if (isLateNight) Color(0xFF312E81) else SaffronAccent.copy(alpha = 0.25f),
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isLateNight) AmberHighlight.copy(alpha = 0.2f) else EmeraldSoft,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = if (isLateNight) AmberHighlight else EmeraldSuccess,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = if (isLateNight) {
                                                "24x7 Night Mode (+₹30 fee)"
                                            } else {
                                                "0% Commission on Groceries"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isLateNight) AmberHighlight else EmeraldSuccess,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = when (uiState.timeSlot) {
                                        TimeSlot.MORNING -> "Subah ki zaroorat, 10 min mein"
                                        TimeSlot.AFTERNOON -> "Poora shehar, ek app mein"
                                        TimeSlot.LATE_NIGHT -> "Raat ki dawai & urgent needs"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = heroTitleColor,
                                )
                                Text(
                                    text = when (uiState.timeSlot) {
                                        TimeSlot.MORNING -> "Fresh · Bazaar ke rate pe · Seedha ghar"
                                        TimeSlot.AFTERNOON -> "Kirana se Electronics tak · Local shops"
                                        TimeSlot.LATE_NIGHT -> "24x7 open stores · 10 min mein ghar pe"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = heroSubColor,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SaffronAccent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isLateNight) Icons.Rounded.NightsStay else Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = if (isLateNight) AmberHighlight else SaffronAccent,
                                )
                            }
                        }
                    }
                }

                // City Sponsor Banner Ads (Live from Operator Hub)
                items(liveBannerAds, key = { it.id }) { ad ->
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(ad.startColor, ad.endColor)))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.White.copy(alpha = 0.2f),
                                ) {
                                    Text(
                                        text = "CITY SPONSOR",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    text = ad.advertiser,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberHighlight,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ad.headline,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Text(
                                text = ad.subheadline,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                        ) {
                            Text(
                                text = ad.ctaText,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF0F172A),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                // Category Filter Row ("Har dukaan, ek jagah")
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Har dukaan, ek jagah",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            if (selectedCategory != null) {
                                Text(
                                    text = "Show all",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SaffronAccent,
                                    modifier = Modifier.clickable { selectedCategory = null },
                                )
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val availableCats = ShopCategory.entries.filter { cat ->
                                uiState.shops.any { it.category == cat }
                            }
                            items(availableCats, key = { it.name }) { cat ->
                                val selected = selectedCategory == cat
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) SaffronSoft else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) SaffronAccent else MaterialTheme.colorScheme.outline,
                                    ),
                                    modifier = Modifier
                                        .testTag("category_chip_${cat.name.lowercase()}")
                                        .clickable {
                                            selectedCategory = if (selected) null else cat
                                        },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        ShopfrontMiniBadge(category = cat, size = 44.dp)
                                        Text(
                                            text = cat.displayName,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Nearby Open Shops ("Paas ki dukaanein")
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Paas ki dukaanein",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "${uiState.shops.count { isShopEffectivelyOpen(it) }} open now",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                items(uiState.shops, key = { it.id }) { shop ->
                    val openNow = isShopEffectivelyOpen(shop)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .testTag("shop_card_${shop.id}")
                            .clickable { activeShopId = shop.id },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ShopfrontMiniBadge(category = shop.category, size = 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = shop.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (shop.is24x7) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = EmeraldSoft,
                                        ) {
                                            Text(
                                                text = "24x7",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldSuccess,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${shop.distanceMeters} m · ${shop.tagline}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (openNow) EmeraldSoft else MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = if (openNow) "OPEN" else "CLOSED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (openNow) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Text(
                                    text = "${shop.etaMinutes} min",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Product Catalog Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when {
                            activeShop != null -> "Menu · ${activeShop.name}"
                            selectedCategory != null -> "${selectedCategory!!.displayName} Items"
                            isLateNight -> "24x7 Emergency & City Catalog"
                            else -> "Fresh & City Products"
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${filteredProducts.size} items",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 2-Column Product Rows inside LazyColumn
            val productRows = filteredProducts.chunked(2)
            items(productRows) { rowProducts ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowProducts.forEach { product ->
                        val shop = uiState.shops.find { it.id == product.shopId }
                        val open = shop?.let { isShopEffectivelyOpen(it) } ?: true
                        val qty = uiState.cart.find { it.product.id == product.id }?.quantity ?: 0
                        ProductGridCard(
                            product = product,
                            shopName = shop?.name ?: product.category.displayName,
                            isOpen = open,
                            qty = qty,
                            onAdd = { viewModel.addToCart(product) },
                            onDec = { viewModel.decrementCart(product.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowProducts.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Floating Cart Checkout Pill
        if (uiState.cartItemCount > 0) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0F172A),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .testTag("floating_cart_bar")
                    .clickable { showCheckoutSheet = true },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SaffronAccent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${uiState.cartItemCount}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                        Column {
                            Text(
                                text = "${uiState.cartItemCount} items · ₹${uiState.cartItemTotal} + ₹${uiState.cartDeliveryFee + uiState.cartLateNightFee} fee",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1),
                            )
                            Text(
                                text = "Total ₹${uiState.cartGrandTotal}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White,
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Checkout",
                            style = MaterialTheme.typography.titleSmall,
                            color = AmberHighlight,
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowForward,
                            contentDescription = "Proceed to checkout",
                            tint = AmberHighlight,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }

    // Checkout & Bill Details Bottom Sheet
    if (showCheckoutSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCheckoutSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Bill Details",
                    style = MaterialTheme.typography.headlineMedium,
                )
                uiState.cart.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.product.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "₹${item.product.sellingPrice} × ${item.quantity}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            IconButton(
                                onClick = { viewModel.decrementCart(item.product.id) },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                            }
                            Text(
                                text = "${item.quantity}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                            )
                            IconButton(
                                onClick = { viewModel.addToCart(item.product) },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase")
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = deliveryAddress,
                    onValueChange = { deliveryAddress = it },
                    label = { Text("Deliver to") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        BillRow("Item total", "₹${uiState.cartItemTotal}")
                        BillRow("Commission (grocery pe nahi)", "₹0", highlight = EmeraldSuccess)
                        BillRow("Delivery charge", "₹${uiState.cartDeliveryFee}")
                        if (uiState.cartLateNightFee > 0) {
                            BillRow("Late night fee (11 PM+)", "+₹${uiState.cartLateNightFee}", highlight = MaterialTheme.colorScheme.primary)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("To pay", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "₹${uiState.cartGrandTotal}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UPI", "Cash on Delivery").forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(method) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Button(
                    onClick = {
                        val created = viewModel.placeOrder(deliveryAddress, paymentMethod)
                        if (created != null) {
                            showCheckoutSheet = false
                            trackedOrderId = created.id
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("place_order_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pay ₹${uiState.cartGrandTotal} · Place Order",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    // Live Order Tracking & Rating Bottom Sheet
    val trackedOrder: Order? = trackedOrderId?.let { id -> uiState.orders.find { it.id == id } }
    if (trackedOrder != null) {
        var ratingValue by remember(trackedOrder.id) { mutableIntStateOf(trackedOrder.rating ?: 5) }
        var selectedTags by remember(trackedOrder.id) {
            mutableStateOf(
                trackedOrder.feedbackTags.ifEmpty { listOf("Fresh tha", "Jaldi aaya") },
            )
        }

        ModalBottomSheet(
            onDismissRequest = { trackedOrderId = null },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "${trackedOrder.id} · ${trackedOrder.createdAtLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldSuccess,
                )
                Text(
                    text = if (trackedOrder.stage == OrderStage.DELIVERED) {
                        "Delivered in 11 min!"
                    } else {
                        "Order in progress"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldSoft,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(EmeraldSuccess),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = trackedOrder.riderName.take(1),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Column {
                            Text(
                                text = "${trackedOrder.riderName} · Aapka Rider",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF064E3B),
                            )
                            Text(
                                text = "Picked up from ${trackedOrder.shopName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF047857),
                            )
                        }
                    }
                }

                OrderStage.entries.forEach { stage ->
                    val done = stage.ordinal <= trackedOrder.stage.ordinal
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = stage.label,
                            tint = if (done) EmeraldSuccess else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stage.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (done) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (trackedOrder.stage != OrderStage.DELIVERED) {
                    Button(
                        onClick = { viewModel.advanceOrderStage(trackedOrder.id) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("advance_delivery_step_button"),
                    ) {
                        Text("Simulate Next Delivery Step →")
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Saamaan kaisa tha?", style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { star ->
                                    IconButton(
                                        onClick = { ratingValue = star },
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "Rate $star stars",
                                            tint = if (star <= (trackedOrder.rating ?: ratingValue)) {
                                                AmberHighlight
                                            } else {
                                                MaterialTheme.colorScheme.outline
                                            },
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Fresh tha", "Jaldi aaya", "Ghar baithe").forEach { tag ->
                                    val active = tag in (trackedOrder.feedbackTags.ifEmpty { selectedTags })
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            selectedTags = if (tag in selectedTags) {
                                                selectedTags - tag
                                            } else {
                                                selectedTags + tag
                                            }
                                        },
                                        label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                                    )
                                }
                            }
                            if (trackedOrder.rating == null) {
                                Button(
                                    onClick = {
                                        viewModel.rateOrder(trackedOrder.id, ratingValue, selectedTags)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Submit Rating · Khushi se ₹${trackedOrder.deliveryCharge} diya")
                                }
                            } else {
                                Text(
                                    text = "Thanks! Rated ${trackedOrder.rating}★ · ₹${trackedOrder.deliveryCharge} delivery earned",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSuccess,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillRow(
    label: String,
    value: String,
    highlight: Color? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = highlight ?: MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ProductGridCard(
    product: Product,
    shopName: String,
    isOpen: Boolean,
    qty: Int,
    onAdd: () -> Unit,
    onDec: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box {
                ProductArtCardHeader(
                    productName = product.name,
                    category = product.category,
                )
                if (product.isGroceryZeroCommission) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = EmeraldSuccess,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                    ) {
                        Text(
                            text = "Bazaar Rate",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${product.unit} · $shopName",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "₹${product.sellingPrice}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )

                if (!isOpen) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "Closed",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        )
                    }
                } else if (qty == 0) {
                    OutlinedButton(
                        onClick = onAdd,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SaffronAccent),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("add_product_${product.id}"),
                    ) {
                        Text(
                            text = "ADD",
                            style = MaterialTheme.typography.labelMedium,
                            color = SaffronAccent,
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SaffronAccent,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.height(34.dp),
                        ) {
                            IconButton(
                                onClick = onDec,
                                modifier = Modifier.size(30.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Remove one",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = "$qty",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp,
                            )
                            IconButton(
                                onClick = onAdd,
                                modifier = Modifier.size(30.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add one",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
