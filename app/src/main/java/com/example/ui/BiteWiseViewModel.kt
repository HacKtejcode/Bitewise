package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AccountStatus
import com.example.data.model.CrowdLevel
import com.example.data.model.DietaryType
import com.example.data.model.DinerShare
import com.example.data.model.GroupCartItem
import com.example.data.model.Mall
import com.example.data.model.MenuItem
import com.example.data.model.Offer
import com.example.data.model.SortMode
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.Vendor
import com.example.data.repository.BiteWiseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class ScreenTab(val title: String) {
    EXPLORE("Food Courts"),
    COMPARE("Compare"),
    MAP("Floor Map"),
    TRAY("Split Tray")
}

data class UiState(
    val selectedMall: Mall? = null,
    val malls: List<Mall> = emptyList(),
    val vendors: List<Vendor> = emptyList(),
    val offers: List<Offer> = emptyList(),
    val currentTab: ScreenTab = ScreenTab.EXPLORE,
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val selectedDietary: DietaryType = DietaryType.ALL,
    val sortMode: SortMode = SortMode.PRICE_LOW_TO_HIGH,
    val maxBudget: Double = 500.0,
    val selectedVendorForDetails: Vendor? = null,
    val selectedVendorOnMap: Vendor? = null,
    val diners: List<String> = listOf("Me", "Alex", "Maya", "Sam"),
    val activeDinerForAdding: String = "Me",
    val tipPercent: Int = 10,
    val taxPercent: Int = 5,
    val isSplitByItem: Boolean = true,
    // Auth & Role State
    val isSignUpMode: Boolean = false,
    val authErrorMessage: String? = null,
    val authSuccessMessage: String? = null
)

