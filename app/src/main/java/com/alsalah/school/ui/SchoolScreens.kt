package com.alsalah.school.ui

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.alsalah.school.SchoolViewModel

@Composable
fun SchoolRoot(vm: SchoolViewModel = hiltViewModel()) {
    val state by vm.state.collectAsState()
    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
        if (state.role == null) LoginScreen(state.loading, state.error, vm::signIn)
        else if (state.role == "admin") AdminStudentsScreen(state.students, state.error, vm::addStudent, vm::deleteStudent, vm::signOut)
        else RoleScreen(state.role ?: "", vm::signOut)
    }
}

@Composable
private fun LoginScreen(loading: Boolean, error: String?, onSignIn: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("مدرسة الصلاح", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(email, { email = it }, label = { Text("البريد الإلكتروني") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("كلمة المرور") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp))
        Button(onClick = { onSignIn(email, password) }, enabled = !loading, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) { Text(if (loading) "جارٍ الدخول..." else "تسجيل الدخول") }
        TextButton(onClick = {
            val activity = context as? FragmentActivity ?: return@TextButton
            val manager = BiometricManager.from(context)
            if (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS) {
                BiometricPrompt(activity, ContextCompat.getMainExecutor(context), object : BiometricPrompt.AuthenticationCallback() {}).authenticate(
                    BiometricPrompt.PromptInfo.Builder().setTitle("مدرسة الصلاح").setSubtitle("البصمة متاحة بعد تفعيلها من داخل التطبيق").setNegativeButtonText("إلغاء").build())
            }
        }) { Text("فتح بالبصمة (بعد تسجيل الدخول الأول)") }
    }
}

@Composable
private fun AdminStudentsScreen(students: List<com.alsalah.school.data.Student>, error: String?, add: (String, String, String) -> Unit, delete: (String) -> Unit, logout: () -> Unit) {
    var show by remember { mutableStateOf(false) }
    Scaffold(topBar = { TopAppBar(title = { Text("إدارة الطلاب") }, actions = { TextButton(onClick = logout) { Text("خروج") } }) },
        floatingActionButton = { FloatingActionButton(onClick = { show = true }) { Text("+") } }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            Text("عدد الطلاب: ${students.size}", style = MaterialTheme.typography.titleMedium)
            LazyColumn { items(students, key = { it.id }) { student ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(student.name); Text("الصف: ${student.classId}", style = MaterialTheme.typography.bodySmall) }
                        TextButton(onClick = { delete(student.id) }) { Text("تعطيل") }
                    }
                }
            } }
        }
    }
    if (show) AddStudentDialog(onDismiss = { show = false }, onAdd = { n, c, p -> add(n, c, p); show = false })
}

@Composable
private fun AddStudentDialog(onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }; var classId by remember { mutableStateOf("") }; var parent by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("إضافة طالب") }, text = {
        Column { OutlinedTextField(name, { name = it }, label = { Text("اسم الطالب") }); OutlinedTextField(classId, { classId = it }, label = { Text("معرّف الصف") }); OutlinedTextField(parent, { parent = it }, label = { Text("UID حساب ولي الأمر") }) }
    }, confirmButton = { TextButton(onClick = { onAdd(name, classId, parent) }) { Text("حفظ") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } })
}

@Composable
private fun RoleScreen(role: String, logout: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(if (role == "teacher") "واجهة المعلم" else "واجهة الطالب / ولي الأمر", style = MaterialTheme.typography.headlineSmall)
        Text("تم تسجيل الدخول. ستُضاف ميزات هذا الدور في المراحل التالية.")
        Button(onClick = logout) { Text("تسجيل الخروج") }
    }
}
