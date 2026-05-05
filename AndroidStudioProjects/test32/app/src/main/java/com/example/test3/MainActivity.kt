package com.example.test3

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TaskFlowApp()
        }
    }
}

// Data Models
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val category: Category = Category.PERSONAL,
    val isCompleted: Boolean = false,
    val dueDate: Date? = null,
    val createdAt: Date = Date()
)

enum class Priority(val color: Color, val level: Int) {
    HIGH(Color(0xFFFF5252), 3),
    MEDIUM(Color(0xFFFFB74D), 2),
    LOW(Color(0xFF66BB6A), 1)
}

enum class Category(val icon: androidx.compose.ui.graphics.vector.ImageVector, val displayName: String) {
    WORK(Icons.Default.Work, "Work"),
    PERSONAL(Icons.Default.Person, "Personal"),
    SHOPPING(Icons.Default.ShoppingCart, "Shopping"),
    HEALTH(Icons.Default.Favorite, "Health"),
    EDUCATION(Icons.Default.School, "Education")
}

// State Classes
data class TasksState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedCategory: Category? = null
)

data class UserPreferences(
    val isDarkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val priorityFilter: Priority? = null
)

// ViewModel
class TaskViewModel : ViewModel() {
    private val _tasksState = MutableStateFlow(TasksState())
    val tasksState: StateFlow<TasksState> = _tasksState.asStateFlow()

    private val _preferences = MutableStateFlow(UserPreferences())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private val _selectedTask = MutableStateFlow<Task?>(null)
    val selectedTask: StateFlow<Task?> = _selectedTask.asStateFlow()

    private val _showDeleteDialog = MutableStateFlow(false)
    val showDeleteDialog: StateFlow<Boolean> = _showDeleteDialog.asStateFlow()

    private val _showBottomSheet = MutableStateFlow(false)
    val showBottomSheet: StateFlow<Boolean> = _showBottomSheet.asStateFlow()

    private val _showDatePicker = MutableStateFlow(false)
    val showDatePicker: StateFlow<Boolean> = _showDatePicker.asStateFlow()

    private val _selectedDueDate = MutableStateFlow<Date?>(null)
    val selectedDueDate: StateFlow<Date?> = _selectedDueDate.asStateFlow()

    init {
        loadSampleData()
    }

    private fun loadSampleData() {
        _tasksState.update { currentState ->
            currentState.copy(
                tasks = listOf(
                    Task(
                        title = "Complete project proposal",
                        description = "Finish the proposal for the new client project",
                        priority = Priority.HIGH,
                        category = Category.WORK,
                        dueDate = Date(System.currentTimeMillis() + 86400000)
                    ),
                    Task(
                        title = "Buy groceries",
                        description = "Milk, eggs, bread, vegetables",
                        priority = Priority.MEDIUM,
                        category = Category.SHOPPING,
                        dueDate = Date(System.currentTimeMillis() + 172800000)
                    ),
                    Task(
                        title = "Morning workout",
                        description = "30 minutes cardio and stretching",
                        priority = Priority.LOW,
                        category = Category.HEALTH,
                        isCompleted = true
                    ),
                    Task(
                        title = "Study Compose",
                        description = "Learn about animations in Jetpack Compose",
                        priority = Priority.HIGH,
                        category = Category.EDUCATION,
                        dueDate = Date(System.currentTimeMillis() + 43200000)
                    )
                )
            )
        }
    }

    fun addTask(task: Task) {
        _tasksState.update { currentState ->
            currentState.copy(
                tasks = currentState.tasks + task
            )
        }
    }

    fun updateTask(task: Task) {
        _tasksState.update { currentState ->
            currentState.copy(
                tasks = currentState.tasks.map { if (it.id == task.id) task else it }
            )
        }
    }

    fun deleteTask(taskId: String) {
        _tasksState.update { currentState ->
            currentState.copy(
                tasks = currentState.tasks.filter { it.id != taskId }
            )
        }
    }

