package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.math.ConversionCategory
import com.example.ui.components.glassPanel
import com.example.ui.components.bounceClick
import com.example.ui.viewmodel.CalculatorViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UnitConverterView(
    viewModel: CalculatorViewModel,
    isDark: Boolean
) {
    val activeCategory by viewModel.activeCategory.collectAsState()
    val convertFromUnit by viewModel.convertFromUnit.collectAsState()
    val convertToUnit by viewModel.convertToUnit.collectAsState()
    val converterInput by viewModel.converterInput.collectAsState()
    val converterOutput by viewModel.converterOutput.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        // Section: Horizontal category choices
        item {
            Text(
                text = "SELECT CONVERSION REGIME",
                color = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(viewModel.getCategories()) { category ->
                    val isSelected = activeCategory.name == category.name
                    val buttonBrush = if (isSelected) {
                        Brush.horizontalGradient(listOf(Color(0xFFE5B57A), Color(0xFFC57C50)))
                    } else {
                        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    }

                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.glassPanel(cornerRadius = 12.dp, isDark = isDark, borderColorAlphaMultiplier = 2.5f)
                                        .background(buttonBrush, RoundedCornerShape(12.dp))
                                } else {
                                    Modifier.glassPanel(cornerRadius = 12.dp, isDark = isDark, borderColorAlphaMultiplier = 0.5f)
                                }
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .bounceClick { viewModel.onCategorySelected(category) }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.name,
                            color = if (isSelected) {
                                if (isDark) Color(0xFF0F1014) else Color.White
                            } else {
                                if (isDark) Color.LightGray else Color.DarkGray
                            },
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Section: Live equations card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassPanel(cornerRadius = 24.dp, isDark = isDark)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = converterInput.ifEmpty { "0" },
                        color = if (isDark) Color.White else Color.Black,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = convertFromUnit.symbol,
                        color = Color.Gray,
                        fontSize = 16.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold
                    )
                }

                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = "Swapping conversion direction",
                    tint = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .size(32.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = converterOutput.ifEmpty { "0" },
                        color = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.SansSerif,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("converter_output_text")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = convertToUnit.symbol,
                        color = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                        fontSize = 18.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .glassPanel(cornerRadius = 12.dp, isDark = isDark)
                        .background(if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.04f))
                        .clip(RoundedCornerShape(12.dp))
                        .bounceClick { viewModel.saveConversionToHistory() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Save history log",
                            tint = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SAVE CONVERSION TO LOGS",
                            color = if (isDark) Color.White.copy(alpha = 0.9f) else Color.DarkGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        // Section: Numerical Glass Inputs Box
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassPanel(cornerRadius = 20.dp, isDark = isDark)
                    .padding(16.dp)
            ) {
                Text(
                    text = "ENTER MAGNITUDE",
                    color = if (isDark) Color.White.copy(alpha = 0.5f) else Color.DarkGray.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = converterInput,
                    onValueChange = { viewModel.onConverterInputChanged(it) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("Enter number", color = Color.Gray.copy(alpha = 0.6f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                        unfocusedBorderColor = if (isDark) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.15f),
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = if (isDark) Color.White else Color.Black,
                        unfocusedTextColor = if (isDark) Color.White else Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("converter_input_field"),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // Section: From unit chip list
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassPanel(cornerRadius = 20.dp, isDark = isDark)
                    .padding(16.dp)
            ) {
                Text(
                    text = "FROM SPECIFIED UNIT",
                    color = if (isDark) Color.White.copy(alpha = 0.5f) else Color.DarkGray.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeCategory.units.forEach { unit ->
                        val isSelected = convertFromUnit.symbol == unit.symbol
                        val highlightColor = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536)

                        Box(
                            modifier = Modifier
                                .glassPanel(
                                    cornerRadius = 8.dp,
                                    isDark = isDark,
                                    borderColorAlphaMultiplier = if (isSelected) 2f else 0.4f
                                )
                                .then(
                                    if (isSelected) {
                                        Modifier.background(highlightColor.copy(alpha = 0.15f))
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(RoundedCornerShape(8.dp))
                                .bounceClick { viewModel.onConvertFromUnitSelected(unit) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${unit.label} (${unit.symbol})",
                                color = if (isSelected) {
                                    if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536)
                                } else {
                                    if (isDark) Color.LightGray else Color.DarkGray
                                },
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Section: To unit chip list
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassPanel(cornerRadius = 20.dp, isDark = isDark)
                    .padding(16.dp)
            ) {
                Text(
                    text = "TO TARGET UNIT",
                    color = if (isDark) Color.White.copy(alpha = 0.5f) else Color.DarkGray.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeCategory.units.forEach { unit ->
                        val isSelected = convertToUnit.symbol == unit.symbol
                        val highlightColor = if (isDark) Color(0xFFC57C50) else Color(0xFF9E8D77)

                        Box(
                            modifier = Modifier
                                .glassPanel(
                                    cornerRadius = 8.dp,
                                    isDark = isDark,
                                    borderColorAlphaMultiplier = if (isSelected) 2f else 0.4f
                                )
                                .then(
                                    if (isSelected) {
                                        Modifier.background(highlightColor.copy(alpha = 0.15f))
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(RoundedCornerShape(8.dp))
                                .bounceClick { viewModel.onConvertToUnitSelected(unit) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${unit.label} (${unit.symbol})",
                                color = if (isSelected) {
                                    if (isDark) Color(0xFFCE9E7C) else Color(0xFF8A6536)
                                } else {
                                    if (isDark) Color.LightGray else Color.DarkGray
                                },
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}
