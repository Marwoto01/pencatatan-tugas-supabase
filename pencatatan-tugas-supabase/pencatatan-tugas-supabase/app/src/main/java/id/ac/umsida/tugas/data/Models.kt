package id.ac.umsida.tugas.data

import com.google.gson.annotations.SerializedName

data class AuthRequest(val email: String, val password: String)
data class RefreshRequest(@SerializedName("refresh_token") val refreshToken: String)

data class UserDto(val id: String?, val email: String?)
data class AuthResponse(
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("refresh_token") val refreshToken: String?,
    @SerializedName("expires_in") val expiresIn: Long?,
    val user: UserDto?
)

data class Course(
    val id: String? = null,
    val name: String,
    val lecturer: String? = null
)

data class Task(
    val id: String? = null,
    @SerializedName("course_id") val courseId: String? = null,
    val title: String,
    val description: String? = null,
    val deadline: String? = null,           // format yyyy-MM-dd
    @SerializedName("is_done") val isDone: Boolean = false
)

data class TaskDonePatch(@SerializedName("is_done") val isDone: Boolean)
