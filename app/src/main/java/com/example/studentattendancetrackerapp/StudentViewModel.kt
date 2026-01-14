package com.example.studentattendancetrackerapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StudentViewModel(private val repository: StudentRepository) : ViewModel() {

    private val _students = MutableStateFlow<List<StudentEntity>>(emptyList())
    val students: StateFlow<List<StudentEntity>> = _students

    fun loadStudents(classId: Int) {
        viewModelScope.launch {
            _students.value = repository.getStudentsByClass(classId)
        }
    }

    fun addStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.addStudent(student)
            student.classId?.let { loadStudents(it) } // refresh list after adding
        }
    }

    fun updateStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.updateStudent(student)
            loadStudents(student.classId) // refresh list after updating
        }
    }


    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            student.classId?.let { loadStudents(it) } // refresh list after delete
        }
    }
}
