package id.ac.umsida.tugas

import android.app.Application
import id.ac.umsida.tugas.data.ApiClient

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.init(this)
    }
}
