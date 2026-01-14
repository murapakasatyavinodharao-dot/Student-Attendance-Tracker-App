package com.example.studentattendancetrackerapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "AttendanceTable")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: String,
    val studentId: Int,
    val classId: Int,
    val status: String // "Present", "Absent", or "Late"
)
