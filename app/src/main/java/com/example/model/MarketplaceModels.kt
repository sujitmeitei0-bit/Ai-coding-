package com.example.model

import androidx.compose.ui.graphics.Color

enum class AppRole {
    CUSTOMER,
    VENDOR,
    OPERATOR,
}

enum class TimeSlot(val label: String) {
    MORNING("7:00 AM"),
    AFTERNOON("2:00 PM"),
    LATE_NIGHT("11:00 PM"),
}

enum class ShopCategory(val displayName: String) {
    KIRANA("Kirana"),
    DAWAI("Dawai"),
    ELECTRONICS("Electronics"),
    BAKERY("Bakery"),
    MITHAI("Mithai"),
    FASHION("Fashion"),
    HARDWARE("Hardware"),
    STATIONERY("Stationery"),
}

data class Shop(
    val id: String,
    val name: String,
    val category: ShopCategory,
    val distanceMeters: Int,
    val isOpen: Boolean,
    val is24x7: Boolean,
    val rating: Double,
    val etaMinutes: Int,
    val tagline: String,
    val monthlyListingFee: Int,
    val totalOrdersToday: Int,
    val todayPayout: Int,
)

enum class ProductStatus {
    LIVE,
    PENDING_APPROVAL,
}

data class Product(
    val id: String,
    val shopId: String,
    val name: String,
    val subtitle: String,
    val category: ShopCategory,
    val vendorPrice: Int,
    val sellingPrice: Int,
    val unit: String,
    val stock: Int,
    val isGroceryZeroCommission: Boolean,
    val isFeaturedMorning: Boolean = false,
    val isLateNightEssential: Boolean = false,
    val status: ProductStatus = ProductStatus.LIVE,
)

data class CartItem(
    val product: Product,
    val quantity: Int,
)

enum class OrderStage(val label: String) {
    PLACED("Order sent to shop"),
    ACCEPTED("Shop accepted & packing"),
    PACKED("Packed & ready for rider"),
    OUT_FOR_DELIVERY("Rider on the way (10 min)"),
    DELIVERED("Delivered at doorstep"),
}

data class Order(
    val id: String,
    val customerAddress: String,
    val items: List<CartItem>,
    val shopId: String,
    val shopName: String,
    val itemTotal: Int,
    val vendorPayout: Int,
    val operatorMargin: Int,
    val deliveryCharge: Int,
    val lateNightFee: Int,
    val totalPaid: Int,
    val paymentMethod: String,
    val stage: OrderStage,
    val createdAtLabel: String,
    val riderName: String,
    val rating: Int? = null,
    val feedbackTags: List<String> = emptyList(),
)

enum class RequestStatus {
    PENDING,
    APPROVED,
    REJECTED,
}

data class VendorRequest(
    val id: String,
    val shopName: String,
    val category: ShopCategory,
    val tags: String,
    val area: String,
    val monthlyFee: Int,
    val status: RequestStatus = RequestStatus.PENDING,
)

data class BannerAd(
    val id: String,
    val advertiser: String,
    val headline: String,
    val subheadline: String,
    val ctaText: String,
    val placement: String,
    val monthlyFee: Int,
    val activeDaysCount: Int,
    val isLive: Boolean,
    val startColor: Color,
    val endColor: Color,
)

data class BrandThemePreset(
    val id: String,
    val label: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val headerStart: Color,
    val headerEnd: Color,
)

data class BrandConfig(
    val appName: String,
    val cityName: String,
    val themeId: String,
)

data class RevenueSummary(
    val deliveryTotal: Int,
    val marginTotal: Int,
    val bannerMonthlyTotal: Int,
    val listingMonthlyTotal: Int,
    val lateNightTotal: Int,
    val totalDailyOrdersCount: Int,
    val todayOperatorRevenue: Int,
    val monthlyProjectedRevenue: Int,
)
