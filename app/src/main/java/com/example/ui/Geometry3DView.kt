package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.math.GeometryShape
import com.example.ui.components.glassPanel
import com.example.ui.components.bounceClick
import com.example.ui.viewmodel.CalculatorViewModel
import java.util.Locale
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Geometry3DView(
    viewModel: CalculatorViewModel,
    isDark: Boolean
) {
    val activeShape by viewModel.activeShape.collectAsState()
    val shapeInputValues by viewModel.shapeInputValues.collectAsState()
    val volumeResult by viewModel.volumeResult.collectAsState()
    val surfaceAreaResult by viewModel.surfaceAreaResult.collectAsState()
    
    val pitchState = viewModel.pitch.collectAsState()
    val yawState = viewModel.yaw.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        // Section: Shape selector
        item {
            Text(
                text = "SELECT 3D GEOMETRIC SOLID",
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
                items(viewModel.availableShapes) { shape ->
                    val isSelected = activeShape.name == shape.name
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
                            .bounceClick { viewModel.onShapeSelected(shape) }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shape.name,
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

        // Section: 3D Render Canvas with drag controls
        item {
            Shape3DRenderer(
                activeShape = activeShape,
                pitchState = pitchState,
                yawState = yawState,
                isDark = isDark,
                onDrag = { dx, dy -> viewModel.update3DRotations(dx, dy) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .glassPanel(cornerRadius = 24.dp, isDark = isDark)
            )
        }

        // Section: Real-time Output metrics card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassPanel(cornerRadius = 20.dp, isDark = isDark)
                    .padding(16.dp)
            ) {
                Text(
                    text = activeShape.name.uppercase() + " METRICS",
                    color = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Volume",
                            color = if (isDark) Color.LightGray.copy(alpha = 0.7f) else Color.Gray,
                            fontSize = 12.sp
                        )
                        Text(
                            text = String.format(Locale.US, "%.5f", volumeResult),
                            color = if (isDark) Color(0xFFE2D6CB) else Color(0xFF1B1B1F),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = activeShape.formulaVolume,
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Surface Area",
                            color = if (isDark) Color.LightGray.copy(alpha = 0.7f) else Color.Gray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = String.format(Locale.US, "%.5f", surfaceAreaResult),
                            color = if (isDark) Color(0xFFE2D6CB) else Color(0xFF1B1B1F),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = activeShape.formulaSurface,
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.End
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .glassPanel(cornerRadius = 12.dp, isDark = isDark)
                        .background(if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.04f))
                        .clip(RoundedCornerShape(12.dp))
                        .bounceClick { viewModel.saveGeometryToHistory() },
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
                            text = "SAVE CALCULATION TO HISTORY",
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

        // Section: Description of shape
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassPanel(cornerRadius = 16.dp, isDark = isDark)
                    .padding(14.dp)
            ) {
                Text(
                    text = "SPECIFICATIONS & PARAMETERS",
                    color = if (isDark) Color.White.copy(alpha = 0.5f) else Color.DarkGray.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = activeShape.description,
                    color = if (isDark) Color.LightGray else Color.DarkGray,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        // Section: Dimension inputs slider control card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassPanel(cornerRadius = 20.dp, isDark = isDark)
                    .padding(16.dp)
            ) {
                Text(
                    text = "FINE-TUNE DIMENSIONS",
                    color = if (isDark) Color.White else Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val inputs = activeShape.getInputs()
                inputs.forEach { inputSpec ->
                    val currentValue = shapeInputValues[inputSpec.key] ?: inputSpec.defaultValue

                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = inputSpec.label,
                                color = if (isDark) Color.LightGray else Color.DarkGray,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f", currentValue),
                                color = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                        }

                        Slider(
                            value = currentValue.toFloat(),
                            onValueChange = { newValue ->
                                viewModel.onShapeInputValueChanged(inputSpec.key, newValue.toDouble())
                            },
                            valueRange = inputSpec.min.toFloat()..inputSpec.max.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                                activeTrackColor = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                                inactiveTrackColor = if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Shape3DRenderer(
    activeShape: GeometryShape,
    pitchState: State<Float>,
    yawState: State<Float>,
    isDark: Boolean,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val pitch by pitchState
    val yaw by yawState

    Box(
        modifier = modifier
            .pointerInput(activeShape) { // Reload detector scope when shape changes
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
    ) {
        // Interactive helper tip
        Text(
            text = "SWIPE TO ROTATE SOLID PERIMETER",
            color = if (isDark) Color(0xFFE5B57A).copy(alpha = 0.4f) else Color(0xFF8A6536).copy(alpha = 0.5f),
            fontSize = 9.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
        )

        // Generate and remember the mesh once per shape/metrics change
        val mesh = remember(activeShape) { activeShape.generateMesh() }

        // The 3D Perspective Vector Projection Render Mesh
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val centerX = canvasWidth / 2f
            val centerY = canvasHeight / 2f
            // Bound viewport size comfortably
            val scale = min(canvasWidth, canvasHeight) * 0.28f

            try {
                val (vertices, edges) = mesh
                
                // Apply pitch (rotation around X) and yaw (rotation around Y)
                val rotated = vertices.map { vertex ->
                    vertex.rotateX(pitch).rotateY(yaw)
                }

                // Connect and Draw vector wires
                edges.forEach { edge ->
                    // Ensure indices are in safe bounds
                    if (edge.u < rotated.size && edge.v < rotated.size) {
                        val u = rotated[edge.u]
                        val v = rotated[edge.v]

                        // Perspective equation factor 'd' representing distance from viewer camera
                        val d = 11.0f
                        val scaleU = scale * (d / (u.z + d))
                        val scaleV = scale * (d / (v.z + d))

                        val x1 = u.x * scaleU + centerX
                        val y1 = u.y * scaleU + centerY
                        val x2 = v.x * scaleV + centerX
                        val y2 = v.y * scaleV + centerY

                        // Depth cueing: lines closer to viewer (negative/positive depth) are brighter
                        val zAvg = (u.z + v.z) / 2.0f
                        val normalizedZ = ((zAvg + 8f) / 16f).coerceIn(0f, 1f)
                        
                        val edgeColor = if (isDark) {
                            Color(0xFFE5B57A).copy(alpha = 0.25f + 0.75f * normalizedZ)
                        } else {
                            Color(0xFF8A6536).copy(alpha = 0.15f + 0.85f * normalizedZ)
                        }

                        drawLine(
                            color = edgeColor,
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = (1.5f + (1.5f * normalizedZ)).dp.toPx()
                        )
                    }
                }

                // Draw vertex glowing dots
                rotated.forEach { u ->
                    val d = 11.0f
                    val scaleU = scale * (d / (u.z + d))
                    val x1 = u.x * scaleU + centerX
                    val y1 = u.y * scaleU + centerY

                    val dotColor = Color(0xFFC57C50).copy(alpha = if (isDark) 0.95f else 0.8f)
                    drawCircle(
                        color = dotColor,
                        radius = 3.2.dp.toPx(),
                        center = Offset(x1, y1)
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
