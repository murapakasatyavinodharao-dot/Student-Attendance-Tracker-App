package com.example.studentattendancetrackerapp

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceSummaryScreen(
    classId: Int?,

    // Set up AttendanceViewModel using factory
    viewModel: AttendanceViewModel = run {
        val context = LocalContext.current
        val dao = AppDatabase.getDatabase(context).attendanceDao()
        val repository = AttendanceRepository(dao)
        val factory = AttendanceViewModelFactory(repository)
        viewModel(factory = factory)
    },

    // Set up StudentViewModel using factory
    studentViewModel: StudentViewModel = run {
        val context = LocalContext.current
        val dao = AppDatabase.getDatabase(context).studentDao()
        val repository = StudentRepository(dao)
        val factory = StudentViewModelFactory(repository)
        viewModel(factory = factory)
    }
) {
    // Data from the viewmodels
    val summaryList by viewModel.attendanceSummary.collectAsState()
    val students by studentViewModel.students.collectAsState()

    // Date for filtering
    var selectedDate by remember { mutableStateOf("") }

    val context = LocalContext.current

    // Load initial data when classId is available
    LaunchedEffect(classId) {
        classId?.let {
            viewModel.loadSummary(it)
            studentViewModel.loadStudents(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance Summary", color = Color.Black) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AccentColor)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ----- Compute overall statistics -----
            val totalStudents = summaryList.size
            val totalPresent = summaryList.sumOf { it.presentCount }
            val totalAbsent = summaryList.sumOf { it.absentCount }
            val totalLate = summaryList.sumOf { it.lateCount }
            val totalRecords = totalPresent + totalAbsent + totalLate

            // Overall percentage of attendance
            val overallPercentage =
                if (totalRecords > 0) (totalPresent.toFloat() / totalRecords * 100).toInt()
                else 0

            // ----- Statistics card at the top -----
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Text(
                        "Attendance Statistics",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Total students + overall %
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                totalStudents.toString(),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Total Students",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }

                        Column {
                            Text(
                                "$overallPercentage%",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF4CAF50)
                            )
                            Text(
                                "Overall Attendance",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(12.dp))

                    // Present / Absent / Late breakdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatisticItem(totalPresent.toString(), "Present", Color(0xFF4CAF50))
                        StatisticItem(totalAbsent.toString(), "Absent", Color(0xFFF44336))
                        StatisticItem(totalLate.toString(), "Late", Color(0xFFFFC107))
                    }
                }
            }

            // ----- DATE PICKER -----
            val calendar = Calendar.getInstance()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            val datePickerDialog = DatePickerDialog(
                context,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    selectedDate = dateFormat.format(calendar.time) // Set chosen date
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            // Date picker textfield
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

                // Tap anywhere on the field opens date picker
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { datePickerDialog.show() }
                )
            }

            // Button to apply date filter
            Button(
                onClick = {
                    if (classId != null && selectedDate.isNotBlank()) {
                        viewModel.loadSummaryByDate(classId, selectedDate)
                    }
                },
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Apply Filter")
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // ----- Summary list -----
            if (summaryList.isEmpty()) {

                // If no data to show
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No attendance data for this date.")
                }

            } else {

                // Show per-student summary rows
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(summaryList) { s ->
                        val student = students.find { it.id == s.studentId }

                        SummaryRow(
                            name = student?.studentName ?: "Unknown",
                            present = s.presentCount,
                            absent = s.absentCount,
                            late = s.lateCount,
                            total = s.totalCount
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryRow(
    name: String,
    present: Int,
    absent: Int,
    late: Int,
    total: Int
) {
    // Compute % for progress bar
    val percentage =
        if (total > 0) (present.toFloat() / total * 100).toInt() else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Student name
            Text(
                name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Count details
            Text("Present: $present | Absent: $absent | Late: $late")

            Spacer(modifier = Modifier.height(6.dp))

            // Progress bar based on present count
            LinearProgressIndicator(
                progress = if (total > 0) present.toFloat() / total else 0f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .padding(vertical = 5.dp),
                color = Color(0xFF4CAF50)
            )

            Text("Attendance: $percentage%", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun StatisticItem(value: String, label: String, color: Color) {
    // Small row item showing one statistic (Present, Absent, Late)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
    }
}
