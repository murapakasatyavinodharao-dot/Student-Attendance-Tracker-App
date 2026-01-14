package com.example.studentattendancetrackerapp

import androidx.room.*

@Dao
interface ClassDao {

    // Get all classes
    @Query("SELECT * FROM ClassTable ORDER BY id DESC")
    suspend fun getAllClasses(): List<ClassEntity>

    // Insert a new class
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(classEntity: ClassEntity)

    // Update existing class details
    @Update
    suspend fun updateClass(classEntity: ClassEntity)

    // Delete a class
    @Delete
    suspend fun deleteClass(classEntity: ClassEntity)
}
