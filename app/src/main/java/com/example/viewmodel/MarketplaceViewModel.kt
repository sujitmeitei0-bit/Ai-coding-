package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.MarketplaceSeedData
import com.example.model.AppRole
import com.example.model.BannerAd
import com.example.model.BrandConfig
import com.example.model.BrandThemePreset
import com.example.model.CartItem
import com.example.model.Order
import com.example.model.OrderStage
import com.example.model.Product
import com.example.model.ProductStatus
import com.example.model.RequestStatus
import com.example.model.RevenueSummary
import com.example.model.Shop
import com.example.model.ShopCategory
import com.example.model.TimeSlot
import com.example.model.VendorRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max
import kotlin.math.roundToInt

data class MarketplaceUiState(
    val role: AppRole = AppRole.CUSTOMER,
    val timeSlot: TimeSlot = TimeSlot.MORNING,
    val brandConfig: BrandConfig = MarketplaceSeedData.initialBrandConfig,
    val shops: List<Shop> = MarketplaceSeedData.initialShops,
    val products: List<Product> = MarketplaceSeedData.initialProducts,
    val orders: List<Order> = MarketplaceSeedData.initialOrders,
    val cart: List<CartItem> = listOf(
        CartItem(MarketplaceSeedData.initialProducts[0], 1),
        CartItem(MarketplaceSeedData.initialProducts[1], 1),
        CartItem(MarketplaceSeedData.initialProducts[2], 1),
    ),
    val vendorRequests: List<VendorRequest> = MarketplaceSeedData.initialVendorRequests,
    val bannerAds: List<BannerAd> = MarketplaceSeedData.initialBannerAds,
    val selectedVendorShopId: String = MarketplaceSeedData.initialShops.first().id,
) {
    val activeTheme: BrandThemePreset
        get() = MarketplaceSeedData.brandThemes.find { it.id == brandConfig.themeId }
            ?: MarketplaceSeedData.brandThemes.first()

    val isLateNight: Boolean
        get() = timeSlot == TimeSlot.LATE_NIGHT

    val cartItemCount: Int
        get() = cart.sumOf { it.quantity }

    val cartItemTotal: Int
        get() = cart.sumOf { it.product.sellingPrice * it.quantity }

    val cartDeliveryFee: Int
        get() = if (cart.isNotEmpty()) DELIVERY_CHARGE_RUPEES else 0

    val cartLateNightFee: Int
        get() = if (cart.isNotEmpty() && isLateNight) LATE_NIGHT_FEE_RUPEES else 0

    val cartGrandTotal: Int
        get() = cartItemTotal + cartDeliveryFee + cartLateNightFee

    val pendingOperatorActions: Int
        get() = products.count { it.status == ProductStatus.PENDING_APPROVAL } +
            vendorRequests.count { it.status == RequestStatus.PENDING }

    val revenueSummary: RevenueSummary
        get() {
            val totalDailyOrders = BASELINE_COMPLETED_ORDERS + orders.size
            val deliveryTotal = totalDailyOrders * DELIVERY_CHARGE_RUPEES
            val marginTotal = orders.sumOf { it.operatorMargin }
            val lateNightTotal = orders.sumOf { it.lateNightFee }
            val bannerMonthlyTotal = bannerAds.filter { it.isLive }.sumOf { it.monthlyFee }
            val listingMonthlyTotal = shops.sumOf { it.monthlyListingFee }

            val todayRevenue = deliveryTotal +
                marginTotal +
                lateNightTotal +
                ((bannerMonthlyTotal + listingMonthlyTotal) / 30.0).roundToInt()

            val monthlyProjected = deliveryTotal * 30 +
                marginTotal * 30 +
                lateNightTotal * 30 +
                bannerMonthlyTotal +
                listingMonthlyTotal

            return RevenueSummary(
                deliveryTotal = deliveryTotal,
                marginTotal = marginTotal,
                bannerMonthlyTotal = bannerMonthlyTotal,
                listingMonthlyTotal = listingMonthlyTotal,
                lateNightTotal = lateNightTotal,
                totalDailyOrdersCount = totalDailyOrders,
                todayOperatorRevenue = todayRevenue,
                monthlyProjectedRevenue = monthlyProjected,
            )
        }

    companion object {
        const val DELIVERY_CHARGE_RUPEES = 20
        const val LATE_NIGHT_FEE_RUPEES = 30
        const val BASELINE_COMPLETED_ORDERS = 48
    }
}

class MarketplaceViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MarketplaceUiState())
    val uiState: StateFlow<MarketplaceUiState> = _uiState.asStateFlow()

    fun setRole(role: AppRole) {
        _uiState.update { it.copy(role = role) }
    }

    fun setTimeSlot(slot: TimeSlot) {
        _uiState.update { it.copy(timeSlot = slot) }
    }

    fun updateBrandName(appName: String) {
        _uiState.update {
            it.copy(brandConfig = it.brandConfig.copy(appName = appName))
        }
    }

    fun updateCityName(cityName: String) {
        _uiState.update {
            it.copy(brandConfig = it.brandConfig.copy(cityName = cityName))
        }
    }

    fun updateThemeId(themeId: String) {
        _uiState.update {
            it.copy(brandConfig = it.brandConfig.copy(themeId = themeId))
        }
    }

    fun setSelectedVendorShopId(shopId: String) {
        _uiState.update { it.copy(selectedVendorShopId = shopId) }
    }

    fun addToCart(product: Product) {
        _uiState.update { state ->
            val existing = state.cart.find { it.product.id == product.id }
            val nextCart = if (existing != null) {
                state.cart.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                state.cart + CartItem(product, 1)
            }
            state.copy(cart = nextCart)
        }
    }

    fun decrementCart(productId: String) {
        _uiState.update { state ->
            val nextCart = state.cart
                .map {
                    if (it.product.id == productId) it.copy(quantity = it.quantity - 1) else it
                }
                .filter { it.quantity > 0 }
            state.copy(cart = nextCart)
        }
    }

    fun placeOrder(address: String, paymentMethod: String): Order? {
        val current = _uiState.value
        if (current.cart.isEmpty()) return null

        val itemTotal = current.cartItemTotal
        val vendorPayout = current.cart.sumOf { it.product.vendorPrice * it.quantity }
        val operatorMargin = max(0, itemTotal - vendorPayout)
        val deliveryCharge = MarketplaceUiState.DELIVERY_CHARGE_RUPEES
        val lateNightFee = if (current.isLateNight) MarketplaceUiState.LATE_NIGHT_FEE_RUPEES else 0
        val totalPaid = itemTotal + deliveryCharge + lateNightFee

        val primaryShopId = current.cart.first().product.shopId
        val primaryShopName = current.shops.find { it.id == primaryShopId }?.name ?: "Partner Shop"
        val riders = listOf("Raju", "Amit", "Vikram", "Deepak")
        val riderName = riders[current.orders.size % riders.size]
        val timeLabel = when (current.timeSlot) {
            TimeSlot.MORNING -> "7:14 AM"
            TimeSlot.AFTERNOON -> "2:08 PM"
            TimeSlot.LATE_NIGHT -> "11:05 PM"
        }

        val newOrder = Order(
            id = "ORD-${4824 + current.orders.size}",
            customerAddress = address.ifBlank { "Ghar · Sector 14, H.No 218" },
            items = current.cart,
            shopId = primaryShopId,
            shopName = primaryShopName,
            itemTotal = itemTotal,
            vendorPayout = vendorPayout,
            operatorMargin = operatorMargin,
            deliveryCharge = deliveryCharge,
            lateNightFee = lateNightFee,
            totalPaid = totalPaid,
            paymentMethod = paymentMethod,
            stage = OrderStage.PLACED,
            createdAtLabel = timeLabel,
            riderName = riderName,
        )

        _uiState.update { state ->
            val updatedShops = state.shops.map { shop ->
                val shopItems = state.cart.filter { it.product.shopId == shop.id }
                if (shopItems.isEmpty()) {
                    shop
                } else {
                    val payout = shopItems.sumOf { it.product.vendorPrice * it.quantity }
                    shop.copy(
                        totalOrdersToday = shop.totalOrdersToday + 1,
                        todayPayout = shop.todayPayout + payout,
                    )
                }
            }
            state.copy(
                orders = listOf(newOrder) + state.orders,
                shops = updatedShops,
                cart = emptyList(),
            )
        }
        return newOrder
    }

    fun advanceOrderStage(orderId: String) {
        val sequence = OrderStage.entries
        _uiState.update { state ->
            val nextOrders = state.orders.map { ord ->
                if (ord.id != orderId) {
                    ord
                } else {
                    val idx = sequence.indexOf(ord.stage)
                    if (idx < 0 || idx >= sequence.lastIndex) ord
                    else ord.copy(stage = sequence[idx + 1])
                }
            }
            state.copy(orders = nextOrders)
        }
    }

    fun rateOrder(orderId: String, rating: Int, tags: List<String>) {
        _uiState.update { state ->
            val nextOrders = state.orders.map { ord ->
                if (ord.id == orderId) ord.copy(rating = rating, feedbackTags = tags) else ord
            }
            state.copy(orders = nextOrders)
        }
    }

    fun toggleShopOpen(shopId: String) {
        _uiState.update { state ->
            state.copy(
                shops = state.shops.map { s ->
                    if (s.id == shopId) s.copy(isOpen = !s.isOpen) else s
                },
            )
        }
    }

    fun submitVendorProduct(
        shopId: String,
        name: String,
        subtitle: String,
        category: ShopCategory,
        vendorPrice: Int,
        unit: String,
        stock: Int,
        isZeroCommission: Boolean,
    ) {
        val newProduct = Product(
            id = "prod-${System.currentTimeMillis()}",
            shopId = shopId,
            name = name,
            subtitle = subtitle,
            category = category,
            vendorPrice = vendorPrice,
            sellingPrice = if (isZeroCommission) vendorPrice else (vendorPrice * 1.05).roundToInt(),
            unit = unit,
            stock = stock,
            isGroceryZeroCommission = isZeroCommission,
            status = if (isZeroCommission) ProductStatus.LIVE else ProductStatus.PENDING_APPROVAL,
        )
        _uiState.update { state ->
            state.copy(products = listOf(newProduct) + state.products)
        }
    }

    fun approveProductMargin(productId: String, sellingPrice: Int) {
        _uiState.update { state ->
            state.copy(
                products = state.products.map { p ->
                    if (p.id == productId) {
                        p.copy(
                            sellingPrice = max(p.vendorPrice, sellingPrice),
                            status = ProductStatus.LIVE,
                        )
                    } else {
                        p
                    }
                },
            )
        }
    }

    fun approveVendorRequest(requestId: String) {
        _uiState.update { state ->
            val target = state.vendorRequests.find { it.id == requestId }
            if (target == null || target.status == RequestStatus.APPROVED) return@update state

            val newShopId = "shop-${target.id}"
            val newShop = Shop(
                id = newShopId,
                name = target.shopName,
                category = target.category,
                distanceMeters = 420,
                isOpen = true,
                is24x7 = false,
                rating = 4.8,
                etaMinutes = 12,
                tagline = target.tags,
                monthlyListingFee = target.monthlyFee,
                totalOrdersToday = 0,
                todayPayout = 0,
            )

            val starterProduct = Product(
                id = "prod-starter-${target.id}",
                shopId = newShopId,
                name = when (target.category) {
                    ShopCategory.HARDWARE -> "Brass Padlock + Screwdriver Kit"
                    ShopCategory.FASHION -> "Festive Banarasi Silk Saree"
                    else -> "Classmate Notebook Pack (6 pcs)"
                },
                subtitle = "Freshly onboarded from ${target.shopName}",
                category = target.category,
                vendorPrice = if (target.category == ShopCategory.FASHION) 1400 else 280,
                sellingPrice = if (target.category == ShopCategory.FASHION) 1550 else 310,
                unit = "1 pack",
                stock = 15,
                isGroceryZeroCommission = false,
                status = ProductStatus.LIVE,
            )

            state.copy(
                vendorRequests = state.vendorRequests.map { r ->
                    if (r.id == requestId) r.copy(status = RequestStatus.APPROVED) else r
                },
                shops = state.shops + newShop,
                products = listOf(starterProduct) + state.products,
            )
        }
    }

    fun rejectVendorRequest(requestId: String) {
        _uiState.update { state ->
            state.copy(
                vendorRequests = state.vendorRequests.map { r ->
                    if (r.id == requestId) r.copy(status = RequestStatus.REJECTED) else r
                },
            )
        }
    }

    fun toggleBannerAdLive(adId: String) {
        _uiState.update { state ->
            state.copy(
                bannerAds = state.bannerAds.map { ad ->
                    if (ad.id == adId) ad.copy(isLive = !ad.isLive) else ad
                },
            )
        }
    }
}
