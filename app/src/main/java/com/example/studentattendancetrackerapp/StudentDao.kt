package com.example.studentattendancetrackerapp

import androidx.room.*

@Dao
interface StudentDao {

    // Get all students under a specific class
    @Query("SELECT * FROM StudentTable WHERE classId = :classId")
    suspend fun getStudentsByClass(classId: Int): List<StudentEntity>

    // Insert new student
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity)

    @Update
    suspend fun updateStudent(student: StudentEntity)


    // Delete specific student
    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    // Optional: delete all students under a class (e.g., if class deleted)
    @Query("DELETE FROM StudentTable WHERE classId = :classId")
    suspend fun deleteStudentsByClass(classId: Int)

    // Get student count for a specific class
    @Query("SELECT COUNT(*) FROM StudentTable WHERE classId = :classId")
    suspend fun getStudentCountByClass(classId: Int): Int
}
