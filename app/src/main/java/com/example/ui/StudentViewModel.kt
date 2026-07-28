package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Student
import com.example.data.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOption(val label: String) {
    NAME_ASC("Nama (A - Z)"),
    NAME_DESC("Nama (Z - A)"),
    NIM_ASC("NIM (Urut)"),
    GPA_DESC("IPK (Tertinggi)")
}

data class StudentDirectoryUiState(
    val searchSummaryText: String = "",
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val totalProdiCount: Int = 0,
    val averageGpa: Double = 0.0
)

data class FilterState(
    val prodi: String,
    val angkatan: Int?,
    val status: String,
    val sortBy: SortOption
)

class StudentViewModel(private val repository: StudentRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedProdi = MutableStateFlow("Semua")
    val selectedProdi: StateFlow<String> = _selectedProdi.asStateFlow()

    private val _selectedAngkatan = MutableStateFlow<Int?>(null)
    val selectedAngkatan: StateFlow<Int?> = _selectedAngkatan.asStateFlow()

    private val _selectedStatus = MutableStateFlow("Semua")
    val selectedStatus: StateFlow<String> = _selectedStatus.asStateFlow()

    private val _sortBy = MutableStateFlow(SortOption.NAME_ASC)
    val sortBy: StateFlow<SortOption> = _sortBy.asStateFlow()

    private val _filterState = combine(_selectedProdi, _selectedAngkatan, _selectedStatus, _sortBy) { prodi, angkatan, status, sort ->
        FilterState(prodi, angkatan, status, sort)
    }

    private val _selectedStudentForDetail = MutableStateFlow<Student?>(null)
    val selectedStudentForDetail: StateFlow<Student?> = _selectedStudentForDetail.asStateFlow()

    private val _showAddEditDialog = MutableStateFlow(false)
    val showAddEditDialog: StateFlow<Boolean> = _showAddEditDialog.asStateFlow()

    private val _studentToEdit = MutableStateFlow<Student?>(null)
    val studentToEdit: StateFlow<Student?> = _studentToEdit.asStateFlow()

    private val _studentToDelete = MutableStateFlow<Student?>(null)
    val studentToDelete: StateFlow<Student?> = _studentToDelete.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    val availableProdiList = listOf(
        "Semua",
        "Sistem Informasi",
        "Teknik Informatika",
        "Manajemen",
        "Akuntansi",
        "Teknik Elektro",
        "Desain Komunikasi Visual"
    )

    val availableAngkatanList = listOf(null, 2024, 2023, 2022, 2021, 2020)

    val availableStatusList = listOf("Semua", "Aktif", "Cuti", "Lulus")

    // Featured / User profile student (Yohanes Ananto Putro)
    val featuredStudent: StateFlow<Student?> = repository.allStudents.combine(_searchQuery) { list, _ ->
        list.firstOrNull { it.nim == "23083000005" } ?: list.firstOrNull { it.isPinned }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val studentsList: StateFlow<List<Student>> = combine(
        repository.allStudents,
        _searchQuery,
        _filterState
    ) { allStudents, query, filter ->
        allStudents.filter { student ->
            val matchesQuery = query.isBlank() ||
                    student.name.contains(query, ignoreCase = true) ||
                    student.nim.contains(query, ignoreCase = true) ||
                    student.prodi.contains(query, ignoreCase = true)

            val matchesProdi = filter.prodi == "Semua" || student.prodi.equals(filter.prodi, ignoreCase = true)
            val matchesAngkatan = filter.angkatan == null || student.angkatan == filter.angkatan
            val matchesStatus = filter.status == "Semua" || student.status.equals(filter.status, ignoreCase = true)

            matchesQuery && matchesProdi && matchesAngkatan && matchesStatus
        }.let { filtered ->
            when (filter.sortBy) {
                SortOption.NAME_ASC -> filtered.sortedBy { it.name }
                SortOption.NAME_DESC -> filtered.sortedByDescending { it.name }
                SortOption.NIM_ASC -> filtered.sortedBy { it.nim }
                SortOption.GPA_DESC -> filtered.sortedByDescending { it.gpa }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val stats: StateFlow<StudentDirectoryUiState> = repository.allStudents.combine(studentsList) { all, filtered ->
        val totalCount = all.size
        val activeCount = all.count { it.status == "Aktif" }
        val totalProdiCount = all.map { it.prodi }.distinct().size
        val avgGpa = if (all.isNotEmpty()) all.map { it.gpa }.average() else 0.0

        val filterActive = _selectedProdi.value != "Semua" || _selectedAngkatan.value != null || _selectedStatus.value != "Semua" || _searchQuery.value.isNotBlank()
        val summary = if (filterActive) {
            "Menampilkan ${filtered.size} dari $totalCount mahasiswa"
        } else {
            "Total $totalCount mahasiswa terdaftar"
        }

        StudentDirectoryUiState(
            searchSummaryText = summary,
            totalCount = totalCount,
            activeCount = activeCount,
            totalProdiCount = totalProdiCount,
            averageGpa = avgGpa
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudentDirectoryUiState()
    )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onProdiSelect(prodi: String) {
        _selectedProdi.value = prodi
    }

    fun onAngkatanSelect(angkatan: Int?) {
        _selectedAngkatan.value = angkatan
    }

    fun onStatusSelect(status: String) {
        _selectedStatus.value = status
    }

    fun onSortBySelect(sort: SortOption) {
        _sortBy.value = sort
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedProdi.value = "Semua"
        _selectedAngkatan.value = null
        _selectedStatus.value = "Semua"
        _sortBy.value = SortOption.NAME_ASC
    }

    fun selectStudentForDetail(student: Student?) {
        _selectedStudentForDetail.value = student
    }

    fun openAddStudentDialog() {
        _studentToEdit.value = null
        _showAddEditDialog.value = true
    }

    fun openEditStudentDialog(student: Student) {
        _studentToEdit.value = student
        _showAddEditDialog.value = true
    }

    fun closeAddEditDialog() {
        _showAddEditDialog.value = false
        _studentToEdit.value = null
    }

    fun promptDeleteStudent(student: Student) {
        _studentToDelete.value = student
    }

    fun dismissDeleteDialog() {
        _studentToDelete.value = null
    }

    fun executeDeleteStudent() {
        val student = _studentToDelete.value ?: return
        viewModelScope.launch {
            repository.deleteStudent(student)
            _userMessage.value = "Mahasiswa ${student.name} berhasil dihapus"
            _studentToDelete.value = null
            if (_selectedStudentForDetail.value?.id == student.id) {
                _selectedStudentForDetail.value = null
            }
        }
    }

    fun saveStudent(
        id: Int,
        nim: String,
        name: String,
        prodi: String,
        angkatan: Int,
        semester: Int,
        status: String,
        gpa: Double,
        email: String,
        phone: String
    ) {
        viewModelScope.launch {
            if (id == 0) {
                // New student
                val newStudent = Student(
                    nim = nim,
                    name = name,
                    prodi = prodi,
                    angkatan = angkatan,
                    semester = semester,
                    status = status,
                    gpa = gpa,
                    email = if (email.isBlank()) "${nim.lowercase()}@student.ac.id" else email,
                    phone = phone,
                    isPinned = (nim == "23083000005"),
                    avatarColorIndex = (0..9).random()
                )
                repository.insertStudent(newStudent)
                _userMessage.value = "Mahasiswa $name berhasil ditambahkan"
            } else {
                // Existing student update
                val existing = _studentToEdit.value
                val updatedStudent = Student(
                    id = id,
                    nim = nim,
                    name = name,
                    prodi = prodi,
                    angkatan = angkatan,
                    semester = semester,
                    status = status,
                    gpa = gpa,
                    email = email,
                    phone = phone,
                    isPinned = existing?.isPinned ?: (nim == "23083000005"),
                    avatarColorIndex = existing?.avatarColorIndex ?: 0
                )
                repository.updateStudent(updatedStudent)
                _userMessage.value = "Data $name berhasil diperbarui"
                if (_selectedStudentForDetail.value?.id == id) {
                    _selectedStudentForDetail.value = updatedStudent
                }
            }
            closeAddEditDialog()
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }
}

class StudentViewModelFactory(private val repository: StudentRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StudentViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
