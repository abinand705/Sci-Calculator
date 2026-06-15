package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.ui.components.GlassmorphicBackground
import com.example.ui.components.glassPanel
import com.example.ui.components.bounceClick
import com.example.ui.viewmodel.CalculatorViewModel
import java.io.File
import kotlinx.coroutines.launch

@Composable
fun MainScreen(viewModel: CalculatorViewModel) {
    val activeScreen by viewModel.activeScreen.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()
    val pdfExportStatus by viewModel.pdfExportStatus.collectAsState()
    
    val context = LocalContext.current
    var showInfoDialog by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    GlassmorphicBackground(isDark = isDark) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(320.dp)
                        .padding(top = 16.dp, bottom = 16.dp, start = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassPanel(
                                cornerRadius = 24.dp,
                                isDark = isDark,
                                borderColorAlphaMultiplier = 1.3f,
                                glassAlphaMultiplier = 0.95f
                            )
                            .padding(20.dp)
                    ) {
                        // 1. Drawer Header Logo and Name
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Φ ",
                                color = Color(0xFFE5B57A),
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 28.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = "GEOMETRIC LUXE",
                                    color = if (isDark) Color.White.copy(alpha = 0.95f) else Color(0xFF1B1B1F),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    letterSpacing = 1.2.sp
                                )
                                Text(
                                    text = "Offline Workspace",
                                    color = Color.Gray.copy(alpha = 0.8f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(
                            color = (if (isDark) Color.White else Color.Black).copy(alpha = 0.08f),
                            thickness = 1.dp
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // 2. Main Sidebar Navigation Actions
                        Text(
                            text = "OFFLINE SERVICES",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFE5B57A).copy(alpha = 0.60f) else Color(0xFF8A6536).copy(alpha = 0.70f),
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        // Action: Program Guide
                        DrawerActionItem(
                            icon = Icons.Default.Info,
                            title = "Program Guide",
                            subtitle = "Quick reference guide & profiles",
                            isDark = isDark,
                            onClick = {
                                scope.launch { drawerState.close() }
                                showInfoDialog = true
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Action: Export PDF Report
                        DrawerActionItem(
                            icon = Icons.Default.PictureAsPdf,
                            title = "Export Report Sheet",
                            subtitle = "Download local log data as PDF",
                            isDark = isDark,
                            onClick = {
                                scope.launch { drawerState.close() }
                                viewModel.exportPdfReport(context)
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Action: Theme Shift Toggle
                        DrawerActionItem(
                            icon = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            title = if (isDark) "Switch Light Mode" else "Switch Dark Mode",
                            subtitle = "Toggle application theme contrast",
                            isDark = isDark,
                            onClick = {
                                scope.launch { drawerState.close() }
                                viewModel.toggleDarkMode()
                            }
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(
                            color = (if (isDark) Color.White else Color.Black).copy(alpha = 0.08f),
                            thickness = 1.dp
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // 3. User Community Support / Links Section
                        Text(
                            text = "COMMUNITY & SUPPORT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFE5B57A).copy(alpha = 0.60f) else Color(0xFF8A6536).copy(alpha = 0.70f),
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        // Community Mail: Feedback
                        DrawerActionItem(
                            icon = Icons.Default.Email,
                            title = "Send Developer Feedback",
                            subtitle = "Direct mail to specmatch",
                            isDark = isDark,
                            onClick = {
                                scope.launch { drawerState.close() }
                                sendFeedbackEmail(context)
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Developer Portfolio Support url
                        DrawerActionItem(
                            icon = Icons.Default.Launch,
                            title = "Official Support Portal",
                            subtitle = "Visit abinandes.vercel.app",
                            isDark = isDark,
                            onClick = {
                                scope.launch { drawerState.close() }
                                openSupportUrl(context)
                            }
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        // Footer Logo Branding
                        Text(
                            text = "SPEC MATCH PROJECT • VER 1.0.4",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray.copy(alpha = 0.5f),
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                // Section: Top Futuristic Header Navigation Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .glassPanel(cornerRadius = 16.dp, isDark = isDark)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Header Brand Title with Hamburger Menu Button
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                scope.launch { drawerState.open() }
                            },
                            modifier = Modifier.testTag("menu_drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Navigation Menu",
                                tint = if (isDark) Color(0xFFCEB8A2) else Color(0xFF5D3F28)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Φ",
                            color = Color(0xFFE5B57A),
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "GEOMETRIC LUXE",
                            color = if (isDark) Color.White.copy(alpha = 0.9f) else Color(0xFF1B1B1F),
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 14.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Section: Subview viewport wrapper (loads screen according to activeState)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                AnimatedContent(
                    targetState = activeScreen,
                    transitionSpec = {
                        val screenIndices = mapOf(
                            "SCIENTIFIC" to 0,
                            "GEOMETRY_3D" to 1,
                            "UNIT_CONVERSION" to 2,
                            "HISTORY" to 3
                        )
                        val fromIndex = screenIndices[initialState] ?: 0
                        val toIndex = screenIndices[targetState] ?: 0
                        
                        if (toIndex > fromIndex) {
                            (slideInHorizontally { width -> (width * 0.12f).toInt() } + fadeIn(animationSpec = tween(220))).togetherWith(
                                slideOutHorizontally { width -> -(width * 0.12f).toInt() } + fadeOut(animationSpec = tween(220))
                            )
                        } else {
                            (slideInHorizontally { width -> -(width * 0.12f).toInt() } + fadeIn(animationSpec = tween(220))).togetherWith(
                                slideOutHorizontally { width -> (width * 0.12f).toInt() } + fadeOut(animationSpec = tween(220))
                            )
                        }
                    },
                    label = "screen_transition"
                ) { targetScreen ->
                    when (targetScreen) {
                        "SCIENTIFIC" -> ScientificCalculatorView(viewModel = viewModel, isDark = isDark)
                        "GEOMETRY_3D" -> Geometry3DView(viewModel = viewModel, isDark = isDark)
                        "UNIT_CONVERSION" -> UnitConverterView(viewModel = viewModel, isDark = isDark)
                        "HISTORY" -> HistoryView(viewModel = viewModel, isDark = isDark)
                    }
                }
            }

            // Exclude bottom navigation bar height with dynamic system navigation bar insets to prevent collisions
            Spacer(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(98.dp)
            )
        }

        // Section: Bottom Futuristic Glass Floating Navigation bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .windowInsetsPadding(WindowInsets.navigationBars) // safe-drawing layout spacing
                .fillMaxWidth()
                .glassPanel(
                    cornerRadius = 24.dp,
                    isDark = isDark,
                    borderColorAlphaMultiplier = 1.6f,
                    glassAlphaMultiplier = 0.55f
                )
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    label = "Sci Keys",
                    icon = Icons.Default.Calculate,
                    isSelected = activeScreen == "SCIENTIFIC",
                    isDark = isDark,
                    onClick = { viewModel.setActiveScreen("SCIENTIFIC") },
                    tag = "nav_scientific"
                )

                BottomNavItem(
                    label = "3D Shapes",
                    icon = Icons.Default.ChangeHistory,
                    isSelected = activeScreen == "GEOMETRY_3D",
                    isDark = isDark,
                    onClick = { viewModel.setActiveScreen("GEOMETRY_3D") },
                    tag = "nav_geometry_3d"
                )

                BottomNavItem(
                    label = "Units",
                    icon = Icons.Default.Autorenew,
                    isSelected = activeScreen == "UNIT_CONVERSION",
                    isDark = isDark,
                    onClick = { viewModel.setActiveScreen("UNIT_CONVERSION") },
                    tag = "nav_unit_conversion"
                )

                BottomNavItem(
                    label = "Logs",
                    icon = Icons.Default.History,
                    isSelected = activeScreen == "HISTORY",
                    isDark = isDark,
                    onClick = { viewModel.setActiveScreen("HISTORY") },
                    tag = "nav_history"
                )
            }
        }

        // Dialog popup: PDF EXPORTS PROGRESS & RESOLUTION
        if (pdfExportStatus != null) {
            AlertDialog(
                onDismissRequest = { viewModel.clearPdfStatus() },
                confirmButton = {
                    if (pdfExportStatus?.startsWith("SUCCESS:") == true) {
                        Button(
                            onClick = {
                                val path = pdfExportStatus?.substringAfter("SUCCESS: ") ?: ""
                                sharePdf(context, path)
                                viewModel.clearPdfStatus()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536))
                        ) {
                            Text("SHARE REPORT", color = if (isDark) Color(0xFF0F1014) else Color.White)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.clearPdfStatus() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                        ) {
                            Text("CLOSE", color = Color.White)
                        }
                    }
                },
                title = {
                    Text(
                        text = "PDF TRANSACTION SERVICES",
                        color = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        when {
                            pdfExportStatus == "GENERATING" -> {
                                Text(
                                    "Rendering and compiling vector charts, 3D projections, and transaction histories into standard offline PDF sheet...",
                                    color = if (isDark) Color.LightGray else Color.DarkGray,
                                    fontSize = 13.sp
                                )
                                LinearProgressIndicator(
                                    color = Color(0xFFE5B57A),
                                    trackColor = Color.Gray.copy(alpha = 0.2f),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            pdfExportStatus?.startsWith("SUCCESS:") == true -> {
                                val filename = pdfExportStatus?.substringAfterLast("/") ?: "Report.pdf"
                                Text(
                                    "Document compiled successfully!\n\nFile: $filename\n\nSaved securely inside your device files directory. Share it to open or print instantly.",
                                    color = if (isDark) Color.LightGray else Color.DarkGray,
                                    fontSize = 13.sp
                                )
                            }
                            else -> {
                                Text(
                                    "Verification failed during document compiling. Check file storage descriptors on your platform.",
                                    color = Color(0xFFE25C5C),
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                },
                modifier = Modifier.glassPanel(cornerRadius = 24.dp, isDark = isDark),
                containerColor = if (isDark) Color(0xFF101116) else Color(0xFFF3F5FA)
            )
        }

        // Info guide Dialog modal
        if (showInfoDialog) {
            AlertDialog(
                onDismissRequest = { showInfoDialog = false },
                confirmButton = {
                    Button(
                        onClick = { showInfoDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536))
                    ) {
                        Text("PROCEED", color = if (isDark) Color(0xFF0F1014) else Color.White)
                    }
                },
                title = {
                    Text(
                        text = "GEOMETRIC LUXE PROFILE",
                        color = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 1.sp
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "• 3D Shapes Viewport: Slide or drag shapes directly with your fingertips to manipulate space rotation on the fly.",
                            fontSize = 12.sp,
                            color = if (isDark) Color.LightGray else Color.DarkGray
                        )
                        Text(
                            text = "• Scientific Calculator Parser: Evaluation maps brackets, trig functions, powers, and decimals. Switch DEG/RAD in the display box.",
                            fontSize = 12.sp,
                            color = if (isDark) Color.LightGray else Color.DarkGray
                        )
                        Text(
                            text = "• Unit Converter engine: Converts mass, length, areas, speeds, speed indices, temperatures, and volumes instantly.",
                            fontSize = 12.sp,
                            color = if (isDark) Color.LightGray else Color.DarkGray
                        )
                        Text(
                            text = "• Transaction Reports: Press the PDF sign at the topmost header to render visual specifications and system history logs.",
                            fontSize = 12.sp,
                            color = if (isDark) Color.LightGray else Color.DarkGray
                        )
                    }
                },
                modifier = Modifier.glassPanel(cornerRadius = 24.dp, isDark = isDark),
                containerColor = if (isDark) Color(0xFF101116) else Color(0xFFF3F5FA)
            )
        }
        } // ModalNavigationDrawer end
    } // GlassmorphicBackground end
}

@Composable
fun DrawerActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .bounceClick { onClick() }
            .background((if (isDark) Color.White else Color.Black).copy(alpha = 0.03f))
            .border(
                width = 1.dp,
                color = (if (isDark) Color.White else Color.Black).copy(alpha = 0.05f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    if (isDark) Color(0xFF1B1C22) else Color(0xFFEFECE5),
                    RoundedCornerShape(14.dp)
                )
                .border(
                    width = 1.dp,
                    color = (if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536)).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = if (isDark) Color.White.copy(alpha = 0.9f) else Color(0xFF1B1B1F),
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 0.3.sp
            )
            Text(
                text = subtitle,
                color = Color.Gray.copy(alpha = 0.8f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

private fun sendFeedbackEmail(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf("specmatch.project@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, "Geometric Luxe Feedback / Bug Report")
            putExtra(Intent.EXTRA_TEXT, "Hello team,\n\n[Write your feedback here]")
        }
        context.startActivity(Intent.createChooser(intent, "Send feedback email"))
    } catch (e: Exception) {
        Toast.makeText(context, "No email app found on device", Toast.LENGTH_SHORT).show()
    }
}

private fun openSupportUrl(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://abinandes.vercel.app/"))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "No web browser found on device", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun BottomNavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .bounceClick { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) {
                if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536)
            } else {
                Color.Gray.copy(alpha = 0.6f)
            },
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isSelected) {
                if (isDark) Color(0xFFE5B57A) else Color(0xFF8A6536)
            } else {
                Color.Gray.copy(alpha = 0.6f)
            },
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 0.5.sp
        )
    }
}

// Safely invoke Android Share Intent for exported PDF report
private fun sharePdf(context: Context, path: String) {
    try {
        val file = File(path)
        if (!file.exists()) {
            Toast.makeText(context, "Report file not found.", Toast.LENGTH_SHORT).show()
            return
        }

        // Setup FileProvider URI to safely share files on modern levels
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(Intent.createChooser(intent, "Share Geometric Report"))
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Sharing failed: " + e.message, Toast.LENGTH_LONG).show()
    }
}
