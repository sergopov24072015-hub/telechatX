package com.telechatx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.appwrite.Client
import io.appwrite.ID
import io.appwrite.services.Account
import kotlinx.coroutines.launch

private val Bg = Color(0xFF101820)
private val Panel = Color(0xFF1B2733)
private val Accent = Color(0xFF36A9E1)
private val MainText = Color(0xFFF2F6FA)
private val Muted = Color(0xFF9EADB9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val client = Client(this)
            .setEndpoint(AppwriteConfig.ENDPOINT)
            .setProject(AppwriteConfig.PROJECT_ID)
        val account = Account(client)
        setContent { TelechatApp(account) }
    }
}

@Composable
private fun TelechatApp(account: Account) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var signedInEmail by remember { mutableStateOf<String?>(null) }
    var isRegister by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("Подключи Appwrite, чтобы включить аккаунты.") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent, background = Bg, surface = Panel,
        onBackground = MainText, onSurface = MainText
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
            if (signedInEmail != null) {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("telechatX", style = MaterialTheme.typography.headlineLarge, color = MainText)
                    Text("Привет, $signedInEmail", color = Muted)
                    Text("Личные чаты подключим следующим этапом после настройки базы Appwrite.", color = MainText)
                    Text("Сейчас работает экран авторизации; серверные переписки ещё не настроены.", color = Muted)
                    Button(onClick = {
                        scope.launch {
                            busy = true
                            try {
                                account.deleteSession("current")
                                signedInEmail = null
                                status = "Ты вышел из аккаунта."
                            } catch (e: Exception) { status = e.message ?: "Не удалось выйти." }
                            busy = false
                        }
                    }, enabled = !busy) { Text("Выйти") }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text("telechatX", style = MaterialTheme.typography.headlineLarge, color = MainText)
                    Text("Твои разговоры. Твой круг.", color = Muted)
                    Spacer(Modifier.height(28.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(if (isRegister) "Создать аккаунт" else "Войти", style = MaterialTheme.typography.titleLarge)
                            if (isRegister) OutlinedTextField(
                                value = displayName, onValueChange = { displayName = it },
                                label = { Text("Имя профиля") }, singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = email, onValueChange = { email = it },
                                label = { Text("Электронная почта") }, singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = password, onValueChange = { password = it },
                                label = { Text("Пароль") }, singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    scope.launch {
                                        busy = true
                                        status = "Подключаемся…"
                                        try {
                                            if (AppwriteConfig.PROJECT_ID == "PASTE_YOUR_PROJECT_ID_HERE") {
                                                error("Сначала укажи Project ID в AppwriteConfig.kt")
                                            }
                                            if (isRegister) {
                                                account.create(
                                                    userId = ID.unique(),
                                                    email = email.trim(),
                                                    password = password,
                                                    name = displayName.trim().ifBlank { email.substringBefore("@") }
                                                )
                                                account.createEmailPasswordSession(email.trim(), password)
                                            } else {
                                                account.createEmailPasswordSession(email.trim(), password)
                                            }
                                            signedInEmail = email.trim()
                                            status = "Готово!"
                                        } catch (e: Exception) {
                                            status = e.message ?: "Ошибка Appwrite. Проверь настройки проекта."
                                        }
                                        busy = false
                                    }
                                },
                                enabled = !busy && email.contains("@") && password.length >= 8 && (!isRegister || displayName.isNotBlank()),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (busy) "Подожди…" else if (isRegister) "Зарегистрироваться" else "Войти") }
                            TextButton(onClick = { isRegister = !isRegister; status = "" }) {
                                Text(if (isRegister) "Уже есть аккаунт? Войти" else "Нет аккаунта? Создать")
                            }
                            Text(status, color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Версия 0.4 • Android 7.0+", color = Muted)
                }
            }
        }
    }
}