    fun toggleTaskCompletion(taskId: String) {
        _tasksState.update { currentState ->
            currentState.copy(
                tasks = currentState.tasks.map { task ->
                    if (task.id == taskId) {
                        task.copy(isCompleted = !task.isCompleted)
                    } else task
                }
            )
        }
    }

    fun setSearchQuery(query: String) {
        _tasksState.update { it.copy(searchQuery = query) }
    }

    fun setSelectedCategory(category: Category?) {
        _tasksState.update { it.copy(selectedCategory = category) }
    }

    fun toggleDarkMode() {
        _preferences.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun toggleNotifications() {
        _preferences.update { it.copy(notificationsEnabled = !it.notificationsEnabled) }
    }

    fun setPriorityFilter(priority: Priority?) {
        _preferences.update { it.copy(priorityFilter = priority) }
    }

    fun selectTask(task: Task?) {
        _selectedTask.update { task }
    }

    fun showDeleteDialog(show: Boolean) {
        _showDeleteDialog.update { show }
    }

    fun showBottomSheet(show: Boolean) {
        _showBottomSheet.update { show }
    }

    fun showDatePicker(show: Boolean) {
        _showDatePicker.update { show }
    }

    fun setSelectedDueDate(date: Date?) {
        _selectedDueDate.update { date }
    }

    fun getFilteredTasks(): List<Task> {
        val state = _tasksState.value
        val prefs = _preferences.value
        return state.tasks
            .filter { task ->
                (state.searchQuery.isEmpty() || 
                    task.title.contains(state.searchQuery, ignoreCase = true) ||
                    task.description.contains(state.searchQuery, ignoreCase = true))
            }
            .filter { task ->
                state.selectedCategory == null || task.category == state.selectedCategory
            }
            .filter { task ->
                prefs.priorityFilter == null || task.priority == prefs.priorityFilter
            }
            .sortedByDescending { it.priority.level }
    }
}

// Main App Composable
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFlowApp() {
    val viewModel: TaskViewModel = viewModel()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    
    // Custom theme with color seed
    val colorScheme = if (preferences.isDarkMode) {
        darkColorScheme(
            primary = Color(0xFF4CAF50),
            secondary = Color(0xFFFF9800),
            tertiary = Color(0xFF2196F3),
            background = Color(0xFF121212),
            surface = Color(0xFF1E1E1E)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF2E7D32),
            secondary = Color(0xFFF57C00),
            tertiary = Color(0xFF1976D2),
            background = Color(0xFFF5F5F5),
            surface = Color(0xFFFFFFFF)
        )
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            headlineLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp
            ),
            headlineMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 16.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp
            )
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            TaskFlowNavHost(viewModel)
        }
    }
}

// Navigation
@Composable
fun TaskFlowNavHost(viewModel: TaskViewModel) {
    val navController = rememberNavController()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    
    Scaffold(
        topBar = { TaskFlowTopBar(navController, viewModel) },
        bottomBar = { TaskFlowBottomBar(navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showBottomSheet(true) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Task",
                    tint = Color.White
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "tasks",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("tasks") {
                TasksScreen(viewModel, tasksState, preferences)
            }
            
            composable("statistics") {
                StatisticsScreen(viewModel, tasksState)
            }
            
            composable("settings") {
                SettingsScreen(viewModel, preferences)
            }
            
            composable(
                "task_details/{taskId}",
                arguments = listOf(navArgument("taskId") { type = NavType.StringType })
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
                val task = tasksState.tasks.find { it.id == taskId }
                TaskDetailsScreen(
                    task = task,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
        
        // Dialogs and Bottom Sheets
        TaskDialogsAndSheets(viewModel)
    }
}

// Top Bar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFlowTopBar(navController: androidx.navigation.NavController, viewModel: TaskViewModel) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    
    TopAppBar(
        title = {
            Text(
                text = when (currentRoute) {
                    "tasks" -> "Tasks"
                    "statistics" -> "Statistics"
                    "settings" -> "Settings"
                    else -> "TaskFlow"
                }
            )
        },
        navigationIcon = {
            if (currentRoute?.startsWith("task_details") == true) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back"
                    )
                }
            }
        },
        actions = {
            if (currentRoute == "tasks") {
                IconButton(
                    onClick = { viewModel.toggleDarkMode() },
                    modifier = Modifier.semantics {
                        contentDescription = "Toggle dark mode"
                    }
                ) {
                    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
                    Icon(
                        if (preferences.isDarkMode) Icons.Default.DarkMode 
                        else Icons.Default.LightMode,
                        contentDescription = if (preferences.isDarkMode) "Switch to light mode" 
                        else "Switch to dark mode"
                    )
                }
            }
        }
    )
}

