package com.manna.alnasr.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppRepository(context: Context) {
    private val prefs = context.getSharedPreferences("alnasr_hadith_v1", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppSnapshot> = _state

    fun login(email: String, password: String): User? =
        _state.value.users.firstOrNull { it.active && it.email.equals(email.trim(), true) && it.password == password }

    fun addStudent(name: String, age: Int, circleId: Int, guardian: String, phone: String) {
        val s = _state.value
        val id = (s.students.maxOfOrNull { it.id } ?: 0) + 1
        update(s.copy(students = s.students + Student(id, name, age, circleId, guardian, phone)))
    }

    fun addCircle(name: String, teacher: String, days: String, time: String) {
        val s = _state.value
        val id = (s.circles.maxOfOrNull { it.id } ?: 0) + 1
        update(s.copy(circles = s.circles + Halaqa(id, name, teacher, days, time)))
    }

    fun markAttendance(studentId: Int, status: String, note: String = "") {
        val s = _state.value
        val today = dateNow()
        val filtered = s.attendance.filterNot { it.studentId == studentId && it.date == today }
        val id = (s.attendance.maxOfOrNull { it.id } ?: 0) + 1
        update(s.copy(attendance = filtered + AttendanceRecord(id, studentId, today, status, note)))
    }

    fun saveProgress(studentId: Int, bookId: Int, memorized: Int, reviewed: Int, rating: Int, note: String) {
        val s = _state.value
        val id = (s.progress.maxOfOrNull { it.id } ?: 0) + 1
        update(s.copy(progress = s.progress + ProgressRecord(id, studentId, bookId, memorized, reviewed, rating, note, dateNow())))
    }

    fun addUser(name: String, email: String, password: String, role: UserRole, linkedStudentId: Int?) {
        val s = _state.value
        val id = (s.users.maxOfOrNull { it.id } ?: 0) + 1
        update(s.copy(users = s.users + User(id, name, email, password, role, linkedStudentId)))
    }

    fun issueCertificate(studentId: Int, title: String) {
        val s = _state.value
        val id = (s.certificates.maxOfOrNull { it.id } ?: 0) + 1
        update(s.copy(certificates = s.certificates + Certificate(id, studentId, title, dateNow())))
    }

    fun resetDemo() { update(seed()) }

    private fun update(value: AppSnapshot) {
        _state.value = value
        save(value)
    }

    private fun dateNow(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun seed(): AppSnapshot {
        val books = listOf(
            Book(1, "الأربعون النووية", 42, "مبتدئ"),
            Book(2, "المنتخب من رياض الصالحين", 100, "متوسط"),
            Book(3, "المائة اللباب", 100, "متوسط"),
            Book(4, "العمدة", 50, "متقدم"),
            Book(5, "حصن الفتاة", 40, "مبتدئ"),
            Book(6, "رياض الصالحين", 1900, "مرجعي")
        )
        val circles = listOf(
            Halaqa(1, "حلقة الفجر", "أ. مريم", "السبت - الإثنين - الأربعاء", "06:00"),
            Halaqa(2, "حلقة المساء", "أ. سارة", "الأحد - الثلاثاء - الخميس", "17:00")
        )
        val students = listOf(
            Student(1, "ليان أحمد", 13, 1, "أحمد", "0590000001", 240),
            Student(2, "مريم خالد", 12, 1, "خالد", "0590000002", 190),
            Student(3, "نور محمد", 14, 2, "محمد", "0590000003", 310)
        )
        val users = listOf(
            User(1, "إدارة مسجد النصر", "admin@alnasr.app", "Admin123!", UserRole.ADMIN),
            User(2, "المحفظة مريم", "teacher@alnasr.app", "Teacher123!", UserRole.TEACHER),
            User(3, "ولي أمر ليان", "family@alnasr.app", "Family123!", UserRole.FAMILY, 1)
        )
        val attendance = listOf(
            AttendanceRecord(1, 1, dateNow(), "حاضر"),
            AttendanceRecord(2, 2, dateNow(), "حاضر"),
            AttendanceRecord(3, 3, dateNow(), "غائب", "بعذر")
        )
        val progress = listOf(
            ProgressRecord(1, 1, 1, 18, 14, 5, "ممتازة في الضبط", dateNow()),
            ProgressRecord(2, 2, 1, 12, 10, 4, "تحتاج مراجعة الحديث 10", dateNow()),
            ProgressRecord(3, 3, 2, 35, 28, 5, "تقدم مميز", dateNow())
        )
        return AppSnapshot(users, students, circles, books, attendance, progress, emptyList())
    }

    private fun load(): AppSnapshot {
        val raw = prefs.getString("snapshot", null) ?: return seed().also { save(it) }
        return runCatching { fromJson(JSONObject(raw)) }.getOrElse { seed().also { save(it) } }
    }

    private fun save(s: AppSnapshot) {
        prefs.edit().putString("snapshot", toJson(s).toString()).apply()
    }

    private fun toJson(s: AppSnapshot) = JSONObject().apply {
        put("users", JSONArray(s.users.map { JSONObject().apply { put("id",it.id);put("name",it.name);put("email",it.email);put("password",it.password);put("role",it.role.name);put("linked",it.linkedStudentId ?: JSONObject.NULL);put("active",it.active) } }))
        put("students", JSONArray(s.students.map { JSONObject().apply { put("id",it.id);put("name",it.name);put("age",it.age);put("circle",it.circleId);put("guardian",it.guardian);put("phone",it.phone);put("points",it.points) } }))
        put("circles", JSONArray(s.circles.map { JSONObject().apply { put("id",it.id);put("name",it.name);put("teacher",it.teacherName);put("days",it.days);put("time",it.time) } }))
        put("books", JSONArray(s.books.map { JSONObject().apply { put("id",it.id);put("title",it.title);put("count",it.hadithCount);put("level",it.level) } }))
        put("attendance", JSONArray(s.attendance.map { JSONObject().apply { put("id",it.id);put("student",it.studentId);put("date",it.date);put("status",it.status);put("note",it.note) } }))
        put("progress", JSONArray(s.progress.map { JSONObject().apply { put("id",it.id);put("student",it.studentId);put("book",it.bookId);put("memorized",it.memorized);put("reviewed",it.reviewed);put("rating",it.rating);put("note",it.note);put("date",it.date) } }))
        put("certificates", JSONArray(s.certificates.map { JSONObject().apply { put("id",it.id);put("student",it.studentId);put("title",it.title);put("date",it.date) } }))
    }

    private fun fromJson(o: JSONObject): AppSnapshot {
        fun arr(name: String) = o.optJSONArray(name) ?: JSONArray()
        val users = (0 until arr("users").length()).map { arr("users").getJSONObject(it) }.map { x -> User(x.getInt("id"),x.getString("name"),x.getString("email"),x.getString("password"),UserRole.valueOf(x.getString("role")),if(x.isNull("linked")) null else x.getInt("linked"),x.optBoolean("active",true)) }
        val students = (0 until arr("students").length()).map { arr("students").getJSONObject(it) }.map { x -> Student(x.getInt("id"),x.getString("name"),x.getInt("age"),x.getInt("circle"),x.getString("guardian"),x.getString("phone"),x.optInt("points",0)) }
        val circles = (0 until arr("circles").length()).map { arr("circles").getJSONObject(it) }.map { x -> Halaqa(x.getInt("id"),x.getString("name"),x.getString("teacher"),x.getString("days"),x.getString("time")) }
        val books = (0 until arr("books").length()).map { arr("books").getJSONObject(it) }.map { x -> Book(x.getInt("id"),x.getString("title"),x.getInt("count"),x.getString("level")) }
        val attendance = (0 until arr("attendance").length()).map { arr("attendance").getJSONObject(it) }.map { x -> AttendanceRecord(x.getInt("id"),x.getInt("student"),x.getString("date"),x.getString("status"),x.optString("note")) }
        val progress = (0 until arr("progress").length()).map { arr("progress").getJSONObject(it) }.map { x -> ProgressRecord(x.getInt("id"),x.getInt("student"),x.getInt("book"),x.getInt("memorized"),x.getInt("reviewed"),x.getInt("rating"),x.optString("note"),x.getString("date")) }
        val certs = (0 until arr("certificates").length()).map { arr("certificates").getJSONObject(it) }.map { x -> Certificate(x.getInt("id"),x.getInt("student"),x.getString("title"),x.getString("date")) }
        return AppSnapshot(users,students,circles,books,attendance,progress,certs)
    }
}
