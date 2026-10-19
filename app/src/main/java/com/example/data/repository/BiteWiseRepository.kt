package com.example.data.repository

import com.example.data.model.AccountStatus
import com.example.data.model.CrowdLevel
import com.example.data.model.DietaryType
import com.example.data.model.GroupCartItem
import com.example.data.model.Mall
import com.example.data.model.MenuItem
import com.example.data.model.Offer
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.Vendor
import com.example.data.remote.SupabaseClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class BiteWiseRepository {

    // Initial Local Seed Data for Grand Galleria & Pacific Bay
    private val initialMalls = listOf(
        Mall(
            id = "mall-1",
            name = "Grand Galleria Food Court",
            city = "Metro Central",
            location = "Level 4, Sky Atrium, Downtown",
            foodCourtFloor = "Level 4 (Zone A & B)",
            totalStalls = 18,
            operatingHours = "10:30 AM – 11:00 PM"
        ),
        Mall(
            id = "mall-2",
            name = "Pacific Bay Atrium",
            city = "Marina Promenade",
            location = "3rd Floor, Ocean Wing",
            foodCourtFloor = "Level 3",
            totalStalls = 14,
            operatingHours = "11:00 AM – 10:30 PM"
        ),
        Mall(
            id = "mall-3",
            name = "Phoenix Apex Oasis",
            city = "Silicon Sector",
            location = "5th Floor, Apex Dome",
            foodCourtFloor = "Level 5",
            totalStalls = 22,
            operatingHours = "10:00 AM – Midnight"
        )
    )

    private val initialVendors = mutableListOf(
        Vendor(
            id = "v-1",
            mallId = "mall-1",
            name = "Biryani & Spice Co.",
            stallNumber = "FC-101",
            cuisine = "Awadhi & Hyderabadi",
            rating = 4.7,
            reviewCount = 1240,
            currentWaitMinutes = 8,
            crowdLevel = "MODERATE",
            isOpen = true,
            mapX = 1,
            mapY = 1
        ),
        Vendor(
            id = "v-2",
            mallId = "mall-1",
            name = "Burger Haven & Shakes",
            stallNumber = "FC-102",
            cuisine = "American Gourmet",
            rating = 4.5,
            reviewCount = 890,
            currentWaitMinutes = 4,
            crowdLevel = "LOW",
            isOpen = true,
            mapX = 2,
            mapY = 1
        ),
        Vendor(
            id = "v-3",
            mallId = "mall-1",
            name = "Dosa Express & Udupi",
            stallNumber = "FC-103",
            cuisine = "South Indian Pure Veg",
            rating = 4.8,
            reviewCount = 2150,
            currentWaitMinutes = 6,
            crowdLevel = "LOW",
            isOpen = true,
            mapX = 3,
            mapY = 1
        ),
        Vendor(
            id = "v-4",
            mallId = "mall-1",
            name = "Wok & Roll Dimsum",
            stallNumber = "FC-104",
            cuisine = "Pan-Asian & Noodles",
            rating = 4.3,
            reviewCount = 670,
            currentWaitMinutes = 20,
            crowdLevel = "PEAK",
            isOpen = true,
            mapX = 1,
            mapY = 2
        ),
        Vendor(
            id = "v-5",
            mallId = "mall-1",
            name = "Tandoor Nation",
            stallNumber = "FC-105",
            cuisine = "North Indian Kebabs",
            rating = 4.6,
            reviewCount = 1420,
            currentWaitMinutes = 12,
            crowdLevel = "MODERATE",
            isOpen = true,
            mapX = 2,
            mapY = 2
        ),
        Vendor(
            id = "v-6",
            mallId = "mall-1",
            name = "Pizza Roma Trattoria",
            stallNumber = "FC-106",
            cuisine = "Wood-Fired Italian",
            rating = 4.4,
            reviewCount = 940,
            currentWaitMinutes = 14,
            crowdLevel = "MODERATE",
            isOpen = true,
            mapX = 3,
            mapY = 2
        ),
        Vendor(
            id = "v-7",
            mallId = "mall-1",
            name = "Green Bowl Healthy Bar",
            stallNumber = "FC-107",
            cuisine = "Vegan Bowls & Juices",
            rating = 4.7,
            reviewCount = 520,
            currentWaitMinutes = 3,
            crowdLevel = "LOW",
            isOpen = true,
            mapX = 1,
            mapY = 3
        ),
        Vendor(
            id = "v-8",
            mallId = "mall-1",
            name = "Chai Junction & Bites",
            stallNumber = "FC-108",
            cuisine = "Cafe & Street Snacks",
            rating = 4.6,
            reviewCount = 1880,
            currentWaitMinutes = 2,
            crowdLevel = "LOW",
            isOpen = true,
            mapX = 3,
            mapY = 3
        )
    )

    private val initialMenuItems = mutableListOf(
        MenuItem(
            id = "m-1",
            vendorId = "v-1",
            vendorName = "Biryani & Spice Co.",
            stallNumber = "FC-101",
            mallId = "mall-1",
            name = "Hyderabadi Dum Chicken Biryani",
            description = "Slow cooked aromatic basmati rice with marinated chicken, served with mirchi ka salan and burani raita",
            price = 280.0,
            discountPrice = 249.0,
            dietaryType = "NON_VEG",
            portionWeightGrams = 480,
            calories = 620,
            prepTimeMinutes = 8,
            rating = 4.8,
            category = "Biryani"
        ),
        MenuItem(
            id = "m-2",
            vendorId = "v-5",
            vendorName = "Tandoor Nation",
            stallNumber = "FC-105",
            mallId = "mall-1",
            name = "Lucknowi Murgh Biryani",
            description = "Fragrant long-grain basmati with tender spiced chicken pieces and saffron essence",
            price = 310.0,
            discountPrice = 289.0,
            dietaryType = "NON_VEG",
            portionWeightGrams = 450,
            calories = 590,
            prepTimeMinutes = 12,
            rating = 4.6,
            category = "Biryani"
        ),
        MenuItem(
            id = "m-3",
            vendorId = "v-1",
            vendorName = "Biryani & Spice Co.",
            stallNumber = "FC-101",
            mallId = "mall-1",
            name = "Royal Paneer Tikka Biryani",
            description = "Charcoal grilled paneer cubes layered with saffron spiced basmati rice (Jain option available)",
            price = 240.0,
            discountPrice = 219.0,
            dietaryType = "VEG",
            portionWeightGrams = 460,
            calories = 540,
            prepTimeMinutes = 7,
            rating = 4.7,
            category = "Biryani"
        ),
        MenuItem(
            id = "m-4",
            vendorId = "v-2",
            vendorName = "Burger Haven & Shakes",
            stallNumber = "FC-102",
            mallId = "mall-1",
            name = "Smoky BBQ Crispy Chicken Burger",
            description = "Crispy buttermilk chicken breast, cheddar melt, jalapeño slaw, smoky barbecue sauce",
            price = 220.0,
            discountPrice = 189.0,
            dietaryType = "NON_VEG",
            portionWeightGrams = 320,
            calories = 580,
            prepTimeMinutes = 5,
            rating = 4.7,
            category = "Burgers"
        ),
        MenuItem(
            id = "m-5",
            vendorId = "v-2",
            vendorName = "Burger Haven & Shakes",
            stallNumber = "FC-102",
            mallId = "mall-1",
            name = "Classic Veggie Supreme Burger",
            description = "Crispy spiced potato and herb patty with tomato relish and cheese slice",
            price = 150.0,
            discountPrice = 129.0,
            dietaryType = "VEG",
            portionWeightGrams = 280,
            calories = 420,
            prepTimeMinutes = 4,
            rating = 4.4,
            category = "Burgers"
        ),
        MenuItem(
            id = "m-6",
            vendorId = "v-3",
            vendorName = "Dosa Express & Udupi",
            stallNumber = "FC-103",
            mallId = "mall-1",
            name = "Mysore Masala Ghee Dosa",
            description = "Golden crisp rice crepe lined with fiery red chutney and spiced potato mash",
            price = 160.0,
            discountPrice = 145.0,
            dietaryType = "VEG",
            portionWeightGrams = 350,
            calories = 380,
            prepTimeMinutes = 6,
            rating = 4.9,
            category = "South Indian"
        ),
        MenuItem(
            id = "m-7",
            vendorId = "v-3",
            vendorName = "Dosa Express & Udupi",
            stallNumber = "FC-103",
            mallId = "mall-1",
            name = "Steamed Ghee Podi Idli (4 Pcs)",
            description = "Fluffy button idlis tossed in gun powder podi and desi ghee with coconut dip",
            price = 120.0,
            discountPrice = 110.0,
            dietaryType = "JAIN",
            portionWeightGrams = 300,
            calories = 290,
            prepTimeMinutes = 3,
            rating = 4.8,
            category = "South Indian"
        ),
        MenuItem(
            id = "m-8",
            vendorId = "v-4",
            vendorName = "Wok & Roll Dimsum",
            stallNumber = "FC-104",
            mallId = "mall-1",
            name = "Hakka Chilli Garlic Noodles",
            description = "Wok tossed handmade noodles with shredded greens, bell peppers, and scallions",
            price = 190.0,
            discountPrice = 169.0,
            dietaryType = "VEGAN",
            portionWeightGrams = 400,
            calories = 450,
            prepTimeMinutes = 15,
            rating = 4.5,
            category = "Pan Asian"
        ),
        MenuItem(
            id = "m-9",
            vendorId = "v-4",
            vendorName = "Wok & Roll Dimsum",
            stallNumber = "FC-104",
            mallId = "mall-1",
            name = "Steamed Chicken Dimsum Basket (6 Pcs)",
            description = "Thin translucent crystal dumplings stuffed with minced lemongrass chicken and sesame dip",
            price = 240.0,
            discountPrice = 210.0,
            dietaryType = "NON_VEG",
            portionWeightGrams = 240,
            calories = 310,
            prepTimeMinutes = 18,
            rating = 4.6,
            category = "Pan Asian"
        ),
        MenuItem(
            id = "m-10",
            vendorId = "v-6",
            vendorName = "Pizza Roma Trattoria",
            stallNumber = "FC-106",
            mallId = "mall-1",
            name = "Margherita Classica (10-Inch)",
            description = "San Marzano tomato base, bocconcini mozzarella, fresh basil, extra virgin olive oil",
            price = 320.0,
            discountPrice = 279.0,
            dietaryType = "VEG",
            portionWeightGrams = 420,
            calories = 680,
            prepTimeMinutes = 14,
            rating = 4.6,
            category = "Pizzas"
        ),
        MenuItem(
            id = "m-11",
            vendorId = "v-6",
            vendorName = "Pizza Roma Trattoria",
            stallNumber = "FC-106",
            mallId = "mall-1",
            name = "Gluten-Free Quattro Formaggi",
            description = "Cauliflower-almond crust baked with gorgonzola, parmesan, provolone, and mozzarella",
            price = 380.0,
            discountPrice = 349.0,
            dietaryType = "GLUTEN_FREE",
            portionWeightGrams = 380,
            calories = 590,
            prepTimeMinutes = 16,
            rating = 4.5,
            category = "Pizzas"
        ),
        MenuItem(
            id = "m-12",
            vendorId = "v-7",
            vendorName = "Green Bowl Healthy Bar",
            stallNumber = "FC-107",
            mallId = "mall-1",
            name = "Mediterranean Quinoa & Falafel Bowl",
            description = "Organic tri-color quinoa, crispy baked herb falafel, beet hummus, tahini drizzle",
            price = 260.0,
            discountPrice = 229.0,
            dietaryType = "VEGAN",
            portionWeightGrams = 440,
            calories = 390,
            prepTimeMinutes = 4,
            rating = 4.8,
            category = "Healthy"
        ),
        MenuItem(
            id = "m-13",
            vendorId = "v-8",
            vendorName = "Chai Junction & Bites",
            stallNumber = "FC-108",
            mallId = "mall-1",
            name = "Masala Chai Kulhad & Bun Maska",
            description = "Handmade clay pot ginger cardamom tea served with buttered toasted bun",
            price = 90.0,
            discountPrice = 79.0,
            dietaryType = "VEG",
            portionWeightGrams = 220,
            calories = 240,
            prepTimeMinutes = 2,
            rating = 4.9,
            category = "Beverages"
        )
    )

    private val initialOffers = mutableListOf(
        Offer(
            id = "o-1",
            vendorId = "v-1",
            vendorName = "Biryani & Spice Co.",
            title = "Flat 15% OFF on Combo Biryanis",
            promoCode = "BIRYANI15",
            discountPercent = 15,
            minOrderAmount = 250.0,
            validUntil = "Today, 10 PM"
        ),
        Offer(
            id = "o-2",
            vendorId = "v-2",
            vendorName = "Burger Haven & Shakes",
            title = "Free Fries with any Double Burger",
            promoCode = "HAVENFRIES",
            discountPercent = 20,
            minOrderAmount = 200.0,
            validUntil = "All Week"
        ),
        Offer(
            id = "o-3",
            vendorId = "v-6",
            vendorName = "Pizza Roma Trattoria",
            title = "Student Special: 20% OFF Pizzas",
            promoCode = "PIZZAWIZ",
            discountPercent = 20,
            minOrderAmount = 300.0,
            validUntil = "Mon - Fri"
        )
    )

    // User authentication database
    private data class UserRecord(
        val user: User,
        val passwordPlain: String
    )

    private val initialUsers = mutableListOf(
        UserRecord(
            user = User(
                id = "u-admin-1",
                name = "Mall Operations Admin",
                email = "admin@grandgalleria.com",
                role = UserRole.MALL_ADMIN,
                mallId = "mall-1",
                status = AccountStatus.ACTIVE
            ),
            passwordPlain = "admin123"
        ),
        UserRecord(
            user = User(
                id = "u-vendor-1",
                name = "Chef Tariq (Biryani & Spice)",
                email = "vendor@biryanispice.com",
                role = UserRole.FOOD_VENDOR,
                mallId = "mall-1",
                vendorId = "v-1",
                proposedStallName = "Biryani & Spice Co.",
                proposedCuisine = "Awadhi & Hyderabadi",
                status = AccountStatus.ACTIVE
            ),
            passwordPlain = "vendor123"
        ),
        UserRecord(
            user = User(
                id = "u-customer-1",
                name = "Alex Diner",
                email = "alex@bitewise.com",
                role = UserRole.CUSTOMER,
                status = AccountStatus.ACTIVE
            ),
            passwordPlain = "customer123"
        ),
        UserRecord(
            user = User(
                id = "u-vendor-pending",
                name = "Marco (Fiesta Tacos)",
                email = "taco@fiesta.com",
                role = UserRole.FOOD_VENDOR,
                mallId = "mall-1",
                proposedStallName = "Fiesta Tacos & Burritos",
                proposedCuisine = "Mexican Street Tacos",
                status = AccountStatus.PENDING_APPROVAL
            ),
            passwordPlain = "vendor123"
        )
    )

    // Observable flows
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _registeredUsers = MutableStateFlow<List<User>>(initialUsers.map { it.user })
    val registeredUsers: StateFlow<List<User>> = _registeredUsers.asStateFlow()

    private val _malls = MutableStateFlow<List<Mall>>(initialMalls)
    val malls: StateFlow<List<Mall>> = _malls.asStateFlow()

    private val _vendors = MutableStateFlow<List<Vendor>>(initialVendors)
    val vendors: StateFlow<List<Vendor>> = _vendors.asStateFlow()

    private val _menuItems = MutableStateFlow<List<MenuItem>>(initialMenuItems)
    val menuItems: StateFlow<List<MenuItem>> = _menuItems.asStateFlow()

    private val _offers = MutableStateFlow<List<Offer>>(initialOffers)
    val offers: StateFlow<List<Offer>> = _offers.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(setOf("m-1", "m-6"))
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _groupCart = MutableStateFlow<List<GroupCartItem>>(emptyList())
    val groupCart: StateFlow<List<GroupCartItem>> = _groupCart.asStateFlow()

    // -------------------------------------------------------------
    // Authentication Operations
    // -------------------------------------------------------------

    fun login(email: String, password: String): Result<User> {
        val trimmedEmail = email.trim()
        val record = initialUsers.find { it.user.email.equals(trimmedEmail, ignoreCase = true) }
            ?: return Result.failure(Exception("No account registered with this email address."))

        if (record.passwordPlain != password) {
            return Result.failure(Exception("Invalid password. Please verify and retry."))
        }

        if (record.user.status == AccountStatus.PENDING_APPROVAL) {
            return Result.failure(Exception("Your vendor registration is currently pending Mall Admin approval."))
        }

        if (record.user.status == AccountStatus.REJECTED) {
            return Result.failure(Exception("Your vendor registration was not approved by the mall administration."))
        }

        _currentUser.value = record.user
        return Result.success(record.user)
    }

    fun register(
        name: String,
        email: String,
        password: String,
        role: UserRole,
        mallId: String?,
        proposedStallName: String?,
        proposedCuisine: String?
    ): Result<User> {
        val trimmedEmail = email.trim()
        if (initialUsers.any { it.user.email.equals(trimmedEmail, ignoreCase = true) }) {
            return Result.failure(Exception("An account with this email is already registered."))
        }

        val status = if (role == UserRole.FOOD_VENDOR) AccountStatus.PENDING_APPROVAL else AccountStatus.ACTIVE
        val newUser = User(
            id = "u-${UUID.randomUUID()}",
            name = name.trim(),
            email = trimmedEmail,
            role = role,
            mallId = mallId,
            proposedStallName = proposedStallName?.trim(),
            proposedCuisine = proposedCuisine?.trim(),
            status = status
        )

        initialUsers.add(UserRecord(newUser, password))
        _registeredUsers.value = initialUsers.map { it.user }

        if (status == AccountStatus.ACTIVE) {
            _currentUser.value = newUser
        }

        return Result.success(newUser)
    }

    fun logout() {
        _currentUser.value = null
        _groupCart.value = emptyList()
    }

    // -------------------------------------------------------------
    // Mall Admin Operations
    // -------------------------------------------------------------

    fun approveVendor(userId: String, assignedStallNumber: String) {
        val index = initialUsers.indexOfFirst { it.user.id == userId }
        if (index >= 0) {
            val record = initialUsers[index]
            val vendorId = "v-${UUID.randomUUID().toString().take(6)}"

            // Create new vendor stall in food court
            val newVendor = Vendor(
                id = vendorId,
                mallId = record.user.mallId ?: "mall-1",
                name = record.user.proposedStallName ?: "New Stall",
                stallNumber = assignedStallNumber,
                cuisine = record.user.proposedCuisine ?: "Multi-Cuisine",
                rating = 4.5,
                reviewCount = 1,
                currentWaitMinutes = 10,
                crowdLevel = "MODERATE",
                isOpen = true,
                mapX = 2,
                mapY = 3
            )

            val updatedVendors = _vendors.value.toMutableList()
            updatedVendors.add(newVendor)
            _vendors.value = updatedVendors

            val approvedUser = record.user.copy(
                status = AccountStatus.ACTIVE,
                vendorId = vendorId
            )
            initialUsers[index] = record.copy(user = approvedUser)
            _registeredUsers.value = initialUsers.map { it.user }
        }
    }

    fun rejectVendor(userId: String) {
        val index = initialUsers.indexOfFirst { it.user.id == userId }
        if (index >= 0) {
            val record = initialUsers[index]
            val rejectedUser = record.user.copy(status = AccountStatus.REJECTED)
            initialUsers[index] = record.copy(user = rejectedUser)
            _registeredUsers.value = initialUsers.map { it.user }
        }
    }

    // -------------------------------------------------------------
    // Food Vendor Operations
    // -------------------------------------------------------------

    fun addMenuItem(item: MenuItem) {
        val list = _menuItems.value.toMutableList()
        list.add(item)
        _menuItems.value = list
    }

    fun deleteMenuItem(itemId: String) {
        val list = _menuItems.value.toMutableList()
        list.removeAll { it.id == itemId }
        _menuItems.value = list
    }

    fun addOffer(offer: Offer) {
        val list = _offers.value.toMutableList()
        list.add(offer)
        _offers.value = list
    }

    // -------------------------------------------------------------
    // Cloud / Data Synchronization
    // -------------------------------------------------------------

    suspend fun refreshData(mallId: String = "mall-1") {
        if (!SupabaseClient.isConfigured) return

        try {
            val api = SupabaseClient.api ?: return
            val key = SupabaseClient.supabaseAnonKey
            val auth = "Bearer $key"

            val remoteMalls = api.getMalls(key, auth)
            if (remoteMalls.isSuccessful && !remoteMalls.body().isNullOrEmpty()) {
                _malls.value = remoteMalls.body()!!
            }

            val remoteVendors = api.getVendors(key, auth, "eq.$mallId")
            if (remoteVendors.isSuccessful && !remoteVendors.body().isNullOrEmpty()) {
                _vendors.value = remoteVendors.body()!!
            }

            val remoteItems = api.getMenuItems(key, auth, "eq.$mallId")
            if (remoteItems.isSuccessful && !remoteItems.body().isNullOrEmpty()) {
                _menuItems.value = remoteItems.body()!!
            }

            val remoteOffers = api.getOffers(key, auth)
            if (remoteOffers.isSuccessful && !remoteOffers.body().isNullOrEmpty()) {
                _offers.value = remoteOffers.body()!!
            }
        } catch (_: Exception) {
            // Keep local cached dataset on network exceptions
        }
    }

    // Toggle favorite dish
    fun toggleFavorite(itemId: String) {
        val current = _favorites.value.toMutableSet()
        if (current.contains(itemId)) {
            current.remove(itemId)
        } else {
            current.add(itemId)
        }
        _favorites.value = current
    }

    // Cart operations
    fun addToCart(item: MenuItem, dinerName: String = "Me") {
        val current = _groupCart.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.menuItem.id == item.id && it.assignedDinerName == dinerName }
        if (existingIndex >= 0) {
            val existing = current[existingIndex]
            current[existingIndex] = existing.copy(quantity = existing.quantity + 1)
        } else {
            current.add(
                GroupCartItem(
                    id = UUID.randomUUID().toString(),
                    menuItem = item,
                    quantity = 1,
                    assignedDinerName = dinerName
                )
            )
        }
        _groupCart.value = current
    }

    fun updateCartItemQuantity(cartItemId: String, newQuantity: Int) {
        val current = _groupCart.value.toMutableList()
        val index = current.indexOfFirst { it.id == cartItemId }
        if (index >= 0) {
            if (newQuantity <= 0) {
                current.removeAt(index)
            } else {
                current[index] = current[index].copy(quantity = newQuantity)
            }
            _groupCart.value = current
        }
    }

    fun reassignDiner(cartItemId: String, newDinerName: String) {
        val current = _groupCart.value.toMutableList()
        val index = current.indexOfFirst { it.id == cartItemId }
        if (index >= 0) {
            current[index] = current[index].copy(assignedDinerName = newDinerName)
            _groupCart.value = current
        }
    }

    fun clearCart() {
        _groupCart.value = emptyList()
    }

    // Admin updates
    fun updateVendorCrowdStatus(vendorId: String, newWaitMinutes: Int, newCrowdLevel: CrowdLevel) {
        val list = _vendors.value.toMutableList()
        val idx = list.indexOfFirst { it.id == vendorId }
        if (idx >= 0) {
            val updated = list[idx].copy(
                currentWaitMinutes = newWaitMinutes,
                crowdLevel = newCrowdLevel.name
            )
            list[idx] = updated
            _vendors.value = list
        }
    }

    fun updateMenuItemPrice(itemId: String, newPrice: Double, newDiscountPrice: Double?) {
        val list = _menuItems.value.toMutableList()
        val idx = list.indexOfFirst { it.id == itemId }
        if (idx >= 0) {
            val updated = list[idx].copy(
                price = newPrice,
                discountPrice = newDiscountPrice
            )
            list[idx] = updated
            _menuItems.value = list
        }
    }
}