// Bottom Bar
@Composable
fun TaskFlowBottomBar(navController: androidx.navigation.NavController) {
    val items = listOf(
        BottomNavItem("Tasks", Icons.AutoMirrored.Filled.List, "tasks"),
        BottomNavItem("Statistics", Icons.Default.BarChart, "statistics"),
        BottomNavItem("Settings", Icons.Default.Settings, "settings")
    )
    
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        item.icon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

data class BottomNavItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val route: String)

// Tasks Screen
@Composable
fun TasksScreen(
    viewModel: TaskViewModel,
    tasksState: TasksState,
    @Suppress("UNUSED_PARAMETER") preferences: UserPreferences
) {
    val filteredTasks by remember { derivedStateOf { viewModel.getFilteredTasks() } }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = tasksState.searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search tasks...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (tasksState.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.setSearchQuery("") }
                    ) {
                        Icon(
                            Icons.Default.Clear,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Category Chips (LazyRow)
        Text(
            text = "Categories",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = tasksState.selectedCategory == null,
                    onClick = { viewModel.setSelectedCategory(null) },
                    label = { Text("All") },
                    modifier = Modifier.semantics {
                        contentDescription = "Show all categories"
                    }
                )
            }
            
            items(Category.entries) { category ->
                FilterChip(
                    selected = tasksState.selectedCategory == category,
                    onClick = { viewModel.setSelectedCategory(category) },
                    label = { Text(category.displayName) },
                    leadingIcon = {
                        Icon(
                            category.icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Tasks List
        Text(
            text = "Tasks",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(
                items = filteredTasks,
                key = { it.id }
            ) { task ->
                TaskItem(
                    task = task,
                    viewModel = viewModel
                )
            }
        }
    }
}

// Task Item with Animation
@Composable
fun TaskItem(
    task: Task,
    viewModel: TaskViewModel
) {
    val navController = rememberNavController()
    val backgroundColor by animateColorAsState(
        targetValue = if (task.isCompleted) 
            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(durationMillis = 500), label = ""
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate("task_details/${task.id}")
            }
            .animateContentSize(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox for task completion
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { 
                    viewModel.toggleTaskCompletion(task.id)
                },
                modifier = Modifier.semantics {
                    contentDescription = if (task.isCompleted) "Mark task as incomplete" 
                    else "Mark task as complete"
                }
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Task content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                AnimatedContent(
                    targetState = task.isCompleted,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut() using SizeTransform(clip = false)
                    }, label = ""
                ) { isCompleted ->
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isCompleted) 
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.animateContentSize()
                    )
                }
                
                if (task.description.isNotEmpty()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Priority indicator
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(task.priority.color)
                    )
                    
                    // Category
                    Text(
                        text = task.category.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    
                    // Due date if exists
                    task.dueDate?.let { date ->
                        Text(
                            text = SimpleDateFormat("MMM dd", Locale.getDefault()).format(date),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

// Task Details Screen
@Composable
fun TaskDetailsScreen(
    task: Task?,
    viewModel: TaskViewModel,
    @Suppress("UNUSED_PARAMETER") onNavigateBack: () -> Unit
) {
    if (task == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Task not found")
        }
        return
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = task.title,
            style = MaterialTheme.typography.headlineLarge
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Description",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Text(
            text = task.description.ifEmpty { "No description" },
            style = MaterialTheme.typography.bodyLarge
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Priority selection with RadioButtons
        Text(
            text = "Priority",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Priority.entries.forEach { priority ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = task.priority == priority,
                    onClick = { 
                        viewModel.updateTask(task.copy(priority = priority))
                    },
                    modifier = Modifier.semantics {
                        contentDescription = "${priority.name} priority"
                    }
                )
                Text(
                    text = priority.name,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Delete button
        Button(
            onClick = { 
                viewModel.selectTask(task)
                viewModel.showDeleteDialog(true)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Delete, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Delete Task")
        }
    }
}

// Statistics Screen with LazyRow for stats cards
@Composable
fun StatisticsScreen(
    @Suppress("UNUSED_PARAMETER") viewModel: TaskViewModel,
    tasksState: TasksState
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Statistics",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Stats Cards LazyRow
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                StatCard(
                    title = "Total Tasks",
                    value = tasksState.tasks.size.toString(),
                    icon = Icons.AutoMirrored.Filled.List
                )
            }
            
            item {
                StatCard(
                    title = "Completed",
                    value = tasksState.tasks.count { it.isCompleted }.toString(),
                    icon = Icons.Default.CheckCircle
                )
            }
            
            item {
                StatCard(
                    title = "Pending",
                    value = tasksState.tasks.count { !it.isCompleted }.toString(),
                    icon = Icons.Default.Pending
                )
            }
            
            item {
                StatCard(
                    title = "High Priority",
                    value = tasksState.tasks.count { it.priority == Priority.HIGH }.toString(),
                    icon = Icons.Default.PriorityHigh
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Category breakdown
        Text(
            text = "Tasks by Category",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(Category.entries) { category ->
                val count = tasksState.tasks.count { it.category == category }
                val percentage = if (tasksState.tasks.isNotEmpty()) {
                    (count.toFloat() / tasksState.tasks.size * 100).toInt()
                } else 0
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row {
                        Icon(category.icon, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(category.displayName)
                    }
                    Text("$count tasks ($percentage%)")
                }
                
                LinearProgressIndicator(
                    progress = { if (tasksState.tasks.isNotEmpty()) count.toFloat() / tasksState.tasks.size else 0f },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = Modifier.width(150.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// Settings Screen
@Composable
fun SettingsScreen(
    viewModel: TaskViewModel,
    preferences: UserPreferences
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Dark mode toggle with Switch
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    Icon(Icons.Default.DarkMode, contentDescription = null)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Dark Mode")
                }
                Switch(
                    checked = preferences.isDarkMode,
                    onCheckedChange = { viewModel.toggleDarkMode() },
                    modifier = Modifier.semantics {
                        contentDescription = if (preferences.isDarkMode) "Disable dark mode" 
                        else "Enable dark mode"
                    }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Notifications toggle with Switch
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    Icon(Icons.Default.Notifications, contentDescription = null)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Enable Notifications")
                }
                Switch(
                    checked = preferences.notificationsEnabled,
                    onCheckedChange = { viewModel.toggleNotifications() },
                    modifier = Modifier.semantics {
                        contentDescription = if (preferences.notificationsEnabled) 
                            "Disable notifications" else "Enable notifications"
                    }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Priority Filter",
            style = MaterialTheme.typography.headlineMedium
        )
        
        // Priority filter with RadioButtons
        listOf(null, Priority.HIGH, Priority.MEDIUM, Priority.LOW).forEach { priority ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = preferences.priorityFilter == priority,
                    onClick = { viewModel.setPriorityFilter(priority) },
                    modifier = Modifier.semantics {
                        contentDescription = when (priority) {
                            null -> "Show all priorities"
                            Priority.HIGH -> "Show high priority only"
                            Priority.MEDIUM -> "Show medium priority only"
                            Priority.LOW -> "Show low priority only"
                        }
                    }
                )
                Text(
                    text = priority?.name ?: "All Priorities",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

// Dialogs and Bottom Sheets
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDialogsAndSheets(viewModel: TaskViewModel) {
    val context = LocalContext.current
    val showDeleteDialog by viewModel.showDeleteDialog.collectAsStateWithLifecycle()
    val showBottomSheet by viewModel.showBottomSheet.collectAsStateWithLifecycle()
    val showDatePicker by viewModel.showDatePicker.collectAsStateWithLifecycle()
    val selectedTask by viewModel.selectedTask.collectAsStateWithLifecycle()
    
    // Delete Confirmation Dialog
    if (showDeleteDialog && selectedTask != null) {
        AlertDialog(
            onDismissRequest = { viewModel.showDeleteDialog(false) },
            title = { Text("Delete Task") },
            text = { Text("Are you sure you want to delete this task?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedTask?.let { viewModel.deleteTask(it.id) }
                        viewModel.showDeleteDialog(false)
                        viewModel.selectTask(null)
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showDeleteDialog(false) }) {
                    Text("Cancel")
                }
            },
            icon = { Icon(Icons.Default.Warning, contentDescription = null) }
        )
    }
    
    // Add Task Bottom Sheet
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.showBottomSheet(false) },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            AddTaskBottomSheetContent(viewModel)
        }
    }
    
    // Date Picker Dialog
    if (showDatePicker) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                viewModel.setSelectedDueDate(calendar.time)
                viewModel.showDatePicker(false)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskBottomSheetContent(viewModel: TaskViewModel) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(Priority.MEDIUM) }
    var selectedCategory by remember { mutableStateOf(Category.PERSONAL) }
    var titleError by remember { mutableStateOf<String?>(null) }
    
    val selectedDueDate by viewModel.selectedDueDate.collectAsStateWithLifecycle()
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Add New Task",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Title Input with error state
        OutlinedTextField(
            value = title,
            onValueChange = { 
                title = it
                titleError = if (it.isBlank()) "Title cannot be empty" else null
            },
            label = { Text("Task Title") },
            modifier = Modifier.fillMaxWidth(),
            isError = titleError != null,
            supportingText = {
                if (titleError != null) {
                    Text(
                        text = titleError!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Description Input
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description (Optional)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            minLines = 2,
            maxLines = 3
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Priority Selection
        Text(
            text = "Priority",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Priority.entries.forEach { priority ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = selectedPriority == priority,
                    onClick = { selectedPriority = priority },
                    modifier = Modifier.semantics {
                        contentDescription = "${priority.name} priority"
                    }
                )
                Text(
                    text = priority.name,
                    modifier = Modifier.padding(start = 8.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(priority.color)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Category Selection
        Text(
            text = "Category",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Category.entries.forEach { category ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    modifier = Modifier.semantics {
                        contentDescription = category.displayName
                    }
                )
                Icon(category.icon, contentDescription = null)
                Text(
                    text = category.displayName,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Due Date Selection
        Text(
            text = "Due Date (Optional)",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedDueDate?.let {
                    SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(it)
                } ?: "No date selected"
            )
            
            Button(
                onClick = { viewModel.showDatePicker(true) },
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pick Date")
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Add Task Button
        Button(
            onClick = {
                if (title.isNotBlank()) {
                    val newTask = Task(
                        title = title,
                        description = description,
                        priority = selectedPriority,
                        category = selectedCategory,
                        dueDate = selectedDueDate
                    )
                    viewModel.addTask(newTask)
                    viewModel.showBottomSheet(false)
                    viewModel.setSelectedDueDate(null)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = title.isNotBlank(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Add Task")
        }
    }
}
