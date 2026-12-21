package id.ac.umsida.tugas.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import id.ac.umsida.tugas.data.Course
import id.ac.umsida.tugas.data.Task

@Composable
fun AuthScreen(vm: AppViewModel) {
    var mail by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Catatan Tugas Kuliah", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text("Masuk atau daftar untuk menyimpan tugasmu", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(mail, { mail = it }, label = { Text("Email") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(pass, { pass = it }, label = { Text("Password (min. 6 karakter)") },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.login(mail, pass) }, enabled = !vm.loading && mail.isNotBlank() && pass.length >= 6) { Text("Login") }
            OutlinedButton(onClick = { vm.register(mail, pass) }, enabled = !vm.loading && mail.isNotBlank() && pass.length >= 6) { Text("Daftar") }
        }
        if (vm.loading) { Spacer(Modifier.height(12.dp)); LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: AppViewModel) {
    var tab by remember { mutableIntStateOf(0) }
    var showDialog by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column { Text("Catatan Tugas"); Text(vm.email, style = MaterialTheme.typography.labelSmall) } },
                actions = {
                    TextButton(onClick = { vm.refresh() }) { Text("Muat ulang") }
                    TextButton(onClick = { vm.logout() }) { Text("Logout") }
                }
            )
        },
        floatingActionButton = { FloatingActionButton(onClick = { showDialog = true }) { Text("+") } },
        snackbarHost = {}
    ) { pad ->
        Column(Modifier.padding(pad)) {
            TabRow(selectedTabIndex = tab) {
                Tab(tab == 0, { tab = 0 }, text = { Text("Tugas (${vm.tasks.size})") })
                Tab(tab == 1, { tab = 1 }, text = { Text("Mata Kuliah (${vm.courses.size})") })
            }
            if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (tab == 0) TaskList(vm) else CourseList(vm)
        }
    }
    if (showDialog) {
        if (tab == 0) AddTaskDialog(vm) { showDialog = false } else AddCourseDialog(vm) { showDialog = false }
    }
}

@Composable
private fun TaskList(vm: AppViewModel) {
    if (vm.tasks.isEmpty()) { Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Belum ada tugas") }; return }
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(vm.tasks, key = { it.id ?: it.title }) { t ->
            val course = vm.courses.firstOrNull { it.id == t.courseId }?.name
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(t.isDone, { vm.toggleDone(t) })
                    Column(Modifier.weight(1f)) {
                        Text(t.title, style = MaterialTheme.typography.titleMedium)
                        listOfNotNull(course, t.deadline?.let { "Deadline $it" }).joinToString(" • ")
                            .takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        t.description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                    TextButton(onClick = { vm.deleteTask(t) }) { Text("Hapus") }
                }
            }
        }
    }
}

@Composable
private fun CourseList(vm: AppViewModel) {
    if (vm.courses.isEmpty()) { Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Belum ada mata kuliah") }; return }
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(vm.courses, key = { it.id ?: it.name }) { c: Course ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(c.name, style = MaterialTheme.typography.titleMedium)
                        c.lecturer?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                    TextButton(onClick = { vm.deleteCourse(c) }) { Text("Hapus") }
                }
            }
        }
    }
}

@Composable
private fun AddCourseDialog(vm: AppViewModel, onClose: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var lecturer by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Tambah Mata Kuliah") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nama mata kuliah") }, singleLine = true)
                OutlinedTextField(lecturer, { lecturer = it }, label = { Text("Dosen (opsional)") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { vm.addCourse(name.trim(), lecturer.trim()); onClose() }, enabled = name.isNotBlank()) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Batal") } }
    )
}

@Composable
private fun AddTaskDialog(vm: AppViewModel, onClose: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }
    var courseId by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Tambah Tugas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Judul tugas") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("Deskripsi (opsional)") })
                OutlinedTextField(deadline, { deadline = it }, label = { Text("Deadline (yyyy-MM-dd)") }, singleLine = true)
                if (vm.courses.isNotEmpty()) {
                    Text("Mata kuliah:", style = MaterialTheme.typography.labelMedium)
                    vm.courses.forEach { c ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(courseId == c.id, { courseId = c.id })
                            Text(c.name)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { vm.addTask(title.trim(), desc.trim(), deadline.trim(), courseId); onClose() },
                enabled = title.isNotBlank()) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Batal") } }
    )
}
