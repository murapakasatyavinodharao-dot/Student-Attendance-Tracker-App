package com.example.studentattendancetrackerapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ClassTable")
data class ClassEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,                // Primary key, auto-incremented
    val className: String,          // e.g. "BSIT 2A"
    val subjectName: String         // e.g. "Object-Oriented Programming"
)
