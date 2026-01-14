package com.example.studentattendancetrackerapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ClassViewModel(private val repository: ClassRepository) : ViewModel() {

    // Holds the list of classes (UI state)
    private val _classList = MutableStateFlow<List<ClassEntity>>(emptyList())
    val classList: StateFlow<List<ClassEntity>> = _classList.asStateFlow()

    // Load all classes from the DB
    fun loadClasses() {
        viewModelScope.launch {
            _classList.value = repository.getAllClasses()
        }
    }

    // Add a new class
    fun addClass(className: String, subjectName: String) {
        viewModelScope.launch {
            val newClass = ClassEntity(className = className, subjectName = subjectName)
            repository.insertClass(newClass)
            loadClasses() // refresh list
        }
    }

    // Update an existing class
    fun updateClass(classEntity: ClassEntity) {
        viewModelScope.launch {
            repository.updateClass(classEntity)
            loadClasses()
        }
    }

    // Delete a class
    fun deleteClass(classEntity: ClassEntity) {
        viewModelScope.launch {
            repository.deleteClass(classEntity)
            loadClasses()
        }
    }
}
