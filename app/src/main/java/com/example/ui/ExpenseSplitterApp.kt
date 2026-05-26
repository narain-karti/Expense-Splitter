package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.*
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.flow.flowOf
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput

import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import androidx.activity.result.PickVisualMediaRequest
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import android.net.Uri
import android.content.Context
import android.content.Intent

// --- Navigation Routes ---
object Routes {
    const val HOME = "home"
    const val SPACES = "spaces"
    const val ADD_EXPENSE = "add_expense"
    const val TOOLS = "tools"
    const val PROFILE = "profile"
    const val CATEGORY_MANAGER = "category_manager"
    const val BUDGET_MANAGER = "budget_manager"
    const val RECURRING_MANAGER = "recurring_manager"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseSplitterApp(viewModel: ExpenseViewModel, isDarkTheme: Boolean = true, onThemeToggle: () -> Unit = {}) {
    val navController = rememberNavController()
    val activeUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val currentRoute = remember { mutableStateOf(Routes.HOME) }
    
    // Switch Profile Dialog state
    var showSwitchProfileDialog by remember { mutableStateOf(false) }
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background, // Rich atmospheric depth
                        MaterialTheme.colorScheme.background  // True deep dark black
                    )
                )
            )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "⚡",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SPLITIFY",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                letterSpacing = 2.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),
                    actions = {
                        IconButton(onClick = onThemeToggle) {
                            Text(
                                text = if (isDarkTheme) "�" else "??",
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        // Active user avatar at top right
                        activeUser?.let { user ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                    .clickable { showSwitchProfileDialog = true }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("top_profile_badge")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                ) {
                                    Text(
                                        text = user.name.take(1).uppercase(),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = user.name,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Switch User",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                )
            },
            bottomBar = {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), thickness = 1.dp)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        tonalElevation = 0.dp,
                        modifier = Modifier.testTag("bottom_nav")
                    ) {
                    val items = listOf(
                        NavigationItem("Home", Routes.HOME, Icons.Default.Home, "home_tab"),
                        NavigationItem("Spaces", Routes.SPACES, Icons.Default.Group, "spaces_tab"),
                        NavigationItem("Add", Routes.ADD_EXPENSE, Icons.Default.AddCircle, "add_tab"),
                        NavigationItem("Tools", Routes.TOOLS, Icons.Default.Calculate, "tools_tab"),
                        NavigationItem("Profile", Routes.PROFILE, Icons.Default.Person, "profile_tab")
                    )

                    items.forEach { item ->
                        val selected = currentRoute.value == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute.value != item.route) {
                                    currentRoute.value = item.route
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(if (selected) 24.dp else 22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
                }
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier.padding(innerPadding)
            ) {
            composable(Routes.HOME) {
                HomeScreen(viewModel, onNavigateToSpace = { spaceId ->
                    viewModel.selectSpace(spaceId)
                    currentRoute.value = Routes.SPACES
                    navController.navigate(Routes.SPACES)
                })
            }
            composable(Routes.SPACES) {
                SpacesScreen(viewModel)
            }
            composable(Routes.ADD_EXPENSE) {
                AddExpenseScreen(viewModel, onSaved = {
                    currentRoute.value = Routes.HOME
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                })
            }
            composable(Routes.TOOLS) {
                ToolsScreen(
                    viewModel = viewModel,
                    onNavigateToAddExpense = {
                        currentRoute.value = Routes.ADD_EXPENSE
                        navController.navigate(Routes.ADD_EXPENSE) {
                            popUpTo(Routes.TOOLS) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    viewModel = viewModel,
                    onNavigateToCategoryManager = { navController.navigate(Routes.CATEGORY_MANAGER) },
                    onNavigateToBudgetManager = { navController.navigate(Routes.BUDGET_MANAGER) },
                    onNavigateToSubscriptionManager = { navController.navigate(Routes.RECURRING_MANAGER) }
                )
            }
            composable(Routes.CATEGORY_MANAGER) {
                CategoryManagerScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.BUDGET_MANAGER) {
                BudgetManagerScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.RECURRING_MANAGER) {
                SubscriptionManagerScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }

    // switch user dialog
    if (showSwitchProfileDialog) {
        Dialog(onDismissRequest = { showSwitchProfileDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Switch Active User",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 240.dp)
                    ) {
                        items(allUsers) { user ->
                            val isCurrent = user.id == activeUser?.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                    .clickable {
                                        viewModel.selectCurrentUser(user.id)
                                        showSwitchProfileDialog = false
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                ) {
                                    Text(
                                        text = user.name.take(1).uppercase(),
                                        color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = user.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                    Text(text = user.email, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                }
                                if (isCurrent) {
                                    Spacer(modifier = Modifier.weight(1f))
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Active",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = { showSwitchProfileDialog = false }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
    }
}

data class NavigationItem(
    val label: String,
    val route: String,
    val icon: ImageVector,
    val testTag: String
)

// --- HOME SCREEN ---
@Composable
fun HomeScreen(viewModel: ExpenseViewModel, onNavigateToSpace: (Long) -> Unit) {
    val activeUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val spaces by viewModel.allSpaces.collectAsStateWithLifecycle()
    val expenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val memberships by viewModel.allSpaceMembers.collectAsStateWithLifecycle()
    val overallBalance by viewModel.overallUserBalance.collectAsStateWithLifecycle()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Welcome back,",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = activeUser?.name ?: "Guest",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.testTag("user_welcome_text")
                    )
                }
                
                // Exquisite active date status widget
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "MAY",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "24",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Total Balance component at the top showing "Who owes you" (neon green) and "Who you owe" (soft orange)
        item(span = { GridItemSpan(2) }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            )
                        )
                    )
                    .testTag("balance_summary_card")
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "NET POSITION",
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.5.sp
                            )
                            val isPositive = overallBalance.netBalance >= -0.01
                            Text(
                                text = if (isPositive) "You are owed overall" else "You owe overall",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = if (overallBalance.netBalance >= 0.0) {
                                "+₹${String.format(Locale.US, "%.2f", overallBalance.netBalance)}"
                            } else {
                                "-₹${String.format(Locale.US, "%.2f", kotlin.math.abs(overallBalance.netBalance))}"
                            },
                            color = if (overallBalance.netBalance >= 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Who owes you widget - Neon Green
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "WHO OWES YOU",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "₹${String.format(Locale.US, "%.2f", overallBalance.totalOwedToYou)}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    modifier = Modifier.testTag("total_owed_to_you_text")
                                )
                            }
                        }

                        // Who you owe widget - Soft Orange
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "WHO YOU OWE",
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "₹${String.format(Locale.US, "%.2f", overallBalance.totalYouOwe)}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    modifier = Modifier.testTag("total_you_owe_text")
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Budget Progress Section ---
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Budget Progress (May 2026)",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item(span = { GridItemSpan(2) }) {
            val budgets by viewModel.allBudgets.collectAsStateWithLifecycle()
            val currentMonthYear = "05/2026"
            val calendar = remember { Calendar.getInstance() }
            val currentMonthExpenses = remember(expenses) {
                expenses.filter { exp ->
                    calendar.timeInMillis = exp.date
                    val m = calendar.get(Calendar.MONTH) + 1
                    val y = calendar.get(Calendar.YEAR)
                    val formatted = String.format(Locale.US, "%02d/%04d", m, y)
                    formatted == currentMonthYear
                }
            }

            if (budgets.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("No limits set yet. Add limits in Profile Settings!", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("budget_progress_row")
                ) {
                    items(budgets) { budget ->
                        val label = if (budget.isGlobal) "Global" else budget.categoryName ?: "Other"
                        val totalSpent = if (budget.isGlobal) {
                            currentMonthExpenses.sumOf { it.amount }
                        } else {
                            currentMonthExpenses.filter { it.category.lowercase() == (budget.categoryName?.lowercase() ?: "") }.sumOf { it.amount }
                        }
                        val limit = budget.limitAmount
                        val fraction = if (limit > 0.0) (totalSpent / limit).coerceIn(0.0, 1.0) else 0.0
                        val percentage = (fraction * 100).toInt()
                        
                        val isHigh = fraction >= 0.8
                        val progressColor = if (isHigh) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, progressColor.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .width(140.dp)
                                .testTag("budget_card_${label}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Box(contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        progress = fraction.toFloat(),
                                        color = progressColor,
                                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        strokeWidth = 5.dp,
                                        modifier = Modifier.size(54.dp)
                                    )
                                    Text(
                                        text = "$percentage%",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "₹${String.format(Locale.US, "%.0f", totalSpent)} / $${String.format(Locale.US, "%.0f", limit)}",
                                    color = if (isHigh) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section header for "Active Spaces"
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Active Spaces",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${spaces.size} Groups",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Active Spaces List Grid
        if (spaces.isEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp)
                ) {
                    Text(
                        text = "No spaces registered yet. Head to Spaces to create one!",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            items(spaces) { space ->
                val spaceExpenses = expenses.filter { it.spaceId == space.id }
                val spaceMemberIds = memberships.filter { it.spaceId == space.id }.map { it.userId }
                val spaceMembers = allUsers.filter { it.id in spaceMemberIds }
                val totalSpent = spaceExpenses.sumOf { it.amount }

                SpaceCard(
                    space = space,
                    totalSpent = totalSpent,
                    members = spaceMembers,
                    onClick = { onNavigateToSpace(space.id) }
                )
            }
        }
    }
}

@Composable
fun SpaceCard(
    space: Space,
    totalSpent: Double,
    members: List<User>,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .clickable { onClick() }
            .testTag("home_space_card_${space.id}")
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = space.name,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = space.description,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Overlapping avatars
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    members.take(3).forEachIndexed { index, user ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .offset(x = if (index > 0) (-8 * index).dp else 0.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        ) {
                            Text(
                                text = user.name.take(1).uppercase(),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    if (members.size > 3) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .offset(x = (-8 * 3).dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        ) {
                            Text(
                                text = "+${members.size - 3}",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Spent Information
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total Spent",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "₹${String.format(Locale.US, "%.1f", totalSpent)}",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

// --- SPACES SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpacesScreen(viewModel: ExpenseViewModel) {
    val spaces by viewModel.allSpaces.collectAsStateWithLifecycle()
    val activeSpaceId by viewModel.activeSpaceId.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()

    var showCreateSpaceDialog by remember { mutableStateOf(false) }
    var showCameraScanner by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (isGranted) {
            showCameraScanner = true
        } else {
            Toast.makeText(context, "Camera permission is required to scan QR codes.", Toast.LENGTH_LONG).show()
        }
    }

    if (showCameraScanner) {
        var isProcessing by remember { mutableStateOf(false) }
        CameraScannerView(
            onQRCodeScanned = { code ->
                if (!isProcessing) {
                    isProcessing = true
                    try {
                        val decompressed = decompressString(code)
                        val payload = sharingJson.decodeFromString(SharedSpacePayload.serializer(), decompressed)
                        viewModel.importSharedSpace(payload) { success ->
                            isProcessing = false
                            if (success) {
                                Toast.makeText(context, "Space '${payload.spaceName}' imported successfully!", Toast.LENGTH_LONG).show()
                                showCameraScanner = false
                            } else {
                                Toast.makeText(context, "Failed to import space.", Toast.LENGTH_LONG).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        isProcessing = false
                        Toast.makeText(context, "Invalid QR Code or corrupted data.", Toast.LENGTH_LONG).show()
                    }
                }
            },
            onClose = {
                showCameraScanner = false
            }
        )
    } else if (activeSpaceId != null) {
        // Render Detail View
        SpaceDetailScreen(viewModel)
    } else {
        // Render List of Spaces
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showCreateSpaceDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("create_space_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Create Group")
                }
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Expense Split Spaces",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        IconButton(
                            onClick = {
                                if (hasCameraPermission) {
                                    showCameraScanner = true
                                } else {
                                    cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), CircleShape)
                                .testTag("scan_to_join_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan to Join",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (spaces.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = "",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No spaces setup yet.",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Create a space (e.g. flatmates, trip) using the + button to start sharing bills!",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 24.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(spaces) { space ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.surface,
                                            MaterialTheme.colorScheme.surface
                                        )
                                    )
                                )
                                .clickable { viewModel.selectSpace(space.id) }
                                .testTag("space_item_${space.id}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = space.name,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteSpace(space) },
                                        modifier = Modifier.testTag("delete_space_${space.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Space",
                                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Text(
                                    text = space.description,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.People,
                                        contentDescription = "Members",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "View details and settlement plans",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // dialog to create a space
    if (showCreateSpaceDialog) {
        var spaceName by remember { mutableStateOf("") }
        var spaceDesc by remember { mutableStateOf("") }
        val selectedUserIds = remember { mutableStateListOf<Long>() }

        Dialog(onDismissRequest = { showCreateSpaceDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Create New Space",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = spaceName,
                        onValueChange = { spaceName = it },
                        label = { Text("Space Name (e.g., Flatmates)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_space_name_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = spaceDesc,
                        onValueChange = { spaceDesc = it },
                        label = { Text("Description") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Select Members:",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    LazyColumn(
                        modifier = Modifier.height(120.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(allUsers) { user ->
                            val isChecked = selectedUserIds.contains(user.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        if (isChecked) selectedUserIds.remove(user.id)
                                        else selectedUserIds.add(user.id)
                                    }
                                    .padding(vertical = 4.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = {
                                        if (isChecked) selectedUserIds.remove(user.id)
                                        else selectedUserIds.add(user.id)
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = user.name, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showCreateSpaceDialog = false }) {
                            Text("Cancel", color = MaterialTheme.colorScheme.secondary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (spaceName.isNotBlank() && selectedUserIds.isNotEmpty()) {
                                    viewModel.createSpace(spaceName, spaceDesc, selectedUserIds)
                                    showCreateSpaceDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("submit_space_button")
                        ) {
                            Text("Create", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- SPACE DETAIL SCREEN ---
@Composable
fun SpaceDetailScreen(viewModel: ExpenseViewModel) {
    val space by viewModel.activeSpace.collectAsStateWithLifecycle()
    val members by viewModel.activeSpaceMembers.collectAsStateWithLifecycle()
    val expenses by viewModel.activeSpaceExpenses.collectAsStateWithLifecycle()
    val balances by viewModel.activeSpaceBalances.collectAsStateWithLifecycle()
    val transactions by viewModel.activeSpaceSettlementTransactions.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableStateOf(0) }
    var showShareDialog by remember { mutableStateOf(false) }

    if (showShareDialog && space != null) {
        ShareSpaceDialog(
            spaceId = space!!.id,
            viewModel = viewModel,
            onDismiss = { showShareDialog = false }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Back Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = { viewModel.selectSpace(null) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                        .testTag("back_to_spaces")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = space?.name ?: "Loading...",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            letterSpacing = 0.5.sp
                        )
                        if (space != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = { showShareDialog = true },
                                modifier = Modifier.size(28.dp).testTag("share_space_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share Space",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = space?.description ?: "",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // High-end Total Spent indicator
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "TOTAL SPENT",
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                val totalSpentValue = expenses.sumOf { it.amount }
                Text(
                    text = "₹${String.format(Locale.US, "%.2f", totalSpentValue)}",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = { Text("Expenses", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = { Text("Balances & Settlement", fontWeight = FontWeight.Bold) }
            )
        }

        when (selectedTabIndex) {
            0 -> SpaceExpensesTab(expenses, members, viewModel)
            1 -> SpaceBalancesTab(balances, transactions, viewModel)
        }
    }
}

data class ChartPoint(
    val xLabel: String,
    val date: Long,
    val value: Float
)

@Composable
fun ExpensesOverTimeChart(
    expenses: List<Expense>,
    modifier: Modifier = Modifier
) {
    if (expenses.isEmpty()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
            modifier = modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "Chart updates as expenses are added.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        return
    }

    // Sort chronologically
    val sortedExpenses = remember(expenses) {
        expenses.sortedBy { it.date }
    }

    // Calculate cumulative sums
    val chartPoints = remember(sortedExpenses) {
        var cumul = 0.0
        val pts = ArrayList<ChartPoint>()
        if (sortedExpenses.isNotEmpty()) {
            val firstDate = sortedExpenses.first().date
            pts.add(ChartPoint("Start", firstDate - 24 * 3600 * 1000, 0f))
        }
        for (exp in sortedExpenses) {
            cumul += exp.amount
            pts.add(ChartPoint(
                xLabel = SimpleDateFormat("MMM d", Locale.US).format(Date(exp.date)),
                date = exp.date,
                value = cumul.toFloat()
            ))
        }
        pts
    }

    val minDate = chartPoints.first().date
    val maxDate = chartPoints.last().date
    val rangeDate = if (maxDate == minDate) 1L else maxDate - minDate

    val maxValue = chartPoints.maxOf { it.value }
    val yMax = if (maxValue == 0f) 100f else maxValue * 1.15f // 15% top padding

    // Hold internal interaction states
    var touchX by remember { mutableStateOf<Float?>(null) }
    var activeIdx by remember { mutableStateOf<Int?>(null) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CUMULATIVE EXPENSES OVER TIME",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    
                    val currentVal = if (activeIdx != null && activeIdx!! < chartPoints.size) {
                        chartPoints[activeIdx!!].value
                    } else {
                        maxValue
                    }
                    val currentDate = if (activeIdx != null && activeIdx!! < chartPoints.size) {
                        SimpleDateFormat("MMMM d • h:mm a", Locale.US).format(Date(chartPoints[activeIdx!!].date))
                    } else {
                        "Interactive Chart"
                    }
                    
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "₹${String.format(Locale.US, "%.2f", currentVal)}",
                            color = MaterialTheme.colorScheme.primary, // Neon Green
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentDate,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .pointerInput(chartPoints) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull()
                                if (change != null) {
                                    if (change.pressed) {
                                        touchX = change.position.x
                                        change.consume()
                                    } else {
                                        touchX = null
                                        activeIdx = null
                                    }
                                }
                            }
                        }
                    }
            ) {
                val chartGridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                val chartPrimaryColor = MaterialTheme.colorScheme.primary
                val chartPrimaryFill = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                val chartPrimaryFillEnd = MaterialTheme.colorScheme.primary.copy(alpha = 0.01f)
                val chartCrosshairColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                val chartHaloColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                val chartDotColor = MaterialTheme.colorScheme.onSurface
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    
                    val computedPoints = chartPoints.map { pt ->
                        val fx = (pt.date - minDate).toFloat() / rangeDate.toFloat()
                        val fy = pt.value / yMax
                        Offset(
                            x = fx * w,
                            y = h - (fy * h)
                        )
                    }

                    // Background grid
                    val gridLinePaint = chartGridColor
                    for (scale in listOf(0.25f, 0.5f, 0.75f)) {
                        drawLine(
                            color = gridLinePaint,
                            start = Offset(0f, h * scale),
                            end = Offset(w, h * scale),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    if (computedPoints.isNotEmpty()) {
                        val strokePath = Path()
                        val fillPath = Path()

                        strokePath.moveTo(computedPoints.first().x, computedPoints.first().y)
                        fillPath.moveTo(computedPoints.first().x, computedPoints.first().y)

                        if (computedPoints.size < 3) {
                            for (p in computedPoints) {
                                strokePath.lineTo(p.x, p.y)
                                fillPath.lineTo(p.x, p.y)
                            }
                        } else {
                            for (i in 1 until computedPoints.size) {
                                val p0 = computedPoints[i - 1]
                                val p1 = computedPoints[i]
                                val cx1 = p0.x + (p1.x - p0.x) * 0.45f
                                val cy1 = p0.y
                                val cx2 = p0.x + (p1.x - p0.x) * 0.55f
                                val cy2 = p1.y
                                strokePath.cubicTo(cx1, cy1, cx2, cy2, p1.x, p1.y)
                                fillPath.cubicTo(cx1, cy1, cx2, cy2, p1.x, p1.y)
                            }
                        }

                        fillPath.lineTo(computedPoints.last().x, h)
                        fillPath.lineTo(computedPoints.first().x, h)
                        fillPath.close()

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    chartPrimaryFill, 
                                    chartPrimaryFillEnd, 
                                    Color.Transparent
                                )
                            )
                        )

                        drawPath(
                            path = strokePath,
                            color = chartPrimaryColor,
                            style = Stroke(
                                width = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        )

                        val currentTouchX = touchX
                        if (currentTouchX != null) {
                            val idx = computedPoints.indices.minByOrNull {
                                kotlin.math.abs(computedPoints[it].x - currentTouchX)
                            } ?: 0
                            activeIdx = idx

                            val intersect = computedPoints[idx]

                            drawLine(
                                color = chartCrosshairColor,
                                start = Offset(intersect.x, 0f),
                                end = Offset(intersect.x, h),
                                strokeWidth = 1.dp.toPx()
                            )

                            drawCircle(
                                color = chartHaloColor,
                                radius = 10.dp.toPx(),
                                center = intersect
                            )

                            drawCircle(
                                color = chartPrimaryColor,
                                radius = 5.dp.toPx(),
                                center = intersect
                            )

                            drawCircle(
                                color = chartDotColor,
                                radius = 2.dp.toPx(),
                                center = intersect
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = chartPoints.first().xLabel,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = chartPoints.last().xLabel,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ExpenseRow(
    expense: Expense,
    members: List<User>,
    onDelete: () -> Unit
) {
    val payer = members.find { it.id == expense.paidById }
    val formattedDate = remember(expense.date) {
        val sdf = SimpleDateFormat("MMM d, yyyy • hh:mm a", Locale.US)
        sdf.format(Date(expense.date))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (expense.category == "Settlement") {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                            .border(
                                1.dp,
                                if (expense.category == "Settlement") MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        val icon = when (expense.category) {
                            "Groceries" -> Icons.Default.ShoppingCart
                            "Transport" -> Icons.Default.DirectionsCar
                            "Settlement" -> Icons.Default.Check
                            else -> Icons.Default.Receipt
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = expense.category,
                            tint = if (expense.category == "Settlement") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = expense.description,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$formattedDate • by ${payer?.name ?: "Unknown"}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "₹${String.format(Locale.US, "%.2f", expense.amount)}",
                        color = if (expense.category == "Settlement") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Red.copy(alpha = 0.05f))
                            .border(1.dp, Color.Red.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Expense",
                            tint = Color.Red.copy(alpha = 0.8f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            if (!expense.attachmentUris.isNullOrEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 72.dp, end = 14.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    expense.attachmentUris.forEach { uriStr ->
                        var isExpanded by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .clickable { isExpanded = true }
                        ) {
                            AsyncImage(
                                model = uriStr,
                                contentDescription = "Receipt Attachment",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        if (isExpanded) {
                            Dialog(onDismissRequest = { isExpanded = false }) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Receipt Attachment", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            IconButton(onClick = { isExpanded = false }, modifier = Modifier.size(28.dp)) {
                                                Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        AsyncImage(
                                            model = uriStr,
                                            contentDescription = "Receipt Detail",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = 420.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpaceExpensesTab(expenses: List<Expense>, members: List<User>, viewModel: ExpenseViewModel) {
    val context = LocalContext.current
    val wallets by viewModel.allWallets.collectAsStateWithLifecycle(emptyList())
    val activeSpaceState by viewModel.activeSpace.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Gorgeous Interactive Chart Header & Component
        item {
            ExpensesOverTimeChart(expenses = expenses)
        }

        // Space Export & Auditing tools card panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = "Audit Reports",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Auditing & Export Engine",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Generate and share formatted spreadsheets or professional line-by-line PDF reports instantly.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val currentSpaceObj = activeSpaceState
                                if (currentSpaceObj != null) {
                                    val excelFile = com.example.utils.ExportEngine.exportSpaceToExcel(
                                        context = context,
                                        spaceName = currentSpaceObj.name,
                                        expenses = expenses,
                                        members = members,
                                        wallets = wallets
                                    )
                                    if (excelFile != null) {
                                        shareFile(context, excelFile, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                                    } else {
                                        Toast.makeText(context, "Failed to compile Excel sheet", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(38.dp).testTag("export_space_excel")
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = "", tint = Color.Black, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Excel", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                val currentSpaceObj = activeSpaceState
                                if (currentSpaceObj != null) {
                                    val csvFile = com.example.utils.ExportEngine.exportSpaceToCSV(
                                        context = context,
                                        spaceName = currentSpaceObj.name,
                                        expenses = expenses,
                                        members = members,
                                        wallets = wallets
                                    )
                                    if (csvFile != null) {
                                        shareFile(context, csvFile, "text/csv")
                                    } else {
                                        Toast.makeText(context, "Failed to generate CSV", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f).height(38.dp).testTag("export_space_csv")
                        ) {
                            Icon(Icons.Default.Description, contentDescription = "", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("CSV", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                val currentSpaceObj = activeSpaceState
                                if (currentSpaceObj != null) {
                                    val pdfFile = com.example.utils.ExportEngine.generateSpaceReportPDF(
                                        context = context,
                                        spaceName = currentSpaceObj.name,
                                        expenses = expenses,
                                        members = members,
                                        wallets = wallets
                                    )
                                    if (pdfFile != null) {
                                        shareFile(context, pdfFile, "application/pdf")
                                    } else {
                                        Toast.makeText(context, "Failed to generate PDF Report", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.2f).height(38.dp).testTag("export_space_pdf")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF Report", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TRANSACTION HISTORY Feed",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp
                )
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${expenses.size} Items",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (expenses.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = "",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No expenses recorded yet",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Add expenses in the '+' tab to feed this group's activity stream & chart statistics automatically.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(expenses) { expense ->
                ExpenseRow(
                    expense = expense,
                    members = members,
                    onDelete = { viewModel.deleteExpense(expense.id) }
                )
            }
        }
    }
}

@Composable
fun SpaceBalancesTab(
    balances: List<ExpenseViewModel.MemberBalance>,
    transactions: List<ExpenseViewModel.SettlementTransaction>,
    viewModel: ExpenseViewModel
) {
    val spaceId by viewModel.activeSpaceId.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Members Balances Grid List
        item {
            Text(
                text = "Group Net Balances",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(balances) { balance ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        ) {
                            Text(
                                text = balance.user.name.take(1).uppercase(),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = balance.user.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Paid: $${String.format(Locale.US, "%.2f", balance.totalPaid)}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        val isOwed = balance.netBalance > 0.01
                        val isSettled = kotlin.math.abs(balance.netBalance) <= 0.01
                        val sign = if (isSettled) "" else if (isOwed) "+" else "-"
                        val color = if (isSettled) MaterialTheme.colorScheme.onSurfaceVariant else if (isOwed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        
                        Text(
                            text = if (isSettled) "Settled" else "$sign?${String.format(Locale.US, "%.2f", kotlin.math.abs(balance.netBalance))}",
                            color = color,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Settlement Center Section
        item {
            Text(
                text = "Settlement Plans (Suggested Payment Flows)",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (transactions.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Text(
                            text = "Everyone is settled! No payments needed.",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(transactions) { tx ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = tx.debtor.name,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = " owes ",
                                    color = Color.White
                                )
                                Text(
                                    text = tx.creditor.name,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Amount: $${String.format(Locale.US, "%.2f", tx.amount)}",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Button(
                            onClick = {
                                spaceId?.let { sId ->
                                    viewModel.settleDebt(sId, tx.debtor.id, tx.creditor.id, tx.amount)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.testTag("settle_button_${tx.debtor.id}_${tx.creditor.id}")
                        ) {
                            Text("Settle Up", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// --- DATA CLASS FOR ITEMIZED SPLIT ---
data class ReceiptItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val price: Double,
    val memberIds: List<Long> = emptyList()
)

// --- ADD EXPENSE SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(viewModel: ExpenseViewModel, onSaved: () -> Unit) {
    val spaces by viewModel.allSpaces.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()

    var description by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }

    val pendingAmount by viewModel.pendingExpenseAmount.collectAsStateWithLifecycle()
    LaunchedEffect(pendingAmount) {
        pendingAmount?.let { amt ->
            amountText = String.format(Locale.US, "%.2f", amt)
            viewModel.clearPendingExpenseAmount()
        }
    }
    var category by remember { mutableStateOf("Groceries") }

    // Dropdown States
    var selectedSpace by remember { mutableStateOf<Space?>(null) }
    var selectedPayerId by remember { mutableStateOf<Long?>(null) }
    
    var spaceExpanded by remember { mutableStateOf(false) }
    var payerExpanded by remember { mutableStateOf(false) }

    // Time/Date state
    var selectedTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val sdf = SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.US)

    // Secure local photo attachments state
    val attachedUris = remember { mutableStateListOf<String>() }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5),
        onResult = { uris ->
            uris.take(5).forEach { uri ->
                if (attachedUris.size < 5) {
                    val localUriStr = copyUriToLocal(context, uri)
                    if (localUriStr != null) {
                        attachedUris.add(localUriStr)
                    }
                }
            }
        }
    )

    // Tab Index: 0 -> Equally, 1 -> Exact Amount, 2 -> Percentage, 3 -> Itemized Receipt
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabTitles = listOf("Split Equally", "Exact Amount", "Percentage", "Itemized Receipt")

    // Custom Split states
    val checkedMembers = remember { mutableStateMapOf<Long, Boolean>() }
    val exactAmounts = remember { mutableStateMapOf<Long, String>() }
    val percentages = remember { mutableStateMapOf<Long, String>() }
    
    // Receipt Split states
    var nextItemName by remember { mutableStateOf("") }
    var nextItemPrice by remember { mutableStateOf("") }
    val receiptItems = remember { mutableStateListOf<ReceiptItem>() }

    // Member list of selected space
    val activeMembersList = remember { mutableStateListOf<User>() }

    // Dynamic database states
    val wallets by viewModel.allWallets.collectAsStateWithLifecycle(emptyList())
    val categoriesDb by viewModel.allCategories.collectAsStateWithLifecycle(emptyList())

    var selectedWalletId by remember { mutableStateOf<Long>(1L) }

    // Automatically select the first wallet if not already selected
    LaunchedEffect(wallets) {
        if (wallets.isNotEmpty() && !wallets.any { it.id == selectedWalletId }) {
            selectedWalletId = wallets.first().id
        }
    }

    // Automatically select the first category if current is not in db
    LaunchedEffect(categoriesDb) {
        if (categoriesDb.isNotEmpty() && !categoriesDb.any { it.name == category }) {
            category = categoriesDb.first().name
        }
    }

    // Auto-update default selection
    LaunchedEffect(spaces) {
        if (spaces.isNotEmpty() && selectedSpace == null) {
            selectedSpace = spaces.first()
        }
    }

    // Load actual group members for split
    val currentSpaceId = selectedSpace?.id
    val spaceMembersFlow = remember(currentSpaceId) {
        if (currentSpaceId != null) viewModel.activeSpaceMembers else flowOf(emptyList())
    }
    val spaceMembers by spaceMembersFlow.collectAsStateWithLifecycle(emptyList())

    LaunchedEffect(spaceMembers) {
        if (spaceMembers.isNotEmpty()) {
            activeMembersList.clear()
            activeMembersList.addAll(spaceMembers)
            
            // Populate defaults
            spaceMembers.forEach { member ->
                if (!checkedMembers.containsKey(member.id)) {
                    checkedMembers[member.id] = true
                }
                if (!exactAmounts.containsKey(member.id)) {
                    exactAmounts[member.id] = ""
                }
                if (!percentages.containsKey(member.id)) {
                    percentages[member.id] = ""
                }
            }
            if (selectedPayerId == null || !spaceMembers.any { it.id == selectedPayerId }) {
                selectedPayerId = spaceMembers.first().id
            }
        }
    }

    // When items are updated in Itemized Receipt, update the total amount text automatically
    val receiptTotal = receiptItems.sumOf { it.price }
    LaunchedEffect(receiptTotal, selectedTabIndex) {
        if (selectedTabIndex == 3 && receiptTotal > 0.0) {
            amountText = String.format(Locale.US, "%.2f", receiptTotal)
        }
    }

    val darkTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Add Bill or Expense",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Horizontal scrollable Wallet Selector
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Select Funding Wallet",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallet_selector")
                ) {
                    lazyItems(wallets) { wallet ->
                        val isSelected = wallet.id == selectedWalletId
                        val cardBgColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        val cardBorderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        val textColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.White
                        val icon = when (wallet.type.lowercase()) {
                            "cash" -> Icons.Default.Payments
                            "credit card" -> Icons.Default.CreditCard
                            else -> Icons.Default.AccountBalance
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardBgColor),
                            border = BorderStroke(1.dp, cardBorderColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .width(145.dp)
                                .clickable { selectedWalletId = wallet.id }
                                .testTag("wallet_chip_${wallet.name}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = wallet.type,
                                    tint = textColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = wallet.name,
                                    color = textColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "₹${String.format(Locale.US, "%.2f", wallet.balance)}",
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Description Input Form Field
        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("What was this for? (e.g., Pizza, Fuel)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expense_description"),
                colors = darkTextFieldColors,
                singleLine = true
            )
        }

        // Amount Input Field
        item {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Total Amount ($)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("amount_input"),
                colors = darkTextFieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                leadingIcon = {
                    Text(
                        text = "?",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            )
        }

        // Date and Time selection
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val calendar = Calendar.getInstance().apply { timeInMillis = selectedTimestamp }
                        android.app.DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                calendar.set(Calendar.YEAR, year)
                                calendar.set(Calendar.MONTH, month)
                                calendar.set(Calendar.DAY_OF_MONTH, day)
                                
                                android.app.TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                                        calendar.set(Calendar.MINUTE, minute)
                                        selectedTimestamp = calendar.timeInMillis
                                    },
                                    calendar.get(Calendar.HOUR_OF_DAY),
                                    calendar.get(Calendar.MINUTE),
                                    false
                                ).show()
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                    .testTag("date_picker_trigger")
            ) {
                OutlinedTextField(
                    value = sdf.format(Date(selectedTimestamp)),
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    label = { Text("Date & Time") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = "Select Date",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledContainerColor = Color.Transparent,
                        disabledLeadingIconColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        // Attach Bill & PhotoPicker section (Max 5 items)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Attach Bills / Receipts (${attachedUris.size}/5)",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (attachedUris.size < 5) {
                        TextButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("attach_bill_trigger")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "Add Attachment",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                
                if (attachedUris.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .clickable {
                                if (attachedUris.size < 5) {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudUpload, contentDescription = "Upload", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tap here to attach image bills", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                    }
                } else {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        lazyItems(attachedUris) { uriStr ->
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            ) {
                                AsyncImage(
                                    model = uriStr,
                                    contentDescription = "Receipt Preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Remove button trigger
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.7f))
                                        .clickable { attachedUris.remove(uriStr) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Deselect",
                                        tint = Color.Red,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Space selector details
        item {
            Text(
                text = "Select Settle Space:",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            ExposedDropdownMenuBox(
                expanded = spaceExpanded,
                onExpandedChange = { spaceExpanded = !spaceExpanded }
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = selectedSpace?.name ?: "No Space Selected",
                    onValueChange = {},
                    label = { Text("Group/Space") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = spaceExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .testTag("space_selector"),
                    colors = darkTextFieldColors
                )
                ExposedDropdownMenu(
                    expanded = spaceExpanded,
                    onDismissRequest = { spaceExpanded = false }
                ) {
                    spaces.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s.name) },
                            onClick = {
                                selectedSpace = s
                                spaceExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Payer selector details
        if (selectedSpace != null && spaceMembers.isNotEmpty()) {
            item {
                Text(
                    text = "Who paid?",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = payerExpanded,
                    onExpandedChange = { payerExpanded = !payerExpanded }
                ) {
                    val payerName = spaceMembers.find { it.id == selectedPayerId }?.name ?: "Select Payer"
                    OutlinedTextField(
                        readOnly = true,
                        value = payerName,
                        onValueChange = {},
                        label = { Text("Paid By") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = payerExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .testTag("payer_selector"),
                        colors = darkTextFieldColors
                    )
                    ExposedDropdownMenu(
                        expanded = payerExpanded,
                        onDismissRequest = { payerExpanded = false }
                    ) {
                        spaceMembers.forEach { member ->
                            DropdownMenuItem(
                                text = { Text(member.name) },
                                onClick = {
                                    selectedPayerId = member.id
                                    payerExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Custom Category Chips
        item {
            Text(
                text = "Category (Parent ➔ Sub-category)",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            val displayedCategories = if (categoriesDb.isNotEmpty()) {
                categoriesDb.map { cat ->
                    val parent = categoriesDb.find { it.id == cat.parentId }
                    val label = if (parent != null) "${parent.name} ➔ ${cat.name}" else cat.name
                    cat.name to label
                }
            } else {
                listOf("Groceries", "Transport", "Bills", "General").map { it to it }
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lazyItems(displayedCategories) { (name, label) ->
                    val selected = category == name
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .clickable { category = name }
                            .testTag("category_chip_$name")
                    ) {
                        Text(
                            text = label,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Navigation Tabs for split choices
        if (selectedSpace != null && spaceMembers.isNotEmpty()) {
            item {
                Text(
                    text = "Split Options",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }

            // Split engine view content based on Tab select
            item {
                when (selectedTabIndex) {
                    0 -> {
                        // Split Equally
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Who participates in equal split?",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    spaceMembers.forEach { member ->
                                        val isChecked = checkedMembers[member.id] ?: true
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { checkedMembers[member.id] = !isChecked }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = isChecked,
                                                onCheckedChange = { checkedMembers[member.id] = it },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = MaterialTheme.colorScheme.primary,
                                                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                modifier = Modifier.testTag("equal_checkbox_${member.id}")
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                            ) {
                                                Text(
                                                    text = member.name.take(1).uppercase(),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(text = member.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.weight(1f))

                                            val checkedCount = checkedMembers.values.count { it }
                                            val amountVal = amountText.toDoubleOrNull() ?: 0.0
                                            val share = if (isChecked && checkedCount > 0) amountVal / checkedCount else 0.0
                                            Text(
                                                text = "₹${String.format(Locale.US, "%.2f", share)}",
                                                color = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        // Exact Amount
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Assign Custom Dollar Amounts:",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                TextButton(
                                    onClick = {
                                        val amountVal = amountText.toDoubleOrNull() ?: 0.0
                                        if (spaceMembers.isNotEmpty()) {
                                            val share = amountVal / spaceMembers.size
                                            spaceMembers.forEach { m ->
                                                exactAmounts[m.id] = String.format(Locale.US, "%.2f", share)
                                            }
                                        }
                                    }
                                ) {
                                    Text("Distribute Equally", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    spaceMembers.forEach { member ->
                                        val currentVal = exactAmounts[member.id] ?: ""
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                            ) {
                                                Text(
                                                    text = member.name.take(1).uppercase(),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(text = member.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, modifier = Modifier.weight(1f))

                                            OutlinedTextField(
                                                value = currentVal,
                                                onValueChange = { exactAmounts[member.id] = it },
                                                placeholder = { Text("0.00", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                colors = darkTextFieldColors,
                                                singleLine = true,
                                                modifier = Modifier.width(110.dp).testTag("exact_${member.id}"),
                                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                            )
                                        }
                                    }

                                    val sumPaid = exactAmounts.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
                                    val totalEntered = amountText.toDoubleOrNull() ?: 0.0
                                    val difference = totalEntered - sumPaid
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Total Assigned: $${String.format(Locale.US, "%.2f", sumPaid)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (Math.abs(difference) > 0.02) {
                                            Text(
                                                text = "Unassigned: $${String.format(Locale.US, "%.2f", difference)}",
                                                fontSize = 12.sp,
                                                color = if (difference > 0) Color.Yellow else Color.Red,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        } else {
                                            Text(text = "Matches Total!", fontSize = 12.sp, color = Color.Green, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        // Percentage
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Assign Custom Percentages:",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                TextButton(
                                    onClick = {
                                        if (spaceMembers.isNotEmpty()) {
                                            val pct = 100.0 / spaceMembers.size
                                            spaceMembers.forEach { m ->
                                                percentages[m.id] = String.format(Locale.US, "%.1f", pct)
                                            }
                                        }
                                    }
                                ) {
                                    Text("Distribute Equally", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    spaceMembers.forEach { member ->
                                        val currentPct = percentages[member.id] ?: ""
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                            ) {
                                                Text(
                                                    text = member.name.take(1).uppercase(),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(text = member.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, modifier = Modifier.weight(1f))

                                            val totalEntered = amountText.toDoubleOrNull() ?: 0.0
                                            val mPct = currentPct.toDoubleOrNull() ?: 0.0
                                            val calculatedShare = totalEntered * (mPct / 100.0)
                                            Text(
                                                text = "₹${String.format(Locale.US, "%.2f", calculatedShare)}",
                                                color = MaterialTheme.colorScheme.primary,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(end = 8.dp)
                                            )

                                            OutlinedTextField(
                                                value = currentPct,
                                                onValueChange = { percentages[member.id] = it },
                                                placeholder = { Text("0 %", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                colors = darkTextFieldColors,
                                                singleLine = true,
                                                modifier = Modifier.width(90.dp).testTag("pct_${member.id}"),
                                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                            )
                                        }
                                    }

                                    val sumPct = percentages.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
                                    val diffPct = 100.0 - sumPct
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Total Percent: ${String.format(Locale.US, "%.1f", sumPct)}%", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (Math.abs(diffPct) > 0.05) {
                                            Text(
                                                text = "Remaining: ${String.format(Locale.US, "%.1f", diffPct)}%",
                                                fontSize = 12.sp,
                                                color = if (diffPct > 0) Color.Yellow else Color.Red,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        } else {
                                            Text(text = "Matches 100%!", fontSize = 12.sp, color = Color.Green, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        // Itemized Receipt
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Add Item to Receipt:",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = nextItemName,
                                    onValueChange = { nextItemName = it },
                                    label = { Text("Item (e.g., Burger)", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1.5f).testTag("receipt_item_name_input"),
                                    colors = darkTextFieldColors,
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = nextItemPrice,
                                    onValueChange = { nextItemPrice = it },
                                    label = { Text("Price ($)", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1.2f).testTag("receipt_item_price_input"),
                                    colors = darkTextFieldColors,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                                Button(
                                    onClick = {
                                        val price = nextItemPrice.toDoubleOrNull()
                                        if (nextItemName.isNotBlank() && price != null && price > 0.0) {
                                            receiptItems.add(
                                                ReceiptItem(
                                                    name = nextItemName,
                                                    price = price,
                                                    memberIds = spaceMembers.map { it.id } // assign all by default
                                                )
                                            )
                                            nextItemName = ""
                                            nextItemPrice = ""
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier
                                        .height(56.dp)
                                        .testTag("add_receipt_item_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add Item")
                                }
                            }

                            if (receiptItems.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Receipt Items (Tap avatar to toggle assignment):",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                receiptItems.forEachIndexed { idx, item ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(text = item.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    val perPerson = if (item.memberIds.isNotEmpty()) item.price / item.memberIds.size else 0.0
                                                    Text(
                                                        text = "Price: $${String.format(Locale.US, "%.2f", item.price)} (${item.memberIds.size} split: $${String.format(Locale.US, "%.2f", perPerson)} each)",
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { receiptItems.removeAt(idx) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))

                                            // Member avatar selection for item
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                spaceMembers.forEach { member ->
                                                    val isAssigned = item.memberIds.contains(member.id)
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .size(32.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isAssigned) MaterialTheme.colorScheme.primary 
                                                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                                                            )
                                                            .clickable {
                                                                val curSelected = item.memberIds.toMutableList()
                                                                if (isAssigned) {
                                                                    curSelected.remove(member.id)
                                                                } else {
                                                                    curSelected.add(member.id)
                                                                }
                                                                receiptItems[idx] = item.copy(memberIds = curSelected)
                                                            }
                                                            .border(
                                                                1.dp,
                                                                if (isAssigned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                                                CircleShape
                                                            )
                                                            .testTag("receipt_item_${item.id}_avatar_${member.id}")
                                                    ) {
                                                        Text(
                                                            text = member.name.take(1).uppercase(),
                                                            color = if (isAssigned) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Trigger Button
        item {
            Button(
                onClick = {
                    val finalAmount = amountText.toDoubleOrNull() ?: 0.0
                    val sId = selectedSpace?.id
                    val pId = selectedPayerId
                    if (description.isNotBlank() && finalAmount > 0.0 && sId != null && pId != null) {
                        val finalUris = attachedUris.toList()
                        when (selectedTabIndex) {
                            0 -> {
                                val participatingIds = checkedMembers.filter { it.value }.map { it.key }
                                val targetParticipantIds = if (participatingIds.isEmpty()) spaceMembers.map { it.id } else participatingIds
                                viewModel.addExpenseEqualSplit(
                                    spaceId = sId,
                                    paidById = pId,
                                    description = description,
                                    amount = finalAmount,
                                    category = category,
                                    participantIds = targetParticipantIds,
                                    date = selectedTimestamp,
                                    walletId = selectedWalletId,
                                    attachmentUris = finalUris
                                )
                            }
                            1 -> {
                                val splitsMap = mutableMapOf<Long, Double>()
                                spaceMembers.forEach { m ->
                                    splitsMap[m.id] = exactAmounts[m.id]?.toDoubleOrNull() ?: 0.0
                                }
                                viewModel.addExpenseExactSplit(
                                    spaceId = sId,
                                    paidById = pId,
                                    description = description,
                                    amount = finalAmount,
                                    category = category,
                                    splitsMap = splitsMap,
                                    date = selectedTimestamp,
                                    walletId = selectedWalletId,
                                    attachmentUris = finalUris
                                )
                            }
                            2 -> {
                                val splitsMap = mutableMapOf<Long, Double>()
                                spaceMembers.forEach { m ->
                                    val pct = percentages[m.id]?.toDoubleOrNull() ?: 0.0
                                    splitsMap[m.id] = finalAmount * (pct / 100.0)
                                }
                                viewModel.addExpenseExactSplit(
                                    spaceId = sId,
                                    paidById = pId,
                                    description = description,
                                    amount = finalAmount,
                                    category = category,
                                    splitsMap = splitsMap,
                                    date = selectedTimestamp,
                                    walletId = selectedWalletId,
                                    attachmentUris = finalUris
                                )
                            }
                            3 -> {
                                val splitsMap = mutableMapOf<Long, Double>()
                                spaceMembers.forEach { m -> splitsMap[m.id] = 0.0 }
                                receiptItems.forEach { item ->
                                    if (item.memberIds.isNotEmpty()) {
                                        val share = item.price / item.memberIds.size
                                        item.memberIds.forEach { mId ->
                                            val currentVal = splitsMap[mId] ?: 0.0
                                            splitsMap[mId] = currentVal + share
                                        }
                                    }
                                }
                                viewModel.addExpenseExactSplit(
                                    spaceId = sId,
                                    paidById = pId,
                                    description = description,
                                    amount = finalAmount,
                                    category = category,
                                    splitsMap = splitsMap,
                                    date = selectedTimestamp,
                                    walletId = selectedWalletId,
                                    attachmentUris = finalUris
                                )
                            }
                        }
                        onSaved()
                    }
                },
                enabled = description.isNotBlank() && amountText.toDoubleOrNull() != null && selectedSpace != null && spaceMembers.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_expense_button")
            ) {
                Text(
                    text = "Save Expense & Split",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// --- PROFILE SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ExpenseViewModel,
    onNavigateToCategoryManager: () -> Unit,
    onNavigateToBudgetManager: () -> Unit,
    onNavigateToSubscriptionManager: () -> Unit
) {
    val activeUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()

    var newUsername by remember { mutableStateOf("") }
    var newUserEmail by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Manage Profiles & Users",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Active Profile details Card (visual delight)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            )
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = (activeUser?.name ?: "Guest").take(1).uppercase(),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "CURRENT ACTIVE PROFILE",
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeUser?.name ?: "Loading...",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                        Text(
                            text = activeUser?.email ?: "",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Settings Wallet Auditing & Ledger Exports Card
        item {
            val context = LocalContext.current
            val wallets by viewModel.allWallets.collectAsStateWithLifecycle(emptyList())
            val allExpenses by viewModel.allExpenses.collectAsStateWithLifecycle(emptyList())
            var selectedWalletIndex by remember { mutableStateOf(0) }
            var dropdownExpanded by remember { mutableStateOf(false) }

            if (wallets.isNotEmpty()) {
                val currentWallet = wallets.getOrNull(selectedWalletIndex) ?: wallets.first()
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Wallet Auditing",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Wallet Auditing & Exports",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Select a wallet funding channel to audit and export formatted ledger spreadsheets or report files.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Wallet dropdown selector
                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                        ) {
                            OutlinedTextField(
                                readOnly = true,
                                value = "${currentWallet.name} (${currentWallet.type})",
                                onValueChange = {},
                                label = { Text("Select Wallet") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                                    .testTag("audit_wallet_selector"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                wallets.forEachIndexed { index, w ->
                                    DropdownMenuItem(
                                        text = { Text("${w.name} (${w.type})") },
                                        onClick = {
                                            selectedWalletIndex = index
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val excelFile = com.example.utils.ExportEngine.exportWalletToExcel(
                                        context = context,
                                        wallet = currentWallet,
                                        expenses = allExpenses,
                                        members = allUsers
                                    )
                                    if (excelFile != null) {
                                        shareFile(context, excelFile, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                                    } else {
                                        Toast.makeText(context, "Failed to compile wallet Excel sheet", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(38.dp).testTag("export_wallet_excel")
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = "", tint = Color.Black, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Excel", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    val csvFile = com.example.utils.ExportEngine.exportWalletToCSV(
                                        context = context,
                                        wallet = currentWallet,
                                        expenses = allExpenses,
                                        members = allUsers
                                    )
                                    if (csvFile != null) {
                                        shareFile(context, csvFile, "text/csv")
                                    } else {
                                        Toast.makeText(context, "Failed to compile wallet CSV", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f).height(38.dp).testTag("export_wallet_csv")
                            ) {
                                Icon(Icons.Default.Description, contentDescription = "", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("CSV", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    val pdfFile = com.example.utils.ExportEngine.generateWalletReportPDF(
                                        context = context,
                                        wallet = currentWallet,
                                        expenses = allExpenses,
                                        members = allUsers
                                    )
                                    if (pdfFile != null) {
                                        shareFile(context, pdfFile, "application/pdf")
                                    } else {
                                        Toast.makeText(context, "Failed to compile wallet PDF", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1.2f).height(38.dp).testTag("export_wallet_pdf")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PDF Report", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Settings Category Manager Navigation Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToCategoryManager() }
                    .testTag("manage_categories_nav_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = "Categories",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Category Manager",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Add, edit, or nest expense categories",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Navigate",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Settings Budget Manager Navigation Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToBudgetManager() }
                    .testTag("manage_budgets_nav_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Savings,
                                contentDescription = "Budgets",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Budget Manager",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Set global or per-category monthly limits",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Navigate",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Settings Subscription Manager Navigation Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToSubscriptionManager() }
                    .testTag("manage_subscriptions_nav_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Autorenew,
                                contentDescription = "Subscriptions",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Subscription Manager",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Manage automated recurring expenses & bills",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Navigate",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Register new user locally inside database
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Register New Local User",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Add users locally to include them in group spaces.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = newUsername,
                        onValueChange = { newUsername = it },
                        label = { Text("Name (e.g. David)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_user_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = newUserEmail,
                        onValueChange = { newUserEmail = it },
                        label = { Text("Email (e.g. david@example.com)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_user_email_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (newUsername.isNotBlank() && newUserEmail.isNotBlank()) {
                                viewModel.createUser(newUsername, newUserEmail)
                                newUsername = ""
                                newUserEmail = ""
                                focusManager.clearFocus()
                            }
                        },
                        enabled = newUsername.isNotBlank() && newUserEmail.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_user_button")
                    ) {
                        Text("Add User to Local System", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Switch profile list title
        item {
            Text(
                text = "Switch active profile perspective to:",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(allUsers) { user ->
            val isCurrent = user.id == activeUser?.id
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isCurrent) {
                            Brush.linearGradient(
                                colors = listOf(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.tertiaryContainer)
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)
                            )
                        }
                    )
                    .clickable { viewModel.selectCurrentUser(user.id) }
                    .testTag("profile_item_${user.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = user.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text(text = user.email, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    if (isCurrent) {
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Active user profile",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

// --- PEER-TO-PEER QR SHARING CODEC HELPERS ---
val sharingJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

fun compressString(input: String): String {
    val arr = input.toByteArray(Charsets.UTF_8)
    val compressor = java.util.zip.Deflater()
    compressor.setInput(arr)
    compressor.finish()
    val bos = java.io.ByteArrayOutputStream(arr.size)
    val buf = ByteArray(1024)
    while (!compressor.finished()) {
        val count = compressor.deflate(buf)
        bos.write(buf, 0, count)
    }
    bos.close()
    return android.util.Base64.encodeToString(bos.toByteArray(), android.util.Base64.NO_WRAP)
}

fun decompressString(compressedBase64: String): String {
    val arr = android.util.Base64.decode(compressedBase64, android.util.Base64.NO_WRAP)
    val decompressor = java.util.zip.Inflater()
    decompressor.setInput(arr)
    val bos = java.io.ByteArrayOutputStream(arr.size)
    val buf = ByteArray(1024)
    while (!decompressor.finished()) {
        val count = decompressor.inflate(buf)
        bos.write(buf, 0, count)
    }
    bos.close()
    return bos.toString("UTF-8")
}

fun generateQRCodeBitmap(content: String, size: Int = 512): Bitmap? {
    return try {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        bitmap
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

class QRCodeAnalyzer(
    private val onQRCodeDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {
    private val scanner = BarcodeScanning.getClient()

    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    for (barcode in barcodes) {
                        barcode.rawValue?.let { rawValue ->
                            onQRCodeDetected(rawValue)
                        }
                    }
                }
                .addOnFailureListener {
                    it.printStackTrace()
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}

@Composable
fun CameraScannerView(
    onQRCodeScanned: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
                val executor = ContextCompat.getMainExecutor(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().apply {
                        setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build().apply {
                            setAnalyzer(executor, QRCodeAnalyzer { code ->
                                onQRCodeScanned(code)
                            })
                        }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageAnalysis
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, executor)
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay with scanner target frame and Close button
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Scanner target frame
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                    .background(Color.Transparent)
            )

            // Close button at top-right
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 16.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Camera",
                    tint = Color.White
                )
            }

            Text(
                text = "Align QR code inside the frame to import space",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun ShareSpaceDialog(
    spaceId: Long,
    viewModel: ExpenseViewModel,
    onDismiss: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(spaceId) {
        try {
            val payload = viewModel.getSharePayloadForSpace(spaceId)
            if (payload != null) {
                val jsonStr = sharingJson.encodeToString(SharedSpacePayload.serializer(), payload)
                val compressedStr = compressString(jsonStr)
                val bitmap = generateQRCodeBitmap(compressedStr)
                if (bitmap != null) {
                    qrBitmap = bitmap
                } else {
                    errorMsg = "Failed to generate QR Code image"
                }
            } else {
                errorMsg = "Space not found"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            errorMsg = e.message ?: "An unexpected error occurred"
        } finally {
            isLoading = false
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Share Space",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )

                Text(
                    text = "A friend can scan this QR code to join this space and import all associated bills instantly.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    } else if (errorMsg != null) {
                        Text(text = errorMsg!!, color = Color.Red, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    } else if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap!!.asImageBitmap(),
                            contentDescription = "QR Code",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Close", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Copy visual media files to local storage to maintain persistence and prevent dynamic URI permission expiration
 */
private fun copyUriToLocal(context: Context, uri: Uri): String? {
    try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val fileName = "bill_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(6)}.jpg"
        val file = java.io.File(context.filesDir, fileName)
        file.outputStream().use { outputStream ->
            inputStream.use { it.copyTo(outputStream) }
        }
        return Uri.fromFile(file).toString()
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}

/**
 * Share any generated CSV, Excel, or PDF report securely via system chooser
 */
private fun shareFile(context: Context, file: java.io.File, mimeType: String) {
    try {
        val authority = "${context.packageName}.fileprovider"
        val uri = androidx.core.content.FileProvider.getUriForFile(context, authority, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
            putExtra(Intent.EXTRA_TEXT, "Here is the requested ledger audit file generated securely by Settle Split.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Export File"))
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Sharing failed: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}




