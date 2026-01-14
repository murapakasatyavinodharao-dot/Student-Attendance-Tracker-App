package com.example.studentattendancetrackerapp

data class AttendanceSummary(
    val studentId: Int,
    val presentCount: Int,
    val absentCount: Int,
    val lateCount: Int,
    val totalCount: Int
)
