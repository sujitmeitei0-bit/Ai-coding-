package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MarketplaceSeedData
import com.example.model.Product
import com.example.model.ProductStatus
import com.example.model.RequestStatus
import com.example.ui.components.ShopfrontMiniBadge
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SaffronAccent
import com.example.viewmodel.MarketplaceUiState
import com.example.viewmodel.MarketplaceViewModel
import kotlin.math.max

private enum class OperatorTab(val label: String) {
    MARGINS("Margin Approvals"),
    VENDORS("Vendor Requests"),
    BANNERS("Banner Ads"),
    BRAND("Brand Studio"),
}

@Composable
fun OperatorScreen(
    uiState: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(OperatorTab.MARGINS) }
    val pendingProducts = remember(uiState.products) {
        uiState.products.filter { it.status == ProductStatus.PENDING_APPROVAL }
    }
    val pendingVendors = remember(uiState.vendorRequests) {
        uiState.vendorRequests.filter { it.status == RequestStatus.PENDING }
    }
    val summary = uiState.revenueSummary

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero Ledger Card ("Phir Bhi Kamaai 5 Raaston Se")
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B))),
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = SaffronAccent.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = "₹0 STOCK HELD",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberHighlight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = EmeraldSuccess.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = "${uiState.shops.size} ACTIVE DUKAANEIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF6EE7B7),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                Text(
                    text = "Phir Bhi Kamaai 5 Raaston Se",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Aaj (${summary.totalDailyOrdersCount} orders)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFC7D2FE),
                            )
                            Text(
                                text = "₹${summary.todayOperatorRevenue}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = AmberHighlight,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldSuccess.copy(alpha = 0.2f),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Monthly Projected",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA7F3D0),
                            )
                            Text(
                                text = "₹${summary.monthlyProjectedRevenue}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color(0xFF6EE7B7),
                            )
                        }
                    }
                }

                // 5 Revenue Streams Horizontal Strip
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        RevenuePill(
                            icon = Icons.Rounded.LocalShipping,
                            title = "1. Delivery",
                            amount = "₹${summary.deliveryTotal}",
                            hint = "₹20/order",
                        )
                    }
                    item {
                        RevenuePill(
                            icon = Icons.Rounded.Percent,
                            title = "2. Margin",
                            amount = "₹${summary.marginTotal}",
                            hint = "Approved markup",
                        )
                    }
                    item {
                        RevenuePill(
                            icon = Icons.Rounded.Campaign,
                            title = "3. Banners",
                            amount = "₹${summary.bannerMonthlyTotal}/mo",
                            hint = "${uiState.bannerAds.count { it.isLive }} live",
                        )
                    }
                    item {
                        RevenuePill(
                            icon = Icons.Rounded.Storefront,
                            title = "4. Listings",
                            amount = "₹${summary.listingMonthlyTotal}/mo",
                            hint = "${uiState.shops.size} shops",
                        )
                    }
                    item {
                        RevenuePill(
                            icon = Icons.Rounded.NightsStay,
                            title = "5. Late Night",
                            amount = "₹${summary.lateNightTotal}",
                            hint = "+₹30 after 11 PM",
                        )
                    }
                }
            }
        }

        // Operator Sub-Tabs
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(OperatorTab.entries, key = { it.name }) { tab ->
                    val badgeCount = when (tab) {
                        OperatorTab.MARGINS -> pendingProducts.size
                        OperatorTab.VENDORS -> pendingVendors.size
                        OperatorTab.BANNERS -> uiState.bannerAds.count { it.isLive }
                        OperatorTab.BRAND -> 0
                    }
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = {
                            Text(
                                text = if (badgeCount > 0) "${tab.label} ($badgeCount)" else tab.label,
                            )
                        },
                        modifier = Modifier.testTag("operator_tab_${tab.name.lowercase()}"),
                    )
                }
            }
        }

        // Tab Contents
        when (activeTab) {
            OperatorTab.MARGINS -> {
                if (pendingProducts.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(36.dp),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "All vendor product listings are approved!",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Submit a non-grocery product in Dukaan tab to test margin approval.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    items(pendingProducts, key = { it.id }) { product ->
                        val shopName = uiState.shops.find { it.id == product.shopId }?.name
                            ?: "Partner Shop"
                        MarginApprovalCard(
                            product = product,
                            shopName = shopName,
                            onPublish = { selling ->
                                viewModel.approveProductMargin(product.id, selling)
                            },
                        )
                    }
                }
            }

            OperatorTab.VENDORS -> {
                items(uiState.vendorRequests, key = { it.id }) { req ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ShopfrontMiniBadge(category = req.category, size = 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = req.shopName,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "${req.area} · ${req.tags}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Listing fee: ₹${req.monthlyFee}/month",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            when (req.status) {
                                RequestStatus.PENDING -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(
                                            onClick = { viewModel.rejectVendorRequest(req.id) },
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Reject ${req.shopName}",
                                            )
                                        }
                                        Button(
                                            onClick = { viewModel.approveVendorRequest(req.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SaffronAccent),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.testTag("approve_vendor_${req.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Approve", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                                RequestStatus.APPROVED -> {
                                    Surface(shape = RoundedCornerShape(10.dp), color = EmeraldSoft) {
                                        Text(
                                            text = "Live",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EmeraldSuccess,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                                RequestStatus.REJECTED -> {
                                    Text(
                                        text = "Declined",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OperatorTab.BANNERS -> {
                items(uiState.bannerAds, key = { it.id }) { ad ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(ad.startColor, ad.endColor)))
                                    .padding(14.dp),
                            ) {
                                Text(
                                    text = "${ad.advertiser} · ${if (ad.isLive) "LIVE" else "PAUSED"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberHighlight,
                                )
                                Text(
                                    text = ad.headline,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = ad.subheadline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = ad.placement,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "₹${ad.monthlyFee} / month · ${ad.activeDaysCount} days",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = EmeraldSuccess,
                                )
                            }

                            Button(
                                onClick = { viewModel.toggleBannerAdLive(ad.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (ad.isLive) Color(0xFF0F172A) else EmeraldSuccess,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("toggle_banner_${ad.id}"),
                            ) {
                                Text(
                                    text = if (ad.isLive) "Pause Banner Ad" else "Activate on Home Screen",
                                )
                            }
                        }
                    }
                }
            }

            OperatorTab.BRAND -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = null,
                                    tint = SaffronAccent,
                                )
                                Text(
                                    text = "App Aapka · Brand Aapka",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }

                            OutlinedTextField(
                                value = uiState.brandConfig.appName,
                                onValueChange = { viewModel.updateBrandName(it) },
                                label = { Text("App / Brand Name") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("brand_name_input"),
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("SheharMart", "Apna Bazaar", "DesiKart", "GuptaFresh")) { preset ->
                                    FilterChip(
                                        selected = uiState.brandConfig.appName == preset,
                                        onClick = { viewModel.updateBrandName(preset) },
                                        label = { Text(preset) },
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = uiState.brandConfig.cityName,
                                onValueChange = { viewModel.updateCityName(it) },
                                label = { Text("City & Zone") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Text(
                                text = "Brand Theme Palette",
                                style = MaterialTheme.typography.titleSmall,
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                MarketplaceSeedData.brandThemes.chunked(2).forEach { rowThemes ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        rowThemes.forEach { preset ->
                                            val selected = uiState.brandConfig.themeId == preset.id
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(
                                                    if (selected) 2.dp else 1.dp,
                                                    if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { viewModel.updateThemeId(preset.id) },
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(24.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(
                                                                Brush.horizontalGradient(
                                                                    listOf(preset.headerStart, preset.headerEnd),
                                                                ),
                                                            ),
                                                    )
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = preset.label,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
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
            }
        }
    }
}

@Composable
private fun RevenuePill(
    icon: ImageVector,
    title: String,
    amount: String,
    hint: String,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
    ) {
        Column(
            modifier = Modifier
                .width(126.dp)
                .padding(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = AmberHighlight,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE2E8F0),
                )
            }
            Text(
                text = amount,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(
                text = hint,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
            )
        }
    }
}

@Composable
private fun MarginApprovalCard(
    product: Product,
    shopName: String,
    onPublish: (Int) -> Unit,
) {
    var sellingInput by remember(product.id) {
        mutableStateOf(
            if (product.sellingPrice > product.vendorPrice) {
                product.sellingPrice.toString()
            } else {
                (product.vendorPrice + 800).toString()
            },
        )
    }

    val numericSelling = sellingInput.toIntOrNull() ?: product.vendorPrice
    val margin = max(0, numericSelling - product.vendorPrice)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$shopName · ${product.category.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = product.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.CurrencyRupee,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Vendor Price (100% to shop)",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "₹${product.vendorPrice}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            OutlinedTextField(
                value = sellingInput,
                onValueChange = { sellingInput = it.filter(Char::isDigit) },
                label = { Text("Aapka Selling Price (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("margin_selling_input_${product.id}"),
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(200, 500, 800, 1200)) { bump ->
                    FilterChip(
                        selected = margin == bump,
                        onClick = { sellingInput = (product.vendorPrice + bump).toString() },
                        label = { Text("+₹$bump") },
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldSoft,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Aapka Margin (Per Order)",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldSuccess,
                        )
                        Text(
                            text = "Customer sees ₹$numericSelling",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF047857),
                        )
                    }
                    Text(
                        text = "+₹$margin",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = EmeraldSuccess,
                    )
                }
            }

            Button(
                onClick = { onPublish(numericSelling) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("publish_margin_${product.id}"),
            ) {
                Text("Publish to Customer App →")
            }
        }
    }
}
