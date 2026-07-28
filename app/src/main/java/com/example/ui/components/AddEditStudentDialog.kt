package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Student

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditStudentDialog(
    studentToEdit: Student?,
    availableProdiList: List<String>,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditMode = studentToEdit != null

    var nim by remember { mutableStateOf(studentToEdit?.nim ?: "") }
    var name by remember { mutableStateOf(studentToEdit?.name ?: "") }
    var selectedProdi by remember {
        mutableStateOf(
            studentToEdit?.prodi ?: availableProdiList.firstOrNull { it != "Semua" } ?: "Sistem Informasi"
        )
    }
    var angkatanText by remember { mutableStateOf(studentToEdit?.angkatan?.toString() ?: "2023") }
    var semesterText by remember { mutableStateOf(studentToEdit?.semester?.toString() ?: "6") }
    var selectedStatus by remember { mutableStateOf(studentToEdit?.status ?: "Aktif") }
    var gpaText by remember { mutableStateOf(studentToEdit?.gpa?.toString() ?: "3.50") }
    var email by remember { mutableStateOf(studentToEdit?.email ?: "") }
    var phone by remember { mutableStateOf(studentToEdit?.phone ?: "") }

    var prodiExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    var nimError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var gpaError by remember { mutableStateOf<String?>(null) }

    val prodiOptions = availableProdiList.filter { it != "Semua" }
    val statusOptions = listOf("Aktif", "Cuti", "Lulus")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditMode) "Edit Data Mahasiswa" else "Tambah Mahasiswa Baru",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Name Input
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = if (it.isBlank()) "Nama tidak boleh kosong" else null
                    },
                    label = { Text("Nama Lengkap") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_student_name")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // NIM Input
                OutlinedTextField(
                    value = nim,
                    onValueChange = {
                        nim = it
                        nimError = if (it.isBlank()) "NIM tidak boleh kosong" else null
                    },
                    label = { Text("NIM (Nomor Induk Mahasiswa)") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Badge, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = nimError != null,
                    supportingText = nimError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_student_nim")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Prodi Dropdown
                ExposedDropdownMenuBox(
                    expanded = prodiExpanded,
                    onExpandedChange = { prodiExpanded = !prodiExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedProdi,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Program Studi / Jurusan") },
                        leadingIcon = { Icon(imageVector = Icons.Default.School, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = prodiExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("dropdown_prodi")
                    )

                    ExposedDropdownMenu(
                        expanded = prodiExpanded,
                        onDismissRequest = { prodiExpanded = false }
                    ) {
                        prodiOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedProdi = option
                                    prodiExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Angkatan & Semester Row
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = angkatanText,
                        onValueChange = { angkatanText = it },
                        label = { Text("Angkatan") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_angkatan")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = semesterText,
                        onValueChange = { semesterText = it },
                        label = { Text("Semester") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_semester")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Status & GPA Row
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Status Dropdown
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedStatus,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Status") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                                .testTag("dropdown_status")
                        )

                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            statusOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        selectedStatus = option
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // GPA Input
                    OutlinedTextField(
                        value = gpaText,
                        onValueChange = {
                            gpaText = it
                            val parsed = it.toDoubleOrNull()
                            gpaError = if (parsed == null || parsed < 0.0 || parsed > 4.0) {
                                "0.0 - 4.0"
                            } else null
                        },
                        label = { Text("IPK") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Grade, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = gpaError != null,
                        supportingText = gpaError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_gpa")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Mahasiswa") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_email")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Phone
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Nomor HP / WhatsApp") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_phone")
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    var isValid = true
                    if (name.isBlank()) {
                        nameError = "Nama tidak boleh kosong"
                        isValid = false
                    }
                    if (nim.isBlank()) {
                        nimError = "NIM tidak boleh kosong"
                        isValid = false
                    }
                    val parsedGpa = gpaText.toDoubleOrNull()
                    if (parsedGpa == null || parsedGpa < 0.0 || parsedGpa > 4.0) {
                        gpaError = "IPK harus antara 0.00 dan 4.00"
                        isValid = false
                    }

                    if (isValid) {
                        val angkatanInt = angkatanText.toIntOrNull() ?: 2023
                        val semesterInt = semesterText.toIntOrNull() ?: 1
                        onSave(
                            studentToEdit?.id ?: 0,
                            nim.trim(),
                            name.trim(),
                            selectedProdi,
                            angkatanInt,
                            semesterInt,
                            selectedStatus,
                            parsedGpa ?: 3.50,
                            email.trim(),
                            phone.trim()
                        )
                    }
                },
                modifier = Modifier.testTag("save_student_button")
            ) {
                Text(if (isEditMode) "Simpan Perubahan" else "Tambah Mahasiswa", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_student_button")
            ) {
                Text("Batal")
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}
