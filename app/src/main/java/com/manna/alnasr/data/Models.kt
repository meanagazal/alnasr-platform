package com.manna.alnasr.data

enum class UserRole { ADMIN, TEACHER, FAMILY }

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val linkedStudentId: Int? = null,
    val active: Boolean = true
)

data class Student(
    val id: Int,
    val name: String,
    val age: Int,
    val circleId: Int,
    val guardian: String,
    val phone: String,
    val points: Int = 0
)

data class Halaqa(
    val id: Int,
    val name: String,
    val teacherName: String,
    val days: String,
    val time: String
)

data class Book(
    val id: Int,
    val title: String,
    val hadithCount: Int,
    val level: String
)

data class AttendanceRecord(
    val id: Int,
    val studentId: Int,
    val date: String,
    val status: String,
    val note: String = ""
)

data class ProgressRecord(
    val id: Int,
    val studentId: Int,
    val bookId: Int,
    val memorized: Int,
    val reviewed: Int,
    val rating: Int,
    val note: String,
    val date: String
)

data class Certificate(
    val id: Int,
    val studentId: Int,
    val title: String,
    val date: String
)

data class AppSnapshot(
    val users: List<User> = emptyList(),
    val students: List<Student> = emptyList(),
    val circles: List<Halaqa> = emptyList(),
    val books: List<Book> = emptyList(),
    val attendance: List<AttendanceRecord> = emptyList(),
    val progress: List<ProgressRecord> = emptyList(),
    val certificates: List<Certificate> = emptyList()
)
