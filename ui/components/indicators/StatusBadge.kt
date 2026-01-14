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
        Task.TaskStatus.NEW -> Pair(Color(0xFF2196F3), Color.White) // Синий
        Task.TaskStatus.ASSIGNED -> Pair(Color(0xFF9C27B0), Color.White) // Фиолетовый
        Task.TaskStatus.IN_PROGRESS -> Pair(Color(0xFFFF9800), Color.Black) // Оранжевый
        Task.TaskStatus.COMPLETED -> Pair(Color(0xFF4CAF50), Color.White) // Зеленый
        Task.TaskStatus.VERIFIED -> Pair(Color(0xFF795548), Color.White) // Коричневый
        Task.TaskStatus.PAID -> Pair(Color(0xFF607D8B), Color.White) // Серый
        Task.TaskStatus.ARCHIVED -> Pair(Color(0xFF9E9E9E), Color.White) // Серый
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