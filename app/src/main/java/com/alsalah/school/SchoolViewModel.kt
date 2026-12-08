package com.alsalah.school

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alsalah.school.data.SchoolRepository
import com.alsalah.school.data.Student
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class UiState(val loading: Boolean = false, val role: String? = null, val students: List<Student> = emptyList(), val error: String? = null)

@HiltViewModel
class SchoolViewModel @Inject constructor(private val repo: SchoolRepository) : ViewModel() {
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.observeStudents().catch { _state.value = _state.value.copy(error = it.localizedMessage ?: "تعذر تحميل الطلاب") }
                .collect { list -> _state.value = _state.value.copy(students = list) }
        }
    }

    fun signIn(email: String, password: String) = viewModelScope.launch {
        _state.value = _state.value.copy(loading = true, error = null)
        try { repo.signIn(email, password); val role = repo.currentRole(); _state.value = _state.value.copy(loading = false, role = role) }
        catch (e: Exception) { _state.value = _state.value.copy(loading = false, error = e.localizedMessage ?: "تعذر تسجيل الدخول") }
    }
    fun addStudent(name: String, classId: String, parentUid: String) = viewModelScope.launch {
        try { repo.addStudent(name, classId, parentUid) } catch (e: Exception) { _state.value = _state.value.copy(error = e.localizedMessage ?: "تعذر إضافة الطالب") }
    }
    fun deleteStudent(id: String) = viewModelScope.launch {
        try { repo.deleteStudent(id) } catch (e: Exception) { _state.value = _state.value.copy(error = e.localizedMessage ?: "تعذر حذف الطالب") }
    }
    fun signOut() = viewModelScope.launch { repo.signOut(); _state.value = UiState() }
}

