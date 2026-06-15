package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.glassPanel
import com.example.ui.components.bounceClick
import com.example.ui.viewmodel.CalculatorViewModel

@Composable
fun ScientificCalculatorView(
    viewModel: CalculatorViewModel,
    isDark: Boolean
) {
    val inputExpression by viewModel.inputExpression.collectAsState()
    val lastResult by viewModel.lastResult.collectAsState()
    val realtimePreview by viewModel.realtimePreview.collectAsState()
    val isDegrees by viewModel.isDegrees.collectAsState()
    val scientificMemory by viewModel.scientificMemory.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section: Real-time Glass Screen Display Monitor
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.1f) // Fills remaining space dynamically with slightly more breathing room
                .glassPanel(cornerRadius = 24.dp, isDark = isDark)
                .background(
                    if (isDark) {
                        Brush.verticalGradient(listOf(Color(0xFF0F1014).copy(alpha = 0.4f), Color(0xFF040507).copy(alpha = 0.2f)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFFFFFDF9).copy(alpha = 0.6f), Color(0xFFF3EFE9).copy(alpha = 0.3f)))
                    }
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.End
        ) {
            // Status bar row: Deg/Rad indicators and Memory log
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Angle Mode Active Indicator Button
                Box(
                    modifier = Modifier
                        .clickable { viewModel.toggleAngleUnit() }
                        .glassPanel(cornerRadius = 10.dp, isDark = isDark, borderColorAlphaMultiplier = 1.5f)
                        .background(
                            if (isDark) Color(0xFFE5B57A).copy(alpha = 0.08f) else Color(0xFF8A6536).copy(alpha = 0.06f)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isDegrees) "DEG" else "RAD",
                        color = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 1.2.sp
                    )
                }

                // Memory active dot
                if (scientificMemory != 0.0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .glassPanel(cornerRadius = 8.dp, isDark = isDark)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFFE5B57A), RoundedCornerShape(3.dp))
                        )
                        Text(
                            text = "MEM ACTIVE",
                            color = if (isDark) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.5f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            // Input formula text view area
            Text(
                text = inputExpression.ifEmpty { "0" },
                color = if (isDark) Color.White.copy(alpha = 0.85f) else Color.DarkGray,
                fontSize = if (inputExpression.length > 25) 20.sp else 24.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.End,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                maxLines = 2
            )

            // Calculations Result Text OR Live Preview
            if (lastResult.isNotEmpty()) {
                Text(
                    text = lastResult,
                    color = when {
                        lastResult.startsWith("Error") -> Color(0xFFE25C5C)
                        isDark -> Color(0xFFE5B57A)
                        else -> Color(0xFF8A6536)
                    },
                    fontSize = if (lastResult.length > 15) 30.sp else 40.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calculator_result_text")
                )
            } else if (realtimePreview.isNotEmpty()) {
                Text(
                    text = "≈ $realtimePreview",
                    color = if (isDark) Color(0xFFE5B57A).copy(alpha = 0.55f) else Color(0xFF8A6536).copy(alpha = 0.55f),
                    fontSize = if (realtimePreview.length > 15) 24.sp else 28.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calculator_realtime_preview")
                )
            } else if (inputExpression.isNotEmpty()) {
                // Subtle divider space or empty line to preserve layout flow
                Spacer(modifier = Modifier.height(2.dp))
            }
        }

        // Section: Grid Layout Panel Keyboard
        val buttonRows = listOf(
            "sin", "cos", "tan", "log", "ln",
            "sqrt", "xʸ", "x²", "C", "⌫",
            "(", ")", "π", "e", "÷",
            "7", "8", "9", "M+", "×",
            "4", "5", "6", "M-", "-",
            "1", "2", "3", "MR", "+",
            "0", ".", "MC", "+/-", "="
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp) // Aesthetic padding since bottom bar is handled globally by MainScreen
        ) {
            items(buttonRows) { symbol ->
                CalculatorBtn(
                    symbol = symbol,
                    isDark = isDark,
                    onClick = {
                        if (symbol == "+/-") {
                            // Quick negated wrapper
                            val cur = inputExpression
                            if (cur.startsWith("-")) {
                                viewModel.onScientificButton("C")
                                viewModel.onScientificButton(cur.substring(1))
                            } else if (cur.isNotEmpty()) {
                                viewModel.onScientificButton("C")
                                viewModel.onScientificButton("-($cur)")
                            }
                        } else {
                            viewModel.onScientificButton(symbol)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun CalculatorBtn(
    symbol: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    // Elegant accentuating styling
    val isOperator = symbol in listOf("÷", "×", "-", "+", "=")
    val isScientific = symbol in listOf("sin", "cos", "tan", "log", "ln", "sqrt", "xʸ", "x²", "(", ")", "π", "e")
    val isClearFunc = symbol in listOf("C", "⌫")
    val isMemory = symbol in listOf("M+", "M-", "MR", "MC")

    val bgBrush = when {
        symbol == "=" -> Brush.horizontalGradient(listOf(Color(0xFFE5B57A), Color(0xFFC57C50)))
        isClearFunc -> Brush.linearGradient(
            listOf(
                Color(0xFFE25C5C).copy(alpha = 0.18f),
                Color(0xFFE25C5C).copy(alpha = 0.05f)
            )
        )
        isOperator -> Brush.linearGradient(
            listOf(
                if (isDark) Color(0xFFE5B57A).copy(alpha = 0.16f) else Color(0xFF8A6536).copy(alpha = 0.12f),
                if (isDark) Color(0xFFE5B57A).copy(alpha = 0.04f) else Color(0xFF8A6536).copy(alpha = 0.02f)
            )
        )
        isMemory -> Brush.linearGradient(
            listOf(
                if (isDark) Color(0xFF817C75).copy(alpha = 0.15f) else Color(0xFF9E958A).copy(alpha = 0.12f),
                if (isDark) Color(0xFF4E4A43).copy(alpha = 0.04f) else Color(0xFF8E8375).copy(alpha = 0.02f)
            )
        )
        else -> Brush.linearGradient(
            listOf(
                if (isDark) Color(0xFFFFFFFF).copy(alpha = 0.04f) else Color(0xFF000000).copy(alpha = 0.03f),
                if (isDark) Color(0xFFFFFFFF).copy(alpha = 0.01f) else Color(0xFF000000).copy(alpha = 0.01f)
            )
        )
    }

    val textColor = when {
        symbol == "=" -> if (isDark) Color(0xFF0A0B0E) else Color.White
        isClearFunc -> Color(0xFFE25C5C)
        isOperator -> if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536)
        isMemory -> if (isDark) Color(0xFFCEB8A2) else Color(0xFF6F5E4E)
        isScientific -> if (isDark) Color(0xFFAFA9A0) else Color(0xFF5D5346)
        else -> if (isDark) Color.White.copy(alpha = 0.95f) else Color(0xFF1B1B1F)
    }

    val finalModifier = Modifier
        .aspectRatio(1.22f)
        .testTag("calculator_btn_$symbol")
        .glassPanel(
            cornerRadius = 14.dp,
            isDark = isDark,
            borderColorAlphaMultiplier = if (isOperator || symbol == "=") 2.2f else 0.7f
        )
        .background(bgBrush, RoundedCornerShape(14.dp))
        .bounceClick { onClick() }

    Box(
        modifier = finalModifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = when (symbol) {
                "sqrt" -> "√"
                "x²" -> "x²"
                "x³" -> "x³"
                "xʸ" -> "xʸ"
                else -> symbol
            },
            color = textColor,
            fontSize = if (symbol.length > 2) 11.sp else 16.sp,
            fontWeight = if (isOperator || isMemory || symbol == "=" || isClearFunc || symbol in "0123456789.") FontWeight.SemiBold else FontWeight.Normal,
            fontFamily = FontFamily.SansSerif,
            textAlign = TextAlign.Center,
            letterSpacing = if (symbol.length > 1) 0.5.sp else 0.sp
        )
    }
}

