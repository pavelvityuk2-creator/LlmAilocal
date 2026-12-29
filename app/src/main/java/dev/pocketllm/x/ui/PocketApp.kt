package dev.pocketllm.x.ui

import android.content.Context
import android.net.Uri
import android.os.PowerManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import com.arm.aichat.AiChat
import com.arm.aichat.InferenceEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private data class Msg(val user: Boolean, val text: String)

@Composable
fun PocketApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val engine = remember { AiChat.getInferenceEngine(context.applicationContext) }
    val state by engine.state.collectAsState()
    var modelPath by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Импортируй GGUF-файл, затем загрузи модель.") }
    var prompt by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf<Msg>() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            status = "Проверка и импорт модели…"
            try {
                modelPath = importGguf(context, uri)
                status = "Модель импортирована. Нажми «Загрузить»."
            } catch (e: Exception) {
                status = "Ошибка импорта: ${e.message}"
            } finally { busy = false }
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("PocketLLM X", style = MaterialTheme.typography.headlineMedium)
        Text("Локальный GGUF-инференс · ARM64")
        Spacer(Modifier.height(12.dp))
        Text(status, style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { picker.launch(arrayOf("*/*")) }, enabled = !busy) { Text("Импорт GGUF") }
            Button(onClick = {
                val path = modelPath ?: return@Button
                scope.launch {
                    busy = true
                    try {
                        val initial = engine.state.first {
                            it is InferenceEngine.State.Initialized || it is InferenceEngine.State.Error
                        }
                        if (initial is InferenceEngine.State.Error) throw initial.exception
                        engine.loadModel(path)
                        engine.setSystemPrompt("Ты полезный локальный ИИ-помощник. Отвечай ясно и по делу.")
                        status = "Модель загружена локально."
                    } catch (e: Exception) { status = "Ошибка загрузки: ${e.message}" }
                    finally { busy = false }
                }
            }, enabled = modelPath != null && !busy) { Text("Загрузить") }
        }
        Text("Состояние: ${state.javaClass.simpleName}", style = MaterialTheme.typography.labelSmall)
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp)) {
            items(messages) { m ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text((if (m.user) "Ты: " else "ИИ: ") + m.text, Modifier.padding(12.dp))
                }
            }
        }
        OutlinedTextField(
            value = prompt, onValueChange = { prompt = it },
            modifier = Modifier.fillMaxWidth(), label = { Text("Сообщение") }
        )
        Button(
            onClick = {
                val q = prompt.trim()
                if (q.isNotEmpty() && state is InferenceEngine.State.ModelReady) {
                    prompt = ""
                    messages.add(Msg(true, q))
                    val answerIndex = messages.size
                    messages.add(Msg(false, ""))
                    scope.launch {
                        try {
                            engine.sendUserPrompt(q, predictLength = 256).collect { piece ->
                                val old = messages[answerIndex]
                                messages[answerIndex] = old.copy(text = old.text + piece)
                            }
                        } catch (e: Exception) {
                            messages[answerIndex] = Msg(false, "Ошибка генерации: ${e.message}")
                        }
                    }
                }
            },
            enabled = state is InferenceEngine.State.ModelReady && prompt.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Отправить") }
    }
}

private suspend fun importGguf(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
    val name = DocumentFile.fromSingleUri(context, uri)?.name ?: "model.gguf"
    require(name.endsWith(".gguf", ignoreCase = true)) { "Нужен файл .gguf" }
    val dir = File(context.filesDir, "models").apply { mkdirs() }
    val target = File(dir, name.replace(Regex("[^A-Za-z0-9._-]"), "_"))
    require(!target.exists()) { "Модель с таким именем уже импортирована" }
    context.contentResolver.openInputStream(uri)?.use { input ->
        val magic = ByteArray(4)
        require(input.read(magic) == 4 && magic.contentEquals(byteArrayOf(71, 71, 85, 70))) {
            "Неверная сигнатура GGUF"
        }
        target.outputStream().buffered().use { out ->
            out.write(magic)
            input.copyTo(out)
        }
    } ?: error("Не удалось открыть файл")
    target.absolutePath
}
