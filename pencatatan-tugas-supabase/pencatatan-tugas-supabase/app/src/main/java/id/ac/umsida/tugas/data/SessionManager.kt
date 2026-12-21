package id.ac.umsida.tugas.data

import android.content.Context
import com.google.gson.Gson
import id.ac.umsida.tugas.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/** Menyimpan access token + refresh token (JWT dari Supabase Auth). */
class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    private val plain = OkHttpClient()
    private val gson = Gson()

    val accessToken: String? get() = prefs.getString("access", null)
    val refreshToken: String? get() = prefs.getString("refresh", null)
    val email: String? get() = prefs.getString("email", null)
    val isLoggedIn: Boolean get() = accessToken != null

    fun save(res: AuthResponse, fallbackEmail: String? = null) {
        prefs.edit()
            .putString("access", res.accessToken)
            .putString("refresh", res.refreshToken)
            .putString("email", res.user?.email ?: fallbackEmail ?: email)
            .apply()
    }

    fun clear() = prefs.edit().clear().apply()

    /** Dipanggil OkHttp Authenticator saat server membalas 401 (token kedaluwarsa). */
    @Synchronized
    fun refreshBlocking(): Boolean {
        val rt = refreshToken ?: return false
        val body = gson.toJson(RefreshRequest(rt)).toRequestBody("application/json".toMediaType())
        val req = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/auth/v1/token?grant_type=refresh_token")
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .post(body).build()
        return try {
            plain.newCall(req).execute().use { r ->
                if (!r.isSuccessful) { clear(); false }
                else {
                    val res = gson.fromJson(r.body?.string(), AuthResponse::class.java)
                    if (res.accessToken == null) { clear(); false } else { save(res); true }
                }
            }
        } catch (e: Exception) { false }
    }
}
