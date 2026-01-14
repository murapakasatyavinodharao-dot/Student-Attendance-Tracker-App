package com.example.studentattendancetrackerapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.MoreVert
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassListScreen(
    // Initialize ViewModel manually using database + repository
    viewModel: ClassViewModel = run {
        val context = LocalContext.current
        val dao = AppDatabase.getDatabase(context).classDao()
        val repository = ClassRepository(dao)
        val factory = ClassViewModelFactory(repository)
        viewModel(factory = factory)
    },

    // Callback functions when a user taps an action option
    onClassClick: (Int) -> Unit = {},
    onStudentListClick: (Int) -> Unit = {},
    onMarkAttendanceClick: (Int) -> Unit = {},
    onViewSummaryClick: (Int) -> Unit = {}
) {
    // Collect classes from ViewModel
    val classList by viewModel.classList.collectAsState()

    // Get student DAO for retrieving student count
    val context = LocalContext.current
    val studentDao = remember { AppDatabase.getDatabase(context).studentDao() }
    val scope = rememberCoroutineScope()

    // Cache for storing student count per class
    var studentCounts by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }

    // States for dialogs
    var showDialog by remember { mutableStateOf(false) }
    var editMode by remember { mutableStateOf(false) }
    var currentClass by remember { mutableStateOf<ClassEntity?>(null) }
    var classToDelete by remember { mutableStateOf<ClassEntity?>(null) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var selectedClassId by remember { mutableStateOf<Int?>(null) }
    var showClassOptionsDialog by remember { mutableStateOf(false) }
    var expandedClassId by remember { mutableStateOf<Int?>(null) }

    // Text fields for Add/Edit dialog
    var className by remember { mutableStateOf(TextFieldValue("")) }
    var subjectName by remember { mutableStateOf(TextFieldValue("")) }

    // Load student count every time classList changes
    LaunchedEffect(classList) {
        scope.launch {
            val counts = classList.associate { classEntity ->
                classEntity.id to studentDao.getStudentCountByClass(classEntity.id)
            }
            studentCounts = counts
        }
    }

    // Load classes when screen starts
    LaunchedEffect(Unit) {
        viewModel.loadClasses()
    }

    // Scaffold = main layout with top bar + floating button
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Class List", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },

        // Floating + button
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Reset fields for adding new class
                    editMode = false
                    currentClass = null
                    className = TextFieldValue("")
                    subjectName = TextFieldValue("")
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Class", tint = Color.White)
            }
        }
    ) { padding ->

        // Main screen container
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(padding)
        ) {

            // If empty state, show message
            if (classList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No classes yet. Add one using the + button.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                    )
                }
            } else {

                // List of classes
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(classList) { item ->
                        val studentCount = studentCounts[item.id] ?: 0
                        val isExpanded = expandedClassId == item.id

                        // Card for each class
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                // Click = open options dialog
                                .clickable {
                                    selectedClassId = item.id
                                    showClassOptionsDialog = true
                                },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = MaterialTheme.shapes.large
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {

                                // Title row with menu button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {

                                    Column(modifier = Modifier.weight(1f)) {

                                        // Class name (big bold)
                                        Text(
                                            text = item.className,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Subject name
                                        Text(
                                            text = item.subjectName,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 15.sp
                                            )
                                        )
                                    }

                                    // Expand button (...)
                                    IconButton(
                                        onClick = {
                                            expandedClassId = if (isExpanded) null else item.id
                                        }
                                    ) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "More options")
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Student count row
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = "Students",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "$studentCount students",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }

                                // Expanded menu
                                if (isExpanded) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Divider()
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {

                                        // Edit button
                                        TextButton(
                                            onClick = {
                                                editMode = true
                                                currentClass = item
                                                className = TextFieldValue(item.className)
                                                subjectName = TextFieldValue(item.subjectName)
                                                showDialog = true
                                                expandedClassId = null
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                                            Text("Edit")
                                        }

                                        // Delete button
                                        TextButton(
                                            onClick = {
                                                classToDelete = item
                                                showDeleteConfirmation = true
                                                expandedClassId = null
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = MaterialTheme.colorScheme.error
                                            )
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                                            Text("Delete")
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

    // Add / Edit Class Dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    // Validate text fields
                    if (className.text.isNotBlank() && subjectName.text.isNotBlank()) {

                        if (editMode && currentClass != null) {
                            // Update existing class
                            viewModel.updateClass(
                                currentClass!!.copy(
                                    className = className.text,
                                    subjectName = subjectName.text
                                )
                            )
                        } else {
                            // Add new class
                            viewModel.addClass(className.text, subjectName.text)
                        }

                        showDialog = false
                    }
                }) {
                    Text(if (editMode) "Update" else "Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            },
            title = {
                Text(
                    if (editMode) "Edit Class" else "Add New Class",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = className,
                        onValueChange = { className = it },
                        label = { Text("Class Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = { subjectName = it },
                        label = { Text("Subject Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }

    // Class Options Dialog
    if (showClassOptionsDialog && selectedClassId != null) {
        AlertDialog(
            onDismissRequest = {
                showClassOptionsDialog = false
                selectedClassId = null
            },

            title = {
                Text("Class Options", fontWeight = FontWeight.Bold)
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // Student List
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedClassId?.let { onStudentListClick(it) }
                                showClassOptionsDialog = false
                                selectedClassId = null
                            }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(48.dp))
                            Text("Student List", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Mark Attendance
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedClassId?.let { onMarkAttendanceClick(it) }
                                showClassOptionsDialog = false
                                selectedClassId = null
                            }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(48.dp))
                            Text("Mark Attendance", fontWeight = FontWeight.Bold)
                        }
                    }

                    // View Summary
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedClassId?.let { onViewSummaryClick(it) }
                                showClassOptionsDialog = false
                                selectedClassId = null
                            }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(48.dp))
                            Text("View Summary", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },

            confirmButton = {},
            dismissButton = {
                TextButton(onClick = {
                    showClassOptionsDialog = false
                    selectedClassId = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirmation && classToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
                classToDelete = null
            },
            title = {
                Text("Delete Class", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Are you sure you want to delete ${classToDelete?.className}? This will remove all students and attendance records.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        classToDelete?.let { viewModel.deleteClass(it) }
                        showDeleteConfirmation = false
                        classToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteConfirmation = false
                    classToDelete = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}
