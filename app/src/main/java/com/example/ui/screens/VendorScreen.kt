package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OrderStage
import com.example.model.ProductStatus
import com.example.model.ShopCategory
import com.example.ui.components.ShopfrontMiniBadge
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SaffronAccent
import com.example.viewmodel.MarketplaceUiState
import com.example.viewmodel.MarketplaceViewModel

@Composable
fun VendorScreen(
    uiState: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier,
) {
    val currentShop = uiState.shops.find { it.id == uiState.selectedVendorShopId }
        ?: uiState.shops.first()
    val shopOrders = remember(uiState.orders, currentShop.id) {
        uiState.orders.filter { it.shopId == currentShop.id }
    }
    val shopProducts = remember(uiState.products, currentShop.id) {
        uiState.products.filter { it.shopId == currentShop.id }
    }

    var productName by remember { mutableStateOf("") }
    var vendorPriceText by remember { mutableStateOf("") }
    var unitText by remember { mutableStateOf("1 unit") }
    var stockText by remember { mutableStateOf("5") }
    var isZeroCommission by remember(currentShop.id) {
        mutableStateOf(
            currentShop.category == ShopCategory.KIRANA || currentShop.category == ShopCategory.DAWAI,
        )
    }
    var confirmationMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Partner Header Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF0F172A),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = EmeraldSuccess.copy(alpha = 0.2f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Store,
                                contentDescription = null,
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "DUKAAN PARTNER · MAAL UNKA, DUKAAN UNKI",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF6EE7B7),
                            )
                        }
                    }
                    Text(
                        text = "Manage Your Local Shop Online",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Text(
                        text = "Toggle online orders, pack 10-min deliveries, and list new items with 100% of your vendor price guaranteed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                    )
                }
            }
        }

        // Switch Partner Shop Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.shops, key = { it.id }) { shop ->
                    FilterChip(
                        selected = shop.id == currentShop.id,
                        onClick = { viewModel.setSelectedVendorShopId(shop.id) },
                        label = { Text(shop.name) },
                        modifier = Modifier.testTag("vendor_shop_chip_${shop.id}"),
                    )
                }
            }
        }

        // Shop Online Status & Metrics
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
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            ShopfrontMiniBadge(category = currentShop.category, size = 48.dp)
                            Column {
                                Text(
                                    text = currentShop.name,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "${currentShop.category.displayName} · ${currentShop.distanceMeters}m",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Switch(
                                checked = currentShop.isOpen,
                                onCheckedChange = { viewModel.toggleShopOpen(currentShop.id) },
                                modifier = Modifier.testTag("vendor_online_switch"),
                            )
                            Text(
                                text = if (currentShop.isOpen) "Online" else "Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (currentShop.isOpen) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VendorStatTile(
                            label = "Orders Today",
                            value = "${currentShop.totalOrdersToday}",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        VendorStatTile(
                            label = "100% Payout",
                            value = "₹${currentShop.todayPayout}",
                            containerColor = EmeraldSoft,
                            valueColor = EmeraldSuccess,
                            modifier = Modifier.weight(1f),
                        )
                        VendorStatTile(
                            label = "Live Items",
                            value = "${shopProducts.count { it.status == ProductStatus.LIVE }}",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            valueColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Live Shop Orders
        item {
            Text(
                text = "Live Shop Orders (${shopOrders.size})",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (shopOrders.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "No active orders for ${currentShop.name}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Place an order from ${currentShop.name} in Customer tab to manage it here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        } else {
            items(shopOrders, key = { it.id }) { order ->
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = order.id,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                ) {
                                    Text(
                                        text = order.stage.name.replace('_', ' '),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = order.items.joinToString { "${it.quantity}× ${it.product.name}" },
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                            Text(
                                text = "Payout: ₹${order.vendorPayout} · Rider: ${order.riderName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSuccess,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (order.stage != OrderStage.DELIVERED) {
                            Button(
                                onClick = { viewModel.advanceOrderStage(order.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("vendor_advance_${order.id}"),
                            ) {
                                Text(
                                    text = when (order.stage) {
                                        OrderStage.PLACED -> "Accept"
                                        OrderStage.ACCEPTED -> "Packed"
                                        OrderStage.PACKED -> "Hand Rider"
                                        OrderStage.OUT_FOR_DELIVERY -> "Delivered"
                                        OrderStage.DELIVERED -> "Done"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Settled",
                                tint = EmeraldSuccess,
                            )
                        }
                    }
                }
            }
        }

        // Submit New Product Form ("Naya Product List Karein")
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
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Naya Product List Karein",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Submit new items with your vendor price — zero godown required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (confirmationMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldSoft,
                        ) {
                            Text(
                                text = confirmationMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSuccess,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = productName,
                        onValueChange = { productName = it },
                        label = { Text("Product Name") },
                        placeholder = { Text("e.g., Smart Air Fryer 4.5L") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vendor_product_name_input"),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = vendorPriceText,
                            onValueChange = { vendorPriceText = it.filter(Char::isDigit) },
                            label = { Text("Vendor Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vendor_product_price_input"),
                        )
                        OutlinedTextField(
                            value = unitText,
                            onValueChange = { unitText = it },
                            label = { Text("Unit") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Checkbox(
                            checked = isZeroCommission,
                            onCheckedChange = { isZeroCommission = it },
                        )
                        Text(
                            text = "Daily Grocery 0% Commission (Instant live at bazaar rate)",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    Button(
                        onClick = {
                            val parsedPrice = vendorPriceText.toIntOrNull() ?: 0
                            if (productName.isNotBlank() && parsedPrice > 0) {
                                viewModel.submitVendorProduct(
                                    shopId = currentShop.id,
                                    name = productName.trim(),
                                    subtitle = "Supplied by ${currentShop.name}",
                                    category = currentShop.category,
                                    vendorPrice = parsedPrice,
                                    unit = unitText.ifBlank { "1 unit" },
                                    stock = stockText.toIntOrNull() ?: 5,
                                    isZeroCommission = isZeroCommission,
                                )
                                confirmationMessage = if (isZeroCommission) {
                                    "\"${productName.trim()}\" is now LIVE at ₹$parsedPrice!"
                                } else {
                                    "\"${productName.trim()}\" sent to Operator Hub for margin approval!"
                                }
                                productName = ""
                                vendorPriceText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("vendor_submit_product_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isZeroCommission) "Publish Directly" else "Submit for Margin Approval",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VendorStatTile(
    label: String,
    value: String,
    containerColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = valueColor,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}
