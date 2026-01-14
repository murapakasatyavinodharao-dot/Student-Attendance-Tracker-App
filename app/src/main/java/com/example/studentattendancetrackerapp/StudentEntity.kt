package com.example.studentattendancetrackerapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "StudentTable")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentName: String,
    val studentIdNumber: Int,
    val classId: Int, // Foreign key from ClassTable
    val courseYear: String // Added field
)
