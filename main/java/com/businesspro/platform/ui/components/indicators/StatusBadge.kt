package com.businesspro.platform.ui.components.indicators

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.businesspro.platform.data.models.Task

@Composable
fun StatusBadge(
    status: Task.TaskStatus,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor) = when (status) {
        Task.TaskStatus.NEW -> Color(0xFF2196F3) to Color.White
        Task.TaskStatus.IN_PROGRESS -> Color(0xFFFF9800) to Color.Black
        Task.TaskStatus.ON_HOLD -> Color(0xFF9E9E9E) to Color.White
        Task.TaskStatus.COMPLETED -> Color(0xFF4CAF50) to Color.White
        Task.TaskStatus.VERIFIED -> Color(0xFF00BCD4) to Color.White
        Task.TaskStatus.CANCELLED -> Color(0xFFF44336) to Color.White
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.displayName,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}