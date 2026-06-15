package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalculationHistory
import com.example.ui.components.glassPanel
import com.example.ui.viewmodel.CalculatorViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryView(
    viewModel: CalculatorViewModel,
    isDark: Boolean
) {
    val history by viewModel.historyList.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Area: Top configuration header (Clear all action)
        if (history.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${history.size} CALCULATION ENTRIES LOGGED",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Box(
                    modifier = Modifier
                        .glassPanel(cornerRadius = 10.dp, isDark = isDark)
                        .clickable { viewModel.clearAllHistory() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "CLEAR ALL",
                        color = Color(0xFFFF5252),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // Area: Lazy List
        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .glassPanel(cornerRadius = 24.dp, isDark = isDark),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "∅",
                        fontSize = 44.sp,
                        color = if (isDark) Color(0xFFE5B57A).copy(alpha = 0.5f) else Color(0xFF8A6536).copy(alpha = 0.4f)
                    )
                    Text(
                        text = "COGNITIVE ARCHIVES EMPTY",
                        fontSize = 12.sp,
                        color = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Calculations, geometrical calculations, and converter values you run will appear here automatically.",
                        fontSize = 12.sp,
                        color = Color.Gray.copy(alpha = 0.7f),
                        textAlign = Alignment.Center.let { androidx.compose.ui.text.style.TextAlign.Center },
                        lineHeight = 16.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    HistoryItemCard(
                        item = item,
                        isDark = isDark,
                        onDelete = { viewModel.deleteHistoryItem(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(
    item: CalculationHistory,
    isDark: Boolean,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassPanel(cornerRadius = 16.dp, isDark = isDark)
            .padding(14.dp)
            .testTag("history_item_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Header line: category tag and date Formatted
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tagBg = when (item.type) {
                        "SCIENTIFIC" -> if (isDark) Color(0xFFE5B57A).copy(alpha = 0.12f) else Color(0xFF8A6536).copy(alpha = 0.10f)
                        "GEOMETRY" -> if (isDark) Color(0xFFC57C50).copy(alpha = 0.12f) else Color(0xFF9E8D77).copy(alpha = 0.10f)
                        else -> if (isDark) Color(0xFFE2D6CB).copy(alpha = 0.12f) else Color(0xFF7F7870).copy(alpha = 0.10f)
                    }

                    val tagColor = when (item.type) {
                        "SCIENTIFIC" -> if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536)
                        "GEOMETRY" -> if (isDark) Color(0xFFCE9E7C) else Color(0xFF8D8375)
                        else -> if (isDark) Color(0xFFE2D6CB) else Color(0xFF5D5346)
                    }

                    Box(
                        modifier = Modifier
                            .background(tagBg, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.type,
                            color = tagColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 0.5.sp
                        )
                    }

                    val df = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    val timeString = df.format(Date(item.timestamp))
                    Text(
                        text = timeString,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Formula expression
                Text(
                    text = item.expression,
                    color = if (isDark) Color.White.copy(alpha = 0.9f) else Color.DarkGray,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium
                )

                // Results outputs
                Text(
                    text = item.result,
                    color = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.padding(top = 2.dp)
                )

                // Input details Metadata (if available)
                if (item.details.isNotEmpty()) {
                    Text(
                        text = item.details,
                        color = Color.Gray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Deletion icon
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("delete_item_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete item",
                    tint = Color.Gray.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
