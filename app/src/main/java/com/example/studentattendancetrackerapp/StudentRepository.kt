package com.example.studentattendancetrackerapp

class StudentRepository(private val studentDao: StudentDao) {

    suspend fun getStudentsByClass(classId: Int): List<StudentEntity> {
        return studentDao.getStudentsByClass(classId)
    }

    suspend fun addStudent(student: StudentEntity) {
        studentDao.insertStudent(student)
    }

    suspend fun updateStudent(student: StudentEntity) =
        studentDao.updateStudent(student)


    suspend fun deleteStudent(student: StudentEntity) {
        studentDao.deleteStudent(student)
    }

    suspend fun deleteStudentsByClass(classId: Int) {
        studentDao.deleteStudentsByClass(classId)
    }
}