class BiteWiseViewModel(
    private val repository: BiteWiseRepository = BiteWiseRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<User?> = repository.currentUser
    val registeredUsers: StateFlow<List<User>> = repository.registeredUsers
    val malls: StateFlow<List<Mall>> = repository.malls
    val vendors: StateFlow<List<Vendor>> = repository.vendors
    val menuItems: StateFlow<List<MenuItem>> = repository.menuItems
    val offers: StateFlow<List<Offer>> = repository.offers
    val favorites: StateFlow<Set<String>> = repository.favorites
    val groupCart: StateFlow<List<GroupCartItem>> = repository.groupCart

    init {
        viewModelScope.launch {
            malls.collect { list ->
                if (_uiState.value.selectedMall == null && list.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        selectedMall = list.first(),
                        malls = list
                    )
                } else {
                    _uiState.value = _uiState.value.copy(malls = list)
                }
            }
        }
        viewModelScope.launch {
            vendors.collect { list ->
                _uiState.value = _uiState.value.copy(
                    vendors = list,
                    selectedVendorOnMap = _uiState.value.selectedVendorOnMap ?: list.firstOrNull()
                )
            }
        }
        viewModelScope.launch {
            offers.collect { list ->
                _uiState.value = _uiState.value.copy(offers = list)
            }
        }
    }

    // -------------------------------------------------------------
    // Authentication Operations
    // -------------------------------------------------------------

    fun setSignUpMode(isSignUp: Boolean) {
        _uiState.value = _uiState.value.copy(
            isSignUpMode = isSignUp,
            authErrorMessage = null,
            authSuccessMessage = null
        )
    }

    fun login(email: String, password: String): Boolean {
        _uiState.value = _uiState.value.copy(authErrorMessage = null, authSuccessMessage = null)
        val result = repository.login(email, password)
        return if (result.isSuccess) {
            val user = result.getOrNull()
            if (user?.mallId != null) {
                val assignedMall = malls.value.find { it.id == user.mallId }
                if (assignedMall != null) {
                    _uiState.value = _uiState.value.copy(selectedMall = assignedMall)
                }
            }
            true
        } else {
            _uiState.value = _uiState.value.copy(
                authErrorMessage = result.exceptionOrNull()?.message ?: "Login failed"
            )
            false
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        role: UserRole,
        mallId: String?,
        proposedStallName: String?,
        proposedCuisine: String?
    ): Boolean {
        _uiState.value = _uiState.value.copy(authErrorMessage = null, authSuccessMessage = null)
        val result = repository.register(
            name, email, password, role, mallId, proposedStallName, proposedCuisine
        )
        return if (result.isSuccess) {
            val user = result.getOrNull()
            if (user?.status == AccountStatus.PENDING_APPROVAL) {
                _uiState.value = _uiState.value.copy(
                    isSignUpMode = false,
                    authSuccessMessage = "Registration submitted! Your food vendor account is awaiting approval by the Mall Administrator."
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isSignUpMode = false,
                    authSuccessMessage = "Account registered successfully! Welcome to BiteWise."
                )
            }
            true
        } else {
            _uiState.value = _uiState.value.copy(
                authErrorMessage = result.exceptionOrNull()?.message ?: "Registration failed"
            )
            false
        }
    }

    fun logout() {
        repository.logout()
        _uiState.value = _uiState.value.copy(
            authErrorMessage = null,
            authSuccessMessage = null,
            currentTab = ScreenTab.EXPLORE
        )
    }

    fun clearAuthMessages() {
        _uiState.value = _uiState.value.copy(authErrorMessage = null, authSuccessMessage = null)
    }

    // -------------------------------------------------------------
    // Mall Admin Workflows
    // -------------------------------------------------------------

    fun approveVendor(userId: String, assignedStallNumber: String) {
        repository.approveVendor(userId, assignedStallNumber)
    }

    fun rejectVendor(userId: String) {
        repository.rejectVendor(userId)
    }

    // -------------------------------------------------------------
    // Food Vendor Workflows
    // -------------------------------------------------------------

    fun addVendorMenuItem(
        name: String,
        category: String,
        price: Double,
        discountPrice: Double?,
        dietaryType: DietaryType,
        portionGrams: Int,
        calories: Int,
        prepMinutes: Int,
        description: String
    ) {
        val user = currentUser.value ?: return
        val vendor = vendors.value.find { it.id == user.vendorId } ?: return

        val newItem = MenuItem(
            id = "m-${UUID.randomUUID().toString().take(6)}",
            vendorId = vendor.id,
            vendorName = vendor.name,
            stallNumber = vendor.stallNumber,
            mallId = vendor.mallId,
            name = name.trim(),
            description = description.trim(),
            price = price,
            discountPrice = discountPrice,
            dietaryType = dietaryType.name,
            portionWeightGrams = portionGrams,
            calories = calories,
            prepTimeMinutes = prepMinutes,
            rating = 4.8,
            category = category,
            isAvailable = true
        )
        repository.addMenuItem(newItem)
    }

    fun deleteMenuItem(itemId: String) {
        repository.deleteMenuItem(itemId)
    }

    fun addVendorOffer(title: String, promoCode: String, discountPercent: Int, minOrder: Double) {
        val user = currentUser.value ?: return
        val vendor = vendors.value.find { it.id == user.vendorId } ?: return

        val newOffer = Offer(
            id = "o-${UUID.randomUUID().toString().take(6)}",
            vendorId = vendor.id,
            vendorName = vendor.name,
            title = title.trim(),
            promoCode = promoCode.trim().uppercase(),
            discountPercent = discountPercent,
            minOrderAmount = minOrder,
            validUntil = "Limited Time"
        )
        repository.addOffer(newOffer)
    }

    // Navigation and Filtering
    fun selectTab(tab: ScreenTab) {
        _uiState.value = _uiState.value.copy(currentTab = tab)
    }

    fun selectMall(mall: Mall) {
        _uiState.value = _uiState.value.copy(selectedMall = mall)
        viewModelScope.launch {
            repository.refreshData(mall.id)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun selectDietary(dietary: DietaryType) {
        _uiState.value = _uiState.value.copy(selectedDietary = dietary)
    }

    fun setSortMode(sortMode: SortMode) {
        _uiState.value = _uiState.value.copy(sortMode = sortMode)
    }

    fun setMaxBudget(budget: Double) {
        _uiState.value = _uiState.value.copy(maxBudget = budget)
    }

    fun selectVendorForDetails(vendor: Vendor?) {
        _uiState.value = _uiState.value.copy(selectedVendorForDetails = vendor)
    }

    fun selectVendorOnMap(vendor: Vendor) {
        _uiState.value = _uiState.value.copy(selectedVendorOnMap = vendor)
    }

    // Cart and Split Bill
    fun setActiveDiner(diner: String) {
        _uiState.value = _uiState.value.copy(activeDinerForAdding = diner)
    }

    fun addDiner(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotBlank() && !_uiState.value.diners.contains(trimmed)) {
            val updated = _uiState.value.diners + trimmed
            _uiState.value = _uiState.value.copy(diners = updated)
        }
    }

    fun addToCart(item: MenuItem, dinerName: String = _uiState.value.activeDinerForAdding) {
        repository.addToCart(item, dinerName)
    }

    fun updateCartQuantity(cartItemId: String, qty: Int) {
        repository.updateCartItemQuantity(cartItemId, qty)
    }

    fun reassignCartItem(cartItemId: String, newDiner: String) {
        repository.reassignDiner(cartItemId, newDiner)
    }

    fun clearCart() {
        repository.clearCart()
    }

    fun setTipPercent(tip: Int) {
        _uiState.value = _uiState.value.copy(tipPercent = tip)
    }

    fun setTaxPercent(tax: Int) {
        _uiState.value = _uiState.value.copy(taxPercent = tax)
    }

    fun setSplitMode(isByItem: Boolean) {
        _uiState.value = _uiState.value.copy(isSplitByItem = isByItem)
    }

    fun toggleFavorite(itemId: String) {
        repository.toggleFavorite(itemId)
    }

    fun updateVendorCrowd(vendorId: String, waitMin: Int, crowd: CrowdLevel) {
        repository.updateVendorCrowdStatus(vendorId, waitMin, crowd)
    }

    fun updateItemPrice(itemId: String, price: Double, discountPrice: Double?) {
        repository.updateMenuItemPrice(itemId, price, discountPrice)
    }

    // Filtered & Sorted Comparison Matrix Items
    val filteredMenuItems: StateFlow<List<MenuItem>> = combine(
        menuItems,
        _uiState
    ) { items, state ->
        items.filter { item ->
            val queryMatch = state.searchQuery.isBlank() ||
                item.name.contains(state.searchQuery, ignoreCase = true) ||
                item.category.contains(state.searchQuery, ignoreCase = true) ||
                item.vendorName.contains(state.searchQuery, ignoreCase = true)

            val categoryMatch = state.selectedCategory == "All" || item.category.equals(state.selectedCategory, ignoreCase = true)
            val dietaryMatch = state.selectedDietary == DietaryType.ALL || item.dietary == state.selectedDietary
            val budgetMatch = item.effectivePrice <= state.maxBudget

            queryMatch && categoryMatch && dietaryMatch && budgetMatch
        }.sortedWith { a, b ->
            when (state.sortMode) {
                SortMode.PRICE_LOW_TO_HIGH -> a.effectivePrice.compareTo(b.effectivePrice)
                SortMode.PRICE_HIGH_TO_LOW -> b.effectivePrice.compareTo(a.effectivePrice)
                SortMode.RATING_HIGH_TO_LOW -> b.rating.compareTo(a.rating)
                SortMode.VALUE_PER_GRAM -> a.pricePer100g.compareTo(b.pricePer100g)
                SortMode.FASTEST_PREP -> a.prepTimeMinutes.compareTo(b.prepTimeMinutes)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Split Bill Calculations
    val calculatedShares: StateFlow<List<DinerShare>> = combine(
        groupCart,
        _uiState
    ) { cartItems, state ->
        if (cartItems.isEmpty()) return@combine emptyList()

        val subtotalAll = cartItems.sumOf { it.totalPrice }
        val taxRate = state.taxPercent / 100.0
        val tipRate = state.tipPercent / 100.0

        if (!state.isSplitByItem) {
            val dinerCount = state.diners.size.coerceAtLeast(1)
            val perDinerSubtotal = subtotalAll / dinerCount
            val perDinerTax = perDinerSubtotal * taxRate
            val perDinerTotal = perDinerSubtotal + perDinerTax + (perDinerSubtotal * tipRate)

            state.diners.map { diner ->
                DinerShare(
                    dinerName = diner,
                    items = cartItems,
                    subtotal = perDinerSubtotal,
                    taxAndFees = perDinerTax + (perDinerSubtotal * tipRate),
                    totalAmount = perDinerTotal
                )
            }
        } else {
            state.diners.map { diner ->
                val assignedItems = cartItems.filter { it.assignedDinerName == diner }
                val dinerSubtotal = assignedItems.sumOf { it.totalPrice }
                val dinerTax = dinerSubtotal * taxRate
                val dinerTip = dinerSubtotal * tipRate
                DinerShare(
                    dinerName = diner,
                    items = assignedItems,
                    subtotal = dinerSubtotal,
                    taxAndFees = dinerTax + dinerTip,
                    totalAmount = dinerSubtotal + dinerTax + dinerTip
                )
            }.filter { it.items.isNotEmpty() || it.dinerName == "Me" }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
