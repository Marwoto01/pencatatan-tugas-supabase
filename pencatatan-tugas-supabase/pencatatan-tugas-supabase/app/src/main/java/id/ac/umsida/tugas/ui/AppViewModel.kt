package id.ac.umsida.tugas.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParser
import id.ac.umsida.tugas.data.*
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AppViewModel : ViewModel() {
    var loggedIn by mutableStateOf(ApiClient.session.isLoggedIn)
    var email by mutableStateOf(ApiClient.session.email ?: "")
    var loading by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)
    val courses = mutableStateListOf<Course>()
    val tasks = mutableStateListOf<Task>()

    init { if (loggedIn) refresh() }

    private fun run(block: suspend () -> Unit) = viewModelScope.launch {
        loading = true
        try { block() } catch (e: Exception) { message = errorText(e) } finally { loading = false }
    }

    private fun errorText(e: Exception): String {
        if (e is HttpException) {
            if (e.code() == 401) { forceLogout(); return "Sesi berakhir, silakan login lagi" }
            try {
                val o = JsonParser.parseString(e.response()?.errorBody()?.string()).asJsonObject
                for (k in listOf("msg", "error_description", "message", "error"))
                    if (o.has(k)) return o.get(k).asString
            } catch (_: Exception) {}
            return "Kesalahan server (${e.code()})"
        }
        return e.message ?: "Terjadi kesalahan"
    }

    private fun forceLogout() { ApiClient.session.clear(); loggedIn = false; courses.clear(); tasks.clear() }

    fun login(mail: String, pass: String) = run {
        val res = ApiClient.auth.signIn(AuthRequest(mail.trim(), pass))
        ApiClient.session.save(res, mail.trim())
        email = ApiClient.session.email ?: mail
        loggedIn = true
        loadAll()
    }

    fun register(mail: String, pass: String) = run {
        val r = ApiClient.auth.signUp(AuthRequest(mail.trim(), pass))
        if (!r.isSuccessful) throw HttpException(r)
        // Jika "Confirm email" dimatikan di Supabase, langsung bisa login
        try {
            val res = ApiClient.auth.signIn(AuthRequest(mail.trim(), pass))
            ApiClient.session.save(res, mail.trim())
            email = mail.trim(); loggedIn = true; loadAll()
        } catch (e: Exception) {
            message = "Registrasi berhasil. Cek email untuk konfirmasi, lalu login."
        }
    }

    fun logout() = viewModelScope.launch {
        try { ApiClient.auth.logout() } catch (_: Exception) {}
        forceLogout()
    }

    fun refresh() { run { loadAll() } }

    private suspend fun loadAll() {
        val c = ApiClient.data.courses(); val t = ApiClient.data.tasks()
        courses.clear(); courses.addAll(c)
        tasks.clear(); tasks.addAll(t)
    }

    fun addCourse(name: String, lecturer: String) = run {
        ApiClient.data.addCourse(Course(name = name, lecturer = lecturer.ifBlank { null }))
        loadAll()
    }

    fun deleteCourse(c: Course) = run { ApiClient.data.deleteCourse("eq.${c.id}"); loadAll() }

    fun addTask(title: String, desc: String, deadline: String, courseId: String?) = run {
        ApiClient.data.addTask(
            Task(courseId = courseId, title = title,
                description = desc.ifBlank { null }, deadline = deadline.ifBlank { null })
        )
        loadAll()
    }

    fun toggleDone(t: Task) = run {
        ApiClient.data.setDone("eq.${t.id}", TaskDonePatch(!t.isDone)); loadAll()
    }

    fun deleteTask(t: Task) = run { ApiClient.data.deleteTask("eq.${t.id}"); loadAll() }
}
