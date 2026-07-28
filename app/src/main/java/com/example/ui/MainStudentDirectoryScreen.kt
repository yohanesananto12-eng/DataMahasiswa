package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AddEditStudentDialog
import com.example.ui.components.FeaturedStudentCard
import com.example.ui.components.FilterChipsRow
import com.example.ui.components.StudentCard
import com.example.ui.components.StudentDetailSheet
import com.example.ui.components.StudentStatsBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainStudentDirectoryScreen(
    viewModel: StudentViewModel,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedProdi by viewModel.selectedProdi.collectAsStateWithLifecycle()
    val selectedAngkatan by viewModel.selectedAngkatan.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatus.collectAsStateWithLifecycle()
    val sortBy by viewModel.sortBy.collectAsStateWithLifecycle()
    val studentsList by viewModel.studentsList.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val featuredStudent by viewModel.featuredStudent.collectAsStateWithLifecycle()

    val selectedStudentForDetail by viewModel.selectedStudentForDetail.collectAsStateWithLifecycle()
    val showAddEditDialog by viewModel.showAddEditDialog.collectAsStateWithLifecycle()
    val studentToEdit by viewModel.studentToEdit.collectAsStateWithLifecycle()
    val studentToDelete by viewModel.studentToDelete.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(userMessage) {
        userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUserMessage()
        }
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Daftar Mahasiswa",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Direktori & Filter Akademik",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openAddStudentDialog() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_student_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Mahasiswa")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 88.dp, start = 16.dp, end = 16.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Featured User Profile Card (Yohanes Ananto Putro)
            item(key = "featured_profile") {
                FeaturedStudentCard(
                    student = featuredStudent,
                    onCardClick = { viewModel.selectStudentForDetail(it) },
                    onFilterProdiClick = { prodi -> viewModel.onProdiSelect(prodi) }
                )
            }

            // 2. Search Bar Field
            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = { Text("Cari nama, NIM, atau prodi...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Cari")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Hapus Pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_student_field")
                )
            }

            // 3. Stats Dashboard Banner
            item(key = "stats_banner") {
                StudentStatsBanner(stats = stats)
            }

            // 4. Filter Chips Section (Prodi / Jurusan & Tahun Angkatan)
            item(key = "filter_chips") {
                FilterChipsRow(
                    prodiList = viewModel.availableProdiList,
                    selectedProdi = selectedProdi,
                    onProdiSelect = { viewModel.onProdiSelect(it) },
                    angkatanList = viewModel.availableAngkatanList,
                    selectedAngkatan = selectedAngkatan,
                    onAngkatanSelect = { viewModel.onAngkatanSelect(it) },
                    statusList = viewModel.availableStatusList,
                    selectedStatus = selectedStatus,
                    onStatusSelect = { viewModel.onStatusSelect(it) },
                    currentSort = sortBy,
                    onSortSelect = { viewModel.onSortBySelect(it) },
                    onResetFilters = { viewModel.resetFilters() }
                )
            }

            // 5. Students List or Empty State
            if (studentsList.isEmpty()) {
                item(key = "empty_state") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                            .testTag("empty_state_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonSearch,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Data Mahasiswa Tidak Ditemukan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Tidak ada mahasiswa yang sesuai dengan pencarian atau filter yang dipilih.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { viewModel.resetFilters() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("reset_empty_state_button")
                            ) {
                                Text("Reset Semua Filter")
                            }
                        }
                    }
                }
            } else {
                items(
                    items = studentsList,
                    key = { it.id }
                ) { student ->
                    StudentCard(
                        student = student,
                        onCardClick = { viewModel.selectStudentForDetail(it) }
                    )
                }
            }
        }
    }

    // Modal Bottom Sheet for Detail View
    selectedStudentForDetail?.let { student ->
        StudentDetailSheet(
            student = student,
            sheetState = sheetState,
            onDismiss = { viewModel.selectStudentForDetail(null) },
            onEditClick = {
                viewModel.selectStudentForDetail(null)
                viewModel.openEditStudentDialog(it)
            },
            onDeleteClick = {
                viewModel.promptDeleteStudent(it)
            }
        )
    }

    // Dialog for Adding / Editing Student
    if (showAddEditDialog) {
        AddEditStudentDialog(
            studentToEdit = studentToEdit,
            availableProdiList = viewModel.availableProdiList,
            onDismiss = { viewModel.closeAddEditDialog() },
            onSave = { id, nim, name, prodi, angkatan, semester, status, gpa, email, phone ->
                viewModel.saveStudent(id, nim, name, prodi, angkatan, semester, status, gpa, email, phone)
            }
        )
    }

    // AlertDialog for Delete Confirmation
    studentToDelete?.let { student ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissDeleteDialog() },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Apakah Anda yakin ingin menghapus data mahasiswa ${student.name} (NIM: ${student.nim})?") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.executeDeleteStudent() },
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissDeleteDialog() },
                    modifier = Modifier.testTag("cancel_delete_button")
                ) {
                    Text("Batal")
                }
            }
        )
    }
}
