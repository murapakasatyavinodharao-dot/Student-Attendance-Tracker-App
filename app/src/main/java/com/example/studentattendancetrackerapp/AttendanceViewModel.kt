package com.example.studentattendancetrackerapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AttendanceViewModel(private val repository: AttendanceRepository) : ViewModel() {

    private val _attendanceList = MutableStateFlow<List<AttendanceEntity>>(emptyList())
    val attendanceList: StateFlow<List<AttendanceEntity>> = _attendanceList

    private val _attendanceSummary = MutableStateFlow<List<AttendanceSummary>>(emptyList())
    val attendanceSummary: StateFlow<List<AttendanceSummary>> = _attendanceSummary

    // Load all attendance records for a specific date
    fun loadAttendance(date: String) {
        viewModelScope.launch {
            _attendanceList.value = repository.getAttendanceByDate(date)
        }
    }

    // Mark attendance for a student
    fun markAttendance(studentId: Int, date: String, status: String, classId: Int) {
        viewModelScope.launch {
            val attendance = AttendanceEntity(
                date = date,
                studentId = studentId,
                classId = classId, // required
                status = status
            )
            repository.insertAttendance(attendance)
            loadAttendance(date)
        }
    }

    // Load summary for a class
    fun loadSummary(classId: Int?) {
        viewModelScope.launch {
            _attendanceSummary.value = repository.getAttendanceSummary(classId)
        }
    }

    // Alternate save function
    fun saveAttendance(attendance: AttendanceEntity) {
        viewModelScope.launch {
            repository.insertAttendance(attendance)
        }
    }

    fun loadSummaryByDate(classId: Int, date: String) {
        viewModelScope.launch {
            _attendanceSummary.value = repository.getAttendanceByDateAndClass(date, classId)
                .groupBy { it.studentId }
                .map { (studentId, records) ->
                    AttendanceSummary(
                        studentId = studentId,
                        presentCount = records.count { it.status == "Present" },
                        absentCount = records.count { it.status == "Absent" },
                        lateCount = records.count { it.status == "Late" },
                        totalCount = records.size
                    )
                }
        }
    }
}
