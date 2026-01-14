package com.example.studentattendancetrackerapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

val AccentColor = Color(0xFFE6DAFA) // same color as ClassListScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListScreen(
    classId: Int,
    viewModel: StudentViewModel = run {
        val context = LocalContext.current
        val dao = AppDatabase.getDatabase(context).studentDao()
        val repository = StudentRepository(dao)
        val factory = StudentViewModelFactory(repository)
        viewModel(factory = factory)
    }
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var studentName by remember { mutableStateOf(TextFieldValue("")) }
    var studentIdNumber by remember { mutableStateOf(TextFieldValue("")) }
    var studentCourseYear by remember { mutableStateOf(TextFieldValue("")) }

    var showDialog by remember { mutableStateOf(false) }
    var editMode by remember { mutableStateOf(false) }
    var currentStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var studentToDelete by remember { mutableStateOf<StudentEntity?>(null) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    val students by viewModel.students.collectAsState()

    LaunchedEffect(classId) {
        viewModel.loadStudents(classId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Students for Class $classId") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AccentColor,
                    titleContentColor = Color.Black
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editMode = false
                    currentStudent = null
                    studentName = TextFieldValue("")
                    studentIdNumber = TextFieldValue("")
                    studentCourseYear = TextFieldValue("")
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Student", tint = Color.White)
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Student List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(students) { student ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    student.studentName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp // adjust the size as you like
                                    )
                                )

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "ID: ${student.studentIdNumber}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "Course/Year: ${student.courseYear}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            Row {
                                IconButton(onClick = {
                                    editMode = true
                                    currentStudent = student
                                    studentName = TextFieldValue(student.studentName)
                                    studentIdNumber = TextFieldValue(student.studentIdNumber.toString())
                                    studentCourseYear = TextFieldValue(student.courseYear)
                                    showDialog = true
                                },
                                    colors = IconButtonDefaults.iconButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                                    ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Student")
                                }

                                IconButton(
                                    onClick = {
                                        studentToDelete = student
                                        showDeleteConfirmation = true
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete Student",
                                        tint = Color(0xFFB0251C)
                                    )
                                }

                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog for Add / Edit Student
    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                editMode = false
                currentStudent = null
                studentName = TextFieldValue("")
                studentIdNumber = TextFieldValue("")
                studentCourseYear = TextFieldValue("")
            },
            title = {
                Text(
                    if (editMode) "Edit Student" else "Add New Student",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        label = { Text("Student Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = studentIdNumber,
                        onValueChange = { newValue: TextFieldValue ->
                            // Only allow numeric input
                            val text = newValue.text
                            if (text.all { char: Char -> char.isDigit() } || text.isEmpty()) {
                                studentIdNumber = newValue
                            }
                        },
                        label = { Text("Student ID Number") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        enabled = !editMode // Disable ID editing when in edit mode
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = studentCourseYear,
                        onValueChange = { studentCourseYear = it },
                        label = { Text("Year/Course") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = studentName.text.trim()
                        val idNumText = studentIdNumber.text.trim()
                        val course = studentCourseYear.text.trim()

                        if (name.isNotBlank() && idNumText.isNotBlank() && course.isNotBlank()) {
                            // Validate and convert ID number to Int
                            val idNum = try {
                                idNumText.toInt()
                            } catch (e: NumberFormatException) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Please enter a valid student ID number.")
                                }
                                return@TextButton
                            }

                            if (!editMode) {
                                val duplicate = students.any {
                                    it.studentIdNumber == idNum
                                }

                                if (duplicate) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Student with this ID already exists.")
                                    }
                                    return@TextButton
                                }
                            }

                            if (editMode && currentStudent != null) {
                                // Use original student's ID number when editing
                                val updatedStudent = currentStudent!!.copy(
                                    studentName = name,
                                    courseYear = course
                                )
                                viewModel.updateStudent(updatedStudent)
                                scope.launch { snackbarHostState.showSnackbar("Student updated.") }
                            } else {
                                val newStudent = StudentEntity(
                                    studentName = name,
                                    studentIdNumber = idNum,
                                    classId = classId,
                                    courseYear = course
                                )
                                viewModel.addStudent(newStudent)
                                scope.launch { snackbarHostState.showSnackbar("Student added.") }
                            }

                            // Reset fields and close dialog
                            studentName = TextFieldValue("")
                            studentIdNumber = TextFieldValue("")
                            studentCourseYear = TextFieldValue("")
                            editMode = false
                            currentStudent = null
                            showDialog = false
                            keyboardController?.hide()
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar("Please fill out all fields.")
                            }
                        }
                    }
                ) {
                    Text(if (editMode) "Update" else "Add")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        editMode = false
                        currentStudent = null
                        studentName = TextFieldValue("")
                        studentIdNumber = TextFieldValue("")
                        studentCourseYear = TextFieldValue("")
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirmation && studentToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
                studentToDelete = null
            },
            title = {
                Text("Delete Student", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            },
            text = {
                Text("Are you sure you want to delete ${studentToDelete?.studentName}? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        studentToDelete?.let { student ->
                            viewModel.deleteStudent(student)
                            scope.launch {
                                snackbarHostState.showSnackbar("Student deleted.")
                            }
                        }
                        showDeleteConfirmation = false
                        studentToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFB0251C))
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        studentToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
