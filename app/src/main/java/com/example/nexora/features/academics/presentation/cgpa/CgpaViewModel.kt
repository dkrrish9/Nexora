package com.example.nexora.features.academics.presentation.cgpa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.academics.domain.model.Grade
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class CgpaState(
    val grades: List<Grade> = emptyList(),
    val cgpa: Float = 0f,
    val isLoading: Boolean = true
)

@HiltViewModel
class CgpaViewModel @Inject constructor(
    private val academicsRepository: AcademicsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CgpaState())
    val state: StateFlow<CgpaState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            academicsRepository.observeGrades().collect { list ->
                val cgpa = calculateCgpa(list)
                _state.value = _state.value.copy(
                    grades = list,
                    cgpa = cgpa,
                    isLoading = false
                )
            }
        }
    }

    private fun calculateCgpa(grades: List<Grade>): Float {
        if (grades.isEmpty()) return 0f
        var totalCredits = 0
        var totalPoints = 0f
        grades.forEach {
            totalCredits += it.credits
            totalPoints += (it.credits * it.gradeValue)
        }
        return if (totalCredits > 0) totalPoints / totalCredits else 0f
    }

    fun addGrade(subjectName: String, credits: Int, gradeValue: Float, semester: Int) {
        viewModelScope.launch {
            val grade = Grade(
                id = UUID.randomUUID().toString(),
                subjectName = subjectName,
                credits = credits,
                gradeValue = gradeValue,
                semester = semester
            )
            academicsRepository.addGrade(grade)
        }
    }

    fun deleteGrade(gradeId: String) {
        viewModelScope.launch {
            academicsRepository.deleteGrade(gradeId)
        }
    }
}
