package id.ac.umsida.tugas

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import id.ac.umsida.tugas.data.ApiClient
import id.ac.umsida.tugas.ui.AppViewModel
import id.ac.umsida.tugas.ui.AuthScreen
import id.ac.umsida.tugas.ui.HomeScreen

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    LaunchedEffect(vm.message) {
                        vm.message?.let { Toast.makeText(this@MainActivity, it, Toast.LENGTH_LONG).show(); vm.message = null }
                    }
                    if (vm.loggedIn) HomeScreen(vm) else AuthScreen(vm)
                }
            }
        }
    }
}
