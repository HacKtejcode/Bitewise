package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CrowdLevel
import com.example.data.model.Vendor
import com.example.ui.BiteWiseViewModel
import com.example.ui.components.CrowdStatusChip
import com.example.ui.components.RatingBadge
import com.example.ui.theme.CrowdModerate
import com.example.ui.theme.CrowdPeak
import com.example.ui.theme.CrowdQuick

@Composable
fun FoodCourtMapScreen(
    viewModel: BiteWiseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val vendors by viewModel.vendors.collectAsState()

    val selectedVendor = uiState.selectedVendorOnMap ?: vendors.firstOrNull()
    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("food_court_map_screen")
    ) {
        // Map Title & Instructions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Food Court Floor Plan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${uiState.selectedMall?.name ?: "Level 4"} • Tap any stall counter to inspect",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Map Legend
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = CrowdQuick, label = "Quick (<5m)")
                LegendItem(color = CrowdModerate, label = "Moderate (5-15m)")
                LegendItem(color = CrowdPeak, label = "Peak (>15m)")
                LegendItem(color = Color(0xFF90A4AE), label = "Seating Area")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Interactive Canvas Map
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                .padding(8.dp)
                .testTag("food_court_canvas_box")
        ) {
            FoodCourtCanvas(
                vendors = vendors,
                selectedVendor = selectedVendor,
                textMeasurer = textMeasurer,
                onStallTapped = { vendor ->
                    viewModel.selectVendorOnMap(vendor)
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Selected Stall Inspector Card
        if (selectedVendor != null) {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("selected_stall_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = selectedVendor.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Counter ${selectedVendor.stallNumber} • ${selectedVendor.cuisine}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        RatingBadge(rating = selectedVendor.rating)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CrowdStatusChip(crowd = selectedVendor.crowd, waitMinutes = selectedVendor.currentWaitMinutes)

                        Button(
                            onClick = { viewModel.selectVendorForDetails(selectedVendor) },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("inspect_stall_menu_button")
                        ) {
                            Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Open Menu", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FoodCourtCanvas(
    vendors: List<Vendor>,
    selectedVendor: Vendor?,
    textMeasurer: TextMeasurer,
    onStallTapped: (Vendor) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(vendors) {
                detectTapGestures { tapOffset ->
                    val w = size.width
                    val h = size.height
                    val colWidth = w / 3f
                    val rowHeight = h / 4f

                    // Find which stall cell was tapped
                    vendors.forEach { vendor ->
                        val col = (vendor.mapX - 1).coerceIn(0, 2)
                        val row = (vendor.mapY - 1).coerceIn(0, 3)

                        val cellLeft = col * colWidth + 8f
                        val cellTop = row * rowHeight + 8f
                        val cellRight = cellLeft + colWidth - 16f
                        val cellBottom = cellTop + rowHeight - 16f

                        if (tapOffset.x in cellLeft..cellRight && tapOffset.y in cellTop..cellBottom) {
                            onStallTapped(vendor)
                            return@detectTapGestures
                        }
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height

        val colWidth = w / 3f
        val rowHeight = h / 4f

        // Draw Center Dining Atrium
        val centerLeft = colWidth + 8f
        val centerTop = rowHeight * 1.5f
        val centerWidth = colWidth - 16f
        val centerHeight = rowHeight * 1.2f

        drawRoundRect(
            color = Color(0xFFECEFF1),
            topLeft = Offset(centerLeft, centerTop),
            size = Size(centerWidth, centerHeight),
            cornerRadius = CornerRadius(12f, 12f)
        )

        drawText(
            textMeasurer = textMeasurer,
            text = "🍽️ FOOD COURT\nDINING SEATING",
            topLeft = Offset(centerLeft + 16f, centerTop + 16f),
            style = TextStyle(
                color = Color(0xFF607D8B),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        )

        // Draw each vendor stall
        vendors.forEach { vendor ->
            val col = (vendor.mapX - 1).coerceIn(0, 2)
            val row = (vendor.mapY - 1).coerceIn(0, 3)

            val stallX = col * colWidth + 8f
            val stallY = row * rowHeight + 8f
            val stallW = colWidth - 16f
            val stallH = rowHeight - 16f

            val isSelected = vendor.id == selectedVendor?.id

            val stallColor = when (vendor.crowd) {
                CrowdLevel.LOW -> CrowdQuick
                CrowdLevel.MODERATE -> CrowdModerate
                CrowdLevel.PEAK -> CrowdPeak
            }

            // Stall background card
            drawRoundRect(
                color = stallColor.copy(alpha = if (isSelected) 0.22f else 0.12f),
                topLeft = Offset(stallX, stallY),
                size = Size(stallW, stallH),
                cornerRadius = CornerRadius(10f, 10f)
            )

            // Stall border
            drawRoundRect(
                color = if (isSelected) stallColor else stallColor.copy(alpha = 0.5f),
                topLeft = Offset(stallX, stallY),
                size = Size(stallW, stallH),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = if (isSelected) 3.dp.toPx() else 1.5.dp.toPx())
            )

            // Counter Header Tag
            drawText(
                textMeasurer = textMeasurer,
                text = "${vendor.stallNumber} • ${vendor.currentWaitMinutes}m",
                topLeft = Offset(stallX + 8f, stallY + 8f),
                style = TextStyle(
                    color = stallColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            )

            // Stall Name
            val shortenedName = if (vendor.name.length > 14) vendor.name.take(13) + "…" else vendor.name
            drawText(
                textMeasurer = textMeasurer,
                text = shortenedName,
                topLeft = Offset(stallX + 8f, stallY + 26f),
                style = TextStyle(
                    color = Color.Black,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            // Cuisine Subtext
            val shortenedCuisine = if (vendor.cuisine.length > 15) vendor.cuisine.take(14) + "…" else vendor.cuisine
            drawText(
                textMeasurer = textMeasurer,
                text = shortenedCuisine,
                topLeft = Offset(stallX + 8f, stallY + 44f),
                style = TextStyle(
                    color = Color.DarkGray,
                    fontSize = 9.sp
                )
            )
        }
    }
}

@Composable
fun LegendItem(
    color: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
