package id.ac.umsida.tugas.data

import retrofit2.Response
import retrofit2.http.*

interface AuthApi {
    @POST("auth/v1/signup")
    suspend fun signUp(@Body body: AuthRequest): Response<Unit>

    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(@Body body: AuthRequest): AuthResponse

    @POST("auth/v1/logout")
    suspend fun logout(): Response<Unit>
}

/** Endpoint PostgREST. Authorization: Bearer <access_token> ditambahkan oleh interceptor. */
interface DataApi {
    @GET("rest/v1/courses?select=*&order=created_at.desc")
    suspend fun courses(): List<Course>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/courses")
    suspend fun addCourse(@Body c: Course): List<Course>

    @DELETE("rest/v1/courses")
    suspend fun deleteCourse(@Query("id") idEq: String): Response<Unit>

    @GET("rest/v1/tasks?select=*&order=deadline.asc.nullslast")
    suspend fun tasks(): List<Task>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/tasks")
    suspend fun addTask(@Body t: Task): List<Task>

    @PATCH("rest/v1/tasks")
    suspend fun setDone(@Query("id") idEq: String, @Body body: TaskDonePatch): Response<Unit>

    @DELETE("rest/v1/tasks")
    suspend fun deleteTask(@Query("id") idEq: String): Response<Unit>
}
