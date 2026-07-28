package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nim: String,
    val name: String,
    val prodi: String,
    val angkatan: Int,
    val semester: Int,
    val status: String = "Aktif", // "Aktif", "Cuti", "Lulus"
    val gpa: Double = 3.50,
    val email: String = "",
    val phone: String = "",
    val isPinned: Boolean = false,
    val avatarColorIndex: Int = 0
)
