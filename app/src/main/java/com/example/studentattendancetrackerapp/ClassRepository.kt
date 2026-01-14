package com.example.studentattendancetrackerapp

class ClassRepository(private val classDao: ClassDao) {

    // Get all classes from the database
    suspend fun getAllClasses(): List<ClassEntity> {
        return classDao.getAllClasses()
    }

    // Insert a new class
    suspend fun insertClass(classEntity: ClassEntity) {
        classDao.insertClass(classEntity)
    }

    // Update existing class
    suspend fun updateClass(classEntity: ClassEntity) {
        classDao.updateClass(classEntity)
    }

    // Delete a class
    suspend fun deleteClass(classEntity: ClassEntity) {
        classDao.deleteClass(classEntity)
    }
}
