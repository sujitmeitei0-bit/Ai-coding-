package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ShopCategory

data class CategoryVisualStyle(
    val bgStart: Color,
    val bgEnd: Color,
    val border: Color,
    val awning: Color,
    val iconTint: Color,
    val icon: ImageVector,
)

fun categoryStyle(category: ShopCategory): CategoryVisualStyle = when (category) {
    ShopCategory.KIRANA -> CategoryVisualStyle(
        bgStart = Color(0xFFFFFBEB),
        bgEnd = Color(0xFFFFEDD5),
        border = Color(0xFFFED7AA),
        awning = Color(0xFFF97316),
        iconTint = Color(0xFFEA580C),
        icon = Icons.Rounded.ShoppingBasket,
    )
    ShopCategory.DAWAI -> CategoryVisualStyle(
        bgStart = Color(0xFFECFDF5),
        bgEnd = Color(0xFFCCFBF1),
        border = Color(0xFFA7F3D0),
        awning = Color(0xFF059669),
        iconTint = Color(0xFF047857),
        icon = Icons.Rounded.LocalPharmacy,
    )
    ShopCategory.ELECTRONICS -> CategoryVisualStyle(
        bgStart = Color(0xFFEFF6FF),
        bgEnd = Color(0xFFE0E7FF),
        border = Color(0xFFC7D2FE),
        awning = Color(0xFF4F46E5),
        iconTint = Color(0xFF4338CA),
        icon = Icons.Rounded.Devices,
    )
    ShopCategory.BAKERY -> CategoryVisualStyle(
        bgStart = Color(0xFFFDF2F8),
        bgEnd = Color(0xFFFFE4E6),
        border = Color(0xFFFBCFE8),
        awning = Color(0xFFE11D48),
        iconTint = Color(0xFFBE123C),
        icon = Icons.Rounded.BakeryDining,
    )
    ShopCategory.MITHAI -> CategoryVisualStyle(
        bgStart = Color(0xFFFEFCE8),
        bgEnd = Color(0xFFFEF3C7),
        border = Color(0xFFFDE68A),
        awning = Color(0xFFD97706),
        iconTint = Color(0xFFB45309),
        icon = Icons.Rounded.AutoAwesome,
    )
    ShopCategory.FASHION -> CategoryVisualStyle(
        bgStart = Color(0xFFF5F3FF),
        bgEnd = Color(0xFFEDE9FE),
        border = Color(0xFFDDD6FE),
        awning = Color(0xFF7C3AED),
        iconTint = Color(0xFF6D28D9),
        icon = Icons.Rounded.Checkroom,
    )
    ShopCategory.HARDWARE -> CategoryVisualStyle(
        bgStart = Color(0xFFF1F5F9),
        bgEnd = Color(0xFFE2E8F0),
        border = Color(0xFFCBD5E1),
        awning = Color(0xFF334155),
        iconTint = Color(0xFF1E293B),
        icon = Icons.Rounded.Build,
    )
    ShopCategory.STATIONERY -> CategoryVisualStyle(
        bgStart = Color(0xFFECFEFF),
        bgEnd = Color(0xFFE0F2FE),
        border = Color(0xFFA5F3FC),
        awning = Color(0xFF0891B2),
        iconTint = Color(0xFF0E7490),
        icon = Icons.Rounded.AutoStories,
    )
}

@Composable
fun ShopfrontMiniBadge(
    category: ShopCategory,
    size: Dp = 48.dp,
) {
    val style = categoryStyle(category)
    Column(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(style.bgStart, style.bgEnd)))
            .border(1.dp, style.border, RoundedCornerShape(14.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Striped Shop Awning
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
        ) {
            repeat(5) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (idx % 2 == 0) style.awning else Color.White.copy(alpha = 0.9f)),
                )
            }
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = category.displayName,
                tint = style.iconTint,
                modifier = Modifier.size(size * 0.45f),
            )
        }
    }
}

@Composable
fun ProductArtCardHeader(
    productName: String,
    category: ShopCategory,
) {
    val style = categoryStyle(category)
    val lower = productName.lowercase()
    val icon = when {
        "doodh" in lower || "milk" in lower -> Icons.Rounded.LocalDrink
        "tea" in lower || "chai" in lower -> Icons.Rounded.LocalCafe
        "cough" in lower || "syrup" in lower || "ors" in lower -> Icons.Rounded.Medication
        else -> style.icon
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(style.bgStart, style.bgEnd)))
            .border(1.dp, style.border, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 12.dp, y = 12.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.45f)),
        )
        Icon(
            imageVector = icon,
            contentDescription = productName,
            tint = style.iconTint,
            modifier = Modifier.size(34.dp),
        )
    }
}
