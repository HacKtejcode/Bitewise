package com.example.ui.screens.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CrowdLevel
import com.example.data.model.DietaryType
import com.example.data.model.MenuItem
import com.example.data.model.Offer
import com.example.data.model.Vendor
import com.example.ui.BiteWiseViewModel
import com.example.ui.components.CrowdStatusChip
import com.example.ui.components.DietaryBadge
import com.example.ui.components.RatingBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorDashboardScreen(
    viewModel: BiteWiseViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val vendors by viewModel.vendors.collectAsState()
    val allMenuItems by viewModel.menuItems.collectAsState()
    val allOffers by viewModel.offers.collectAsState()

    // Find the vendor's assigned counter stall
    val myVendor = vendors.find { it.id == currentUser?.vendorId } ?: vendors.firstOrNull()

    val myMenuItems = allMenuItems.filter { it.vendorId == myVendor?.id }
    val myOffers = allOffers.filter { it.vendorId == myVendor?.id }

    var showAddDishDialog by remember { mutableStateOf(false) }
    var showAddOfferDialog by remember { mutableStateOf(false) }

    var waitSlider by remember(myVendor?.currentWaitMinutes) {
        mutableFloatStateOf(myVendor?.currentWaitMinutes?.toFloat() ?: 8f)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("vendor_dashboard_screen")
    ) {
        // Vendor Header
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = myVendor?.name ?: "Vendor Portal",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Counter ${myVendor?.stallNumber ?: "FC-101"} • Food Vendor Control",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = { viewModel.logout() },
                    modifier = Modifier.testTag("vendor_logout_button")
                ) {
                    Icon(Icons.Default.Logout, contentDescription = "Log Out")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Queue Telemetry Tuner Card
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("queue_tuner_card"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Live Counter Queue Status",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (myVendor != null) {
                                CrowdStatusChip(crowd = myVendor.crowd, waitMinutes = myVendor.currentWaitMinutes)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Adjust the current customer wait time shown to diners on comparison tables and the food court map:",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Preparation & Queue:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${waitSlider.toInt()} mins (${if (waitSlider <= 5) "Quick" else if (waitSlider <= 15) "Moderate" else "Peak Rush"})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Slider(
                            value = waitSlider,
                            onValueChange = { waitSlider = it },
                            valueRange = 1f..35f,
                            steps = 33,
                            onValueChangeFinished = {
                                if (myVendor != null) {
                                    val mins = waitSlider.toInt()
                                    val crowd = when {
                                        mins <= 5 -> CrowdLevel.LOW
                                        mins <= 15 -> CrowdLevel.MODERATE
                                        else -> CrowdLevel.PEAK
                                    }
                                    viewModel.updateVendorCrowd(myVendor.id, mins, crowd)
                                }
                            },
                            modifier = Modifier.testTag("vendor_wait_slider")
                        )
                    }
                }
            }

            // Menu Items Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Stall Menu Dishes (${myMenuItems.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = { showAddDishDialog = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp).testTag("add_dish_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Dish", fontSize = 12.sp)
                    }
                }
            }

            // Menu Item Cards
            items(myMenuItems) { dish ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                DietaryBadge(dietary = dish.dietary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = dish.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "₹${dish.effectivePrice.toInt()}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "• ${dish.portionWeightGrams}g • ${dish.calories} kcal • ${dish.prepTimeMinutes}m prep",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.deleteMenuItem(dish.id) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Promotional Offers Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Flash Offers & Discounts (${myOffers.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(onClick = { showAddOfferDialog = true }) {
                        Icon(Icons.Default.LocalOffer, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create Promo", fontSize = 12.sp)
                    }
                }
            }

            items(myOffers) { offer ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = offer.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                text = "Code: ${offer.promoCode} • ${offer.discountPercent}% OFF • Min ₹${offer.minOrderAmount.toInt()}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Dish Dialog
    if (showAddDishDialog) {
        AddDishDialog(
            onDismiss = { showAddDishDialog = false },
            onAddDish = { name, cat, price, disc, diet, weight, cal, prep, desc ->
                viewModel.addVendorMenuItem(name, cat, price, disc, diet, weight, cal, prep, desc)
                showAddDishDialog = false
            }
        )
    }

    // Add Promo Dialog
    if (showAddOfferDialog) {
        AddPromoDialog(
            onDismiss = { showAddOfferDialog = false },
            onAddOffer = { title, code, pct, minOrder ->
                viewModel.addVendorOffer(title, code, pct, minOrder)
                showAddOfferDialog = false
            }
        )
    }
}

@Composable
fun AddDishDialog(
    onDismiss: () -> Unit,
    onAddDish: (String, String, Double, Double?, DietaryType, Int, Int, Int, String) -> Unit
) {
    var dishName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Mains") }
    var priceStr by remember { mutableStateOf("") }
    var discountStr by remember { mutableStateOf("") }
    var selectedDiet by remember { mutableStateOf(DietaryType.VEG) }
    var portionStr by remember { mutableStateOf("300") }
    var caloriesStr by remember { mutableStateOf("450") }
    var prepStr by remember { mutableStateOf("10") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Food Item", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = dishName,
                    onValueChange = { dishName = it },
                    label = { Text("Dish Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("Price (₹)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discountStr,
                        onValueChange = { discountStr = it },
                        label = { Text("Discounted (₹)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = portionStr,
                        onValueChange = { portionStr = it },
                        label = { Text("Portion (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = caloriesStr,
                        onValueChange = { caloriesStr = it },
                        label = { Text("Calories") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Dietary selector
                Text(text = "Dietary Classification:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(DietaryType.VEG, DietaryType.NON_VEG, DietaryType.VEGAN, DietaryType.JAIN).forEach { diet ->
                        FilterChip(
                            selected = selectedDiet == diet,
                            onClick = { selectedDiet = diet },
                            label = { Text(diet.shortCode, fontSize = 10.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Ingredients / Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceStr.toDoubleOrNull() ?: 100.0
                    val disc = discountStr.toDoubleOrNull()
                    val portion = portionStr.toIntOrNull() ?: 300
                    val cal = caloriesStr.toIntOrNull() ?: 450
                    val prep = prepStr.toIntOrNull() ?: 10
                    if (dishName.isNotBlank()) {
                        onAddDish(dishName, category, price, disc, selectedDiet, portion, cal, prep, description)
                    }
                }
            ) {
                Text("Save Dish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddPromoDialog(
    onDismiss: () -> Unit,
    onAddOffer: (String, String, Int, Double) -> Unit
) {
    var promoTitle by remember { mutableStateOf("") }
    var promoCode by remember { mutableStateOf("") }
    var discountPercentStr by remember { mutableStateOf("15") }
    var minOrderStr by remember { mutableStateOf("200") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Promotional Offer", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = promoTitle,
                    onValueChange = { promoTitle = it },
                    label = { Text("Offer Title") },
                    placeholder = { Text("e.g. 15% OFF Biryani Combos") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = promoCode,
                    onValueChange = { promoCode = it },
                    label = { Text("Promo Code") },
                    placeholder = { Text("e.g. TASTY15") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountPercentStr,
                        onValueChange = { discountPercentStr = it },
                        label = { Text("Discount (%)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minOrderStr,
                        onValueChange = { minOrderStr = it },
                        label = { Text("Min Order (₹)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pct = discountPercentStr.toIntOrNull() ?: 15
                    val minOrder = minOrderStr.toDoubleOrNull() ?: 0.0
                    if (promoTitle.isNotBlank()) {
                        onAddOffer(promoTitle, promoCode, pct, minOrder)
                    }
                }
            ) {
                Text("Publish Offer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
