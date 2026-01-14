package com.example.studentattendancetrackerapp

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceMarkingScreen(
    classId: Int,

    // Init StudentViewModel manually using factory
    studentViewModel: StudentViewModel = run {
        val context = LocalContext.current
        val studentDao = AppDatabase.getDatabase(context).studentDao()
        val studentRepo = StudentRepository(studentDao)
        val factory = StudentViewModelFactory(studentRepo)
        viewModel(factory = factory)
    },

    // Init AttendanceViewModel manually using factory
    attendanceViewModel: AttendanceViewModel = run {
        val context = LocalContext.current
        val attendanceDao = AppDatabase.getDatabase(context).attendanceDao()
        val attendanceRepo = AttendanceRepository(attendanceDao)
        val factory = AttendanceViewModelFactory(attendanceRepo)
        viewModel(factory = factory)
    }
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var selectedDate by remember { mutableStateOf("") }

    // Live list of students + attendance data
    val students by studentViewModel.students.collectAsState()
    val attendanceList by attendanceViewModel.attendanceList.collectAsState()

    // Load students for this class
    LaunchedEffect(classId) {
        studentViewModel.loadStudents(classId)
    }

    // Load attendance whenever the selected date changes
    LaunchedEffect(selectedDate) {
        if (selectedDate.isNotBlank()) {
            attendanceViewModel.loadAttendance(selectedDate)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mark Attendance", color = Color.Black) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AccentColor)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {

            // Setup date picker parts
            val calendar = Calendar.getInstance()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val datePickerDialog = DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    selectedDate = dateFormat.format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            // Date picker UI field
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedDate,
                    onValueChange = {},
                    label = { Text("Select Date") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )

                // Invisible clickable layer to open the date picker
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { datePickerDialog.show() }
                )
            }

            // Student list
            LazyColumn {
                items(students) { student ->

                    // Check if student already has attendance for selected date
                    val existingAttendance = attendanceList.firstOrNull {
                        it.studentId == student.id && it.date == selectedDate
                    }

                    // Keep track of chosen status (Present, Absent, Late)
                    var status by remember(selectedDate, student.id, existingAttendance) {
                        mutableStateOf(existingAttendance?.status ?: "")
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            // Student info
                            Text(
                                student.studentName,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("ID: ${student.studentIdNumber}")
                            Text("Course/Year: ${student.courseYear}")

                            // Attendance chips (selection buttons)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                AttendanceChip(
                                    label = "Present",
                                    selected = status == "Present",
                                    color = Color(0xFF4CAF50)
                                ) { status = "Present" }

                                AttendanceChip(
                                    label = "Absent",
                                    selected = status == "Absent",
                                    color = Color(0xFFF44336)
                                ) { status = "Absent" }

                                AttendanceChip(
                                    label = "Late",
                                    selected = status == "Late",
                                    color = Color(0xFFFFC107)
                                ) { status = "Late" }
                            }

                            // Save button for each student
                            Button(
                                onClick = {
                                    when {
                                        selectedDate.isBlank() -> {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Please select a date first")
                                            }
                                        }

                                        status.isBlank() -> {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Please select an attendance status")
                                            }
                                        }

                                        else -> {
                                            // Save or update attendance
                                            attendanceViewModel.saveAttendance(
                                                AttendanceEntity(
                                                    date = selectedDate,
                                                    studentId = student.id,
                                                    classId = classId,
                                                    status = status
                                                )
                                            )

                                            // Refresh list
                                            attendanceViewModel.loadAttendance(selectedDate)

                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "Attendance saved for ${student.studentName}"
                                                )
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .align(Alignment.CenterHorizontally)
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            }
        }
    }
}

// Simple selectable chip UI
@Composable
fun AttendanceChip(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .height(40.dp)
            .wrapContentWidth()
            .clickable(onClick = onClick),
        color = if (selected) color else Color.LightGray,
        shape = MaterialTheme.shapes.small,
        tonalElevation = if (selected) 4.dp else 0.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .fillMaxHeight()
        ) {
            Text(label, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
