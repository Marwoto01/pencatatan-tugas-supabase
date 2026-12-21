package id.ac.umsida.tugas.data

import android.content.Context
import id.ac.umsida.tugas.BuildConfig
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    lateinit var session: SessionManager
        private set
    lateinit var auth: AuthApi
        private set
    lateinit var data: DataApi
        private set

    fun init(context: Context) {
        session = SessionManager(context.applicationContext)

        // TOKEN DI SETIAP REQUEST: apikey + Authorization: Bearer <JWT user>
        val headers = Interceptor { chain ->
            val token = session.accessToken ?: BuildConfig.SUPABASE_ANON_KEY
            chain.proceed(
                chain.request().newBuilder()
                    .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    .header("Authorization", "Bearer $token")
                    .header("Content-Type", "application/json")
                    .build()
            )
        }

        // Jika 401 (JWT expired): refresh token lalu ulangi request satu kali
        val refresher = Authenticator { _, response ->
            val path = response.request.url.encodedPath
            if (response.request.header("X-Retried") != null || path.startsWith("/auth/v1/token")) null
            else if (!session.refreshBlocking()) null
            else response.request.newBuilder().header("X-Retried", "1").build()
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(headers)
            .authenticator(refresher)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BuildConfig.SUPABASE_URL.trimEnd('/') + "/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        auth = retrofit.create(AuthApi::class.java)
        data = retrofit.create(DataApi::class.java)
    }
}
