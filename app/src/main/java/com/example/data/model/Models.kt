package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

enum class UserRole(val displayName: String, val description: String) {
    CUSTOMER("Customer", "Browse food courts, compare prices, and split dining bills"),
    FOOD_VENDOR("Food Vendor", "Manage your counter queue, menu items, prices, and flash offers"),
    MALL_ADMIN("Mall Admin", "Oversee mall food court stalls, review vendor approvals, and publish announcements")
}

enum class AccountStatus {
    ACTIVE,
    PENDING_APPROVAL,
    REJECTED
}

@JsonClass(generateAdapter = true)
data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val mallId: String? = null,
    val vendorId: String? = null,
    val proposedStallName: String? = null,
    val proposedCuisine: String? = null,
    val status: AccountStatus = AccountStatus.ACTIVE
)

enum class DietaryType(val label: String, val shortCode: String) {
    ALL("All", "ALL"),
    VEG("Pure Veg", "VEG"),
    NON_VEG("Non-Veg", "NON_VEG"),
    VEGAN("Vegan", "VEGAN"),
    JAIN("Jain Friendly", "JAIN"),
    GLUTEN_FREE("Gluten-Free", "GF")
}

enum class CrowdLevel(val label: String, val waitDescription: String) {
    LOW("Quick", "< 5 mins wait"),
    MODERATE("Moderate", "5–15 mins wait"),
    PEAK("Peak Rush", "15–30 mins wait")
}

enum class SortMode(val label: String) {
    PRICE_LOW_TO_HIGH("Lowest Price"),
    PRICE_HIGH_TO_LOW("Highest Price"),
    RATING_HIGH_TO_LOW("Top Rated"),
    VALUE_PER_GRAM("Best Portion Value"),
    FASTEST_PREP("Quickest Prep")
}

@JsonClass(generateAdapter = true)
data class Mall(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "city") val city: String,
    @Json(name = "location") val location: String,
    @Json(name = "food_court_floor") val foodCourtFloor: String,
    @Json(name = "total_stalls") val totalStalls: Int,
    @Json(name = "operating_hours") val operatingHours: String,
    @Json(name = "image_url") val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class Vendor(
    @Json(name = "id") val id: String,
    @Json(name = "mall_id") val mallId: String,
    @Json(name = "name") val name: String,
    @Json(name = "stall_number") val stallNumber: String,
    @Json(name = "cuisine") val cuisine: String,
    @Json(name = "rating") val rating: Double,
    @Json(name = "review_count") val reviewCount: Int,
    @Json(name = "current_wait_minutes") val currentWaitMinutes: Int,
    @Json(name = "crowd_level") val crowdLevel: String, // LOW, MODERATE, PEAK
    @Json(name = "logo_url") val logoUrl: String? = null,
    @Json(name = "is_open") val isOpen: Boolean = true,
    @Json(name = "map_x") val mapX: Int = 0,
    @Json(name = "map_y") val mapY: Int = 0
) {
    val crowd: CrowdLevel
        get() = try {
            CrowdLevel.valueOf(crowdLevel.uppercase())
        } catch (_: Exception) {
            when {
                currentWaitMinutes <= 5 -> CrowdLevel.LOW
                currentWaitMinutes <= 15 -> CrowdLevel.MODERATE
                else -> CrowdLevel.PEAK
            }
        }
}

@JsonClass(generateAdapter = true)
data class MenuItem(
    @Json(name = "id") val id: String,
    @Json(name = "vendor_id") val vendorId: String,
    @Json(name = "vendor_name") val vendorName: String = "",
    @Json(name = "stall_number") val stallNumber: String = "",
    @Json(name = "mall_id") val mallId: String,
    @Json(name = "name") val name: String,
    @Json(name = "description") val description: String? = null,
    @Json(name = "price") val price: Double,
    @Json(name = "discount_price") val discountPrice: Double? = null,
    @Json(name = "dietary_type") val dietaryType: String, // VEG, NON_VEG, etc.
    @Json(name = "portion_weight_grams") val portionWeightGrams: Int = 250,
    @Json(name = "calories") val calories: Int = 400,
    @Json(name = "prep_time_minutes") val prepTimeMinutes: Int = 10,
    @Json(name = "rating") val rating: Double = 4.5,
    @Json(name = "category") val category: String = "Mains",
    @Json(name = "is_available") val isAvailable: Boolean = true
) {
    val dietary: DietaryType
        get() = try {
            DietaryType.valueOf(dietaryType.uppercase())
        } catch (_: Exception) {
            DietaryType.VEG
        }

    val effectivePrice: Double
        get() = discountPrice ?: price

    // Price per 100 grams to evaluate real quantity value
    val pricePer100g: Double
        get() = if (portionWeightGrams > 0) (effectivePrice / portionWeightGrams) * 100.0 else effectivePrice
}

@JsonClass(generateAdapter = true)
data class Offer(
    @Json(name = "id") val id: String,
    @Json(name = "vendor_id") val vendorId: String,
    @Json(name = "vendor_name") val vendorName: String = "",
    @Json(name = "title") val title: String,
    @Json(name = "promo_code") val promoCode: String? = null,
    @Json(name = "discount_percent") val discountPercent: Int = 15,
    @Json(name = "min_order_amount") val minOrderAmount: Double = 0.0,
    @Json(name = "valid_until") val validUntil: String? = null
)

data class GroupCartItem(
    val id: String,
    val menuItem: MenuItem,
    val quantity: Int = 1,
    val assignedDinerName: String = "Me"
) {
    val totalPrice: Double
        get() = menuItem.effectivePrice * quantity
}

data class DinerShare(
    val dinerName: String,
    val items: List<GroupCartItem>,
    val subtotal: Double,
    val taxAndFees: Double,
    val totalAmount: Double
)
