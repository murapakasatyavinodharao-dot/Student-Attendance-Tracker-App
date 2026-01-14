package com.example.studentattendancetrackerapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class ClassViewModelFactory(
    private val repository: ClassRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClassViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClassViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}


