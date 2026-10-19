package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CrowdLevel
import com.example.data.model.DietaryType
import com.example.ui.theme.ColorGlutenFree
import com.example.ui.theme.ColorJain
import com.example.ui.theme.ColorNonVeg
import com.example.ui.theme.ColorVeg
import com.example.ui.theme.ColorVegan
import com.example.ui.theme.CrowdModerate
import com.example.ui.theme.CrowdPeak
import com.example.ui.theme.CrowdQuick
import com.example.ui.theme.GoldRating

@Composable
fun DietaryBadge(
    dietary: DietaryType,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, label) = when (dietary) {
        DietaryType.VEG -> Triple(ColorVeg.copy(alpha = 0.12f), ColorVeg, "PURE VEG")
        DietaryType.NON_VEG -> Triple(ColorNonVeg.copy(alpha = 0.12f), ColorNonVeg, "NON-VEG")
        DietaryType.VEGAN -> Triple(ColorVegan.copy(alpha = 0.12f), ColorVegan, "VEGAN")
        DietaryType.JAIN -> Triple(ColorJain.copy(alpha = 0.12f), ColorJain, "JAIN FRIENDLY")
        DietaryType.GLUTEN_FREE -> Triple(ColorGlutenFree.copy(alpha = 0.12f), ColorGlutenFree, "GLUTEN-FREE")
        DietaryType.ALL -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, "ALL")
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(textColor, CircleShape)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = textColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun CrowdStatusChip(
    crowd: CrowdLevel,
    waitMinutes: Int,
    modifier: Modifier = Modifier
) {
    val (badgeColor, bgTint) = when (crowd) {
        CrowdLevel.LOW -> Pair(CrowdQuick, CrowdQuick.copy(alpha = 0.12f))
        CrowdLevel.MODERATE -> Pair(CrowdModerate, CrowdModerate.copy(alpha = 0.12f))
        CrowdLevel.PEAK -> Pair(CrowdPeak, CrowdPeak.copy(alpha = 0.12f))
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bgTint
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${crowd.label} • ${waitMinutes}m",
                color = badgeColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun RatingBadge(
    rating: Double,
    reviewCount: Int? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = GoldRating.copy(alpha = 0.15f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Rating",
                tint = GoldRating,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = String.format("%.1f", rating),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (reviewCount != null) {
                Text(
                    text = " ($reviewCount)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ValueTag(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = containerColor
    ) {
        Text(
            text = text.uppercase(),
            color = contentColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            letterSpacing = 0.4.sp
        )
    }
}
